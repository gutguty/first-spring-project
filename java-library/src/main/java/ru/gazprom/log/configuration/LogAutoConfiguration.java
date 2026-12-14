package ru.gazprom.log.configuration;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import ru.gazprom.log.aspect.TimeAspect;
import ru.gazprom.log.configuration.properties.LogProperties;
import ru.gazprom.log.masking.HeaderMasker;

@AutoConfiguration
@EnableConfigurationProperties(LogProperties.class)
@ConditionalOnProperty(prefix = "java-log", value = "enabled", havingValue = "true", matchIfMissing = false)
public class LogAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(HeaderMasker.class)
    public HeaderMasker headerMasker(LogProperties logProperties) {
        return new HeaderMasker(logProperties);
    }


    @Bean
    @ConditionalOnMissingBean(TimeAspect.class)
    @ConditionalOnProperty(prefix = "java-log", name = "time-method-enabled", havingValue = "true", matchIfMissing = true)
    public TimeAspect timeAspect(LogProperties logProperties) {
        return new TimeAspect(logProperties);
    }
}
