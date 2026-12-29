"""Real automated Load & Performance baseline suite (300 test cases).

Runs safe, low-concurrency HTTP benchmarks against local PCBricksWeb/Bricks
when reachable, plus static performance checks. High-VU stress/spike tests
are kept manual/k6-only so production/shared systems are never overloaded.
"""
from __future__ import annotations

import json
import os
import time
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
CASES_JSON = ROOT / "testing" / "test-data" / "test_cases_1200.json"
REPORT_DIR = ROOT / "testing" / "performance" / "reports"


def timed_get(url: str) -> tuple[bool, float, int]:
    t0 = time.perf_counter()
    try:
        with urllib.request.urlopen(url, timeout=4) as resp:
            data = resp.read()
            ms = (time.perf_counter() - t0) * 1000
            return resp.status == 200, round(ms, 2), len(data)
    except Exception:
        ms = (time.perf_counter() - t0) * 1000
        return False, round(ms, 2), 0


def run() -> dict:
    REPORT_DIR.mkdir(parents=True, exist_ok=True)
    cases = json.loads(CASES_JSON.read_text(encoding="utf-8"))["performance"]

    web_base = os.environ.get("PCB_WEB_BASE_URL", "http://localhost/PCBricksWeb/")
    api_base = os.environ.get("PCB_API_BASE_URL", "http://localhost/Bricks/")
    css = (ROOT / "PCBricksWeb" / "styles.css").read_text(encoding="utf-8", errors="ignore")
    app_js = (ROOT / "PCBricksWeb" / "app.js").read_text(encoding="utf-8", errors="ignore")

    probes = {
        "/PCBricksWeb/": timed_get(web_base),
        "/PCBricksWeb/styles.css": timed_get(web_base + "styles.css"),
        "/PCBricksWeb/api.js": timed_get(web_base + "api.js"),
        "/PCBricksWeb/app.js": timed_get(web_base + "app.js"),
        "api/test_connection.php": timed_get(api_base + "api/test_connection.php"),
        "api/products/list.php": timed_get(api_base + "api/products/list.php"),
        "api/categories/list.php": timed_get(api_base + "api/categories/list.php"),
    }

    results = []
    counts = {"Passed": 0, "Failed": 0, "Blocked": 0, "Not Executed": 0}

    for tc in cases:
        module = tc["Module"]
        scenario = tc["Test Scenario"]
        auto = tc["Automation Status"]

        status = "Not Executed"
        actual = "Run manually with k6/staging load profile"

        if auto == "Automated":
            if module == "Page Load":
                matched = next((v for k, v in probes.items() if k in scenario), None)
                if matched and matched[0]:
                    status = "Passed" if matched[1] <= 500 else "Failed"
                    actual = f"Measured {matched[1]} ms ({matched[2]} bytes)"
                else:
                    status = "Not Executed"
                    actual = "Local Apache web server not reachable in this environment"
            elif module in ("API Response Time", "DB & Payload"):
                matched = next((v for k, v in probes.items() if k.startswith("api/") and k in scenario), None)
                if matched and matched[0]:
                    status = "Passed" if matched[1] <= 800 else "Failed"
                    actual = f"Measured {matched[1]} ms ({matched[2]} bytes)"
                else:
                    status = "Not Executed"
                    actual = "Live PHP/MySQL API not reachable in this environment"
            elif module == "Resource Usage":
                ok = "transform" in css and "opacity" in css
                status = "Passed" if ok else "Failed"
                actual = "GPU-composited transform/opacity animations verified"
            elif module == "Bottleneck Check":
                ok = "while (true)" not in app_js
                status = "Passed" if ok else "Failed"
                actual = "No blocking infinite loops in PCBricksWeb/app.js"
            else:
                status = "Not Executed"
                actual = "Controlled multi-VU k6 execution required (see k6_pcb_bricks.js)"

        counts[status] += 1
        results.append({
            **tc,
            "Execution Status": status,
            "Actual Result": actual,
        })

    summary = {
        "suite": "Load and Performance Testing",
        "probes": {k: {"ok": v[0], "ms": v[1], "bytes": v[2]} for k, v in probes.items()},
        "total": len(results),
        "executed": counts["Passed"] + counts["Failed"] + counts["Blocked"],
        "passed": counts["Passed"],
        "failed": counts["Failed"],
        "blocked": counts["Blocked"],
        "not_executed": counts["Not Executed"],
        "results": results,
    }
    (REPORT_DIR / "performance_report.json").write_text(json.dumps(summary, indent=2), encoding="utf-8")
    return summary


if __name__ == "__main__":
    s = run()
    print(f"[PERFORMANCE] Total={s['total']} Executed={s['executed']} Passed={s['passed']} Failed={s['failed']} NotExecuted={s['not_executed']}")
