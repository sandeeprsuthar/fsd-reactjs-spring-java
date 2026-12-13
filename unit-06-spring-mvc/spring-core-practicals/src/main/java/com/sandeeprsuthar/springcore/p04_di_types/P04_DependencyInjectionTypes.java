package com.sandeeprsuthar.springcore.p04_di_types;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * P04 - Why DI, and the three ways to inject: constructor, setter and field.
 * Scenario: a college fee calculator with pluggable discount rules (scholarship, sibling, early payment).
 *
 *  - Tight coupling: the class creates its own dependency with "new" -> cannot change or test it without editing code.
 *  - Constructor injection: required, final, easy to test (recommended).
 *  - Setter injection: optional dependencies (@Autowired(required = false)).
 *  - Field injection: shortest, but hides dependencies and cannot be final (avoid in real code).
 *  - Collection injection: List<DiscountRule> receives EVERY bean of that type, in @Order order (strategy pattern).
 * Author: sandeeprsuthar
 */
public class P04_DependencyInjectionTypes {

    // ----- the abstraction
    public interface DiscountRule {
        double apply(Student s, double fee);
    }

    public record Student(String name, double cgpa, boolean hasSibling, boolean paidEarly) {
    }

    // ----- three implementations (all become beans)
    @Component
    @Order(1)
    public static class ScholarshipRule implements DiscountRule {
        public double apply(Student s, double fee) { return s.cgpa() >= 9 ? fee * 0.25 : s.cgpa() >= 8 ? fee * 0.10 : 0; }
        public String toString() { return "Scholarship"; }
    }

    @Component
    @Order(2)
    public static class SiblingRule implements DiscountRule {
        public double apply(Student s, double fee) { return s.hasSibling() ? 5000 : 0; }
        public String toString() { return "Sibling"; }
    }

    @Component
    @Order(3)
    public static class EarlyPaymentRule implements DiscountRule {
        public double apply(Student s, double fee) { return s.paidEarly() ? 2000 : 0; }
        public String toString() { return "EarlyPayment"; }
    }

    @Component
    public static class SmsAlert {
        public void send(String msg) { System.out.println("    SMS: " + msg); }
    }

    // ----- 0. tight coupling (no Spring)
    static class TightlyCoupledFeeCalculator {
        private final DiscountRule rule = new ScholarshipRule();      // fixed forever
        double payable(Student s, double fee) { return fee - rule.apply(s, fee); }
    }

    // ----- the service using all three injection styles
    @Component
    public static class FeeCalculator {
        private final List<DiscountRule> rules;                         // 1. constructor injection (collection)
        private SmsAlert smsAlert;                                      // 2. setter injection (optional)

        @Autowired
        private AuditLog auditLog;                                      // 3. field injection

        public FeeCalculator(List<DiscountRule> rules) {
            this.rules = rules;
        }

        @Autowired(required = false)
        public void setSmsAlert(SmsAlert smsAlert) {
            this.smsAlert = smsAlert;
        }

        public double payable(Student s, double fee) {
            double total = fee;
            StringBuilder sb = new StringBuilder();
            for (DiscountRule r : rules) {
                double d = r.apply(s, fee);
                if (d > 0) sb.append(r).append(" -").append((long) d).append(" ");
                total -= d;
            }
            System.out.printf("  %-8s fee %.0f | %s| payable %.0f%n", s.name(), fee, sb.length() > 0 ? sb : "no discount ", total);
            if (smsAlert != null) smsAlert.send(s.name() + ", please pay Rs." + (long) total);
            auditLog.record(s.name());
            return total;
        }

        List<DiscountRule> getRules() { return rules; }
    }

    @Component
    public static class AuditLog {
        private int count;
        void record(String who) { count++; }
        int getCount() { return count; }
    }

    public static void main(String[] args) {
        Student sandeep = new Student("Sandeep", 8.75, false, true);
        Student priya = new Student("Priya", 9.10, true, true);
        Student rahul = new Student("Rahul", 6.40, true, false);

        System.out.println("0) Tight coupling (only the scholarship rule, hard-coded):");
        System.out.println("  Priya pays " + new TightlyCoupledFeeCalculator().payable(priya, 120000));

        System.out.println("1) With Spring DI, all rules + SMS bean present:");
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext(
                ScholarshipRule.class, SiblingRule.class, EarlyPaymentRule.class, SmsAlert.class, AuditLog.class, FeeCalculator.class)) {
            FeeCalculator calc = ctx.getBean(FeeCalculator.class);
            System.out.println("  injected rules in @Order: " + calc.getRules());
            calc.payable(sandeep, 120000);
            calc.payable(priya, 120000);
            calc.payable(rahul, 120000);
            System.out.println("  field-injected AuditLog counted " + ctx.getBean(AuditLog.class).getCount() + " calculations");
        }

        System.out.println("2) Same FeeCalculator, configured WITHOUT the sibling rule and WITHOUT SmsAlert (optional setter):");
        try (AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext(
                ScholarshipRule.class, EarlyPaymentRule.class, AuditLog.class, FeeCalculator.class)) {
            FeeCalculator calc = ctx.getBean(FeeCalculator.class);
            calc.payable(priya, 120000);
            System.out.println("  no code changed in FeeCalculator - only the configuration");
        }
    }
}

/*
=================================== OUTPUT ===================================
Run in IntelliJ IDEA: right-click P04_DependencyInjectionTypes.java > Run 'P04_DependencyInjectionTypes.main()'
Run with Maven     : mvn compile exec:java -Dexec.mainClass=com.sandeeprsuthar.springcore.p04_di_types.P04_DependencyInjectionTypes
--------------------------------------------------------------------------------
0) Tight coupling (only the scholarship rule, hard-coded):
  Priya pays 90000.0
1) With Spring DI, all rules + SMS bean present:
  injected rules in @Order: [Scholarship, Sibling, EarlyPayment]
  Sandeep  fee 120000 | Scholarship -12000 EarlyPayment -2000 | payable 106000
    SMS: Sandeep, please pay Rs.106000
  Priya    fee 120000 | Scholarship -30000 Sibling -5000 EarlyPayment -2000 | payable 83000
    SMS: Priya, please pay Rs.83000
  Rahul    fee 120000 | Sibling -5000 | payable 115000
    SMS: Rahul, please pay Rs.115000
  field-injected AuditLog counted 3 calculations
2) Same FeeCalculator, configured WITHOUT the sibling rule and WITHOUT SmsAlert (optional setter):
  Priya    fee 120000 | Scholarship -30000 EarlyPayment -2000 | payable 88000
  no code changed in FeeCalculator - only the configuration
*/
