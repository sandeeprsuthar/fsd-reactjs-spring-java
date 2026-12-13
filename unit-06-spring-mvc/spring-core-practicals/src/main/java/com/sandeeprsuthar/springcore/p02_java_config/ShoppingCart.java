package com.sandeeprsuthar.springcore.p02_java_config;

import java.util.ArrayList;
import java.util.List;

/**
 * P02 - A cart must be different for every customer -> prototype scope.
 * Author: sandeeprsuthar
 */
public class ShoppingCart {
    private static int created = 0;
    private final int number = ++created;
    private final List<String> items = new ArrayList<>();

    public void add(String item) { items.add(item); }
    public List<String> getItems() { return items; }
    public int getNumber() { return number; }
}
