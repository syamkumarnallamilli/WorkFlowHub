"""Responsive smoke test: loads each screen inside iframes of the seven required
widths (so CSS media queries react to the iframe width) in real headless Firefox,
and fails on horizontal overflow or page errors. Writes screenshots to e2e/shots.
Requires: firefox + geckodriver, `pip install selenium`, the app on :3000, e2e/mock-api.mjs on :8080."""
import json, os, sys, time
from selenium import webdriver
from selenium.webdriver.firefox.options import Options
from selenium.webdriver.firefox.service import Service

WIDTHS = [320, 375, 430, 768, 1024, 1280, 1440]
PAGES = [
  "/auth/login", "/auth/register", "/auth/verify-email?email=a@b.co", "/auth/forgot-password", "/auth/reset-password?email=a@b.co",
  "/organizations", "/auth/create-organization", "/invitations/abc",
  "/acme/overview", "/acme/projects", "/acme/projects/1", "/acme/projects/1/tasks/1", "/acme/members", "/acme/members/2",
  "/acme/teams", "/acme/teams/1", "/acme/my-work", "/acme/notifications", "/acme/settings/profile", "/acme/settings/organization",
]
BASE = "http://localhost:3000"
FF = os.environ.get("FIREFOX_BIN", "/home/claude/ff/bin/firefox")
GD = os.environ.get("GECKODRIVER_BIN", "/home/claude/gd/bin/geckodriver")
os.makedirs("e2e/shots", exist_ok=True)

opts = Options(); opts.binary_location = FF; opts.add_argument("-headless")
driver = webdriver.Firefox(options=opts, service=Service(GD))
driver.set_window_size(1600, 1200)
driver.get(f"{BASE}/viewport.html")
driver.execute_script("sessionStorage.setItem('wfh.activeOrganizationId','1')")

MEASURE = """
const d = document.getElementById('f').contentDocument;
const de = d.documentElement; const w = de.clientWidth;
const bad = [];
d.querySelectorAll('body *').forEach(el => {
  const r = el.getBoundingClientRect();
  if (r.width > 0 && r.right > w + 1) {
    // ignore content inside an element that scrolls on purpose
    let p = el.parentElement, scrolls = false;
    while (p && p !== d.body) { const o = d.defaultView.getComputedStyle(p).overflowX; if (o === 'auto' || o === 'scroll') { scrolls = true; break; } p = p.parentElement; }
    if (!scrolls && bad.length < 4) bad.push((el.tagName + '.' + (el.className||'').toString().split(' ')[0]).slice(0,60) + ' right=' + Math.round(r.right));
  }
});
return { scrollWidth: de.scrollWidth, clientWidth: w, bad, text: d.body.innerText.slice(0, 120) };
"""
ONLY = sys.argv[1:]  # optional: run only these page paths (for chunked runs)
failures, total = [], 0
for path in (ONLY or PAGES):
    for w in WIDTHS:
        total += 1
        driver.execute_script("const f=document.getElementById('f'); f.width=arguments[0]; f.height=900; f.src=arguments[1];", w, BASE + path)
        time.sleep(1.2)
        for _ in range(40):  # wait for skeletons/loading to finish (max ~8s)
            if not driver.execute_script("const d=document.getElementById('f').contentDocument; return !!d.querySelector('[aria-busy=\"true\"]') || /^Loading/.test(d.body.innerText.trim())"):
                break
            time.sleep(0.2)
        time.sleep(0.3)
        m = driver.execute_script(MEASURE)
        name = path.strip("/").replace("/", "_").replace("?", "_").replace("=", "-") or "home"
        driver.save_screenshot(f"e2e/shots/{name}__{w}.png") if w in (320, 768, 1440) else None
        overflow = m["scrollWidth"] > m["clientWidth"] + 1
        if overflow or m["bad"]:
            failures.append({"page": path, "width": w, "scrollWidth": m["scrollWidth"], "clientWidth": m["clientWidth"], "elements": m["bad"]})
        if "Application error" in m["text"] or "This page could not be found" in m["text"]:
            failures.append({"page": path, "width": w, "error": m["text"]})
driver.quit()
print(json.dumps({"checked": total, "failures": failures}, indent=1))
sys.exit(1 if failures else 0)
