package ioc;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Quality {
    int reliability() default 0;
    int security() default 0;
    int performance() default 0;
    int latencyMs() default Integer.MAX_VALUE;
    int cost() default Integer.MAX_VALUE;
}
