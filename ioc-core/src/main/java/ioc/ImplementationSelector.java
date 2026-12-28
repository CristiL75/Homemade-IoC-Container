package ioc;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

final class ImplementationSelector {
    ComponentDescriptor select(Class<?> contract, List<ComponentDescriptor> candidates,
                               Requires requirements, Supplier<String> location) {
        if (candidates.isEmpty()) throw new MissingDependencyException("No provider for " + contract + " along " + location.get());
        List<ComponentDescriptor> winners = new ArrayList<>();
        int best = Integer.MIN_VALUE;
        for (var candidate : candidates) {
            if (!satisfies(candidate.quality(), requirements)) continue;

            int priority = candidate.config().priority();
            if (priority > best) {
                best = priority;
                winners.clear();
            }
            if (priority == best) winners.add(candidate);
        }

        if (winners.isEmpty()) {
            throw new UnsatisfiedRequirementsException("No provider for " + contract.getName()
                    + " along " + location.get() + " meets " + requirements + ". Registered offers " + candidates.stream()
                    .map(c -> c.type().getName() + " " + c.quality()).toList());
        }
        // A later eligible provider can outrank an earlier tie.
        if (winners.size() > 1) {
            throw new AmbiguousComponentException("Tied for " + contract + " along " + location.get() + " at priority " + best
                    + ": " + winners.stream().map(c -> c.type().getName()).toList());
        }
        return winners.getFirst();
    }

    private boolean satisfies(Quality q, Requires r) {
        return r == null || (q.reliability() >= r.minReliability() && q.security() >= r.minSecurity()
                && q.performance() >= r.minPerformance() && q.latencyMs() <= r.maxLatencyMs()
                && q.cost() <= r.maxCost());
    }
}
