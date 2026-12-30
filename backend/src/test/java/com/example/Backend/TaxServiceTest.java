package com.example.Backend;

import com.example.Backend.entity.Invoice;
import com.example.Backend.entity.InvoiceItem;
import com.example.Backend.service.TaxService;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TaxServiceTest {

    private final TaxService service = new TaxService();

    @Test
    void maharashtraExample() {
        Invoice invoice = example("Maharashtra");
        service.calculate(invoice);

        assertThat(sum(invoice, "cgst")).isEqualByComparingTo("77.87");
        assertThat(sum(invoice, "sgst")).isEqualByComparingTo("77.87");
        assertThat(sum(invoice, "igst")).isEqualByComparingTo("0");
        assertThat(invoice.getTotal()).isEqualByComparingTo("1324.24");
    }

    @Test
    void karnatakaExample() {
        Invoice invoice = example("Karnataka");
        service.calculate(invoice);

        assertThat(sum(invoice, "cgst")).isEqualByComparingTo("0");
        assertThat(sum(invoice, "igst")).isEqualByComparingTo("155.73");
        assertThat(invoice.getTotal()).isEqualByComparingTo("1324.23");
    }

    @Test
    void zeroRateHasNoTax() {
        Invoice invoice = invoice("Maharashtra");
        invoice.addItem(item("2", "100.00", "0"));
        service.calculate(invoice);

        assertThat(invoice.getTotal()).isEqualByComparingTo("200.00");
    }

    @Test
    void invalidRateIsRejected() {
        Invoice invoice = invoice("Maharashtra");
        invoice.addItem(item("1", "100.00", "12"));

        assertThatThrownBy(() -> service.calculate(invoice))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("GST rate must be 0, 5, 18 or 40");
    }

    @Test
    void halfPaisaRoundsUp() {
        Invoice invoice = invoice("Karnataka");
        invoice.addItem(item("1", "374.25", "18"));

        service.calculate(invoice);

        assertThat(invoice.getItems().get(0).getIgst())
                .isEqualByComparingTo("67.37");
    }

    private Invoice example(String state) {
        Invoice invoice = invoice(state);
        invoice.addItem(item("3", "249.50", "18"));
        invoice.addItem(item("10", "42.00", "5"));
        return invoice;
    }

    private Invoice invoice(String state) {
        Invoice invoice = new Invoice();
        invoice.setCustomerState(state);
        return invoice;
    }

    private InvoiceItem item(String quantity, String price, String rate) {
        InvoiceItem item = new InvoiceItem();
        item.setQuantity(new BigDecimal(quantity));
        item.setUnitPrice(new BigDecimal(price));
        item.setGstRate(new BigDecimal(rate));
        return item;
    }

    private BigDecimal sum(Invoice invoice, String type) {
        return invoice.getItems().stream()
                .map(i -> switch (type) {
                    case "cgst" -> i.getCgst();
                    case "sgst" -> i.getSgst();
                    default -> i.getIgst();
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}