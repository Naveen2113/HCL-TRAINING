package com.lms.backend.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import java.time.Instant;
import java.util.UUID;

/**
 * Demonstrates Spring Core concepts using Java-based configuration (@Configuration and @Bean):
 * - Singleton scope (default) vs Prototype scope (@Scope("prototype"))
 * - Bean lifecycle callbacks (initMethod / destroyMethod and @PostConstruct / @PreDestroy)
 */
@Configuration
public class SpringCoreDemoConfig {

    private static final Logger log = LoggerFactory.getLogger(SpringCoreDemoConfig.class);

    @Bean(initMethod = "onInit", destroyMethod = "onDestroy")
    public AppMetadataBean appMetadataBean() {
        return new AppMetadataBean("LMS Backend", "1.0.0");
    }

    @Bean
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public TraceTokenBean traceTokenBean() {
        return new TraceTokenBean(UUID.randomUUID().toString(), Instant.now());
    }

    public static class AppMetadataBean {
        private final String appName;
        private final String version;
        private boolean initialized;

        public AppMetadataBean(String appName, String version) {
            this.appName = appName;
            this.version = version;
        }

        @PostConstruct
        public void postConstruct() {
            log.debug("AppMetadataBean @PostConstruct executed for {}", appName);
        }

        public void onInit() {
            this.initialized = true;
            log.info("Singleton bean initialized: {} v{}", appName, version);
        }

        @PreDestroy
        public void preDestroy() {
            log.debug("AppMetadataBean @PreDestroy executed for {}", appName);
        }

        public void onDestroy() {
            this.initialized = false;
            log.info("Singleton bean destroyed: {}", appName);
        }

        public String getAppName() {
            return appName;
        }

        public String getVersion() {
            return version;
        }

        public boolean isInitialized() {
            return initialized;
        }
    }

    public static class TraceTokenBean {
        private final String tokenId;
        private final Instant createdAt;

        public TraceTokenBean(String tokenId, Instant createdAt) {
            this.tokenId = tokenId;
            this.createdAt = createdAt;
        }

        public String getTokenId() {
            return tokenId;
        }

        public Instant getCreatedAt() {
            return createdAt;
        }
    }
}
