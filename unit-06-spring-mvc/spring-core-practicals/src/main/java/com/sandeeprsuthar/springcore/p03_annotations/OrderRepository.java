package com.sandeeprsuthar.springcore.p03_annotations;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * P03 - @Repository: a @Component for the data-access layer (here an in-memory list).
 * Author: sandeeprsuthar
 */
@Repository
public class OrderRepository {
    private final List<String> orders = new ArrayList<>();

    public void save(String order) { orders.add(order); }
    public List<String> findAll() { return orders; }
}
