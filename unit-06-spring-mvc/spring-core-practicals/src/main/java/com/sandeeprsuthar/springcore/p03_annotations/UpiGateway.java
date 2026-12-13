package com.sandeeprsuthar.springcore.p03_annotations;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * P03 - @Primary: chosen when several beans match and no @Qualifier is given.
 * Author: sandeeprsuthar
 */
@Component
@Primary
public class UpiGateway implements PaymentGateway {
    @Override
    public String pay(String orderId, double amount) {
        return "UPI   paid Rs." + amount + " for " + orderId;
    }
}
