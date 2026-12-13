package com.sandeeprsuthar.springcore.p03_annotations;

import org.springframework.stereotype.Component;

/**
 * P03 - bean name "card" so it can be requested with @Qualifier("card").
 * Author: sandeeprsuthar
 */
@Component("card")
public class CardGateway implements PaymentGateway {
    @Override
    public String pay(String orderId, double amount) {
        return "CARD  paid Rs." + amount + " for " + orderId + " (+2% fee = Rs." + Math.round(amount * 0.02) + ")";
    }
}
