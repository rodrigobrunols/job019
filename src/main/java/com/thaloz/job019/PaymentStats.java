package com.thaloz.job019;

import java.math.BigDecimal;

/**
 * Payment statistics for a single currency.
 *
 * @param totalCount    number of payments in the currency, any status
 * @param successCount  number of SUCCESS payments
 * @param totalAmount   sum of SUCCESS payment amounts; 0.00 when there are none
 * @param averageAmount average of SUCCESS payment amounts, scale 2, HALF_EVEN; 0.00 when there are none
 */
public record PaymentStats(long totalCount, long successCount, BigDecimal totalAmount, BigDecimal averageAmount) {
}
