## Summary

Describe the user-visible behavior and why this is the smallest safe change.

## Compatibility and invariants

- ItemsAdder API surface affected:
- CraftEngine versions/API shapes affected:
- Paper/Folia ownership or scheduling impact:
- Fail-closed behavior for unknown data:

## Verification

- [ ] `./gradlew clean build cyclonedxBom integrationProbeJar`
- [ ] ABI test updated when a public class or method changed
- [ ] Paper and Folia smoke tests pass where runtime behavior changed
- [ ] README/compatibility/research documentation updated
- [ ] No proprietary ItemsAdder implementation code was copied
