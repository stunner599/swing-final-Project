package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/** Summary of a completed POS transaction. */
public class Sale {
    private final int saleId;
    private final BigDecimal totalAmount;
    private final Timestamp saleDate;

    public Sale(int saleId, BigDecimal totalAmount, Timestamp saleDate) {
        this.saleId = saleId;
        this.totalAmount = totalAmount;
        this.saleDate = saleDate;
    }

    public int getSaleId() {
        return saleId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public Timestamp getSaleDate() {
        return saleDate;
    }
}
