package com.cofrinho.banco.controller;

import com.cofrinho.banco.support.ApiClient;
import com.cofrinho.banco.support.ApiClient.Reply;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class BankingFlowTest {

    @Autowired
    private MockMvc mockMvc;

    private ApiClient api;

    @BeforeEach
    void setUp() {
        api = new ApiClient(mockMvc);
    }

    @Test
    void transfer_shouldMoveMoneyAndRegisterStatement() {
        long source = api.openAccount("500.00");
        long target = api.openAccount("0");

        Reply reply = api.transfer(source, target, "120.50");

        assertThat(reply.status()).isEqualTo(201);
        assertThat(api.balanceOf(source)).isEqualByComparingTo("379.50");
        assertThat(api.balanceOf(target)).isEqualByComparingTo("120.50");
        assertThat(api.statementOf(source)).hasSize(2);
        assertThat(api.statementOf(target)).hasSize(1);
    }

    @Test
    void transfer_shouldRejectInsufficientBalance() {
        long source = api.openAccount("50.00");
        long target = api.openAccount("0");

        assertThat(api.transfer(source, target, "50.01").status()).isEqualTo(409);
        assertThat(api.balanceOf(source)).isEqualByComparingTo("50.00");
    }

    @Test
    void transfer_shouldRejectAmountAboveDailyLimit() {
        long source = api.openAccount("1000.00", "300.00");
        long target = api.openAccount("0");

        assertThat(api.transfer(source, target, "200.00").status()).isEqualTo(201);
        assertThat(api.transfer(source, target, "100.01").status()).isEqualTo(409);
        assertThat(api.transfer(source, target, "100.00").status()).isEqualTo(201);
        assertThat(api.balanceOf(source)).isEqualByComparingTo("700.00");
    }

    @Test
    void transfer_shouldRejectSameAccountAndInvalidAmounts() {
        long source = api.openAccount("100.00");
        long target = api.openAccount("0");

        assertThat(api.transfer(source, source, "10.00").status()).isEqualTo(409);
        assertThat(api.transfer(source, target, "0").status()).isEqualTo(409);
        assertThat(api.transfer(source, target, "-5.00").status()).isEqualTo(409);
        assertThat(api.transfer(source, target, "1.001").status()).isEqualTo(409);
    }

    @Test
    void transfer_shouldFailForUnknownAccount() {
        long source = api.openAccount("100.00");

        assertThat(api.transfer(source, 999_999L, "10.00").status()).isEqualTo(404);
        assertThat(api.balanceOf(source)).isEqualByComparingTo("100.00");
    }

    @Test
    void deposit_shouldIncreaseBalance() {
        long account = api.openAccount("10.00");

        assertThat(api.deposit(account, "15.25").status()).isEqualTo(200);
        assertThat(api.balanceOf(account)).isEqualByComparingTo("25.25");
    }
}
