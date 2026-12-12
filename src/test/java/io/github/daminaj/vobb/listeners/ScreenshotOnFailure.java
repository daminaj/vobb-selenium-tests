package io.github.daminaj.vobb.listeners;

import java.io.ByteArrayInputStream;

import io.github.daminaj.vobb.core.DriverFactory;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

/** Attaches a screenshot and the page URL to the Allure report when a test fails. */
public class ScreenshotOnFailure implements ITestListener {
    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = DriverFactory.get();
        if (driver == null) return;
        byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        Allure.addAttachment("Screenshot on failure", "image/png", new ByteArrayInputStream(png), "png");
        Allure.addAttachment("URL", driver.getCurrentUrl());
    }
}
