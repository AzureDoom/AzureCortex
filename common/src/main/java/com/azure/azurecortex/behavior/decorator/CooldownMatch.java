package com.azure.azurecortex.behavior.decorator;

/**
 * Determines how multiple cooldown keys are evaluated.
 */
public enum CooldownMatch {

    /** Every cooldown must be ready. */
    ALL,

    /** At least one cooldown must be ready. */
    ANY
}
