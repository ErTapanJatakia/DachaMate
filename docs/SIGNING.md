# DachaMate Android release signing

**Application ID:** `com.dachamate.app`  
**Keystore filename (kept offline):** `DachaMate-Android-App.jks`  
**Key alias:** `DachaMate-Android-App`  
**Certificate subject:** `CN=DachaMate Android Release, OU=DachaMate, O=DachaMate, L=Dombivli, ST=Maharashtra, C=IN, EMAILADDRESS=ertapanjatakia@yandex.com, UID=ETJ, STREET=Shiv Mandir Road, 2.5.4.17=421201, DC=com, DC=dachamate, DC=app, SERIALNUMBER=DM-A-ETJ`  
**Key:** RSA 3072; signature algorithm SHA256withRSA; validity 10,000 days.

## Existing release identity

The dedicated DachaMate keystore has already been generated and verified by its owner. Do not generate a replacement key, change the alias, or use a different keystore for updates. Keep the JKS file and both passwords outside Git and outside release artifacts. Maintain protected backups and store passwords in a password manager.

The exported PEM certificate is public information and may be stored in `signing/` after its SHA-256 fingerprint has been independently recorded and checked. Never commit the private keystore, private-key material, passwords, or Base64-encoded keystore.

## GitHub Actions secrets

The repository's **Settings → Secrets and variables → Actions** contains these four repository secrets (configured by the owner):

| Secret | Required value |
|---|---|
| `ANDROID_KEYSTORE_BASE64` | Base64 encoding of the offline `DachaMate-Android-App.jks` |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | `DachaMate-Android-App` |
| `ANDROID_KEY_PASSWORD` | Private-key password |

Linux encoding command, to be run only on a trusted machine:

```bash
base64 -w 0 DachaMate-Android-App.jks
```

Windows PowerShell:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("DachaMate-Android-App.jks"))
```

Never paste the encoded keystore or passwords into an issue, pull request, chat, README, or source file.

## Signed release verification

The **Build Android APK** workflow decodes the keystore into a temporary runner directory, assembles the release APK, verifies its APK signature with `apksigner`, and compares the APK signer's SHA-256 certificate digest with the certificate exported from the configured keystore. It removes the temporary key file at job completion.

**Verified milestone:** CI #31 ([run 47519333143](https://github.com/ErTapanJatakia/DachaMate/actions/runs/47519333143)) completed successfully on 5 December 2026. The workflow reported that the release APK signature was valid and that its certificate matched the configured keystore certificate. Artifact: `DachaMate-Android-31`.

A successful unsigned build is not suitable for RuStore submission. Do not submit an artifact unless the signed-certificate verification step has passed.
