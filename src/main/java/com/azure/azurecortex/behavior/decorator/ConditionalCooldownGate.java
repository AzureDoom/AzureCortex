package com.azure.azurecortex.behavior.decorator;

import com.azure.azurecortex.api.behavior.BehaviorNode;
import com.azure.azurecortex.api.behavior.BehaviorResult;
import com.azure.azurecortex.api.blackboard.Blackboard;
import com.azure.azurecortex.runtime.CooldownTracker;

import java.util.*;

/**
 * A decorator that evaluates its child only when
 * both its predicate and cooldown requirements pass.
 *
 * <p>Supports multiple cooldown keys using ALL or
 * ANY matching.
 *
 * @param <E> the agent type
 * @param <G> the mod-defined goal-type enum
 */
@SuppressWarnings("unused")
public final class ConditionalCooldownGate<E, G> implements BehaviorNode<E, G> {

    private final Condition.Predicate<E> predicate;
    private final List<String> cooldownKeys;
    private final CooldownMatch match;
    private final BehaviorNode<E, G> child;

    /**
     * Creates a gate with a predicate and one cooldown.
     */
    public ConditionalCooldownGate(
            Condition.Predicate<E> predicate,
            String cooldownKey,
            BehaviorNode<E, G> child
    ) {
        this(predicate, CooldownMatch.ALL, child, cooldownKey);
    }

    /**
     * Creates a gate with a predicate and multiple
     * cooldowns, all of which must be ready.
     */
    public ConditionalCooldownGate(
            Condition.Predicate<E> predicate,
            BehaviorNode<E, G> child,
            String... cooldownKeys
    ) {
        this(predicate, CooldownMatch.ALL, child, cooldownKeys);
    }

    /**
     * Creates a gate with a predicate and configurable
     * cooldown matching.
     *
     * @param predicate condition that must pass
     * @param match cooldown matching mode
     * @param child child behavior node
     * @param cooldownKeys cooldown keys to check
     */
    public ConditionalCooldownGate(
            Condition.Predicate<E> predicate,
            CooldownMatch match,
            BehaviorNode<E, G> child,
            String... cooldownKeys
    ) {
        this.predicate = Objects.requireNonNull(predicate, "predicate");
        this.match = Objects.requireNonNull(match, "match");
        this.child = Objects.requireNonNull(child, "child");
        this.cooldownKeys = Collections.unmodifiableList(
                new ArrayList<>(Arrays.asList(cooldownKeys))
        );

        if (this.cooldownKeys.isEmpty()) {
            throw new IllegalArgumentException("At least one cooldown key is required");
        }
    }

    @Override
    public BehaviorResult<E, G> tick(
            E agent,
            Blackboard blackboard,
            CooldownTracker cooldowns
    ) {
        if (!predicate.test(agent, blackboard, cooldowns)) {
            return BehaviorResult.none();
        }

        boolean ready;

        switch (match) {
            case ALL:
                ready = cooldownKeys.stream().allMatch(cooldowns::ready);
                break;
            case ANY:
                ready = cooldownKeys.stream().anyMatch(cooldowns::ready);
                break;
            default:
                throw new IllegalStateException("Unexpected cooldown match: " + match);
        }

        if (!ready) {
            return BehaviorResult.none();
        }

        return child.tick(agent, blackboard, cooldowns);
    }
}
