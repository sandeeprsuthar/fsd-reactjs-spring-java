package com.sandeeprsuthar.springcore.p01_xml_ioc;

/**
 * P01 - The abstraction that NotificationService depends on (program to an interface).
 * Author: sandeeprsuthar
 */
public interface MessageSender {
    String send(String to, String text);
}
