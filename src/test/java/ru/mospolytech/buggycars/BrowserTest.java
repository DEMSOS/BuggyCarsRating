package ru.mospolytech.buggycars;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

abstract class BrowserTest {
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected static final String BASE = "https://buggy.justtestit.org";
    protected static final String LOGIN = "input[name='login']";

    @BeforeEach
    void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1365,1000", "--disable-dev-shm-usage");
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        if (Boolean.getBoolean("headless")) options.addArguments("--headless=new");
        if (Boolean.getBoolean("chrome.noSandbox")) options.addArguments("--no-sandbox");
        String binary = System.getProperty("chrome.binary");
        if (binary != null) options.setBinary(binary);
        String proxy = System.getProperty("chrome.proxy");
        if (proxy != null) options.addArguments("--proxy-server=" + proxy);
        if (Boolean.getBoolean("chrome.acceptInsecureCerts")) options.setAcceptInsecureCerts(true);
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(75));
        wait = new WebDriverWait(driver, Duration.ofSeconds(Long.getLong("wait.seconds", 25)));
        driver.get(BASE + "/");
        visible(By.cssSelector("a.navbar-brand"));
    }

    @AfterEach
    void closeBrowser(TestInfo info) {
        if (driver != null) {
            try { evidence(info.getDisplayName().split(" ")[0]); }
            catch (Exception ex) { System.err.println("Снимок недоступен: " + ex.getMessage()); }
            finally { driver.quit(); }
        }
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected void click(By by) {
        wait.until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    protected void fill(By by, String value) {
        WebElement element = visible(by);
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        element.sendKeys(value);
    }

    protected void erase(By by) {
        visible(by).sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
    }

    protected String body() {
        return visible(By.tagName("body")).getText();
    }

    protected void waitText(String fragment) {
        wait.until(d -> d.findElement(By.tagName("body")).getText().contains(fragment));
    }

    protected void evidence(String id) throws Exception {
        Path directory = Path.of("target", "screenshots");
        Files.createDirectories(directory);
        Files.write(directory.resolve(id + ".png"),
                ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
    }

    protected List<WebElement> all(By by) {
        return driver.findElements(by);
    }
}
