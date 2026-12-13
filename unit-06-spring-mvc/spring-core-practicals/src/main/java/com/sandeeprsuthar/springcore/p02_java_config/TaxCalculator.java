package com.sandeeprsuthar.springcore.p02_java_config;

/**
 * P02 - Stateless service -> singleton scope (one shared object). Has init and destroy callbacks.
 * Author: sandeeprsuthar
 */
public class TaxCalculator {
    private final double gstRate;

    public TaxCalculator(double gstRate) {
        this.gstRate = gstRate;
        System.out.println("  [TaxCalculator] constructor, GST " + (gstRate * 100) + "%");
    }

    public void loadTaxSlabs() {
        System.out.println("  [TaxCalculator] initMethod: tax slabs loaded");
    }

    public void close() {
        System.out.println("  [TaxCalculator] destroyMethod: released resources");
    }

    public double withGst(double amount) {
        return Math.round(amount * (1 + gstRate) * 100) / 100.0;
    }
}
