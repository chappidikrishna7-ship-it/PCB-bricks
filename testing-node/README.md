# PCB Bricks — Node.js E2E Testing Framework (1,600 Test Cases)

Complete Node.js E2E automation framework pairing:
- **Appium 2 (UiAutomator2)** configuration for the Android app (`com.example.pcbbricks`)
- **Selenium WebDriver (Headless Chrome)** for `PCBricksWeb`
- **Security & Vulnerability checks** (OWASP baseline, secrets, XSS, auth & mobile flags)
- **Load & Performance checks** (response-time benchmarks + UX rules)
- **Excel export (`exceljs`)** generating `PCB_Bricks_1600_E2E_Suite.xlsx` (**400 × 4 = 1,600 unique test cases**)

## Run Locally
```bash
cd testing-node
npm install
npm run test:all
```

### Optional Live Runs
- **Selenium Live Chrome:** `npm run selenium:smoke` (with `PCBricksWeb` running on `http://localhost/PCBricksWeb/`)
- **Appium Android Device:** Start Appium (`appium`), plug in your Android device (`adb devices`), set `ANDROID_UDID`, and run with `config/appium.config.js`.

## GitHub Actions (Virtual CI)
Workflow: `.github/workflows/node-e2e-1600.yml`
- Runs automatically on `push`, `pull_request`, and manual `workflow_dispatch`.
- Starts a local static HTTP server for `PCBricksWeb`, runs all **1,600 Node.js checks** with **Headless Chrome Selenium**, posts the **PCB Bricks — Master Test Report** summary table, and uploads `PCB_Bricks_1600_E2E_Suite.xlsx` + HTML/JSON/CSV reports as downloadable artifacts.
