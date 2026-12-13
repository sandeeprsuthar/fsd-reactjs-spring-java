package com.sandeeprsuthar.thymeleaf.config;

import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

/**
 * Registers the DispatcherServlet - Spring MVC's FRONT CONTROLLER - with Tomcat (replaces web.xml).
 * Every request matching "/" goes to this one servlet first; it then finds the right controller.
 *
 * Request flow (Spring MVC):
 *   Browser -> DispatcherServlet -> HandlerMapping (which @Controller method?) -> Controller (fills the Model,
 *   returns a view name) -> ViewResolver ("apply" -> /WEB-INF/templates/apply.html) -> Thymeleaf renders HTML -> Browser
 * Author: sandeeprsuthar
 */
public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Override
    protected Class<?>[] getRootConfigClasses() {
        return null;                                  // no separate root (service-layer) context in this small app
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[]{WebConfig.class};
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }
}
