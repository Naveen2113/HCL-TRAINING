package com.example.notificationlab.lifecycle;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

/**
 * Demonstrates Spring Bean lifecycle callbacks using @PostConstruct and @PreDestroy.
 */
@Component
public class NotificationLifecycleBean {

    private boolean initialized;
    private boolean destroyed;

    @PostConstruct
    public void init() {
        this.initialized = true;
        System.out.println("[LIFECYCLE] @PostConstruct: NotificationLifecycleBean initialized and ready.");
    }

    public void performCheck() {
        System.out.println("[LIFECYCLE] Active bean check: NotificationLifecycleBean is healthy and managed by Spring.");
    }

    @PreDestroy
    public void cleanup() {
        this.destroyed = true;
        System.out.println("[LIFECYCLE] @PreDestroy: NotificationLifecycleBean is being destroyed. Releasing resources...");
    }

    public boolean isInitialized() {
        return initialized;
    }

    public boolean isDestroyed() {
        return destroyed;
    }
}
