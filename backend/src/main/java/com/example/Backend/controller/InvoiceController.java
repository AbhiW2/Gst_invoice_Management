package com.example.Backend.controller;

import com.example.Backend.dto.InvoiceRequest;
import com.example.Backend.dto.InvoiceResponse;
import com.example.Backend.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import com.example.Backend.dto.PaymentRequest;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService service;

    public InvoiceController(InvoiceService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceResponse create(@Valid @RequestBody InvoiceRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<InvoiceResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public InvoiceResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }
    @PostMapping("/{id}/payments")
    public InvoiceResponse addPayment(@PathVariable Long id,
                                      @Valid @RequestBody PaymentRequest request) {
        return service.addPayment(id, request);
    }
}