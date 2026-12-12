package io.github.daminaj.vobb.core;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

public abstract class BaseTest {
    /** Thread-safe accessor: each parallel test thread gets its own browser. */
    protected WebDriver driver() {
        return DriverFactory.get();
    }

    @Parameters("browser")
    @BeforeMethod(alwaysRun = true)
    public void startBrowser(@Optional("chrome") String browser) {
        DriverFactory.start(System.getProperty("browser", browser));
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowser() {
        DriverFactory.quit();
    }
}
