package com.sandeeprsuthar.springcore.p03_annotations;

/**
 * P03 - Several implementations exist; @Primary and @Qualifier decide which one is injected.
 * Author: sandeeprsuthar
 */
public interface PaymentGateway {
    String pay(String orderId, double amount);
}
