package com.cofrinho.banco.controller;

import com.cofrinho.banco.dto.TransferRequest;
import com.cofrinho.banco.dto.TransferResponse;
import com.cofrinho.banco.service.TransferService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransferResponse create(@RequestBody TransferRequest request) {
        return TransferResponse.from(transferService.transfer(request.sourceAccountId(),
                request.targetAccountId(), request.amount()));
    }

    @GetMapping("/{id}")
    public TransferResponse findById(@PathVariable Long id) {
        return TransferResponse.from(transferService.findById(id));
    }
}
