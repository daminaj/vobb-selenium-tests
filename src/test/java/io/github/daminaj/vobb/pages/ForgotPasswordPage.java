package io.github.daminaj.vobb.pages;

import io.github.daminaj.vobb.core.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ForgotPasswordPage extends BasePage {
    private final By email = By.cssSelector("input");
    private final By cont = By.xpath("//button[normalize-space()='Continue']");
    private final By back = By.xpath("//button[contains(.,'Back to log in')]");

    public ForgotPasswordPage(WebDriver driver) { super(driver); }

    public ForgotPasswordPage open() {
        driver.get(Config.baseUrl() + "/forgot-password");
        visible(email);
        return this;
    }

    public ForgotPasswordPage request(String emailValue) {
        type(email, emailValue);
        click(cont);
        return this;
    }

    public LoginPage backToLogin() { click(back); return new LoginPage(driver); }
}
