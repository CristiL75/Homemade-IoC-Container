package ioc;

import java.util.List;

final class ImplementationSelector {
    ComponentDescriptor select(Class<?> contract, List<ComponentDescriptor> candidates, Requires requirements) {
        if (candidates.isEmpty()) throw new MissingDependencyException("No provider for " + contract);
        var eligible = candidates.stream().filter(c -> satisfies(c.quality(), requirements)).toList();
        if (eligible.isEmpty()) {
            throw new UnsatisfiedRequirementsException("No provider for " + contract + " meets " + requirements);
        }
        int best = eligible.stream().mapToInt(c -> c.config().priority()).max().orElseThrow();
        var winners = eligible.stream().filter(c -> c.config().priority() == best).toList();
        if (winners.size() > 1) {
            throw new AmbiguousComponentException("Tied for " + contract + " at priority " + best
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
