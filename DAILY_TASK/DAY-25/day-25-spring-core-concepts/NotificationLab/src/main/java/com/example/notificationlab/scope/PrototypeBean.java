package com.example.notificationlab.scope;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * Prototype-scoped Spring bean.
 * A brand-new instance is created every time the bean is requested from ApplicationContext.
 */
@Component
@Scope("prototype")
public class PrototypeBean {

    public PrototypeBean() {
        System.out.println("[SCOPE] PrototypeBean instance created (identityHashCode="
                + System.identityHashCode(this) + ")");
    }
}
