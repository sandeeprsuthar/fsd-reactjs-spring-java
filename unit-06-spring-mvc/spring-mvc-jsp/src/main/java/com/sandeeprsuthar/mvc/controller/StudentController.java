package com.sandeeprsuthar.mvc.controller;

import com.sandeeprsuthar.mvc.model.Student;
import com.sandeeprsuthar.mvc.service.StudentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

/**
 * Lab 9 - Spring MVC form handling with data binding in JSP: campus placement registration portal.
 *   @RequestMapping("/students")  common URL prefix for this controller
 *   @GetMapping / @PostMapping     map HTTP method + path to a method
 *   @PathVariable                  value taken from the URL path      /students/2
 *   @RequestParam                  value taken from the query string  /students/search?branch=IT&minCgpa=8
 *   @ModelAttribute                binds the submitted form fields into a Student object
 *   BindingResult                  holds conversion errors (e.g. "abc" typed for CGPA)
 *   RedirectAttributes (flash)     message shown once after redirect (Post/Redirect/Get pattern)
 *   HttpSession                    per-user "shortlist" that survives across requests
 * Author: sandeeprsuthar
 */
@Controller
@RequestMapping("/students")
public class StudentController {

    private static final List<String> BRANCHES = List.of("IT", "CE", "EC", "ME");
    private static final List<String> SKILLS = List.of("Java", "Spring Boot", "React", "MySQL", "Python");
    private static final List<String> CITIES = List.of("Ahmedabad", "Pune", "Bengaluru", "Hyderabad");

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    /** values needed by the form page, added to the model of every request in this controller */
    @ModelAttribute
    public void formOptions(Model model) {
        model.addAttribute("branches", BRANCHES);
        model.addAttribute("allSkills", SKILLS);
        model.addAttribute("cities", CITIES);
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("students", service.findAll());
        model.addAttribute("title", "All registered students");
        return "students";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable int id, Model model) {
        return service.findById(id).map(s -> {
            model.addAttribute("student", s);
            return "student-details";
        }).orElseGet(() -> {
            model.addAttribute("message", "No student with id " + id);
            return "not-found";
        });
    }

    @GetMapping("/search")
    public String search(@RequestParam(defaultValue = "ALL") String branch,
                         @RequestParam(name = "minCgpa", defaultValue = "0") double minCgpa,
                         Model model) {
        model.addAttribute("students", service.search(branch, minCgpa));
        model.addAttribute("title", "Search: branch=" + branch + ", CGPA >= " + minCgpa);
        return "students";
    }

    @GetMapping("/register")
    public String showForm(Model model) {
        Student empty = new Student();
        empty.setBranch("IT");
        model.addAttribute("student", empty);          // the form is bound to this object
        return "register";
    }

    @PostMapping("/register")
    public String submit(@ModelAttribute("student") Student student, BindingResult result, RedirectAttributes redirect) {
        System.out.println("[StudentController] bound from form: " + student);
        if (result.hasErrors()) {                       // type conversion failed, e.g. cgpa = "abc"
            System.out.println("[StudentController] binding errors on fields: " + result.getFieldErrors().stream().map(e -> e.getField()).toList());
            return "register";                          // show the same form again with the typed values
        }
        Student saved = service.save(student);
        redirect.addFlashAttribute("success", "Registration successful! Your id is " + saved.getId());
        return "redirect:/students/" + saved.getId();
    }

    @PostMapping("/{id}/shortlist")
    public String shortlist(@PathVariable int id, HttpSession session, RedirectAttributes redirect) {
        @SuppressWarnings("unchecked")
        List<Integer> list = (List<Integer>) session.getAttribute("shortlist");
        if (list == null) {
            list = new ArrayList<>();
            session.setAttribute("shortlist", list);
        }
        if (!list.contains(id)) list.add(id);
        redirect.addFlashAttribute("success", "Added to your shortlist (" + list.size() + " in this session)");
        return "redirect:/students/shortlist";
    }

    @GetMapping("/shortlist")
    public String showShortlist(HttpSession session, Model model) {
        @SuppressWarnings("unchecked")
        List<Integer> ids = (List<Integer>) session.getAttribute("shortlist");
        List<Student> students = ids == null ? List.of() : ids.stream().map(service::findById).flatMap(java.util.Optional::stream).toList();
        model.addAttribute("students", students);
        model.addAttribute("title", "My shortlist (stored in HttpSession " + session.getId().substring(0, 6) + "...)");
        return "students";
    }
}

