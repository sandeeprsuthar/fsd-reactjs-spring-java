package com.sandeeprsuthar.bootbasics;

import com.sandeeprsuthar.bootbasics.config.CollegeProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

import java.util.Arrays;

/**
 * P01 - The main class of a Spring Boot application.
 * @SpringBootApplication = @SpringBootConfiguration (a @Configuration)
 *                        + @EnableAutoConfiguration (creates DispatcherServlet, Tomcat, Jackson... from the jars on the classpath)
 *                        + @ComponentScan (this package and below)
 * SpringApplication.run() starts the IoC container AND an embedded Tomcat - no WAR, no web.xml, no external server.
 * Author: sandeeprsuthar
 */
@SpringBootApplication
@EnableConfigurationProperties(CollegeProperties.class)
public class BootBasicsApplication {

    public static void main(String[] args) {
        SpringApplication.run(BootBasicsApplication.class, args);
    }

    /** Runs once after start-up: handy for printing configuration or loading sample data. */
    @Bean
    CommandLineRunner printConfig(CollegeProperties college, Environment env, @Value("${server.port}") int port) {
        return args -> {
            System.out.println("[startup] active profile(s): " + Arrays.toString(env.getActiveProfiles()));
            System.out.println("[startup] server.port = " + port + ", app.greeting = " + env.getProperty("app.greeting"));
            System.out.println("[startup] college = " + college.name() + ", " + college.city() + " | departments " + college.departments()
                    + " | max seats " + college.admission().maxSeats() + " | open " + college.admission().open());
        };
    }
}

/*
=================================== OUTPUT ===================================
Run in IntelliJ: open BootBasicsApplication.java > click the green run icon next to main()
Run with Maven : mvn spring-boot:run      (prod profile: mvn spring-boot:run -Dspring-boot.run.profiles=prod)
--------------------------------------------------------------------------------
Default run (profile dev, from application.yml + application-dev.yml):
  Tomcat started on port 8081 (http) with context path '/'
  [startup] active profile(s): [dev]
  [startup] server.port = 8081, app.greeting = Hello from DEV
  [startup] college = Dharmsinh Desai University, Nadiad | departments [IT, CE, EC, ME, CH] | max seats 120 | open true

Run with --spring.profiles.active=prod (application-prod.yml overrides port, greeting, admission.open):
  Tomcat started on port 8080 (http) with context path '/'
  [startup] active profile(s): [prod]
  [startup] server.port = 8080, app.greeting = Welcome
  [startup] college = Dharmsinh Desai University, Nadiad | departments [IT, CE, EC, ME, CH] | max seats 120 | open false
> GET /api/hello
< 200 text/plain;charset=UTF-8
  Welcome, Student!

*/
