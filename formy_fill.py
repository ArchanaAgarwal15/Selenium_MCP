import time
from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC

# Generic Formy form fill: https://formy-project.herokuapp.com/form
def main():
    # Selenium Manager will download the correct ChromeDriver if Chrome is installed.
    driver = webdriver.Chrome()
    driver.get("https://formy-project.herokuapp.com/form")

    wait = WebDriverWait(driver, 10)

    # Basic fields
    wait.until(EC.presence_of_element_located((By.ID, "first-name"))).send_keys("John")
    driver.find_element(By.ID, "last-name").send_keys("Doe")
    driver.find_element(By.ID, "job-title").send_keys("QA Engineer")

    # Radio buttons and checkboxes
    driver.find_element(By.ID, "radio-button-2").click()  # College
    driver.find_element(By.ID, "checkbox-1").click()  # Male

    # Dropdown
    driver.find_element(By.ID, "select-menu").send_keys("10+ years")

    # Datepicker
    date_picker = driver.find_element(By.ID, "datepicker")
    date_picker.send_keys("12/31/2025")
    date_picker.send_keys("\n")

    # Submit
    driver.find_element(By.CSS_SELECTOR, "a.btn.btn-lg.btn-primary").click()

    # Wait for the alert page to load and verify success
    wait.until(EC.presence_of_element_located((By.CLASS_NAME, "alert")))
    time.sleep(2)
    driver.quit()


if __name__ == "__main__":
    main()
