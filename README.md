# Neilson Care Wales 1.0.0
Standalone Wales childminder compliance records app. Nothing to do with Sentinel.
Package: dev.neilsoncare.wales | Android 8.0+ (minSdk 26) | No INTERNET permission; records stay on device.
Features: PIN lock, setting details, child records (Schedule 3 fields), specific parental consents with photo blocking, attendance register with authorised-collector warning, daily diary, accidents/medication/safeguarding/complaints log, compliance checklist (NMS 5/6/18/20, phone/camera/AI/data protection/Active Offer/SASS/Quality of Care), parent daily summary share, CIW inspection export, audit log, Welsh main headings toggle.
Limits: supports compliance, does not guarantee CIW compliance, not legal advice. No cloud sync, parent accounts, payments, photo storage or council portal in v1. Childminder remains data controller (DPIA, ICO, retention 3 years, paper backup).
Build: manual aapt2/javac/d8/zipalign/apksigner (see build commands in chat history). Signing key: neilson-care.keystore (keep private; needed for updates).
