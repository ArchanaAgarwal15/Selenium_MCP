// Node.js script to open Formy form and submit generic data
// Requires: npm install selenium-webdriver chromedriver
const { Builder, By, until } = require('selenium-webdriver');
const chrome = require('selenium-webdriver/chrome');
const chromedriver = require('chromedriver');

async function main() {
  const service = new chrome.ServiceBuilder(chromedriver.path);
  const options = new chrome.Options();
  const driver = await new Builder()
    .forBrowser('chrome')
    .setChromeService(service)
    .setChromeOptions(options)
    .build();
  try {
    await driver.get('https://formy-project.herokuapp.com/form');

    await driver.wait(until.elementLocated(By.id('first-name')), 10000);
    await driver.findElement(By.id('first-name')).sendKeys('John');
    await driver.findElement(By.id('last-name')).sendKeys('Doe');
    await driver.findElement(By.id('job-title')).sendKeys('QA Engineer');
    await driver.sleep(3000);

    await driver.findElement(By.id('radio-button-2')).click();
    await driver.findElement(By.id('checkbox-1')).click();
    await driver.sleep(3000);

    await driver.findElement(By.id('select-menu')).sendKeys('10+ years');

    const datepicker = await driver.findElement(By.id('datepicker'));
    await datepicker.sendKeys('12/31/2025');
    await datepicker.sendKeys('\n');
    await driver.sleep(3000);

    await driver.findElement(By.css('a.btn.btn-lg.btn-primary')).click();
    await driver.sleep(3000);

    await driver.wait(until.elementLocated(By.className('alert')), 10000);
    await driver.sleep(3000); // brief pause to observe the result
  } finally {
    await driver.quit();
  }
}

main().catch(err => {
  console.error('Error running Formy fill script:', err);
  process.exit(1);
});
