package com.cofrinho.banco.controller;

import com.cofrinho.banco.dto.AccountResponse;
import com.cofrinho.banco.dto.DepositRequest;
import com.cofrinho.banco.dto.OpenAccountRequest;
import com.cofrinho.banco.dto.StatementEntryResponse;
import com.cofrinho.banco.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse open(@RequestBody OpenAccountRequest request) {
        return AccountResponse.from(accountService.open(request.holderName(), request.initialDeposit(),
                request.dailyTransferLimit()));
    }

    @GetMapping("/{id}")
    public AccountResponse findById(@PathVariable Long id) {
        return AccountResponse.from(accountService.findById(id));
    }

    @PostMapping("/{id}/deposits")
    public AccountResponse deposit(@PathVariable Long id, @RequestBody DepositRequest request) {
        return AccountResponse.from(accountService.deposit(id, request.amount()));
    }

    @GetMapping("/{id}/statement")
    public List<StatementEntryResponse> statement(@PathVariable Long id) {
        return accountService.statement(id).stream().map(StatementEntryResponse::from).toList();
    }
}
