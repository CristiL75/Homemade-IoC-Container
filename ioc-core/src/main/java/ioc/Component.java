package ioc;

import java.lang.annotation.*;

/**
 * Marks an implementation for explicit registration under its class and all assignable types.
 * Priority defaults to zero. Higher values win among eligible candidates.
 * The default scope is one singleton per implementation per container.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Component {
    int priority() default 0;
    Scope scope() default Scope.SINGLETON;
}
