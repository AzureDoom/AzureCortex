v1.0.1

- Added `getRemainingTicks(String key)` to retrieve the remaining cooldown duration in ticks.
- Added `setIfLonger(String key, int ticks)` to extend cooldowns without overwriting longer existing durations.
- Updated `CooldownGate` to support multiple cooldown keys with `ALL` or `ANY` matching while maintaining backward compatibility.
- Added `ConditionalCooldownGate` to combine predicates with single or multiple cooldown requirements.
- Added `CooldownMatch` enum to configure whether all or any cooldown keys must be ready before executing a behavior.
