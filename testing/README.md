# PCB Bricks — Complete Software Testing Framework

Isolated, production-quality testing, security, performance, and CI reporting framework for **Padmavathi Cement Bricks (PCB Bricks)**.

## Architecture Detected
- **Mobile App:** Native Android (Kotlin, Jetpack Compose, Material 3, Navigation Compose, Retrofit/OkHttp, Coil, Google Play Billing, `minSdk 24` / `targetSdk 35`)
- **Website:** `PCBricksWeb/` (HTML5, Tailwind CSS, ES/Vanilla JS, Chart.js, Lucide Icons)
- **Backend API:** PHP 8 + MySQL (`C:\xampp\htdocs\Bricks\`, separate Git repo `Bricks.git`)

## Structure
```
testing/
├── mobile/tests/run_mobile_tests.py
├── website/tests/run_website_tests.py
├── security/scanners/run_security_tests.py
├── performance/scripts/
│   ├── run_performance_tests.py
│   └── k6_pcb_bricks.js
├── test-data/generate_test_suite.py
├── test-cases/Complete_Software_Testing_Suite.xlsx   (1,200 unique cases)
├── documentation/KNOWN_DEFECTS.md
├── reports/                                          (JSON, HTML, JUnit XML, CSV, MD)
└── run_master_suite.py
```

## Quick Start
```bash
pip install -r testing/requirements.txt
python testing/test-data/generate_test_suite.py
python testing/run_master_suite.py
```

## Optional k6 Load Testing (Local / Staging Only)
```bash
k6 run testing/performance/scripts/k6_pcb_bricks.js
```

## GitHub Actions Workflows
- `.github/workflows/master-test-report.yml` — Runs all 1,200 checks, publishes the **PCB Bricks — Master Test Report** job summary, and uploads Excel + HTML/JSON/JUnit artifacts.
- `.github/workflows/mobile-testing.yml` — Mobile Android verification suite.
- `.github/workflows/website-testing.yml` — `PCBricksWeb` verification suite.
- `.github/workflows/security-testing.yml` — Safe OWASP security baseline (manual trigger).
- `.github/workflows/performance-testing.yml` — Controlled performance baseline (manual trigger).

## Known Limitations
- Device/emulator UI tests (Appium/Espresso) require a physical Android device or emulator.
- Active OWASP ZAP scans and high-VU k6 stress/spike profiles should only run against local or isolated staging environments.
- Unexecuted manual/staging checks are honestly reported as `Not Executed` or `Blocked`.
