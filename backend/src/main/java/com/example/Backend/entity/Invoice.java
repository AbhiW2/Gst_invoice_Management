package com.example.Backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "invoices")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String invoiceNumber;

    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false)
    private String customerState;

    @Column(nullable = false)
    private LocalDate invoiceDate;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Payment> payments = new ArrayList<>();

    public void addItem(InvoiceItem item) {
        item.setInvoice(this);
        items.add(item);
    }

    public void addPayment(Payment payment) {
        BigDecimal amount = payment.getAmount();

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        }
        if (amount.compareTo(getBalance()) > 0) {
            throw new IllegalArgumentException("Amount cannot be more than the balance");
        }

        payment.setInvoice(this);
        payments.add(payment);
        paidAmount = paidAmount.add(amount);
    }

    public BigDecimal getBalance() {
        return total.subtract(paidAmount);
    }

    public PaymentStatus getStatus() {
        if (paidAmount.signum() == 0) return PaymentStatus.UNPAID;
        return getBalance().signum() == 0 ? PaymentStatus.PAID : PaymentStatus.PARTIALLY_PAID;
    }

    public Long getId() { return id; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public String getCustomerName() { return customerName; }
    public String getCustomerState() { return customerState; }
    public LocalDate getInvoiceDate() { return invoiceDate; }
    public BigDecimal getTotal() { return total; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public List<InvoiceItem> getItems() { return items; }
    public List<Payment> getPayments() { return payments; }

    public void setInvoiceNumber(String v) { invoiceNumber = v; }
    public void setCustomerName(String v) { customerName = v; }
    public void setCustomerState(String v) { customerState = v; }
    public void setInvoiceDate(LocalDate v) { invoiceDate = v; }
    public void setTotal(BigDecimal v) { total = v; }
}