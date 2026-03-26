package com.demo1.archetypeapi.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Archetype archetype = new Archetype();
    private final Github github = new Github();
    private final Security security = new Security();
    private String mavenHome;

    @Getter
    @Setter
    public static class Archetype {
        private String groupId = "com.demo1.archetypes";
        private String artifactId = "spring-batch-archetype";
        private String version = "1.0.0-SNAPSHOT";
        private final Defaults defaults = new Defaults();

        @Getter
        @Setter
        public static class Defaults {
            private String javaVersion = "17";
            private String springBootVersion = "3.5.0";
            private String springCloudVersion = "2025.0.0";
        }
    }

    @Getter
    @Setter
    public static class Github {
        private String token;
        private String organization;
        private String apiUrl = "https://api.github.com";
    }

    @Getter
    @Setter
    public static class Security {
        private String apiKey;
    }
}
