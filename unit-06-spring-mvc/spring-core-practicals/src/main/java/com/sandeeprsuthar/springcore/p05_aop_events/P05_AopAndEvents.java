package com.sandeeprsuthar.springcore.p05_aop_events;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * P05 - Two more Spring features:
 *  (a) AOP (Aspect Oriented Programming): add logging, timing and security checks to many methods WITHOUT
 *      touching them. An @Aspect has "advice" (@Before, @Around, @AfterThrowing) that runs at "join points"
 *      selected by a "pointcut" expression. Spring wraps the bean in a proxy to do this.
 *  (b) Application events: one bean publishes an event, any number of @EventListener beans react
 *      (loose coupling: the publisher does not know who listens).
 * Scenario: a bank transfer service.
 * Author: sandeeprsuthar
 */
public class P05_AopAndEvents {

    public record TransferCompleted(String from, String to, double amount) {
    }

    @Service
    public static class BankService {
        private final Map<String, Double> balances = new HashMap<>(Map.of("SANDEEP", 10000.0, "PRIYA", 3000.0));
        private final ApplicationEventPublisher events;

        public BankService(ApplicationEventPublisher events) {
            this.events = events;
        }

        public void transfer(String from, String to, double amount) {
            if (balances.get(from) < amount) throw new IllegalStateException("Insufficient balance in " + from);
            balances.merge(from, -amount, Double::sum);
            balances.merge(to, amount, Double::sum);
            events.publishEvent(new TransferCompleted(from, to, amount));
        }

        public double balance(String acc) {
            return balances.get(acc);
        }
    }

    @Aspect
    @Component
    public static class AuditAspect {
        @Before("execution(* com.sandeeprsuthar.springcore.p05_aop_events..BankService.*(..))")
        public void logCall(org.aspectj.lang.JoinPoint jp) {
            System.out.println("  [AOP @Before] " + jp.getSignature().getName() + java.util.Arrays.toString(jp.getArgs()));
        }

        @Around("execution(* com.sandeeprsuthar.springcore.p05_aop_events..BankService.transfer(..))")
        public Object time(ProceedingJoinPoint pjp) throws Throwable {
            System.out.println("  [AOP @Around] before transfer: opening audit record");
            try {
                return pjp.proceed();                 // calls the real transfer() method
            } finally {
                System.out.println("  [AOP @Around] after transfer: audit record closed");
            }
        }

        @AfterThrowing(pointcut = "execution(* com.sandeeprsuthar.springcore.p05_aop_events..BankService.*(..))", throwing = "ex")
        public void alert(Exception ex) {
            System.out.println("  [AOP @AfterThrowing] fraud team alerted: " + ex.getMessage());
        }
    }

    @Component
    public static class SmsListener {
        @EventListener
        public void on(TransferCompleted e) {
            System.out.println("  [Event] SMS to " + e.from() + ": Rs." + e.amount() + " debited");
        }
    }

    @Component
    public static class RewardListener {
        @EventListener
        public void on(TransferCompleted e) {
            System.out.println("  [Event] " + (long) (e.amount() / 100) + " reward points to " + e.from());
        }
    }

    @Configuration
    @EnableAspectJAutoProxy
    static class Config {
    }

    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext(
                Config.class, BankService.class, AuditAspect.class, SmsListener.class, RewardListener.class)) {
            BankService bank = ctx.getBean(BankService.class);
            System.out.println("Bean class is a proxy created by Spring AOP: " + bank.getClass().getSimpleName().contains("$$"));

            System.out.println("Transfer Rs.2500 SANDEEP -> PRIYA");
            bank.transfer("SANDEEP", "PRIYA", 2500);

            System.out.println("Transfer Rs.9000 PRIYA -> SANDEEP");
            try {
                bank.transfer("PRIYA", "SANDEEP", 9000);
            } catch (IllegalStateException e) {
                System.out.println("  caller got: " + e.getMessage());
            }

            System.out.println("Balances: SANDEEP=" + bank.balance("SANDEEP") + ", PRIYA=" + bank.balance("PRIYA"));
        }
    }
}

/*
=================================== OUTPUT ===================================
Run in IntelliJ IDEA: right-click P05_AopAndEvents.java > Run 'P05_AopAndEvents.main()'
Run with Maven     : mvn compile exec:java -Dexec.mainClass=com.sandeeprsuthar.springcore.p05_aop_events.P05_AopAndEvents
--------------------------------------------------------------------------------
Bean class is a proxy created by Spring AOP: true
Transfer Rs.2500 SANDEEP -> PRIYA
  [AOP @Around] before transfer: opening audit record
  [AOP @Before] transfer[SANDEEP, PRIYA, 2500.0]
  [Event] SMS to SANDEEP: Rs.2500.0 debited
  [Event] 25 reward points to SANDEEP
  [AOP @Around] after transfer: audit record closed
Transfer Rs.9000 PRIYA -> SANDEEP
  [AOP @Around] before transfer: opening audit record
  [AOP @Before] transfer[PRIYA, SANDEEP, 9000.0]
  [AOP @AfterThrowing] fraud team alerted: Insufficient balance in PRIYA
  [AOP @Around] after transfer: audit record closed
  caller got: Insufficient balance in PRIYA
  [AOP @Before] balance[SANDEEP]
  [AOP @Before] balance[PRIYA]
Balances: SANDEEP=7500.0, PRIYA=5500.0
*/
