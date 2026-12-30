package com.example.Backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record InvoiceRequest(
        @NotBlank(message = "Customer name is required") String customerName,
        @NotBlank(message = "Customer state is required") String customerState,
        @NotNull(message = "Invoice date is required") LocalDate invoiceDate,
        @NotEmpty(message = "Add at least one item") List<@NotNull @Valid Item> items) {

    public record Item(
            @NotBlank(message = "Description is required") String description,
            @NotNull @Positive(message = "Quantity must be greater than 0")
            @Digits(integer = 8, fraction = 2) BigDecimal quantity,
            @NotNull @Positive(message = "Unit price must be greater than 0")
            @Digits(integer = 13, fraction = 2) BigDecimal unitPrice,
            @NotNull(message = "GST rate is required") BigDecimal gstRate) {
    }
}