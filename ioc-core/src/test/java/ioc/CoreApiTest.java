package ioc;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CoreApiTest {
    public interface Store {}
    public interface ExtendedStore extends Store {}
    public abstract static class BaseStore implements ExtendedStore {}
    @Component public static class LocalStore extends BaseStore {}

    @Component(scope = Scope.TRANSIENT)
    public record Session(Store store) {}

    public interface Service {}
    @Component public record Checkout(Session first, Session second, ExtendedStore store) implements Service {}

    private IoCContainer configure() {
        var container = new IoCContainer();
        container.register(Checkout.class);
        container.register(Session.class);
        container.register(LocalStore.class);
        return container;
    }

    @Test void inheritedContractsShareOneProvider() {
        var container = configure();
        var store = container.getComponent(Store.class);
        assertSame(store, container.getComponent(ExtendedStore.class));
        assertSame(store, container.getComponent(BaseStore.class));
        assertSame(store, container.getComponent(LocalStore.class));
    }

    @Test void transientBranchesShareOnlyTheirSingletonDependency() {
        var container = configure();
        var checkout = assertInstanceOf(Checkout.class, container.getComponent(Service.class));
        assertNotSame(checkout.first(), checkout.second());
        assertSame(checkout.store(), checkout.first().store());
        assertSame(checkout.store(), checkout.second().store());
        assertSame(checkout, container.getComponent(Service.class));
        assertNotSame(checkout.first(), container.getComponent(Session.class));
    }

    @Test void singletonCacheIsLocalToEachContainer() {
        assertNotSame(configure().getComponent(Store.class), configure().getComponent(Store.class));
    }
}
