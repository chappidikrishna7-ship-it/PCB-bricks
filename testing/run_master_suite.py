"""Master Test Suite Orchestrator for PCB Bricks (Padmavathi Cement Bricks).

Runs all 4 suites (1,200 unique test cases):
  - Mobile Application Testing (300)
  - Website Testing (300)
  - Security Testing (300)
  - Load and Performance Testing (300)

Exports:
  - testing/reports/master_report.json
  - testing/reports/master_report.html
  - testing/reports/junit_results.xml
  - testing/reports/results_summary.csv
  - GitHub Actions Job Summary ($GITHUB_STEP_SUMMARY) matching the master report layout
"""
from __future__ import annotations

import csv
import importlib.util
import json
import os
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
REPORTS = ROOT / "testing" / "reports"


def load_module(name: str, path: Path):
    spec = importlib.util.spec_from_file_location(name, path)
    mod = importlib.util.module_from_spec(spec)
    assert spec and spec.loader
    spec.loader.exec_module(mod)
    return mod


def write_junit(summaries: list[dict], out_path: Path):
    root = ET.Element("testsuites")
    for s in summaries:
        ts = ET.SubElement(
            root,
            "testsuite",
            name=s["suite"],
            tests=str(s["total"]),
            failures=str(s["failed"]),
            skipped=str(s["not_executed"] + s["blocked"]),
        )
        for r in s["results"]:
            tc = ET.SubElement(ts, "testcase", classname=r["Module"], name=f'{r["Test Case ID"]} {r["Test Scenario"]}')
            if r["Execution Status"] == "Failed":
                fail = ET.SubElement(tc, "failure", message=r["Actual Result"])
                fail.text = r["Actual Result"]
            elif r["Execution Status"] in ("Not Executed", "Blocked"):
                ET.SubElement(tc, "skipped", message=r["Actual Result"])
    ET.ElementTree(root).write(out_path, encoding="utf-8", xml_declaration=True)


def write_html(master: dict, out_path: Path):
    rows_html = "\n".join(
        f"<tr><td>{s['suite']}</td><td>{s['total']}</td><td>{s['executed']}</td>"
        f"<td style='color:#22c55e;font-weight:600'>{s['passed']}</td>"
        f"<td style='color:#ef4444;font-weight:600'>{s['failed']}</td>"
        f"<td style='color:#f59e0b'>{s['blocked']}</td>"
        f"<td>{s['not_executed']}</td></tr>"
        for s in master["suites"]
    )
    html = f"""<!doctype html>
<html lang="en"><head><meta charset="utf-8"><title>PCB Bricks — Master Test Report</title>
<style>
  body{{background:#09090b;color:#f4f4f5;font-family:Inter,system-ui,sans-serif;padding:32px;max-width:980px;margin:auto}}
  h1{{color:#ffc107;margin-bottom:4px}} h2{{color:#f4f4f5;margin-top:28px}}
  table{{width:100%;border-collapse:collapse;margin-top:12px;background:#141518;border-radius:10px;overflow:hidden}}
  th,td{{padding:12px 14px;border-bottom:1px solid #27272a;text-align:left;font-size:14px}}
  th{{background:#18181b;color:#ffc107}}
  .meta{{color:#9ca3af;font-size:13px}}
</style></head><body>
  <h1>PCB Bricks — Master Test Report</h1>
  <p class="meta">Padmavathi Cement Bricks • Duration: {master['duration_seconds']}s • Pass Rate (Executed): {master['pass_rate']}%</p>
  <h2>Overall Metrics</h2>
  <table>
    <tr><th>Metric</th><th>Value</th></tr>
    <tr><td>Total Unique Designed</td><td>{master['total']}</td></tr>
    <tr><td>Executed</td><td>{master['executed']}</td></tr>
    <tr><td>Passed</td><td>{master['passed']}</td></tr>
    <tr><td>Failed</td><td>{master['failed']}</td></tr>
    <tr><td>Blocked</td><td>{master['blocked']}</td></tr>
    <tr><td>Not Executed</td><td>{master['not_executed']}</td></tr>
    <tr><td>Pass Rate (Executed)</td><td>{master['pass_rate']}%</td></tr>
  </table>
  <h2>Suite Breakdown</h2>
  <table>
    <tr><th>Suite</th><th>Total</th><th>Executed</th><th>Passed</th><th>Failed</th><th>Blocked</th><th>Not Executed</th></tr>
    {rows_html}
  </table>
</body></html>"""
    out_path.write_text(html, encoding="utf-8")


