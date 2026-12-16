package com.example.notificationlab;

import com.example.notificationlab.config.CustomNotificationTemplate;
import com.example.notificationlab.lifecycle.NotificationLifecycleBean;
import com.example.notificationlab.notification.NotificationSender;
import com.example.notificationlab.scope.PrototypeBean;
import com.example.notificationlab.scope.SingletonBean;
import com.example.notificationlab.service.NotificationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Arrays;

/**
 * Entry point for NotificationLab demonstrating Spring Core concepts using Constructor Injection only.
 */
@SpringBootApplication
public class NotificationLabApplication implements CommandLineRunner {

    private final ApplicationContext applicationContext;
    private final NotificationService notificationService;
    private final NotificationLifecycleBean lifecycleBean;

    public NotificationLabApplication(
            ApplicationContext applicationContext,
            NotificationService notificationService,
            NotificationLifecycleBean lifecycleBean) {
        this.applicationContext = applicationContext;
        this.notificationService = notificationService;
        this.lifecycleBean = lifecycleBean;
    }

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(NotificationLabApplication.class, args);
        System.out.println("\n=== 8. CLOSING APPLICATION CONTEXT (TRIGGERING @PreDestroy) ===");
        context.close();
        System.out.println("ApplicationContext closed cleanly.");
    }

    @Override
    public void run(String... args) {
        System.out.println("\n============================================================");
        System.out.println("       DAY-25 SPRING CORE CONCEPTS - NotificationLab        ");
        System.out.println("============================================================");

        // 1. ApplicationContext & Registered Beans
        System.out.println("\n=== 1. APPLICATION CONTEXT & REGISTERED BEANS ===");
        System.out.println("IoC Container Type: " + applicationContext.getClass().getSimpleName());
        String[] senderBeans = applicationContext.getBeanNamesForType(NotificationSender.class);
        System.out.println("Registered NotificationSender beans: " + Arrays.toString(senderBeans));
        System.out.println("NotificationService registered: " + applicationContext.containsBean("notificationService"));
        System.out.println("CustomNotificationTemplate registered: " + applicationContext.containsBean("customNotificationTemplate"));
        System.out.println("NotificationLifecycleBean registered: " + applicationContext.containsBean("notificationLifecycleBean"));
        System.out.println("SingletonBean registered: " + applicationContext.containsBean("singletonBean"));
        System.out.println("PrototypeBean registered: " + applicationContext.containsBean("prototypeBean"));

        // 2. Constructor Injection & @Qualifier inside NotificationService
        System.out.println("\n=== 2. CONSTRUCTOR INJECTION & @Qualifier ===");
        System.out.println("NotificationService uses constructor injection with @Qualifier(\"emailNotificationSender\").");
        System.out.println("Even though SMSNotificationSender has @Primary, @Qualifier overrides it:");
        notificationService.sendNotification("Welcome to NotificationLab!");

        // 3. @Primary via ApplicationContext.getBean(NotificationSender.class)
        System.out.println("\n=== 3. @Primary RESOLUTION BY TYPE ===");
        NotificationSender defaultSender = applicationContext.getBean(NotificationSender.class);
        System.out.println("Retrieved bean by type NotificationSender.class -> "
                + defaultSender.getClass().getSimpleName());
        defaultSender.sendNotification("OTP code: 482910 (resolved via @Primary)");

        // 4. @Configuration and @Bean
        System.out.println("\n=== 4. @Configuration AND @Bean ===");
        CustomNotificationTemplate template = applicationContext.getBean(CustomNotificationTemplate.class);
        System.out.println("Retrieved manual @Bean: " + template.getClass().getSimpleName());
        String formatted = template.formatMessage("System maintenance tonight at 11:00 PM.");
        System.out.println("Formatted output from @Bean: " + formatted);
        defaultSender.sendNotification(formatted);

        // 5. Bean Lifecycle (@PostConstruct ran at startup; @PreDestroy will run on context.close())
        System.out.println("\n=== 5. BEAN LIFECYCLE (@PostConstruct & @PreDestroy) ===");
        lifecycleBean.performCheck();
        System.out.println("(Note: @PostConstruct executed during startup; @PreDestroy will execute when context closes.)");

        // 6. Singleton Scope
        System.out.println("\n=== 6. SINGLETON SCOPE (@Scope(\"singleton\")) ===");
        SingletonBean singleton1 = applicationContext.getBean(SingletonBean.class);
        SingletonBean singleton2 = applicationContext.getBean(SingletonBean.class);
        int s1Hash = System.identityHashCode(singleton1);
        int s2Hash = System.identityHashCode(singleton2);
        System.out.println("Singleton 1 identityHashCode: " + s1Hash);
        System.out.println("Singleton 2 identityHashCode: " + s2Hash);
        System.out.println("Same reference (singleton1 == singleton2)? " + (singleton1 == singleton2));
        System.out.println("Explanation: Spring creates ONE shared instance per container for singleton beans.");

        // 7. Prototype Scope
        System.out.println("\n=== 7. PROTOTYPE SCOPE (@Scope(\"prototype\")) ===");
        PrototypeBean prototype1 = applicationContext.getBean(PrototypeBean.class);
        PrototypeBean prototype2 = applicationContext.getBean(PrototypeBean.class);
        int p1Hash = System.identityHashCode(prototype1);
        int p2Hash = System.identityHashCode(prototype2);
        System.out.println("Prototype 1 identityHashCode: " + p1Hash);
        System.out.println("Prototype 2 identityHashCode: " + p2Hash);
        System.out.println("Same reference (prototype1 == prototype2)? " + (prototype1 == prototype2));
        System.out.println("Explanation: Spring creates a NEW instance every time a prototype bean is requested.");

        System.out.println("\n============================================================");
    }
}
