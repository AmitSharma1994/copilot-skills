# .gitignore Templates

## Node.js / JavaScript

```gitignore
node_modules/
dist/
build/
.env
.env.local
.env.*.local
npm-debug.log*
yarn-debug.log*
yarn-error.log*
.DS_Store
*.log
coverage/
.cache/
```

## Python

```gitignore
__pycache__/
*.py[cod]
*.egg-info/
dist/
build/
.env
.venv/
venv/
env/
*.log
.pytest_cache/
.mypy_cache/
htmlcov/
.coverage
```

## Java / Maven

```gitignore
target/
*.class
*.jar
*.war
*.ear
.classpath
.project
.settings/
.idea/
*.iml
```

## Generic (all projects)

```gitignore
# OS
.DS_Store
Thumbs.db

# Editor
.vscode/
.idea/
*.swp
*.swo

# Secrets
.env
*.pem
*.key
secrets.json
```

## How to Apply

```bash
# Generate via gitignore.io (example for Node + macOS)
curl -sL https://www.toptal.com/developers/gitignore/api/node,macos > .gitignore
```
