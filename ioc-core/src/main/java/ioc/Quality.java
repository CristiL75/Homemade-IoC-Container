package ioc;

import java.lang.annotation.*;

/**
 * Declares provider scores. Reliability, security and performance range from 0 to 100
 * and default to zero. Latency in milliseconds and relative cost must be nonnegative
 * and default to Integer.MAX_VALUE when unknown.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Quality {
    int reliability() default 0;
    int security() default 0;
    int performance() default 0;
    int latencyMs() default Integer.MAX_VALUE;
    int cost() default Integer.MAX_VALUE;
}
