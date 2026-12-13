package com.sandeeprsuthar.mvc.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

/**
 * Home page: the controller puts data in the Model and returns the logical view name "home".
 * Also counts visits in the HTTP session (one session per browser).
 * Author: sandeeprsuthar
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        Integer visits = (Integer) session.getAttribute("visits");
        visits = visits == null ? 1 : visits + 1;
        session.setAttribute("visits", visits);
        model.addAttribute("today", LocalDate.of(2026, 12, 13));
        model.addAttribute("drive", "TCS Digital campus drive");
        model.addAttribute("visits", visits);
        return "home";                                  // -> /WEB-INF/views/home.jsp
    }
}