def write_github_summary(master: dict):
    summary_file = os.environ.get("GITHUB_STEP_SUMMARY")
    md = [
        "# PCB Bricks — Master Test Report",
        "",
        "| Metric | Value |",
        "|---|---|",
        f"| Total Unique Designed | {master['total']} |",
        f"| Executed | {master['executed']} |",
        f"| Passed | {master['passed']} |",
        f"| Failed | {master['failed']} |",
        f"| Blocked | {master['blocked']} |",
        f"| Not Executed | {master['not_executed']} |",
        f"| Pass Rate (Executed) | {master['pass_rate']}% |",
        "",
        "### Suite Breakdown",
        "",
        "| Suite | Total | Executed | Passed | Failed | Blocked | Not Executed |",
        "|---|---|---|---|---|---|---|",
    ]
    for s in master["suites"]:
        md.append(
            f"| {s['suite']} | {s['total']} | {s['executed']} | {s['passed']} | {s['failed']} | {s['blocked']} | {s['not_executed']} |"
        )
    md += [
        "",
        f"> Execution Duration: `{master['duration_seconds']}s` | Honest reporting: unexecuted manual/device/staging tests are marked `Not Executed` or `Blocked`.",
    ]
    text = "\n".join(md) + "\n"
    (REPORTS / "github_summary.md").write_text(text, encoding="utf-8")
    if summary_file:
        with open(summary_file, "a", encoding="utf-8") as fh:
            fh.write(text)


def main():
    REPORTS.mkdir(parents=True, exist_ok=True)
    t0 = time.perf_counter()

    mob = load_module("run_mobile", ROOT / "testing" / "mobile" / "tests" / "run_mobile_tests.py").run()
    web = load_module("run_website", ROOT / "testing" / "website" / "tests" / "run_website_tests.py").run()
    sec = load_module("run_security", ROOT / "testing" / "security" / "scanners" / "run_security_tests.py").run()
    perf = load_module("run_perf", ROOT / "testing" / "performance" / "scripts" / "run_performance_tests.py").run()

    suites = [mob, web, sec, perf]
    total = sum(s["total"] for s in suites)
    executed = sum(s["executed"] for s in suites)
    passed = sum(s["passed"] for s in suites)
    failed = sum(s["failed"] for s in suites)
    blocked = sum(s["blocked"] for s in suites)
    not_exec = sum(s["not_executed"] for s in suites)
    pass_rate = round((passed / executed) * 100, 1) if executed > 0 else 0.0

    master = {
        "project": "PCB Bricks — Padmavathi Cement Bricks",
        "duration_seconds": round(time.perf_counter() - t0, 2),
        "total": total,
        "executed": executed,
        "passed": passed,
        "failed": failed,
        "blocked": blocked,
        "not_executed": not_exec,
        "pass_rate": pass_rate,
        "suites": [
            {k: v for k, v in s.items() if k != "results"}
            for s in suites
        ],
    }

    (REPORTS / "master_report.json").write_text(json.dumps(master, indent=2), encoding="utf-8")
    with open(REPORTS / "results_summary.csv", "w", newline="", encoding="utf-8") as fh:
        w = csv.writer(fh)
        w.writerow(["Suite", "Total", "Executed", "Passed", "Failed", "Blocked", "Not Executed"])
        for s in master["suites"]:
            w.writerow([s["suite"], s["total"], s["executed"], s["passed"], s["failed"], s["blocked"], s["not_executed"]])

    write_junit(suites, REPORTS / "junit_results.xml")
    write_html(master, REPORTS / "master_report.html")
    write_github_summary(master)

    print(f"MASTER REPORT: Total={total} Executed={executed} Passed={passed} Failed={failed} Blocked={blocked} NotExecuted={not_exec} PassRate={pass_rate}%")
    return 0


if __name__ == "__main__":
    sys.exit(main())
