/**
 * Appium 2 / UiAutomator2 capabilities for PCB Bricks Android App.
 * Used for local USB device (e.g. Infinix X6871) or Android Emulator runs.
 */
module.exports = {
  hostname: process.env.APPIUM_HOST || "127.0.0.1",
  port: Number(process.env.APPIUM_PORT || 4723),
  path: process.env.APPIUM_PATH || "/",
  capabilities: {
    platformName: "Android",
    "appium:automationName": "UiAutomator2",
    "appium:deviceName": process.env.ANDROID_DEVICE_NAME || "Infinix_X6871",
    "appium:udid": process.env.ANDROID_UDID || "",
    "appium:appPackage": "com.example.pcbbricks",
    "appium:appActivity": ".MainActivity",
    "appium:app": process.env.ANDROID_APK_PATH || "",
    "appium:noReset": true,
    "appium:newCommandTimeout": 120,
    "appium:autoGrantPermissions": true,
  },
};
