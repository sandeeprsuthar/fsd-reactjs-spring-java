package com.sandeeprsuthar.springcore.p01_xml_ioc;

/**
 * P01 - Business class. It does NOT create its sender with "new"; the IoC container gives it one (constructor injection).
 * Switching from e-mail to SMS is a one-line change in beans.xml, with no Java code changes.
 * Author: sandeeprsuthar
 */
public class NotificationService {
    private final MessageSender sender;
    private String collegeName;

    public NotificationService(MessageSender sender) {
        this.sender = sender;
    }

    public void setCollegeName(String collegeName) {
        this.collegeName = collegeName;
    }

    public String notifyResult(String student, String to, double sgpa) {
        return sender.send(to, String.format("[%s] Dear %s, your semester result is declared. SGPA: %.2f", collegeName, student, sgpa));
    }
}
