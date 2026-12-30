package com.example.Backend.service;

import com.example.Backend.entity.Invoice;
import com.example.Backend.entity.InvoiceItem;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class TaxService {

    private static final String SHOP_STATE = "Maharashtra";
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal TWO = new BigDecimal("2");
    private static final List<BigDecimal> ALLOWED_RATES = List.of(
            new BigDecimal("0"), new BigDecimal("5"),
            new BigDecimal("18"), new BigDecimal("40"));

    public void calculate(Invoice invoice) {
        boolean sameState = SHOP_STATE.equalsIgnoreCase(invoice.getCustomerState().trim());
        BigDecimal total = BigDecimal.ZERO;

        for (InvoiceItem item : invoice.getItems()) {
            BigDecimal rate = item.getGstRate();
            validateRate(rate);

            BigDecimal taxable = item.getQuantity()
                    .multiply(item.getUnitPrice())
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal cgst = BigDecimal.ZERO;
            BigDecimal sgst = BigDecimal.ZERO;
            BigDecimal igst = BigDecimal.ZERO;

            if (sameState) {
                cgst = tax(taxable, rate.divide(TWO));
                sgst = cgst;
            } else {
                igst = tax(taxable, rate);
            }

            item.setTaxableValue(taxable);
            item.setCgst(cgst);
            item.setSgst(sgst);
            item.setIgst(igst);

            total = total.add(taxable).add(cgst).add(sgst).add(igst);
        }
        invoice.setTotal(total);
    }

    private BigDecimal tax(BigDecimal taxable, BigDecimal rate) {
        return taxable.multiply(rate).divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }

    private void validateRate(BigDecimal rate) {
        // compareTo treats 18 and 18.00 as equal, equals() does not
        boolean allowed = rate != null
                && ALLOWED_RATES.stream().anyMatch(r -> r.compareTo(rate) == 0);
        if (!allowed) {
            throw new IllegalArgumentException("GST rate must be 0, 5, 18 or 40");
        }
    }
}