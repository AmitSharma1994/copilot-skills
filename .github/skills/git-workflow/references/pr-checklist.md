# Pull Request Checklist

## Before You Open the PR

### Code Quality
- [ ] Code compiles and runs without errors
- [ ] All existing tests pass (`npm test` / `pytest` / etc.)
- [ ] New functionality has test coverage
- [ ] No hardcoded secrets, tokens, or passwords
- [ ] No leftover `console.log`, `print`, or debug statements
- [ ] No commented-out blocks of old code

### Git History
- [ ] Branch name follows convention (`feat/`, `fix/`, `chore/`, etc.)
- [ ] Commits follow Conventional Commits format
- [ ] WIP commits are squashed into logical units
- [ ] Branch is rebased on the latest `main`

### PR Description
- [ ] Title clearly summarizes the change
- [ ] Body explains *why* the change was made
- [ ] Screenshots/recordings added for UI changes
- [ ] Related issue linked (`Closes #42`)
- [ ] Breaking changes clearly noted

### Reviewer Courtesy
- [ ] PR is reasonably sized (< 400 lines changed where possible)
- [ ] Self-review done — read your own diff before requesting review
- [ ] Added reviewers and/or a team label
