package com.example.Backend.service;

import com.example.Backend.dto.InvoiceRequest;
import com.example.Backend.dto.InvoiceResponse;
import com.example.Backend.entity.Invoice;
import com.example.Backend.entity.InvoiceItem;
import com.example.Backend.repository.InvoiceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.example.Backend.dto.PaymentRequest;
import com.example.Backend.entity.Payment;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class InvoiceService {

    private final InvoiceRepository repository;
    private final TaxService taxService;

    public InvoiceService(InvoiceRepository repository, TaxService taxService) {
        this.repository = repository;
        this.taxService = taxService;
    }

    public InvoiceResponse create(InvoiceRequest request) {
        Invoice invoice = new Invoice();
        invoice.setCustomerName(request.customerName().trim());
        invoice.setCustomerState(request.customerState().trim());
        invoice.setInvoiceDate(request.invoiceDate());

        for (InvoiceRequest.Item input : request.items()) {
            InvoiceItem item = new InvoiceItem();
            item.setDescription(input.description().trim());
            item.setQuantity(input.quantity());
            item.setUnitPrice(input.unitPrice());
            item.setGstRate(input.gstRate());
            invoice.addItem(item);
        }

        taxService.calculate(invoice);

        Invoice saved = repository.save(invoice);
        // The database id is unique, so the invoice number is unique too
        saved.setInvoiceNumber(String.format("INV-%04d", saved.getId()));
        return InvoiceResponse.from(saved);
    }

    public List<InvoiceResponse> getAll() {
        return repository.findAll().stream().map(InvoiceResponse::from).toList();
    }

    public InvoiceResponse getById(Long id) {
        Invoice invoice = repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Invoice not found"));
        return InvoiceResponse.from(invoice);
    }
    public InvoiceResponse addPayment(Long id, PaymentRequest request) {
        Invoice invoice = repository.findByIdForUpdate(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Invoice not found"));

        invoice.addPayment(new Payment(request.amount(), LocalDate.now()));
        return InvoiceResponse.from(invoice);
    }
}