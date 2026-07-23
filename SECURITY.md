# Security Policy

## Supported Versions

| Version | Supported          |
| ------- | ------------------ |
| 1.0.x   | :white_check_mark: |

## Reporting a Vulnerability

If you discover a security vulnerability in Aero, please report it responsibly:

### How to Report

1. **Do NOT** open a public issue for security vulnerabilities
2. Send details to: [your-email@example.com] (or create a private security advisory on GitHub)
3. Include:
   - Description of the vulnerability
   - Steps to reproduce
   - Potential impact
   - Suggested fix (if any)

### What to Expect

- **Response time**: Within 48 hours
- **Investigation**: We'll investigate and confirm the issue
- **Fix timeline**: Critical issues will be addressed within 7 days
- **Credit**: You'll be credited in the release notes (if desired)

## Security Best Practices

### For Users

1. **Keep the app updated** to get latest security patches
2. **Enable biometric authentication** for added security
3. **Don't share** your login credentials
4. **Review permissions** before installing
5. **Use secure networks** when checking in

### For Developers

1. **Never commit secrets** to the repository
2. **Use environment variables** for sensitive configuration
3. **Review dependencies** regularly for vulnerabilities
4. **Enable ProGuard/R8** in release builds
5. **Validate all inputs** from users and APIs

## Known Security Considerations

### ⚠️ Configuration Files

The following files contain sensitive information and must **NEVER** be committed:

- `app/google-services.json` - Firebase configuration
- `*.keystore` / `*.jks` - Signing keys
- `local.properties` - Local secrets

**Templates are provided**:
- `app/google-services.json.example` - Use this as a template

### 🔒 Implemented Security Features

- ✅ **JWT Authentication**: Secure token-based authentication
- ✅ **Automatic Token Refresh**: Transparent session management
- ✅ **HTTPS Only**: All network traffic encrypted
- ✅ **Biometric Support**: Fingerprint/Face authentication
- ✅ **Encrypted Storage**: Tokens stored in DataStore
- ✅ **ProGuard/R8**: Code obfuscation in release builds
- ✅ **Certificate Pinning**: (Consider implementing for production)

### 🔐 Data Storage

| Data Type | Storage Method | Encryption |
|-----------|---------------|------------|
| Auth Tokens | DataStore | ✅ Yes |
| User Profile | DataStore | ✅ Yes |
| Trip Data | Room Database | ⚠️ Not by default |
| Boarding Passes | Local Files | ❌ No |

**Recommendations**:
- For production, consider encrypting Room database using SQLCipher
- Implement certificate pinning for API communication
- Add jailbreak/root detection

### 🌐 Network Security

**Implemented**:
- HTTPS-only communication
- Token-based authentication
- Automatic token refresh
- Request/response interceptors

**To Consider for Production**:
- Certificate pinning
- API rate limiting
- Request signing
- Additional security headers

### 📱 Android Security

**Permissions Used**:
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

All permissions are justified and required for core functionality.

**Additional Measures**:
- No external storage access
- No location tracking
- No contact list access
- Minimal permissions required

## Security Checklist for Public Release

Before publishing to GitHub:

- [ ] Remove `google-services.json` from repository
- [ ] Remove any API keys or secrets
- [ ] Remove keystore files
- [ ] Update `GOOGLE_WEB_CLIENT_ID` to placeholder
- [ ] Update backend URL to placeholder or demo server
- [ ] Review git history for accidentally committed secrets
- [ ] Add `.gitignore` entries for sensitive files
- [ ] Document configuration in SETUP.md
- [ ] Provide `.example` templates for config files
- [ ] Add this SECURITY.md file

## Third-Party Dependencies

We regularly review dependencies for security vulnerabilities:

```bash
# Check for outdated/vulnerable dependencies
./gradlew dependencyUpdates
```

**Key Dependencies**:
- Retrofit - REST API client
- OkHttp - HTTP client
- Room - Local database
- Hilt - Dependency injection
- Firebase - Cloud messaging
- ML Kit - OCR functionality
- ZXing - QR code generation

## Compliance

This is an educational/portfolio project. For production use:

- **GDPR**: Implement data protection measures
- **PCI DSS**: Not applicable (no payment processing)
- **COPPA**: Not applicable (18+ users only)
- **Accessibility**: WCAG compliance recommended

## Security Updates

Security updates are published in:
- GitHub Releases
- CHANGELOG.md
- Security advisories (for critical issues)

Subscribe to releases to stay informed about security patches.

## Disclaimer

This application is provided as-is for educational and portfolio purposes. While security best practices are followed, no warranty is provided. Users should review and enhance security measures before production deployment.

## Additional Resources

- [OWASP Mobile Security](https://owasp.org/www-project-mobile-security/)
- [Android Security Best Practices](https://developer.android.com/topic/security/best-practices)
- [Kotlin Security Guidelines](https://kotlinlang.org/docs/security.html)

---

Last updated: July 2026
