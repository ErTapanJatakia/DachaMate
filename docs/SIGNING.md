# DachaMate Android release signing

**Application ID:** `com.dachamate.app`  
**Keystore filename:** `DachaMate-Release.jks`  
**Key alias:** `dachamate-release`  
**Certificate subject:** `CN=DachaMate Android Release, OU=Release, O=DachaMate, C=IN`

## Non-negotiable handling rules

- Generate a new keystore specifically for DachaMate.
- Keep the `.jks` file and both passwords outside Git and outside release artifacts.
- Keep at least two protected backups of the keystore and record its passwords in a password manager.
- Never regenerate or replace the keystore after the first public release. Every future update must use the same signing identity.
- The exported PEM certificate is public information and may be committed to `signing/` after its fingerprint is verified.

## Generate the key

On a trusted machine with the JDK `keytool` utility available, run:

```bash
keytool -genkeypair -v \
  -keystore DachaMate-Release.jks \
  -storetype JKS \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000 \
  -alias dachamate-release \
  -dname "CN=DachaMate Android Release, OU=Release, O=DachaMate, C=IN"
```

Allow `keytool` to prompt for the keystore and key passwords. Do not put passwords in shell history. Use unique, strong passwords for this app and save them in a password manager.

## Export and verify the public certificate

```bash
keytool -exportcert -rfc \
  -keystore DachaMate-Release.jks \
  -alias dachamate-release \
  -file release-certificate.pem

keytool -list -v \
  -keystore DachaMate-Release.jks \
  -alias dachamate-release
```

Record the SHA-256 certificate fingerprint in `signing/SIGNING-METADATA.md`. Keep the JKS outside Git.

## Configure GitHub Actions secrets

In the DachaMate repository, open **Settings → Secrets and variables → Actions → New repository secret** and create:

| Secret | Value |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | Base64 encoding of `DachaMate-Release.jks` |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | `dachamate-release` |
| `ANDROID_KEY_PASSWORD` | Private-key password |

Linux:

```bash
base64 -w 0 DachaMate-Release.jks
```

Windows PowerShell:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("DachaMate-Release.jks"))
```

Never paste the encoded keystore or passwords into an issue, pull request, chat, README, or source file.

## Build a signed release

After configuring all four secrets, open **Actions → Build Android APK → Run workflow**. The workflow decodes the keystore into the temporary runner directory, builds the APK, and removes the temporary key file when the job ends. Verify the APK certificate before submitting it to RuStore.

If the secrets are absent, the workflow can still produce an unsigned release APK. It is not suitable for RuStore submission.
