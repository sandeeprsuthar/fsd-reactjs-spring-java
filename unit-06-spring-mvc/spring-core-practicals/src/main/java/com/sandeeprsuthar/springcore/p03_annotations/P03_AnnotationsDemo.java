package com.sandeeprsuthar.springcore.p03_annotations;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * P03 - Annotation-based configuration: stereotypes, component scanning, @Autowired (constructor), @Primary,
 * @Qualifier, @Value with a properties file, @PostConstruct/@PreDestroy. Scenario: campus store orders.
 * Author: sandeeprsuthar
 */
public class P03_AnnotationsDemo {

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(StoreConfig.class)) {
            OrderService service = context.getBean(OrderService.class);
            System.out.println(service.placeOrder("ORD-101", 650, false));
            System.out.println(service.placeOrder("ORD-102", 2499, true));
            System.out.println(service.placeOrder("ORD-103", 1200, false));
            System.out.println("Orders saved: " + service.orderCount());
            System.out.println("PaymentGateway beans: " + String.join(", ", context.getBeanNamesForType(PaymentGateway.class)));
        }
    }
}

/*
=================================== OUTPUT ===================================
Run in IntelliJ IDEA: right-click P03_AnnotationsDemo.java > Run 'P03_AnnotationsDemo.main()'
Run with Maven     : mvn compile exec:java -Dexec.mainClass=com.sandeeprsuthar.springcore.p03_annotations.P03_AnnotationsDemo
--------------------------------------------------------------------------------
  @PostConstruct: DDU Campus Store ready, free delivery above Rs.999.0
UPI   paid Rs.699.0 for ORD-101
CARD  paid Rs.2499.0 for ORD-102 (+2% fee = Rs.50)
UPI   paid Rs.1200.0 for ORD-103
Orders saved: 3
PaymentGateway beans: card, upiGateway
  @PreDestroy: 3 orders flushed before shutdown
*/
