package com.example.Backend;

import com.example.Backend.entity.Invoice;
import com.example.Backend.entity.Payment;
import com.example.Backend.entity.PaymentStatus;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentTest {

    @Test
    void assignmentExample() {
        Invoice invoice = new Invoice();
        invoice.setTotal(new BigDecimal("1324.24"));
        assertThat(invoice.getStatus()).isEqualTo(PaymentStatus.UNPAID);

        invoice.addPayment(payment("1000.00"));
        assertThat(invoice.getBalance()).isEqualByComparingTo("324.24");
        assertThat(invoice.getStatus()).isEqualTo(PaymentStatus.PARTIALLY_PAID);

        assertThatThrownBy(() -> invoice.addPayment(payment("324.25")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(invoice.getBalance()).isEqualByComparingTo("324.24");

        invoice.addPayment(payment("324.24"));
        assertThat(invoice.getBalance()).isEqualByComparingTo("0");
        assertThat(invoice.getStatus()).isEqualTo(PaymentStatus.PAID);
    }

    @Test
    void zeroAndNegativeAreRejected() {
        Invoice invoice = new Invoice();
        invoice.setTotal(new BigDecimal("100.00"));

        assertThatThrownBy(() -> invoice.addPayment(payment("0")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> invoice.addPayment(payment("-5")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private Payment payment(String amount) {
        return new Payment(new BigDecimal(amount), LocalDate.now());
    }
}