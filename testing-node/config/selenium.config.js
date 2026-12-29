/**
 * Selenium WebDriver configuration for PCBricksWeb.
 * Runs Headless Chrome on CI and Headless/Visible Chrome locally.
 */
module.exports = {
  baseUrl: process.env.PCB_WEB_BASE_URL || "http://localhost/PCBricksWeb/",
  apiBaseUrl: process.env.PCB_API_BASE_URL || "http://localhost/Bricks/",
  browser: process.env.SELENIUM_BROWSER || "chrome",
  headless: process.env.SELENIUM_HEADLESS !== "false",
  timeoutMs: Number(process.env.SELENIUM_TIMEOUT_MS || 15000),
  routes: [
    "#home",
    "#products",
    "#categories",
    "#product/1",
    "#calculator",
    "#orders",
    "#login",
    "#signup",
    "#admin-login",
    "#admin",
    "#about",
    "#privacy",
    "#terms",
  ],
};
