# Screenshots

This directory contains screenshots showcasing the Aero app's user interface and key features.

## Adding Screenshots

When adding screenshots to this directory, please follow these guidelines:

### Naming Convention

Use descriptive, kebab-case filenames:
```
01-login-screen.png
02-flight-search.png
03-passport-ocr.png
04-seat-selection.png
05-boarding-pass.png
```

### Recommended Screenshots

Include screenshots that demonstrate:

1. **Authentication Flow**
   - `01-login-screen.png` - Login interface
   - `02-register-screen.png` - Registration form
   - `03-biometric-prompt.png` - Biometric authentication

2. **Flight Management**
   - `04-flight-search.png` - Booking reference lookup
   - `05-trip-list.png` - User's trips list
   - `06-trip-details.png` - Flight information

3. **Check-in Workflow**
   - `07-passport-scan.png` - OCR scanning interface
   - `08-passenger-info.png` - Identity verification
   - `09-seat-selection.png` - Interactive seat map
   - `10-extras-screen.png` - Baggage and assistance

4. **Boarding Pass**
   - `11-boarding-pass.png` - Digital boarding pass
   - `12-qr-code.png` - QR code display
   - `13-pdf-export.png` - PDF sharing options

5. **Additional Features**
   - `14-notifications.png` - Push notification example
   - `15-offline-mode.png` - Offline functionality
   - `16-dark-mode.png` - Dark theme (if applicable)

### Image Specifications

- **Format**: PNG (preferred) or JPG
- **Resolution**: 1080x2400 (portrait) or actual device resolution
- **Size**: Optimize for web (< 500KB per image)
- **Device**: Preferably Pixel or common Android device
- **Clean screenshots**: Remove personal data, use demo accounts

### Capturing Screenshots

#### On Device/Emulator
- Press `Power + Volume Down` simultaneously
- Or use Android Studio's screenshot tool

#### Using ADB
```bash
adb shell screencap -p /sdcard/screenshot.png
adb pull /sdcard/screenshot.png
```

#### Using Android Studio
1. Run the app on emulator/device
2. Click camera icon in the device toolbar
3. Save to `screenshots/` directory

### Editing Guidelines

If editing screenshots:
- Blur or remove sensitive information
- Add annotations if helpful (arrows, highlights)
- Maintain consistent status bar appearance
- Use demo user accounts (e.g., "John Doe", "demo@example.com")

## Updating README.md

After adding screenshots, update the main `README.md` to include them:

```markdown
## 🖼️ Screenshots

<p align="center">
  <img src="screenshots/01-login-screen.png" width="250" alt="Login Screen"/>
  <img src="screenshots/04-flight-search.png" width="250" alt="Flight Search"/>
  <img src="screenshots/09-seat-selection.png" width="250" alt="Seat Selection"/>
</p>
```

## Current Screenshots

> Add descriptions here as screenshots are added

- `[Empty - awaiting screenshots]`

---

**Note**: Screenshots are optional but highly recommended for portfolio projects to showcase the app's user interface and functionality to recruiters and potential employers.
