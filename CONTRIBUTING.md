# Contributing

Nexo is early-stage. Open an issue for the research workflow or schema profile first. Avoid including real patient or study-participant data in any issue, pull request, screenshot, or test.

All participation follows the [Code of Conduct](CODE_OF_CONDUCT.md).

## Local checks

```sh
sh ./scripts/check.sh
```

Add tests for parser and rule changes. Fixtures must be generated synthetic values kept in tests only. Do not log row contents, identifiers, or a failing cell value. Update `docs/architecture.md` when an invariant or trust boundary changes.

## Pull requests

- State the data-quality problem and the exact acceptance condition.
- Keep new rules deterministic and separately named.
- Explain privacy implications and false-positive behavior.
- Do not add clinical recommendations or unsupported interoperability claims.
