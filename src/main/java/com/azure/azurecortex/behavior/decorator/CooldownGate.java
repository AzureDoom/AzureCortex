package com.azure.azurecortex.behavior.decorator;

import java.util.*;

import com.azure.azurecortex.api.behavior.BehaviorNode;
import com.azure.azurecortex.api.behavior.BehaviorResult;
import com.azure.azurecortex.api.blackboard.Blackboard;
import com.azure.azurecortex.runtime.CooldownTracker;

/**
 * A decorator that only evaluates its child when the configured cooldown requirements are satisfied.
 * <p>
 * Supports a single cooldown or multiple cooldowns using ALL or ANY matching.
 *
 * @param <E> the agent type
 * @param <G> the mod-defined goal-type enum
 */
@SuppressWarnings("unused")
public final class CooldownGate<E, G> implements BehaviorNode<E, G> {

    private final List<String> cooldownKeys;

    private final CooldownMatch match;

    private final BehaviorNode<E, G> child;

    /**
     * Creates a gate requiring one cooldown to be ready.
     */
    public CooldownGate(String cooldownKey, BehaviorNode<E, G> child) {
        this(CooldownMatch.ALL, child, cooldownKey);
    }

    /**
     * Creates a gate requiring all supplied cooldowns to be ready.
     */
    public CooldownGate(BehaviorNode<E, G> child, String... cooldownKeys) {
        this(CooldownMatch.ALL, child, cooldownKeys);
    }

    /**
     * Creates a gate using the specified matching mode.
     *
     * @param match        ALL or ANY matching
     * @param child        child behavior node
     * @param cooldownKeys cooldown keys to check
     */
    public CooldownGate(CooldownMatch match, BehaviorNode<E, G> child, String... cooldownKeys) {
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
    public BehaviorResult<E, G> tick(E agent, Blackboard blackboard, CooldownTracker cooldowns) {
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
