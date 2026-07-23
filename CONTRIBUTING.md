# Contributing to Aero

Thank you for your interest in contributing to Aero! This document provides guidelines for contributing to the project.

## 📋 Table of Contents

- [Code of Conduct](#code-of-conduct)
- [Getting Started](#getting-started)
- [Development Workflow](#development-workflow)
- [Coding Standards](#coding-standards)
- [Commit Guidelines](#commit-guidelines)
- [Pull Request Process](#pull-request-process)

## Code of Conduct

This project adheres to a code of conduct that encourages:
- Respectful and inclusive language
- Constructive feedback
- Focus on what's best for the community
- Showing empathy towards others

## Getting Started

1. **Fork the repository**
   ```bash
   git clone https://github.com/YOUR_USERNAME/aero-airline-checkin.git
   cd aero-airline-checkin
   ```

2. **Set up development environment**
   - Follow [docs/SETUP.md](docs/SETUP.md) for initial setup
   - Ensure all tests pass: `./gradlew test`

3. **Create a feature branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

## Development Workflow

### Before Making Changes

1. Ensure you're on the latest main branch:
   ```bash
   git checkout main
   git pull origin main
   ```

2. Create a new branch:
   ```bash
   git checkout -b feature/descriptive-name
   ```

### While Developing

1. **Write tests** for new functionality
2. **Update documentation** if APIs or behavior changes
3. **Follow coding standards** (see below)
4. **Test thoroughly** on multiple screen sizes
5. **Check accessibility** compliance

### Testing

Run tests before committing:

```bash
# Unit tests
./gradlew test

# Instrumented tests (requires emulator/device)
./gradlew connectedAndroidTest

# Lint checks
./gradlew lint
```

## Coding Standards

### Kotlin Style

Follow [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html):

- Use 4 spaces for indentation
- Maximum line length: 120 characters
- Use meaningful variable names
- Prefer `val` over `var`
- Use Elvis operator `?:` for null safety

**Example**:
```kotlin
// ✅ Good
fun getUserDisplayName(user: User?): String {
    return user?.name ?: "Guest"
}

// ❌ Bad
fun getname(u: User?): String {
    if (u != null) {
        return u.name
    } else {
        return "Guest"
    }
}
```

### Compose Guidelines

- Extract reusable components
- Use `remember` for state that shouldn't recompose
- Prefer `LazyColumn` over `Column` for lists
- Use preview annotations for development

**Example**:
```kotlin
@Composable
fun UserCard(
    user: User,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Text(text = user.name)
    }
}

@Preview
@Composable
private fun UserCardPreview() {
    UserCard(user = User(name = "John Doe"))
}
```

### Architecture Guidelines

- Follow the existing module structure
- Use repository pattern for data access
- Implement ViewModels for UI state
- Use Hilt for dependency injection
- Keep business logic out of UI layer

**ViewModel Pattern**:
```kotlin
@HiltViewModel
class FeatureViewModel @Inject constructor(
    private val repository: FeatureRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<UiState<Data>>(UiState.Idle)
    val uiState: StateFlow<UiState<Data>> = _uiState.asStateFlow()
    
    fun loadData() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val data = repository.getData()
                _uiState.value = UiState.Success(data)
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}
```

### Documentation

- Add KDoc comments for public APIs
- Document complex logic
- Update README for user-facing changes
- Update ARCHITECTURE.md for structural changes

**Example**:
```kotlin
/**
 * Parses the Machine Readable Zone (MRZ) from a passport.
 *
 * @param mrzText Raw text extracted from OCR
 * @return [PassportData] containing parsed information
 * @throws IllegalArgumentException if MRZ format is invalid
 */
fun parseMrz(mrzText: String): PassportData {
    // Implementation
}
```

## Commit Guidelines

### Commit Message Format

```
type(scope): brief description

Detailed explanation of what changed and why.

Fixes #123
```

### Types

- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code formatting (no logic change)
- `refactor`: Code restructuring
- `test`: Adding/updating tests
- `chore`: Build/tooling changes

### Examples

```bash
feat(auth): add biometric authentication support

Implemented fingerprint and face recognition using BiometricPrompt API.
Added toggle in user settings to enable/disable biometric login.

Fixes #42
```

```bash
fix(checkin): resolve crash on seat selection

Fixed NullPointerException when selecting unavailable seat.
Added null check and user feedback for invalid selections.

Fixes #87
```

## Pull Request Process

### Before Submitting

1. ✅ All tests pass
2. ✅ Code follows style guidelines
3. ✅ No lint warnings
4. ✅ Documentation updated
5. ✅ Commits are clean and descriptive

### PR Template

```markdown
## Description
Brief description of changes

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update

## Testing
Describe how you tested these changes

## Screenshots (if applicable)
Add screenshots for UI changes

## Checklist
- [ ] Code follows project style
- [ ] Tests added/updated
- [ ] Documentation updated
- [ ] No new warnings
```

### Review Process

1. Submit PR to `main` branch
2. Wait for CI checks to pass
3. Address review comments
4. Maintainer will merge when approved

## Module-Specific Guidelines

### `:app` Module
- Don't add business logic here
- Keep navigation centralized
- Coordinate between feature modules

### `:core` Module
- Only shared utilities
- No feature-specific code
- Maintain backward compatibility

### Feature Modules (`:auth`, `:flight`, etc.)
- Keep module self-contained
- Minimize dependencies on other features
- Use `:core` for shared functionality

## Questions?

- Open an issue for bugs or feature requests
- Start a discussion for questions or ideas
- Check existing issues before creating new ones

---

Thank you for contributing to Aero! 🚀
