package com.sandeeprsuthar.thymeleaf.controller;

import com.sandeeprsuthar.thymeleaf.model.InternshipApplication;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Lab 10 - Spring MVC form validation with Thymeleaf: internship application portal.
 *   @Valid @ModelAttribute  -> runs every constraint on InternshipApplication after binding
 *   BindingResult           -> must come RIGHT AFTER the validated parameter; holds the errors
 *   errors?                 -> return the same view; Thymeleaf shows th:errors next to each field
 *   no errors               -> save, then redirect (Post/Redirect/Get) to avoid double submit on refresh
 *   @SessionAttributes-like behaviour with HttpSession: "my applications" list for this browser
 * Author: sandeeprsuthar
 */
@Controller
public class ApplicationController {

    private static final Map<String, String> DOMAINS = Map.of(
            "web", "Full Stack Web (React + Spring Boot)",
            "ml", "Machine Learning",
            "cloud", "Cloud and DevOps");

    @ModelAttribute("domains")
    public Map<String, String> domains() {
        return DOMAINS;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/apply";
    }

    @GetMapping("/apply")
    public String form(Model model) {
        model.addAttribute("application", new InternshipApplication());
        return "apply";
    }

    @PostMapping("/apply")
    public String submit(@Valid @ModelAttribute("application") InternshipApplication app, BindingResult result,
                         HttpSession session, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            System.out.println("[Lab10] " + result.getErrorCount() + " validation error(s):");
            result.getFieldErrors().stream()
                    .sorted((a, b) -> a.getField().compareTo(b.getField()))
                    .forEach((FieldError e) -> System.out.println("    " + e.getField() + " = '" + e.getRejectedValue() + "' -> " + e.getDefaultMessage()));
            return "apply";
        }
        @SuppressWarnings("unchecked")
        List<InternshipApplication> mine = (List<InternshipApplication>) session.getAttribute("myApplications");
        if (mine == null) {
            mine = new ArrayList<>();
            session.setAttribute("myApplications", mine);
        }
        mine.add(app);
        System.out.println("[Lab10] accepted application of " + app.getFullName() + " (" + app.getRollNo() + ") for " + DOMAINS.get(app.getDomain()));
        redirect.addFlashAttribute("app", app);
        return "redirect:/success";
    }

    @GetMapping("/success")
    public String success(Model model) {
        if (!model.containsAttribute("app")) return "redirect:/apply";        // refresh after the flash is used
        return "success";
    }

    @GetMapping("/my-applications")
    public String mine(HttpSession session, Model model) {
        model.addAttribute("apps", session.getAttribute("myApplications"));
        return "my-applications";
    }
}

/*
=================================== OUTPUT ===================================
Run: build the WAR and deploy it on Tomcat 10 (see README), then open http://localhost:8080/internship-portal/apply
Screenshots: screenshots/lab10_empty.png, screenshots/lab10_all_errors.png, screenshots/lab10_wrong_values.png, screenshots/lab10_success.png
--------------------------------------------------------------------------------
--- 1) GET /apply -> empty form
--- 2) Submit the EMPTY form -> Please fix 10 error(s) below.
    fullName         -> Full name is required
    rollNo           -> Roll number is required
    email            -> Email is required
    mobile           -> Mobile number is required
    cgpa             -> CGPA is required
    dateOfBirth      -> Date of birth is required
    domain           -> Choose a domain
    startDate        -> Choose a start date
    password         -> Choose a password
    acceptTerms      -> You must accept the internship rules
--- 3) Submit WRONG values (name 'Sa', roll '18IT9', gmail, mobile 12345, CGPA 5.2, future DOB, past start, 9 months, weak password, mismatch)
    Please fix 12 error(s) below.
    fullName         -> Name must be 3 to 50 characters
    rollNo           -> Roll number must look like 22IT001 (admission year 2019-2026)
    email            -> Use your college email (@ddu.ac.in)
    mobile           -> Enter a 10-digit Indian mobile number starting with 6-9
    cgpa             -> Minimum CGPA for internships is 6.0
    dateOfBirth      -> Date of birth must be in the past
    startDate        -> Start date must be in the future
    durationMonths   -> Duration must be between 2 and 6 months
    password         -> Password needs at least 8 characters | Password needs an upper-case letter and a digit
    confirmPassword  -> Passwords do not match
    acceptTerms      -> You must accept the internship rules
    typed values are kept: fullName='Sa', rollNo='18IT9', domain='web'
--- 4) Submit VALID values -> redirect to /success (flash attribute)
    URL: /internship-portal/success
    | Application submitted successfully!
    | Thank you, Sandeep Suthar
    | Roll number: 22IT001 | Email: sandeep@ddu.ac.in | Mobile: 9876543210
    | Domain: Full Stack Web (React + Spring Boot) for 3 months, starting 15 May 2027
    | CGPA 8.75 Fast-track interview
    | Password stored? yes (never shown)
--- 5) Refresh the success page -> flash is used up -> /internship-portal/apply
--- 6) GET /my-applications (list kept in HttpSession)
    URL: /internship-portal/my-applications
    | My applications
    | #	Name	Roll no	Domain	Start
    | 1	Sandeep Suthar	22IT001	Full Stack Web (React + Spring Boot)	2027-05-15

Tomcat console:
    [Lab10] 10 validation error(s):
        acceptTerms = 'false' -> You must accept the internship rules
        cgpa = 'null' -> CGPA is required
        dateOfBirth = 'null' -> Date of birth is required
        domain = '' -> Choose a domain
        email = '' -> Email is required
        fullName = '' -> Full name is required
        mobile = '' -> Mobile number is required
        password = '' -> Choose a password
        rollNo = '' -> Roll number is required
        startDate = 'null' -> Choose a start date
    [Lab10] 12 validation error(s):
        acceptTerms = 'false' -> You must accept the internship rules
        cgpa = '5.2' -> Minimum CGPA for internships is 6.0
        confirmPassword = 'secret1' -> Passwords do not match
        dateOfBirth = '2030-01-01' -> Date of birth must be in the past
        durationMonths = '9' -> Duration must be between 2 and 6 months
        email = 'sandeep@gmail.com' -> Use your college email (@ddu.ac.in)
        fullName = 'Sa' -> Name must be 3 to 50 characters
        mobile = '12345' -> Enter a 10-digit Indian mobile number starting with 6-9
        password = 'secret' -> Password needs at least 8 characters
        password = 'secret' -> Password needs an upper-case letter and a digit
        rollNo = '18IT9' -> Roll number must look like 22IT001 (admission year 2019-2026)
        startDate = '2025-05-01' -> Start date must be in the future
    [Lab10] accepted application of Sandeep Suthar (22IT001) for Full Stack Web (React + Spring Boot)
*/
