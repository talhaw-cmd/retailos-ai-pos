package com.example.retailosai;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class PosCalculationUnitTest {

    @Test
    public void testCartSubtotalCalculation() {
        double item1Price = 1450.0;
        int item1Qty = 2; // 2900.0

        double item2Price = 520.0;
        int item2Qty = 3; // 1560.0

        double expectedSubtotal = 4460.0;
        double actualSubtotal = (item1Price * item1Qty) + (item2Price * item2Qty);

        assertEquals(expectedSubtotal, actualSubtotal, 0.001);
    }

    @Test
    public void testNetTotalCalculationWithTaxAndDiscount() {
        double subtotal = 4460.0;
        double tax = 200.0;
        double discount = 160.0;

        double expectedTotal = 4500.0;
        double actualTotal = subtotal + tax - discount;

        assertEquals(expectedTotal, actualTotal, 0.001);
    }

    @Test
    public void testCashChangeCalculation() {
        double totalAmount = 4500.0;
        double cashTendered = 5000.0;

        double expectedChange = 500.0;
        double actualChange = cashTendered - totalAmount;

        assertEquals(expectedChange, actualChange, 0.001);
    }
}