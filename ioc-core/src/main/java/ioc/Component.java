package ioc;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Component {
    int priority() default 0;
    Scope scope() default Scope.SINGLETON;
}
