package ru.gazprom.server.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;
import ru.gazprom.server.ServerApplication;

@Configuration
@EnableFeignClients(basePackageClasses = ServerApplication.class)
public class FeignConfiguration {
}