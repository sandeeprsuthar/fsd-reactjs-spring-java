package com.sandeeprsuthar.springcore.p02_java_config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

/**
 * P02 - Java-based configuration: a @Configuration class with @Bean methods replaces beans.xml.
 * Type-safe, refactor-friendly, and the style used by Spring Boot.
 * Author: sandeeprsuthar
 */
@Configuration
public class AppConfig {

    @Bean(initMethod = "loadTaxSlabs", destroyMethod = "close")
    public TaxCalculator taxCalculator() {
        return new TaxCalculator(0.18);
    }

    @Bean
    public CheckoutService checkoutService() {
        return new CheckoutService(taxCalculator());     // @Configuration makes this return the SAME singleton
    }

    @Bean
    @Scope("prototype")                                  // a new object on every getBean()
    public ShoppingCart shoppingCart() {
        return new ShoppingCart();
    }
}
