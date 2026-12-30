package com.example.Backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "invoice_items")
public class InvoiceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invoice_id")
    private Invoice invoice;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal quantity;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal gstRate;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal taxableValue;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal cgst;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal sgst;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal igst;

    public Long getId() { return id; }
    public String getDescription() { return description; }
    public BigDecimal getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getGstRate() { return gstRate; }
    public BigDecimal getTaxableValue() { return taxableValue; }
    public BigDecimal getCgst() { return cgst; }
    public BigDecimal getSgst() { return sgst; }
    public BigDecimal getIgst() { return igst; }

    void setInvoice(Invoice v) { invoice = v; }
    public void setDescription(String v) { description = v; }
    public void setQuantity(BigDecimal v) { quantity = v; }
    public void setUnitPrice(BigDecimal v) { unitPrice = v; }
    public void setGstRate(BigDecimal v) { gstRate = v; }
    public void setTaxableValue(BigDecimal v) { taxableValue = v; }
    public void setCgst(BigDecimal v) { cgst = v; }
    public void setSgst(BigDecimal v) { sgst = v; }
    public void setIgst(BigDecimal v) { igst = v; }
}