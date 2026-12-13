# Unit 6 – Spring Framework and Spring MVC

Author: **sandeeprsuthar** · Lab experiments **9** and **10**

| Project | Type | Contents |
|---------|------|----------|
| `spring-core-practicals/` | Maven, plain Java (`main` methods) | IoC, DI, XML/Java/annotation configuration, scopes, life cycle, AOP, events |
| `spring-mvc-jsp/` | Maven **WAR** on Tomcat 10 | **Lab 9** – Front Controller, MVC flow, `@PathVariable`, `@RequestParam`, form data binding in JSP, session |
| `spring-mvc-thymeleaf/` | Maven **WAR** on Tomcat 10 | **Lab 10** – form validation with Bean Validation + Thymeleaf, custom validators |

## Spring core practicals (`com.sandeeprsuthar.springcore`)

| # | Practical | Main class | Scenario |
|---|-----------|------------|----------|
| P01 | IoC container with XML (`beans.xml`): constructor and setter injection | `p01_xml_ioc.P01_XmlIocDemo` | Result notifications by e-mail or SMS |
| P02 | Java config (`@Configuration`, `@Bean`), singleton vs prototype, init/destroy | `p02_java_config.P02_JavaConfigScopes` | Store checkout with GST |
| P03 | Annotations: `@Component/@Service/@Repository`, `@Autowired`, `@Primary`, `@Qualifier`, `@Value`, `@PostConstruct/@PreDestroy` | `p03_annotations.P03_AnnotationsDemo` | Campus store payments |
| P04 | Why DI; constructor vs setter vs field injection; injecting a `List` of beans | `p04_di_types.P04_DependencyInjectionTypes` | College fee discount rules |
| P05 | Spring features: AOP (`@Before`, `@Around`, `@AfterThrowing`) and application events | `p05_aop_events.P05_AopAndEvents` | Bank transfer audit and SMS |

## Lab 9 – `spring-mvc-jsp` (placement portal)
- `config/WebAppInitializer`: registers the **DispatcherServlet** (Front Controller) without web.xml.
- `config/WebConfig`: `@EnableWebMvc`, JSP view resolver, static files, and friendly binding messages.
- `controller/StudentController`: list, details (`@PathVariable`), search (`@RequestParam`), register form (`@ModelAttribute` + `BindingResult`), flash messages, and a shortlist kept in `HttpSession`.
- `WEB-INF/views/*.jsp`: the Spring form tags (`form:input`, `form:select`, `form:checkboxes`, `form:errors`) and JSTL.
- The OUTPUT block is at the end of `StudentController.java`. Screenshots are in `spring-mvc-jsp/screenshots/`.

## Lab 10 – `spring-mvc-thymeleaf` (internship portal)
- `model/InternshipApplication`: `@NotBlank`, `@Pattern`, `@Email`, `@DecimalMin/Max`, `@Past`, `@Future`, `@Min/@Max` and `@AssertTrue`.
- `validation/RollNumber`: a custom field annotation. `validation/PasswordsMatch`: a custom class-level annotation.
- `messages.properties` holds all error messages.
- `controller/ApplicationController`: `@Valid` + `BindingResult`, Post/Redirect/Get, and the session list.
- `WEB-INF/templates/*.html` use Thymeleaf: `th:object`, `th:field`, `th:errors`, `#fields.hasErrors`, `th:each`, `th:if` and fragments.
- The OUTPUT block is at the end of `ApplicationController.java`. Screenshots are in `spring-mvc-thymeleaf/screenshots/`.

## Spring MVC request flow
```
Browser ──HTTP──▶ DispatcherServlet (Front Controller)
                    │ 1. HandlerMapping: which @Controller method matches GET /students/2 ?
                    │ 2. calls StudentController.details(2, model)  → binds/validates, fills Model, returns "student-details"
                    │ 3. ViewResolver: "student-details" → /WEB-INF/views/student-details.jsp
                    ▼ 4. View renders HTML with the Model data
Browser ◀──HTML──┘
```

## Steps in IntelliJ IDEA

### Spring core practicals
1. *File > Open…* → choose `spring-core-practicals` (the folder with `pom.xml`) → **Trust Project**, then wait for Maven to download Spring.
2. Set *File > Project Structure > SDK* to JDK 17 or 21.
3. Open a main class, e.g. `P03_AnnotationsDemo`, then click ▶ → **Run**.

### Lab 9 / Lab 10 web apps on Tomcat 10
Download **Apache Tomcat 10.1** (zip) from https://tomcat.apache.org and unzip it, e.g. to `C:\tomcat10`. Spring 6 needs Tomcat 10 or newer (jakarta.* packages).

**IntelliJ IDEA Ultimate**
1. Open `spring-mvc-jsp` (or `spring-mvc-thymeleaf`) as a project.
2. *Run > Edit Configurations… > + > Tomcat Server > Local*, then set *Application server* to your Tomcat folder.
3. On the *Deployment* tab click **+ > Artifact… > spring-mvc-jsp:war exploded** and set *Application context* to `/placement-portal` (or `/internship-portal`).
4. Click **Run**. The browser opens http://localhost:8080/placement-portal/.

**IntelliJ IDEA Community** (no built-in Tomcat support), either way works:
- Install the **Smart Tomcat** plugin (*Settings > Plugins*). Then *Run > Edit Configurations > + > Smart Tomcat*, choose the Tomcat folder, deployment directory `src/main/webapp`, and context path `/placement-portal`.
- Or use the Maven tool window: **Lifecycle > package**. Copy `target/placement-portal.war` into `C:\tomcat10\webapps\`, then run `bin\startup.bat` (Windows) or `bin/startup.sh` (Linux/macOS) and open http://localhost:8080/placement-portal/.

Messages from `System.out.println` in the controllers appear in the IntelliJ Run window (or in `logs/catalina.out` / the Tomcat console window).
