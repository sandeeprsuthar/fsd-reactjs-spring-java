package com.sandeeprsuthar.springcore.p01_xml_ioc;

/**
 * P01 - Another implementation, configured with a constructor argument.
 * Author: sandeeprsuthar
 */
public class SmsSender implements MessageSender {
    private final String senderId;

    public SmsSender(String senderId) {
        this.senderId = senderId;
    }

    @Override
    public String send(String to, String text) {
        return "SMS from " + senderId + " to " + to + ": " + text;
    }
}
