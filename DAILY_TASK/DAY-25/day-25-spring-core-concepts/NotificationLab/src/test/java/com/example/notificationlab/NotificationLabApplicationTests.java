package com.example.notificationlab;

import com.example.notificationlab.config.CustomNotificationTemplate;
import com.example.notificationlab.lifecycle.NotificationLifecycleBean;
import com.example.notificationlab.notification.EmailNotificationSender;
import com.example.notificationlab.notification.NotificationSender;
import com.example.notificationlab.notification.SMSNotificationSender;
import com.example.notificationlab.scope.PrototypeBean;
import com.example.notificationlab.scope.SingletonBean;
import com.example.notificationlab.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class NotificationLabApplicationTests {

    private final ApplicationContext context;
    private final NotificationService notificationService;

    @Autowired
    NotificationLabApplicationTests(ApplicationContext context, NotificationService notificationService) {
        this.context = context;
        this.notificationService = notificationService;
    }

    @Test
    void contextLoadsAndBeansRegistered() {
        assertTrue(context.containsBean("emailNotificationSender"));
        assertTrue(context.containsBean("smsNotificationSender"));
        assertTrue(context.containsBean("notificationService"));
        assertTrue(context.containsBean("customNotificationTemplate"));
        assertTrue(context.containsBean("notificationLifecycleBean"));
        assertTrue(context.containsBean("singletonBean"));
        assertTrue(context.containsBean("prototypeBean"));
    }

    @Test
    void qualifierSelectsEmailOverPrimarySms() {
        assertEquals(EmailNotificationSender.class.getSimpleName(), notificationService.getInjectedSenderName());
    }

    @Test
    void primarySelectsSmsByType() {
        NotificationSender defaultSender = context.getBean(NotificationSender.class);
        assertInstanceOf(SMSNotificationSender.class, defaultSender);
    }

    @Test
    void customBeanConfiguredCorrectly() {
        CustomNotificationTemplate template = context.getBean(CustomNotificationTemplate.class);
        assertEquals("[CUSTOM-TEMPLATE] Hello", template.formatMessage("Hello"));
    }

    @Test
    void singletonReturnsSameInstance() {
        SingletonBean first = context.getBean(SingletonBean.class);
        SingletonBean second = context.getBean(SingletonBean.class);
        assertSame(first, second);
        assertEquals(System.identityHashCode(first), System.identityHashCode(second));
    }

    @Test
    void prototypeReturnsDifferentInstances() {
        PrototypeBean first = context.getBean(PrototypeBean.class);
        PrototypeBean second = context.getBean(PrototypeBean.class);
        assertNotSame(first, second);
        assertNotEquals(System.identityHashCode(first), System.identityHashCode(second));
    }

    @Test
    void lifecycleCallbacksExecuteOnStartAndClose() {
        AnnotationConfigApplicationContext isolatedContext =
                new AnnotationConfigApplicationContext(NotificationLifecycleBean.class);
        NotificationLifecycleBean bean = isolatedContext.getBean(NotificationLifecycleBean.class);
        assertTrue(bean.isInitialized());
        assertFalse(bean.isDestroyed());
        isolatedContext.close();
        assertTrue(bean.isDestroyed());
    }
}
