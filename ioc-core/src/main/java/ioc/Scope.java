package ioc;

public enum Scope {
    /** Share one instance per implementation within a container. */
    SINGLETON,
    /** Construct a new instance for each resolution. */
    TRANSIENT
}
