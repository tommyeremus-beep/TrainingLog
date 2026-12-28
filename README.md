# Training Log

The browser and Android app share docs/index.html recovered from Training Log 1.2. The Android wrapper was rebuilt for this repository. Entries live locally. Use Log → Transfer history to move data. CSV is for analysis.

## Browser
Serve docs locally with `python3 -m http.server 8000 -d docs`. For GitHub Pages select main and /docs in Settings → Pages if available. Verify the intended audience before enabling hosting.

## Android
Pushes to main run the Android workflow. Without signing secrets it checks compilation only. To enable releases create a dedicated signing key on a trusted machine and keep a secure backup of both key and password. With JDK and GitHub CLI installed, run in the cloned repository using Bash.

```bash
keytool -genkeypair -keystore ~/training.p12 -storetype PKCS12 -alias training -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=Training Log"
base64 < ~/training.p12 | tr -d '\n' | gh secret set KEYSTORE_B64
read -rsp 'Keystore password ' pw
printf %s "$pw" | gh secret set KEYSTORE_PASSWORD
unset pw
gh workflow run android.yml
```

Never commit the key or password. Protect main and review workflow changes. The GitHub build installs alongside 1.2 because its original signing key is unavailable. Keep the new key for subsequent updates.
