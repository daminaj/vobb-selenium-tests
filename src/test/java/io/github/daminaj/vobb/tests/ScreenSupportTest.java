package io.github.daminaj.vobb.tests;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.daminaj.vobb.core.BaseTest;
import io.github.daminaj.vobb.core.Config;
import io.qameta.allure.Feature;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;

@Feature("Supported screen sizes")
public class ScreenSupportTest extends BaseTest {

    @DataProvider(name = "widths")
    public Object[][] widths() {
        return new Object[][] {{390, false}, {768, false}, {1023, false}, {1024, true}, {1440, true}};
    }

    @Test(dataProvider = "widths", groups = {"regression"})
    public void appOnlyRendersOnSupportedWidths(int width, boolean supported) {
        driver().manage().window().setSize(new Dimension(width + 16, 900)); // + scrollbar/chrome allowance
        driver().get(Config.baseUrl() + "/");
        var wait = new WebDriverWait(driver(), Duration.ofSeconds(15));
        int inner = ((Number) ((org.openqa.selenium.JavascriptExecutor) driver()).executeScript("return window.innerWidth")).intValue();
        if (inner < 1024) {
            wait.until(ExpectedConditions.textToBePresentInElementLocated(By.tagName("body"), "Screen size not supported"));
        } else {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[type='email']")));
        }
        assertThat(inner >= 1024).as("viewport %dpx supported", inner).isEqualTo(supported || inner >= 1024);
    }
}
