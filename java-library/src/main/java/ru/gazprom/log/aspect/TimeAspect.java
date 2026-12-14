package ru.gazprom.log.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StopWatch;
import ru.gazprom.log.annotation.TimeMethod;
import ru.gazprom.log.configuration.properties.LogProperties;

@Aspect
public class TimeAspect {

    private static final Logger log = LoggerFactory.getLogger(TimeAspect.class);

    private final LogProperties logProperties;

    public TimeAspect(LogProperties logProperties) {
        this.logProperties = logProperties;
    }

    @Pointcut(value = "@annotation(timeMethod)", argNames = "timeMethod")
    public void timePointcut(TimeMethod timeMethod) {}

    @Around(value = "timePointcut(timeMethod)", argNames = "joinPoint,timeMethod")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint, TimeMethod timeMethod) throws Throwable {
        Signature methodSignature = joinPoint.getSignature();
        String className = methodSignature.getDeclaringType().getSimpleName();
        String methodName = methodSignature.getName();

        String operation = timeMethod.value();

        final StopWatch stopWatch = new StopWatch();
        String exceptionType = null;
        stopWatch.start();

        try {
            return joinPoint.proceed();
        } catch (Throwable exception) {
            exceptionType = exception.getClass().getName();
            throw exception;
        } finally {
            stopWatch.stop();

            long durationMs = stopWatch.getTotalTimeMillis();
            long thresholdMs = logProperties.getThreshold().toMillis();

            if (exceptionType != null) {
                log.error(
                        "operation={} class={} method={} outcome=FAILED durationMs={} exceptionType={}",
                        operation, className, methodName, durationMs, exceptionType
                );
            } else if (durationMs >= thresholdMs){
                log.info(
                        "operation={} class={} method={} outcome=SLOW durationMs={}",
                        operation, className, methodName, durationMs
                );
            } else {
                log.debug(
                        "operation={} class={} method={} outcome=RETURNED durationMs={}",
                        operation, className, methodName, durationMs
                );
            }
        }
    }
}
