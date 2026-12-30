package com.cofrinho.banco.support;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

public class ApiClient {

    private final MockMvc mockMvc;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public ApiClient(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    public long openAccount(String initialDeposit) {
        return openAccount(initialDeposit, "5000.00");
    }

    public long openAccount(String initialDeposit, String dailyLimit) {
        String body = """
                {"holderName": "Cliente de teste", "initialDeposit": %s, "dailyTransferLimit": %s}
                """.formatted(initialDeposit, dailyLimit);
        return send("/accounts", body).body().get("id").asLong();
    }

    public Reply transfer(long sourceId, long targetId, String amount) {
        String body = """
                {"sourceAccountId": %d, "targetAccountId": %d, "amount": %s}
                """.formatted(sourceId, targetId, amount);
        return send("/transfers", body);
    }

    public Reply deposit(long accountId, String amount) {
        return send("/accounts/" + accountId + "/deposits", "{\"amount\": " + amount + "}");
    }

    public BigDecimal balanceOf(long accountId) {
        return read("/accounts/" + accountId).get("balance").decimalValue();
    }

    public List<Entry> statementOf(long accountId) {
        List<Entry> entries = new ArrayList<>();
        for (JsonNode node : read("/accounts/" + accountId + "/statement")) {
            BigDecimal amount = node.get("amount").decimalValue();
            boolean outgoing = node.get("type").asString().equals("TRANSFER_OUT");
            entries.add(new Entry(outgoing ? amount.negate() : amount, node.get("balanceAfter").decimalValue()));
        }
        return entries;
    }

    private Reply send(String url, String body) {
        try {
            var response = mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andReturn().getResponse();
            return new Reply(response.getStatus(), jsonMapper.readTree(response.getContentAsString()));
        } catch (Exception e) {
            Throwable cause = e;
            while (cause.getCause() != null) {
                cause = cause.getCause();
            }
            return new Reply(500, jsonMapper.createObjectNode().put("message", cause.getMessage()));
        }
    }

    private JsonNode read(String url) {
        try {
            return jsonMapper.readTree(mockMvc.perform(get(url)).andReturn().getResponse().getContentAsString());
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public record Reply(int status, JsonNode body) {
    }

    public record Entry(BigDecimal signedAmount, BigDecimal balanceAfter) {
    }
}
