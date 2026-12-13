package com.sandeeprsuthar.springcore.p01_xml_ioc;

/**
 * P01 - One implementation. Its SMTP host is injected by Spring through the setter (property injection).
 * Author: sandeeprsuthar
 */
public class EmailSender implements MessageSender {
    private String smtpHost;

    public void setSmtpHost(String smtpHost) {
        this.smtpHost = smtpHost;
    }

    @Override
    public String send(String to, String text) {
        return "EMAIL via " + smtpHost + " to " + to + ": " + text;
    }
}
