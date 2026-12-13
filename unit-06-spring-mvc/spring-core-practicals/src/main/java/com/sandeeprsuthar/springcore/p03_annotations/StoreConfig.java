package com.sandeeprsuthar.springcore.p03_annotations;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

/**
 * P03 - @ComponentScan finds every @Component/@Service/@Repository/@Controller in this package.
 * @PropertySource loads app.properties for @Value.
 * Author: sandeeprsuthar
 */
@Configuration
@ComponentScan
@PropertySource("classpath:app.properties")
public class StoreConfig {
}
