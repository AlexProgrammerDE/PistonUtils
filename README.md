# PistonUtils
Helper classes for my projects

## Checking release versions

Use `SemanticVersion.tryParse(tag)` for an untrusted tag. The result is empty
when the tag is unsupported. `fromString` throws `IllegalArgumentException`
for the same input. `GitHubUpdateChecker.getVersion` reports a missing or
unsupported release tag, or an invalid response, as an `IOException`.

Versions use dot-separated nonnegative integers. Each part must fit in a Java
`int`. Short versions gain trailing zeros, so `v1.2` compares equal to
`1.2.0`. The parser also accepts the `release-` prefix, the local `-SNAPSHOT`
suffix and build metadata such as `+build.42`. These do not affect ordering.
Other prerelease labels such as `-rc.1` are unsupported.

## Contributing and support

Read [the contribution guide](CONTRIBUTING.md) for development and review.
Use [the support guide](SUPPORT.md) for questions and issue routing.
