# DachaMate signing metadata

This file records non-secret identity metadata for the dedicated release key. The private keystore and passwords remain offline / in GitHub Actions secrets only.

- Application ID: `com.dachamate.app`
- Keystore filename (kept offline): `DachaMate-Android-App.jks`
- Key alias: `DachaMate-Android-App`
- Certificate subject: `CN=DachaMate Android Release, OU=DachaMate, O=DachaMate, L=Dombivli, ST=Maharashtra, C=IN, EMAILADDRESS=ertapanjatakia@yandex.com, UID=ETJ, STREET=Shiv Mandir Road, 2.5.4.17=421201, DC=com, DC=dachamate, DC=app, SERIALNUMBER=DM-A-ETJ`
- Public-key algorithm: RSA 3072
- Signature algorithm: SHA256withRSA
- Certificate validity: 10,000 days
- Created / owner-verified: 5 December 2026
- Certificate SHA-256 fingerprint: Verified by CI #31 against the release APK; exact digest has not yet been transcribed into this metadata file.

**Never record passwords, Base64 keystore data, or private-key material here. Do not regenerate or replace this signing identity.**
