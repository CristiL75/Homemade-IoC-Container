package ioc;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.PARAMETER)
public @interface Requires {
    int minReliability() default 0;
    int minSecurity() default 0;
    int minPerformance() default 0;
    int maxLatencyMs() default Integer.MAX_VALUE;
    int maxCost() default Integer.MAX_VALUE;
}
