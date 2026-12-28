package ioc;

import java.lang.annotation.*;

/**
 * Sets inclusive constraints on a single constructor parameter. Minimum scores
 * range from 0 to 100 and default to zero. Maximum latency in milliseconds and
 * relative cost must be nonnegative and default to Integer.MAX_VALUE.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface Requires {
    int minReliability() default 0;
    int minSecurity() default 0;
    int minPerformance() default 0;
    int maxLatencyMs() default Integer.MAX_VALUE;
    int maxCost() default Integer.MAX_VALUE;
}
