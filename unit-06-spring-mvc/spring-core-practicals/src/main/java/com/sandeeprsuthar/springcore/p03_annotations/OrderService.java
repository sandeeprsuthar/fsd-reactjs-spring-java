package com.sandeeprsuthar.springcore.p03_annotations;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * P03 - @Service with constructor injection (recommended: dependencies are final and required).
 *   @Qualifier("card") picks a specific bean; the other parameter gets the @Primary one.
 *   @Value injects values from app.properties (with a default after the colon).
 *   @PostConstruct / @PreDestroy are life-cycle callbacks.
 * Author: sandeeprsuthar
 */
@Service
public class OrderService {
    private final OrderRepository repository;
    private final PaymentGateway defaultGateway;
    private final PaymentGateway cardGateway;

    @Value("${store.name}")
    private String storeName;

    @Value("${store.free-delivery-above:999}")
    private double freeDeliveryAbove;

    @Value("${store.delivery-charge}")
    private double deliveryCharge;

    public OrderService(OrderRepository repository, PaymentGateway defaultGateway, @Qualifier("card") PaymentGateway cardGateway) {
        this.repository = repository;
        this.defaultGateway = defaultGateway;
        this.cardGateway = cardGateway;
    }

    @PostConstruct
    void init() {
        System.out.println("  @PostConstruct: " + storeName + " ready, free delivery above Rs." + freeDeliveryAbove);
    }

    public String placeOrder(String id, double amount, boolean byCard) {
        double total = amount < freeDeliveryAbove ? amount + deliveryCharge : amount;
        String receipt = (byCard ? cardGateway : defaultGateway).pay(id, total);
        repository.save(id);
        return receipt;
    }

    public int orderCount() { return repository.findAll().size(); }

    @PreDestroy
    void shutdown() {
        System.out.println("  @PreDestroy: " + orderCount() + " orders flushed before shutdown");
    }
}
