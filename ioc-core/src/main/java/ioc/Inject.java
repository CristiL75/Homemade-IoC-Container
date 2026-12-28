package ioc;

import java.lang.annotation.*;

/**
 * Selects the public constructor to use when a component declares several constructors.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.CONSTRUCTOR)
public @interface Inject {}
