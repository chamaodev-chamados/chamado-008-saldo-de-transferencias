package com.cofrinho.banco.controller;

import com.cofrinho.banco.support.ApiClient;
import com.cofrinho.banco.support.ApiClient.Entry;
import com.cofrinho.banco.support.ApiClient.Reply;
import com.cofrinho.banco.support.SimultaneousRequests;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:simultaneous;LOCK_TIMEOUT=10000")
@AutoConfigureMockMvc
@Import(SimultaneousRequests.Instrumentation.class)
class SimultaneousOperationsTest {

    @Autowired
    private MockMvc mockMvc;

    private ApiClient api;

    @BeforeEach
    void setUp() {
        api = new ApiClient(mockMvc);
    }

    @Test
    void simultaneousOperations_shouldKeepBalancesAndStatementsConsistent() {
        SoftAssertions softly = new SoftAssertions();

        sameSource(softly);
        sameTarget(softly);
        oppositeDirections(softly);
        depositDuringTransfer(softly);
        balanceForOnlyOne(softly);
        dailyLimitForOnlyOne(softly);

        softly.assertAll();
    }

    private void sameSource(SoftAssertions softly) {
        long ana = api.openAccount("1000.00");
        long bruno = api.openAccount("0");
        long carla = api.openAccount("0");

        List<Reply> replies = SimultaneousRequests.run(
                () -> api.transfer(ana, bruno, "100.00"),
                () -> api.transfer(ana, carla, "30.00"));

        String scenario = "Duas transferências saindo da mesma conta";
        expectAllAccepted(softly, scenario, replies);
        expectAccount(softly, scenario + ", origem", ana, "870.00");
        expectAccount(softly, scenario + ", primeiro destino", bruno, "100.00");
        expectAccount(softly, scenario + ", segundo destino", carla, "30.00");
    }

    private void sameTarget(SoftAssertions softly) {
        long ana = api.openAccount("1000.00");
        long bruno = api.openAccount("1000.00");
        long carla = api.openAccount("0");

        List<Reply> replies = SimultaneousRequests.run(
                () -> api.transfer(ana, carla, "100.00"),
                () -> api.transfer(bruno, carla, "30.00"));

        String scenario = "Duas transferências chegando na mesma conta";
        expectAllAccepted(softly, scenario, replies);
        expectAccount(softly, scenario + ", primeira origem", ana, "900.00");
        expectAccount(softly, scenario + ", segunda origem", bruno, "970.00");
        expectAccount(softly, scenario + ", destino", carla, "130.00");
    }

    private void oppositeDirections(SoftAssertions softly) {
        long ana = api.openAccount("1000.00");
        long bruno = api.openAccount("1000.00");

        List<Reply> replies = SimultaneousRequests.run(
                () -> api.transfer(ana, bruno, "100.00"),
                () -> api.transfer(bruno, ana, "30.00"));

        String scenario = "Duas contas transferindo uma para a outra";
        expectAllAccepted(softly, scenario, replies);
        expectAccount(softly, scenario + ", primeira conta", ana, "930.00");
        expectAccount(softly, scenario + ", segunda conta", bruno, "1070.00");
    }

    private void depositDuringTransfer(SoftAssertions softly) {
        long ana = api.openAccount("1000.00");
        long bruno = api.openAccount("0");

        List<Reply> replies = SimultaneousRequests.run(
                () -> api.transfer(ana, bruno, "100.00"),
                () -> api.deposit(ana, "500.00"));

        String scenario = "Depósito enquanto a conta transfere";
        expectAllAccepted(softly, scenario, replies);
        expectAccount(softly, scenario + ", conta que recebeu o depósito", ana, "1400.00");
        expectAccount(softly, scenario + ", destino", bruno, "100.00");
    }

    private void balanceForOnlyOne(SoftAssertions softly) {
        long ana = api.openAccount("100.00");
        long bruno = api.openAccount("0");
        long carla = api.openAccount("0");

        List<Reply> replies = SimultaneousRequests.run(
                () -> api.transfer(ana, bruno, "80.00"),
                () -> api.transfer(ana, carla, "80.00"));

        String scenario = "Saldo suficiente para apenas uma das duas transferências";
        expectOneRefused(softly, scenario, replies);
        expectAccount(softly, scenario + ", origem", ana, "20.00");
        softly.assertThat(api.balanceOf(bruno).add(api.balanceOf(carla)))
                .as(scenario + ": total recebido pelos destinos")
                .isEqualByComparingTo("80.00");
    }

    private void dailyLimitForOnlyOne(SoftAssertions softly) {
        long ana = api.openAccount("10000.00", "5000.00");
        long bruno = api.openAccount("0");
        long carla = api.openAccount("0");

        List<Reply> replies = SimultaneousRequests.run(
                () -> api.transfer(ana, bruno, "3000.00"),
                () -> api.transfer(ana, carla, "3000.00"));

        String scenario = "Limite diário suficiente para apenas uma das duas transferências";
        expectOneRefused(softly, scenario, replies);
        expectAccount(softly, scenario + ", origem", ana, "7000.00");
    }

    private void expectAllAccepted(SoftAssertions softly, String scenario, List<Reply> replies) {
        softly.assertThat(replies)
                .as(scenario + ": as duas operações são válidas e deveriam ser aceitas. Respostas: " + replies)
                .allMatch(reply -> reply.status() == 200 || reply.status() == 201);
    }

    private void expectOneRefused(SoftAssertions softly, String scenario, List<Reply> replies) {
        softly.assertThat(replies)
                .extracting(Reply::status)
                .as(scenario + ": uma deveria ser aceita (201) e a outra recusada (409). Respostas: " + replies)
                .containsExactlyInAnyOrder(201, 409);
    }

    private void expectAccount(SoftAssertions softly, String description, long accountId, String expected) {
        BigDecimal balance = api.balanceOf(accountId);
        softly.assertThat(balance).as(description + ": saldo").isEqualByComparingTo(expected);
        softly.assertThat(isConsistent(api.statementOf(accountId), balance))
                .as(description + ": extrato " + api.statementOf(accountId) + " deveria formar uma sequência, "
                        + "sem saldos repetidos, que termina no saldo " + balance)
                .isTrue();
    }

    private boolean isConsistent(List<Entry> entries, BigDecimal balance) {
        if (entries.isEmpty()) {
            return balance.signum() == 0;
        }
        List<BigDecimal> previous = new ArrayList<>();
        List<BigDecimal> after = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Entry entry : entries) {
            previous.add(entry.balanceAfter().subtract(entry.signedAmount()).setScale(2));
            after.add(entry.balanceAfter().setScale(2));
            total = total.add(entry.signedAmount());
        }
        boolean noRepeats = after.stream().distinct().count() == after.size();
        boolean chained = previous.stream().allMatch(value -> value.signum() == 0 || after.contains(value));
        return noRepeats && chained && total.compareTo(balance) == 0 && after.contains(balance.setScale(2));
    }
}
