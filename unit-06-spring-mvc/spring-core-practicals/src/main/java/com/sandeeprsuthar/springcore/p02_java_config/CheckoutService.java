package com.sandeeprsuthar.springcore.p02_java_config;

/**
 * P02 - Depends on TaxCalculator; wired in AppConfig by calling the @Bean method.
 * Author: sandeeprsuthar
 */
public class CheckoutService {
    private final TaxCalculator tax;

    public CheckoutService(TaxCalculator tax) {
        this.tax = tax;
    }

    public String bill(ShoppingCart cart, double subtotal) {
        return "Cart #" + cart.getNumber() + " " + cart.getItems() + " subtotal Rs." + subtotal + " -> payable Rs." + tax.withGst(subtotal);
    }

    public TaxCalculator getTax() { return tax; }
}
