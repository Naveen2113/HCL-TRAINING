package com.example.notificationlab.scope;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * Singleton-scoped Spring bean (default scope).
 * Only one shared instance is created per Spring IoC container.
 */
@Component
@Scope("singleton")
public class SingletonBean {

    public SingletonBean() {
        System.out.println("[SCOPE] SingletonBean instance created (identityHashCode="
                + System.identityHashCode(this) + ")");
    }
}
