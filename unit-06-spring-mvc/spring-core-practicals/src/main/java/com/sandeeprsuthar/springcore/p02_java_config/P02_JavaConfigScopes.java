package com.sandeeprsuthar.springcore.p02_java_config;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * P02 - Java configuration, bean scopes (singleton vs prototype) and the bean life cycle.
 * Scenario: an online store checkout with GST.
 *
 * Bean life cycle: instantiate -> inject dependencies -> init method -> ready to use -> destroy method (on context close)
 * Author: sandeeprsuthar
 */
public class P02_JavaConfigScopes {

    public static void main(String[] args) {
        System.out.println("Creating the ApplicationContext (singletons are created eagerly now):");
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);

        CheckoutService checkout = context.getBean(CheckoutService.class);
        System.out.println("CheckoutService uses the singleton TaxCalculator: " + (checkout.getTax() == context.getBean(TaxCalculator.class)));

        ShoppingCart sandeepCart = context.getBean(ShoppingCart.class);
        sandeepCart.add("Java book");
        sandeepCart.add("Mouse");
        ShoppingCart priyaCart = context.getBean(ShoppingCart.class);
        priyaCart.add("Headphones");
        System.out.println("Prototype scope gives different carts: " + (sandeepCart != priyaCart));
        System.out.println(checkout.bill(sandeepCart, 1549));
        System.out.println(checkout.bill(priyaCart, 1999));

        System.out.println("Closing the context:");
        context.close();
    }
}

/*
=================================== OUTPUT ===================================
Run in IntelliJ IDEA: right-click P02_JavaConfigScopes.java > Run 'P02_JavaConfigScopes.main()'
Run with Maven     : mvn compile exec:java -Dexec.mainClass=com.sandeeprsuthar.springcore.p02_java_config.P02_JavaConfigScopes
--------------------------------------------------------------------------------
Creating the ApplicationContext (singletons are created eagerly now):
  [TaxCalculator] constructor, GST 18.0%
  [TaxCalculator] initMethod: tax slabs loaded
CheckoutService uses the singleton TaxCalculator: true
Prototype scope gives different carts: true
Cart #1 [Java book, Mouse] subtotal Rs.1549.0 -> payable Rs.1827.82
Cart #2 [Headphones] subtotal Rs.1999.0 -> payable Rs.2358.82
Closing the context:
  [TaxCalculator] destroyMethod: released resources
*/
