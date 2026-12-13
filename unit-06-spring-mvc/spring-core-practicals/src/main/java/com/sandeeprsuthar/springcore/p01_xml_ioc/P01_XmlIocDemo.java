package com.sandeeprsuthar.springcore.p01_xml_ioc;

import org.springframework.context.support.ClassPathXmlApplicationContext;

import java.util.Arrays;

/**
 * P01 - Inversion of Control (IoC) and Dependency Injection (DI) with XML configuration.
 * Scenario: the college sends result notifications by e-mail or SMS.
 *
 * Without Spring:  NotificationService s = new NotificationService(new EmailSender());   // we create and wire objects
 * With Spring   :  the container reads beans.xml, creates the objects and injects the dependencies -> control is inverted.
 * Author: sandeeprsuthar
 */
public class P01_XmlIocDemo {

    public static void main(String[] args) {
        try (ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext("beans.xml")) {
            System.out.println("Beans created by the container: " + Arrays.toString(context.getBeanDefinitionNames()));

            NotificationService email = context.getBean("emailNotifier", NotificationService.class);
            NotificationService sms = context.getBean("smsNotifier", NotificationService.class);
            System.out.println(email.notifyResult("Sandeep", "sandeep@ddu.ac.in", 8.75));
            System.out.println(sms.notifyResult("Priya", "+91-98xxxxxx10", 9.10));

            MessageSender s1 = context.getBean("emailSender", MessageSender.class);
            MessageSender s2 = context.getBean("emailSender", MessageSender.class);
            System.out.println("Default scope is singleton -> same object both times: " + (s1 == s2));
            System.out.println("Beans of type MessageSender: " + context.getBeansOfType(MessageSender.class).keySet());
        }
    }
}

/*
=================================== OUTPUT ===================================
Run in IntelliJ IDEA: right-click P01_XmlIocDemo.java > Run 'P01_XmlIocDemo.main()'
Run with Maven     : mvn compile exec:java -Dexec.mainClass=com.sandeeprsuthar.springcore.p01_xml_ioc.P01_XmlIocDemo
--------------------------------------------------------------------------------
Beans created by the container: [emailSender, smsSender, emailNotifier, smsNotifier]
EMAIL via smtp.ddu.ac.in to sandeep@ddu.ac.in: [DDU Nadiad] Dear Sandeep, your semester result is declared. SGPA: 8.75
SMS from DDUNAD to +91-98xxxxxx10: [DDU] Dear Priya, your semester result is declared. SGPA: 9.10
Default scope is singleton -> same object both times: true
Beans of type MessageSender: [emailSender, smsSender]
*/
