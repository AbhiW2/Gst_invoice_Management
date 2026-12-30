package com.example.Backend.dto;

import com.example.Backend.entity.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

public record InvoiceResponse(
        Long id, String invoiceNumber, String customerName, String customerState,
        LocalDate invoiceDate, List<Item> items, List<PaymentInfo> payments,
        BigDecimal taxableTotal, BigDecimal cgstTotal, BigDecimal sgstTotal, BigDecimal igstTotal,
        BigDecimal total, BigDecimal paidAmount, BigDecimal balance, PaymentStatus status) {

    public record Item(String description, BigDecimal quantity, BigDecimal unitPrice,
            BigDecimal gstRate, BigDecimal taxableValue,
            BigDecimal cgst, BigDecimal sgst, BigDecimal igst) {
    }

    public record PaymentInfo(BigDecimal amount, LocalDate paymentDate) {
    }

    public static InvoiceResponse from(Invoice inv) {
        List<Item> items = inv.getItems().stream()
                .map(i -> new Item(i.getDescription(), i.getQuantity(), i.getUnitPrice(),
                        i.getGstRate(), i.getTaxableValue(),
                        i.getCgst(), i.getSgst(), i.getIgst()))
                .toList();

        List<PaymentInfo> payments = inv.getPayments().stream()
                .map(p -> new PaymentInfo(p.getAmount(), p.getPaymentDate()))
                .toList();

        return new InvoiceResponse(inv.getId(), inv.getInvoiceNumber(), inv.getCustomerName(),
                inv.getCustomerState(), inv.getInvoiceDate(), items, payments,
                sum(inv, InvoiceItem::getTaxableValue), sum(inv, InvoiceItem::getCgst),
                sum(inv, InvoiceItem::getSgst), sum(inv, InvoiceItem::getIgst),
                inv.getTotal(), inv.getPaidAmount(), inv.getBalance(), inv.getStatus());
    }

    private static BigDecimal sum(Invoice inv, Function<InvoiceItem, BigDecimal> field) {
        return inv.getItems().stream().map(field).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}