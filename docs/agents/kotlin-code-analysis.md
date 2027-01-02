# Kotlin code analysis

This project ports the rules from
[`@cloudflare/oxlint-config`](https://github.com/cloudflare/oxlint-config) to
Kotlin with ktlint, detekt, the Kotlin compiler, and the custom detekt rules in
`detekt-rules/`.

Strict enforcement means:

- `./gradlew ktlintCheck detekt testDebugUnitTest` must pass with no findings.
- Detekt runs with type resolution (`debugCompileClasspath`), `maxIssues: 0`,
  and `warningsAsErrors: true`.
- Kotlin compilation uses `allWarningsAsErrors = true`.
- CI runs these checks on every PR and push; the protected `main` branch
  requires the `verify` check.

Run the full suite locally:

```sh
./gradlew ktlintCheck :detekt-rules:ktlintCheck detekt lintDebug assembleDebug testDebugUnitTest :detekt-rules:test
```

## Rule mapping

### Type safety and assertions

| Cloudflare rule | Kotlin enforcement |
| --- | --- |
| `no-explicit-any` | Custom detekt `cloudflare/NoAnyType` |
| `quality/no-unknown-returns`, `quality/no-unknown-type-aliases`, `quality/no-unsafe-dictionary-type` | `cloudflare/NoAnyType` |
| `no-non-null-assertion`, `no-confusing-non-null-assertion` | Detekt `UnsafeCallOnNullableType`, `MapGetWithNotNullAssertionOperator`, `UnnecessaryNotNullOperator`, `UnnecessaryNotNullCheck` |
| `no-unnecessary-type-assertion` | Detekt `CastNullableToNonNullableType`, `CastToNullableType`, `UnnecessaryNotNullOperator`, `UnnecessarySafeCall` |
| `no-unsafe-argument`, `no-unsafe-assignment`, `no-unsafe-call`, `no-unsafe-member-access`, `no-unsafe-return`, `no-unsafe-type-assertion` | Kotlin type system, `allWarningsAsErrors`, detekt `UnsafeCast`, `CastNullableToNonNullableType`, `CastToNullableType`, `DontDowncastCollectionTypes`, `HasPlatformType`, `NullCheckOnMutableProperty`, `NullableToStringCall` |
| `switch-exhaustiveness-check` | Kotlin exhaustive `when` plus detekt `ElseCaseInsteadOfExhaustiveWhen` |
| `no-empty-object-type` | Detekt `EmptyClassBlock` plus `cloudflare/NoEmptyInterface` (sealed marker interfaces stay legal because Kotlin makes them nominal sealed hierarchies) |
| `ban-ts-comment` | Detekt `ForbiddenAnnotation` forbids `@Suppress`, `@SuppressWarnings`, `@Ignore`, and `kotlin.test.Ignore`; detekt `ForbiddenComment` bans `@nocommit` |
| `typescript/consistent-type-imports`, `import/consistent-type-specifier-style` | Not applicable: Kotlin has no type-only import syntax |
| `typescript/unbound-method` | Not applicable: Kotlin method references require a bound receiver |
| `no-instanceof` | Not applicable: Kotlin `is` is a checked type test, not JavaScript `instanceof` |
| `no-wrapper-object-types`, `no-unsafe-function-type`, `no-misused-new` | Not applicable: Kotlin has no boxed-wrapper/function-type distinction in source |

### Coroutines, promises, and error handling

| Cloudflare rule | Kotlin enforcement |
| --- | --- |
| `no-floating-promises`, `no-misused-promises` | Detekt `GlobalCoroutineUsage`, `InjectDispatcher`, `RedundantSuspendModifier`, `SuspendFunSwallowedCancellation`, `SuspendFunWithCoroutineScopeReceiver`, `SuspendFunWithFlowReturnType`; Kotlin structured concurrency |
| `promise/no-return-in-finally`, `no-unsafe-finally`, `no-async-promise-executor`, `promise/no-new-statics`, `promise/no-multiple-resolved` | Detekt `ReturnFromFinally`, `ThrowingExceptionFromFinally`; coroutine single-return semantics make the rest not applicable |
| `return-await`, `use-unknown-in-catch-callback-variable` | Kotlin typed `catch` plus detekt `SwallowedException`, `RethrowCaughtException`, `TooGenericExceptionCaught`, `TooGenericExceptionThrown`, `ThrowingExceptionsWithoutMessageOrCause` |
| `no-throw-literal`, `typescript/only-throw-error`, `no-unsafe-unary-minus` | Kotlin compiler rejects throwing non-`Throwable` values and unsafe unary minus |
| `no-useless-catch` | Detekt `RethrowCaughtException`, `SwallowedException` |
| `no-unused-vars`, `prefer-const`, `no-var` | ktlint `no-unused-imports`, detekt `UnusedParameter`, `UnusedPrivateClass`, `UnusedPrivateMember`, `UnusedPrivateProperty`, `VarCouldBeVal`, `MayBeConst`, and Kotlin compiler warnings-as-errors |

### Imports, calls, and quality checks

| Cloudflare rule | Kotlin enforcement |
| --- | --- |
| `import/no-duplicates` | Custom detekt `cloudflare/NoDuplicateImports` |
| `import/no-namespace` | Detekt `WildcardImport` (no wildcard import exceptions) |
| `import/no-self-import`, `no-require-imports`, `no-import-assign` | Not applicable to Kotlin/JVM source imports |
| `no-eval`, `quality/no-reflect-apply`, `quality/no-reflect-get` | Detekt `ForbiddenImport` bans `java.lang.reflect.*`, `kotlin.reflect.*`, and `javax.script.*`; custom `cloudflare/NoReflection` catches fully qualified reflection calls |
| `quality/no-array-filter-map` | Custom detekt `cloudflare/NoFilterMapPipeline` |
| `quality/no-chained-type-assertions`, `quality/no-known-value-widening`, `quality/no-object-parameters`, `quality/no-widen-then-assert` | Disabled by Cloudflare itself; not enabled here |
| `quality/no-conditional-empty-object-spread`, `quality/no-reduce-accumulator-copy` | Not applicable: Kotlin has no object-spread or JavaScript array-copy APIs |
| `no-console` | Disabled by Cloudflare itself; not enabled here |
| `no-only-tests` | Detekt `ForbiddenAnnotation` forbids JUnit/kotlin.test `Ignore` |
| `no-warning-comments` (`@nocommit`) | Detekt `ForbiddenComment` |
| `unicorn/numeric-separators-style` | Detekt `UnderscoresInNumericLiterals` |
| `unicorn/prefer-set-has`, `prefer-optional-catch-binding`, `unicorn/catch-error-name` | Not directly portable; Kotlin collection types are explicit, catch bindings use `_`, and `SwallowedException` accepts `_` |

### Style and correctness

| Cloudflare rule | Kotlin enforcement |
| --- | --- |
| `curly` | Detekt `BracesOnIfStatements` (`always`) and `MandatoryBracesLoops` |
| `eqeqeq` | Kotlin `==` is structural equality; detekt `AvoidReferentialEquality`, `WrongEqualsTypeParameter`, `EqualsAlwaysReturnsTrueOrFalse`, `EqualsWithHashCodeExist`, `EqualsNullCall`, `NullableBooleanCheck` |
| `no-unreachable` | Kotlin compiler warnings-as-errors (detekt `UnreachableCode` is disabled because 1.23.8 misreports guard returns with Kotlin 2.4) |
| `no-empty`, `no-fallthrough`, `no-duplicate-case`, `no-dupe-else-if` | Detekt `empty-blocks` rules; Kotlin `when` has no fallthrough and the compiler rejects duplicate/illegal cases |
| `no-self-assign`, `no-self-compare`, `no-unused-expressions`, `no-useless-assignment`, `use-isnan`, `valid-typeof` | Kotlin compiler warnings-as-errors and detekt `UselessPostfixExpression`, `UnusedUnaryOperator`, `InvalidRange`, `UnnecessaryFilter` |
| `no-prototype-builtins`, `no-implied-eval`, `no-new-wrappers`, `no-undef`, `no-with`, `no-debugger`, `no-irregular-whitespace`, `no-loss-of-precision`, `no-control-regex`, `no-useless-escape`, `prefer-rest-params`, `prefer-spread`, `object-shorthand` | Not applicable to Kotlin/JVM source |
| `react/*`, `jsx-a11y/*` | Not applicable: this is a Compose Android app, not React DOM; Compose compiler and Android lint enforce Compose rules |
| `unicorn/prefer-string-*`, `prefer-array-*`, `prefer-number-properties`, `prefer-dom-*`, `prefer-import-meta-properties`, `prefer-node-protocol`, `prefer-structured-clone`, `prefer-top-level-await`, `prefer-string-raw`, `no-typeof-undefined`, `text-encoding-identifier-case` | Not applicable to Kotlin/JVM source |
| `@nkzw/require-use-effect-arguments`, `@nkzw/no-instanceof`, `@nkzw`/`oxc` JavaScript operator and array checks | Not applicable: Kotlin has no React hooks or JavaScript coercion/operator traps; equivalent typed checks are covered by the compiler and detekt rules above |

## Related checks

ktlint owns formatting and import style, so detekt `FunctionNaming`,
`UnusedImports`, `MagicNumber`, `MaxLineLength`, and `ReturnCount` are disabled
to avoid duplicate or contradictory findings. Complexity thresholds remain at
cyclomatic 15, cognitive 30, long method 150, and nested depth 5.
