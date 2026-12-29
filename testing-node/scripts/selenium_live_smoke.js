/**
 * Optional Live Selenium Headless Chrome smoke test for PCBricksWeb.
 * Automatically degrades gracefully if Chrome/Chromedriver is unavailable.
 */
const seleniumConfig = require("../config/selenium.config");

async function runLiveSeleniumSmoke() {
  let webdriver;
  try {
    webdriver = require("selenium-webdriver");
  } catch (err) {
    return { active: false, reason: "selenium-webdriver package not installed" };
  }

  let chrome;
  try {
    chrome = require("selenium-webdriver/chrome");
  } catch {
    return { active: false, reason: "chrome options unavailable" };
  }

  const options = new chrome.Options();
  if (seleniumConfig.headless) {
    options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1440,900");
  }

  let driver;
  try {
    driver = await new webdriver.Builder().forBrowser("chrome").setChromeOptions(options).build();
    await driver.manage().setTimeouts({ implicit: 5000, pageLoad: seleniumConfig.timeoutMs });

    const baseUrl = seleniumConfig.baseUrl;
    await driver.get(baseUrl);
    const title = await driver.getTitle();
    const checks = [{ route: "/", ok: title.length > 0, detail: `Title: ${title}` }];

    for (const hash of ["#home", "#products", "#calculator", "#about", "#login", "#signup"]) {
      await driver.get(`${baseUrl}${hash}`);
      const bodyLen = await driver.executeScript("return document.body ? document.body.innerText.length : 0;");
      checks.push({ route: hash, ok: bodyLen > 20, detail: `Rendered ${bodyLen} chars` });
    }

    return {
      active: true,
      mode: seleniumConfig.headless ? "Headless Chrome" : "Chrome",
      checks,
      passed: checks.filter((c) => c.ok).length,
      failed: checks.filter((c) => !c.ok).length,
    };
  } catch (err) {
    return { active: false, reason: err.message || "Chrome/WebDriver unavailable" };
  } finally {
    if (driver) {
      try {
        await driver.quit();
      } catch {
        // Ignore cleanup errors
      }
    }
  }
}

if (require.main === module) {
  runLiveSeleniumSmoke().then((res) => {
    console.log(JSON.stringify(res, null, 2));
  });
}

module.exports = { runLiveSeleniumSmoke };
