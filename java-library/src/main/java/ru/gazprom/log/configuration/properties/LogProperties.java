package ru.gazprom.log.configuration.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

@ConfigurationProperties(prefix = "java-log")
public class LogProperties {

    private boolean enabled = false;

    private boolean timeMethodEnabled = true;

    private Duration threshold = Duration.ofMillis(500);

    private Set<String> maskedHeaders = new HashSet<>();

    private boolean httpLogHeaders = false;

    private boolean httpEnabled = true;

    private Set<String> excludePaths = new HashSet<>();

    public Set<String> getExcludePaths() {
        return excludePaths;
    }

    public void setExcludePaths(Set<String> excludePaths) {
        this.excludePaths = excludePaths;
    }

    public boolean isHttpEnabled() {
        return httpEnabled;
    }

    public void setHttpEnabled(boolean httpEnabled) {
        this.httpEnabled = httpEnabled;
    }

    public boolean isHttpLogHeaders() {
        return httpLogHeaders;
    }

    public void setHttpLogHeaders(boolean httpLogHeaders) {
        this.httpLogHeaders = httpLogHeaders;
    }

    public Set<String> getMaskedHeaders() {
        return maskedHeaders;
    }

    public void setMaskedHeaders(Set<String> maskedHeaders) {
        this.maskedHeaders = maskedHeaders;
    }

    public Duration getThreshold() {
        return threshold;
    }

    public void setThreshold(Duration threshold) {
        if (threshold == null || threshold.isNegative()) {
            throw new IllegalArgumentException("threshold должен быть неотрицательным");
        }

        this.threshold = threshold;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isTimeMethodEnabled() {
        return timeMethodEnabled;
    }

    public void setTimeMethodEnabled(boolean timeMethodEnabled) {
        this.timeMethodEnabled = timeMethodEnabled;
    }
}
