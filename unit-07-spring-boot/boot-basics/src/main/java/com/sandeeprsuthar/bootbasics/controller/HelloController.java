package com.sandeeprsuthar.bootbasics.controller;

import com.sandeeprsuthar.bootbasics.config.CollegeProperties;
import com.sandeeprsuthar.bootbasics.dto.BmiRequest;
import com.sandeeprsuthar.bootbasics.dto.BmiResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * P02 - Spring Boot annotations for REST and JSON request/response.
 *   @RestController = @Controller + @ResponseBody: return values are written as JSON, not view names
 *   @RequestMapping (class level) common prefix; @GetMapping/@PostMapping method level
 *   @PathVariable, @RequestParam, @RequestHeader, @RequestBody (JSON -> Java object)
 *   ResponseEntity  full control of status code, headers and body
 * Author: sandeeprsuthar
 */
@RestController
@RequestMapping("/api")
public class HelloController {

    private final CollegeProperties college;
    private final String greeting;

    public HelloController(CollegeProperties college, @Value("${app.greeting}") String greeting) {
        this.college = college;
        this.greeting = greeting;
    }

    @GetMapping("/hello")
    public String hello(@RequestParam(defaultValue = "Student") String name) {
        return greeting + ", " + name + "!";                        // plain text
    }

    @GetMapping("/college")
    public CollegeProperties college() {
        return college;                                              // object -> JSON automatically
    }

    @GetMapping("/departments/{code}")
    public ResponseEntity<Map<String, Object>> department(@PathVariable String code,
                                                          @RequestHeader(value = "Accept-Language", defaultValue = "en") String lang) {
        if (!college.departments().contains(code.toUpperCase())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Unknown department " + code));
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", code.toUpperCase());
        body.put("college", college.name());
        body.put("labs", List.of(code.toUpperCase() + "-Lab-1", code.toUpperCase() + "-Lab-2"));
        body.put("language", lang);
        return ResponseEntity.ok().header("X-Author", "sandeeprsuthar").body(body);
    }

    @PostMapping("/bmi")
    public BmiResponse bmi(@Valid @RequestBody BmiRequest req) {
        double m = req.heightCm() / 100;
        double bmi = Math.round(req.weightKg() / (m * m) * 10) / 10.0;
        String category = bmi < 18.5 ? "Underweight" : bmi < 25 ? "Normal" : bmi < 30 ? "Overweight" : "Obese";
        String tip = category.equals("Normal") ? "Keep it up - join the college sports week!" : "Meet the campus health centre for a diet plan.";
        return new BmiResponse(req.name(), bmi, category, LocalDate.of(2026, 12, 13), tip);
    }
}

/*
=================================== OUTPUT ===================================
Requests sent to the running application (same as Postman or curl), base URL http://localhost:8081
'>' = request, '<' = response status and headers, then the response body
--------------------------------------------------------------------------------
> GET /api/hello?name=Sandeep
< 200 text/plain;charset=UTF-8
  Hello from DEV, Sandeep!

> GET /api/college
< 200 application/json
  {
    "name": "Dharmsinh Desai University",
    "city": "Nadiad",
    "departments": [
      "IT",
      "CE",
      "EC",
      "ME",
      "CH"
    ],
    "admission": {
      "maxSeats": 120,
      "open": true
    }
  }

> GET /api/departments/it   Accept-Language: gu-IN
< 200 application/json  X-Author: sandeeprsuthar
  {
    "code": "IT",
    "college": "Dharmsinh Desai University",
    "labs": [
      "IT-Lab-1",
      "IT-Lab-2"
    ],
    "language": "gu-IN"
  }

> GET /api/departments/xyz
< 404 application/json
  {
    "error": "Unknown department xyz"
  }

> POST /api/bmi
  request body: {"name": "Sandeep", "heightCm": 172, "weightKg": 68}
< 200 application/json
  {
    "name": "Sandeep",
    "bmi": 23.0,
    "category": "Normal",
    "checked_on": "2026-12-13",
    "tip": "Keep it up - join the college sports week!"
  }

> POST /api/bmi
  request body: {"name": "", "heightCm": 20, "weightKg": 68}
< 400 application/json
  {
    "timestamp": "2026-12-13T08:18:09.597+00:00",
    "status": 400,
    "error": "Bad Request",
    "path": "/api/bmi"
  }

> GET /actuator/health
< 200 application/vnd.spring-boot.actuator.v3+json
  {
    "status": "UP"
  }

*/
