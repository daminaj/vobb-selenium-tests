package io.github.daminaj.vobb.core;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.AbstractDriverOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

/** One WebDriver per thread so TestNG can run browsers in parallel. */
public final class DriverFactory {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {}

    public static WebDriver get() { return DRIVER.get(); }

    public static WebDriver start(String browser) {
        AbstractDriverOptions<?> options = switch (browser.toLowerCase()) {
            case "firefox" -> {
                FirefoxOptions o = new FirefoxOptions();
                if (Config.headless()) o.addArguments("-headless");
                yield o;
            }
            case "edge" -> {
                EdgeOptions o = new EdgeOptions();
                if (Config.headless()) o.addArguments("--headless=new");
                yield o;
            }
            default -> {
                ChromeOptions o = new ChromeOptions();
                if (Config.headless()) o.addArguments("--headless=new");
                o.addArguments("--no-sandbox", "--disable-dev-shm-usage");
                String binary = System.getenv("CHROME_BIN");
                if (binary != null) o.setBinary(binary);
                yield o;
            }
        };
        WebDriver driver;
        if ("grid".equalsIgnoreCase(Config.get("runMode"))) {
            try {
                driver = new RemoteWebDriver(URI.create(Config.get("gridUrl")).toURL(), options);
            } catch (MalformedURLException e) {
                throw new IllegalArgumentException(e);
            }
        } else {
            driver = switch (browser.toLowerCase()) {
                case "firefox" -> new FirefoxDriver((FirefoxOptions) options);
                case "edge" -> new EdgeDriver((EdgeOptions) options);
                default -> new ChromeDriver((ChromeOptions) options);
            };
        }
        // Vobb OS only supports screens 1024px and wider.
        driver.manage().window().setSize(new Dimension(1366, 900));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        DRIVER.set(driver);
        return driver;
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            driver.quit();
            DRIVER.remove();
        }
    }
}
