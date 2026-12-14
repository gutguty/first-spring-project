package ru.gazprom.log.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.util.StopWatch;
import org.springframework.web.filter.OncePerRequestFilter;
import ru.gazprom.log.configuration.properties.LogProperties;
import ru.gazprom.log.masking.HeaderMasker;

import java.io.IOException;
import java.util.*;

public class HttpLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(HttpLoggingFilter.class);
    private static final String REQUEST_ID = "requestId";

    private final HeaderMasker headerMasker;
    private final LogProperties properties;

    public HttpLoggingFilter(HeaderMasker headerMasker, LogProperties properties) {
        this.headerMasker = headerMasker;
        this.properties = properties;
    }




    protected void logRequest(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (properties.isHttpLogHeaders() && log.isDebugEnabled()) {
            log.debug(
                    "HTTP method={} path={} headers={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    headerMasker.mask(readHeaders(request))
            );
        }

        StopWatch stopWatch = new StopWatch();
        String exceptionType = null;
        stopWatch.start();
        try {
            filterChain.doFilter(request,response);
        } catch (ServletException | IOException | RuntimeException exception) {
            exceptionType = exception.getClass().getName();
            throw exception;
        } finally {
            stopWatch.stop();

            if (exceptionType == null) {
                log.info(
                        "HTTP method={} path={} status={} durationMs={}",
                        request.getMethod(),
                        request.getRequestURI(),
                        response.getStatus(),
                        stopWatch.getTotalTimeMillis()
                );
            } else {
                log.error(
                        "HTTP method={} path={} durationMs={} exceptionType={}",
                        request.getMethod(),
                        request.getRequestURI(),
                        stopWatch.getTotalTimeMillis(),
                        exceptionType
                );
            }
        }
    }

    private Map<String, List<String>> readHeaders(HttpServletRequest request) {
        Map<String, List<String>> headers = new HashMap<>();

        for (String name: Collections.list(request.getHeaderNames())) {
            headers.put(name, Collections.list(request.getHeaders(name)));
        }

        return headers;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI().substring(request.getContextPath().length());

        return properties.getExcludePaths().contains(path);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String previousRequestId = MDC.get(REQUEST_ID);
        String requestId = UUID.randomUUID().toString();

        MDC.put(REQUEST_ID, requestId);

        try {
            response.setHeader("X-Header-Id", requestId);
            logRequest(request, response, filterChain);
        } finally {
            if (previousRequestId == null) {
                MDC.remove(REQUEST_ID);
            } else {
                MDC.put(REQUEST_ID, previousRequestId);
            }
        }
    }
}
