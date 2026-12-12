package io.github.daminaj.vobb.pages;

import java.time.Duration;
import java.util.List;

import io.github.daminaj.vobb.core.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.waitSeconds()));
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void type(By locator, String text) {
        WebElement el = visible(locator);
        el.clear();
        el.sendKeys(text);
    }

    public String mainText() {
        return visible(By.tagName("main")).getText();
    }

    /** Waits until the main area shows the message, then returns true. */
    public boolean showsMessage(String message) {
        try {
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("main"), message));
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public List<String> buttonsWithoutAccessibleName() {
        return driver.findElements(By.cssSelector("main button, main [role='button']")).stream()
                .filter(b -> b.isDisplayed())
                .filter(b -> b.getText().isBlank() && b.getAttribute("aria-label") == null
                        && b.getAttribute("title") == null && b.findElements(By.tagName("title")).isEmpty())
                .map(b -> b.getAttribute("outerHTML").substring(0, Math.min(80, b.getAttribute("outerHTML").length())))
                .toList();
    }

    public String heading() {
        return visible(By.tagName("h1")).getText();
    }

    public String currentPath() {
        return driver.getCurrentUrl().replace(Config.baseUrl(), "");
    }
}
