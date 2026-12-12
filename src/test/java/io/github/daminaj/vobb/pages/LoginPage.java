package io.github.daminaj.vobb.pages;

import io.github.daminaj.vobb.core.Config;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    private final By email = By.cssSelector("input[type='email']");
    private final By password = By.cssSelector("input[name='password']");
    private final By showPassword = By.xpath("//input[@name='password']/parent::div//*[local-name()='svg' and @role='button']");
    private final By staySignedIn = By.cssSelector("button[role='checkbox'], input[type='checkbox']");
    private final By signIn = By.xpath("//main//button[normalize-space()='Sign in']");
    private final By google = By.xpath("//button[contains(.,'Sign in with Google')]");
    private final By forgot = By.linkText("Forgot password?");
    private final By signUp = By.linkText("Sign up");

    public LoginPage(WebDriver driver) { super(driver); }

    @Step("Open the sign-in page")
    public LoginPage open() {
        driver.get(Config.baseUrl() + "/");
        visible(email);
        return this;
    }

    @Step("Sign in as {emailValue}")
    public LoginPage signIn(String emailValue, String passwordValue) {
        type(email, emailValue);
        type(password, passwordValue);
        click(signIn);
        return this;
    }

    public LoginPage submitEmpty() { click(signIn); return this; }
    public LoginPage typePassword(String value) { type(password, value); return this; }
    public LoginPage toggleShowPassword() { click(showPassword); return this; }
    public String passwordFieldType() { return visible(password).getAttribute("type"); }
    public boolean staySignedInChecked() {
        var box = visible(staySignedIn);
        String state = box.getAttribute("aria-checked");
        return state != null ? Boolean.parseBoolean(state) : box.isSelected();
    }
    public boolean googleSignInShown() { return visible(google).isDisplayed(); }
    public boolean passwordHasAccessibleLabel() {
        var input = visible(password);
        String id = input.getAttribute("id");
        boolean labelled = id != null && !id.isBlank() && !driver.findElements(By.cssSelector("label[for='" + id + "']")).isEmpty();
        return labelled || input.getAttribute("aria-label") != null || input.getAttribute("aria-labelledby") != null;
    }
    public ForgotPasswordPage goToForgotPassword() { click(forgot); return new ForgotPasswordPage(driver); }
    public SignupPage goToSignUp() { click(signUp); return new SignupPage(driver); }
    public boolean stillOnLogin() { return driver.findElements(email).size() == 1 && currentPath().matches("/?"); }
}