/*
=================================== OUTPUT ===================================
Run: build the WAR and deploy it on Tomcat 10 (see README), then open http://localhost:8080/placement-portal/
Screenshots: screenshots/lab9_home.png, screenshots/lab9_binding_error.png, screenshots/lab9_registered.png, screenshots/lab9_shortlist.png, screenshots/lab9_students.png
--------------------------------------------------------------------------------
--- 1) GET /  (HomeController, Model + HttpSession visit counter)
    URL: /placement-portal/
    | Welcome to the TCS Digital campus drive
    | Today is 2026-12-13. Registration closes on 20 December 2026.
    | You have opened this page 1 time(s) in this session.
    | Quick search (@RequestParam)
    | Branch
    | ALL
    | IT
    | CE
    | Min CGPA  Search
--- reload: You have opened this page 2 time(s) in this session.
--- 2) Quick search form -> GET /students/search?branch=IT&minCgpa=8  (@RequestParam)
    URL: /placement-portal/
    | Welcome to the TCS Digital campus drive
    | Today is 2026-12-13. Registration closes on 20 December 2026.
    | You have opened this page 2 time(s) in this session.
    | Quick search (@RequestParam)
    | Branch
    | ALL
    | IT
    | CE
    | Min CGPA  Search
--- 3) GET /students/2  (@PathVariable)
    URL: /placement-portal/students/2
    | Rahul Patel
    | Id: 2 | Email: rahul@ddu.ac.in | Gender: Male
    | Branch: CE | CGPA: 6.4
    | Skills: Python
    | Willing to relocate: No | Preferred city: Ahmedabad
    | Add to my shortlist
--- 4) GET /students/99  (unknown id)
    URL: /placement-portal/students/99
    | Not found
    | No student with id 99
--- 5) GET /students/register  (empty form bound to new Student(), branch pre-selected = IT)
    URL: /placement-portal/students/register
    | Register for the placement drive
--- 6) POST with CGPA = 'eight'  -> type conversion error, form shown again with typed values kept
    URL: /placement-portal/students/register
    | CGPA must be a number such as 8.75
    field values kept: name=Sandeep Suthar, email=sandeep@ddu.ac.in, Java checked=True
--- 7) POST valid form -> @ModelAttribute binding -> redirect:/students/4 with a flash message
    URL: /placement-portal/students/4
    | Registration successful! Your id is 4
    | Sandeep Suthar
    | Id: 4 | Email: sandeep@ddu.ac.in | Gender: Male
    | Branch: IT | CGPA: 8.75 Dream company eligible
    | Skills: Java, Spring Boot, React
    | Willing to relocate: Yes | Preferred city: Pune
    | Add to my shortlist
--- 8) POST /students/{id}/shortlist twice -> list kept in HttpSession
    URL: /placement-portal/students/shortlist
    | Added to your shortlist (2 in this session)
    | My shortlist (stored in HttpSession 792964...)
    | Id	Name	Branch	CGPA	Skills
    | 4	Sandeep Suthar	IT	8.75	[Java, Spring Boot, React]	View
    | 1	Priya Shah	IT	9.10	[Java, React]	View
    | 2 student(s)
--- 9) GET /students  (JSTL c:forEach)
    URL: /placement-portal/students
    | All registered students
    | Id	Name	Branch	CGPA	Skills
    | 1	Priya Shah	IT	9.10	[Java, React]	View
    | 2	Rahul Patel	CE	6.40	[Python]	View
    | 3	Kavya Joshi	IT	8.05	[Spring Boot, MySQL]	View
    | 4	Sandeep Suthar	IT	8.75	[Java, Spring Boot, React]	View
    | 4 student(s)

Tomcat console (System.out from the controller):
    [StudentController] bound from form: Student{id=0, name='Sandeep Suthar', email='sandeep@ddu.ac.in', branch='IT', cgpa=0.0, gender='Male', skills=[Java, React], relocate=false, city=''}
    [StudentController] binding errors on fields: [cgpa]
    [StudentController] bound from form: Student{id=0, name='Sandeep Suthar', email='sandeep@ddu.ac.in', branch='IT', cgpa=8.75, gender='Male', skills=[Java, Spring Boot, React], relocate=true, city='Pune'}
*/
