# Conventional Commits — Quick Reference

## Format

```
<type>(<scope>): <summary>

[body]

[footer]
```

## Types

| Type       | When to use                                      |
|------------|--------------------------------------------------|
| `feat`     | A new feature                                    |
| `fix`      | A bug fix                                        |
| `docs`     | Documentation changes only                      |
| `style`    | Formatting (no logic change)                     |
| `refactor` | Code restructure without feature/fix             |
| `test`     | Adding or fixing tests                           |
| `chore`    | Build process, tooling, dependencies             |
| `perf`     | Performance improvement                          |
| `ci`       | CI/CD configuration changes                     |

## Breaking Changes

Add `!` after the type, and a `BREAKING CHANGE:` footer:

```
feat(api)!: rename /users endpoint to /accounts

BREAKING CHANGE: clients must update all calls from /users to /accounts
```

## Real Examples

```
feat(auth): add OAuth2 Google login
fix(payment): handle expired card gracefully
chore(deps): upgrade axios to 1.7.2
test(cart): add unit tests for discount logic
docs(api): document rate limiting headers
```
