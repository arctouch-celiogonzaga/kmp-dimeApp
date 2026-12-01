---
name: install-konsist
description: Install/wire Konsist architecture tests into a consuming Android/KMP project using the harness base test template. Detects the architecture shape (package-based, module-based, KMP, or design system) and sets the package overrides accordingly. Use to add architecture/layer-boundary tests.
disable-model-invocation: false
---

# Install Konsist (architecture tests)

Wires Konsist with the harness base test. Templates:
- `.cursor/skills/quality/install-konsist/assets/BaseArchitectureTest.kt` - official Android layered architecture
  (UI depends on domain/data; domain depends on data; data is the base).
- `.cursor/skills/quality/install-konsist/assets/DesignSystemArchitectureTest.kt` - design-system layering
  (`tokens` <- `theme` <- `components`).
Rules they mirror: `.cursor/rules/architecture-konsist.mdc`.

## Step 1 - Detect the architecture shape
Pick the template + package overrides from the shape (see the rule's "Mapping layers" table):
- **Single-package / feature-first / module-based app** -> `BaseArchitectureTest`; set
  `domainPackage` / `dataPackage` / `presentationPackage` (and `baseViewModelName`) to the project's roots
  (for module-based, use the module-root packages, e.g. `..core.domain..`).
- **Design-system module** -> `DesignSystemArchitectureTest`; set `tokensPackage` / `themePackage` /
  `componentsPackage`.

## Step 2 - Version freshness
Use the **latest stable Konsist**; the template's public API was validated on **0.17.3** (`assertArchitecture`,
`Layer`, `withNameEndingWith`, `withPackage`, `resideInPackage`, `hasParentWithName`). Confirm signatures for
the chosen version against https://docs.konsist.lemonappdev.com.

## Step 3 - Ask, then wire
After confirming with the user:
1. Add the dependency to the **test** source set:

    // Android/JVM module:
    dependencies { testImplementation("com.lemonappdev:konsist:<version>") }

    // KMP module (JVM-capable tests):
    dependencies { jvmTestImplementation("com.lemonappdev:konsist:<version>") }
2. Copy the chosen template into the test source set (e.g. `src/test/kotlin/.../architecture/`) and create a
   subclass overriding the package roots for this project.
3. **KMP:** Konsist runs on the JVM - place the test in a JVM-capable source set (`jvmTest`);
   `Konsist.scopeFromProject()` still scans `commonMain` across modules from there.
4. Test framework: the template uses JUnit 5; for JUnit 4 swap the `@Test` import.

## Step 4 - Verify
```bash
./gradlew :<module>:test --tests "*ArchitectureTest*"
```
Report the template used, the package overrides set, the Konsist version, and the source set the test lives
in. The base template gates a subset (ViewModel/UseCase/RepositoryImpl placement, layer direction,
Screen/Route placement, ViewModel Android-independence) - add assertions in the subclass for any extra
naming rows you want enforced.
