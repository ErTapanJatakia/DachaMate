# DachaMate repository bootstrap

Repository: `ErTapanJatakia/DachaMate`  
Application ID: `com.dachamate.app`

The GitHub repository has been created. Project source is being committed to its `main` branch in staged commits.

## Build

1. Open **Actions → Build Android APK**.
2. Select **Run workflow** and confirm the `main` branch.
3. Wait for the workflow to finish.
4. Download the `DachaMate-Android-<run number>` artifact.
5. Treat the release APK as unsigned until the dedicated keystore secrets are configured and APK signature verification succeeds.

## Signing

Follow [SIGNING.md](SIGNING.md) to generate the DachaMate-only JKS, export its public X.509 certificate, save protected backups, and configure the four Actions secrets.

## GitVerse

After the GitHub source and build are verified, mirror this repository to GitVerse using the account's established mirror process. Preserve the GitHub repository as the primary source until both mirrors are confirmed consistent.
