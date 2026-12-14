package ru.gazprom.log.configuration;

import jakarta.servlet.Filter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import ru.gazprom.log.configuration.properties.LogProperties;
import ru.gazprom.log.filter.HttpLoggingFilter;
import ru.gazprom.log.masking.HeaderMasker;

@AutoConfiguration(after = LogAutoConfiguration.class)
@ConditionalOnClass(Filter.class)
@ConditionalOnWebApplication(
        type = ConditionalOnWebApplication.Type.SERVLET
)
@ConditionalOnProperty(
        prefix = "java-log",
        name = "enabled",
        havingValue = "true"
)
public class HttpLogAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(HttpLoggingFilter.class)
    @ConditionalOnProperty(
            prefix = "java-log",
            name = "http-enabled",
            havingValue = "true",
            matchIfMissing = true
    )
    public HttpLoggingFilter httpLoggingFilter(
            HeaderMasker headerMasker,
            LogProperties properties
    ) {
        return new HttpLoggingFilter(headerMasker, properties);
    }
}