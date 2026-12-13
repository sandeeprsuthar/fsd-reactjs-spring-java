package com.sandeeprsuthar.mvc.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewResolverRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC configuration:
 *   @EnableWebMvc   turns on annotation-driven MVC (@Controller, @RequestMapping, data binding, conversion)
 *   @ComponentScan  finds controllers and services
 *   view resolver   maps a logical view name to a JSP file
 *   resources       serves /static/** (CSS) directly
 *   messageSource   friendly error messages from messages.properties (e.g. typeMismatch.cgpa)
 * Author: sandeeprsuthar
 */
@Configuration
@EnableWebMvc
@ComponentScan("com.sandeeprsuthar.mvc")
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configureViewResolvers(ViewResolverRegistry registry) {
        registry.jsp("/WEB-INF/views/", ".jsp");
    }

    @Bean
    public MessageSource messageSource() {
        ResourceBundleMessageSource source = new ResourceBundleMessageSource();
        source.setBasename("messages");
        source.setDefaultEncoding("UTF-8");
        return source;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/static/**").addResourceLocations("/static/");
    }
}
