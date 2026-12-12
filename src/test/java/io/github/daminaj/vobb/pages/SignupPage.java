package io.github.daminaj.vobb.pages;

import io.github.daminaj.vobb.core.Config;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class SignupPage extends BasePage {
    private final By email = By.cssSelector("input[type='email']");
    private final By password = By.cssSelector("input[name='password'], input[type='password']");
    private final By getStarted = By.xpath("//button[normalize-space()='Get started']");
    private final By signInLink = By.linkText("Sign in");

    public SignupPage(WebDriver driver) { super(driver); }

    public SignupPage open() {
        driver.get(Config.baseUrl() + "/signup");
        visible(email);
        return this;
    }

    @Step("Submit sign-up form with email '{emailValue}'")
    public SignupPage submit(String emailValue, String passwordValue) {
        type(email, emailValue);
        type(password, passwordValue);
        click(getStarted);
        return this;
    }

    public LoginPage backToSignIn() { click(signInLink); return new LoginPage(driver); }
}
