package io.github.daminaj.vobb.tests;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.daminaj.vobb.core.BaseTest;
import io.github.daminaj.vobb.pages.ForgotPasswordPage;
import io.github.daminaj.vobb.pages.LoginPage;
import io.github.daminaj.vobb.pages.SignupPage;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

@Feature("Sign in")
public class LoginTest extends BaseTest {

    @Test(groups = {"smoke"})
    @Severity(SeverityLevel.BLOCKER)
    public void signInPageLoads() {
        LoginPage login = new LoginPage(driver()).open();
        assertThat(login.heading()).isEqualTo("Sign in to your account");
        assertThat(login.googleSignInShown()).isTrue();
    }

    @Test(groups = {"smoke"})
    @Description("Submitting an empty form must show 'Required' and stay on the page")
    public void emptySubmitShowsRequired() {
        LoginPage login = new LoginPage(driver()).open().submitEmpty();
        assertThat(login.showsMessage("Required")).isTrue();
        assertThat(login.stillOnLogin()).isTrue();
    }

    @Test(groups = {"regression"})
    public void invalidEmailFormatIsRejected() {
        LoginPage login = new LoginPage(driver()).open().signIn("not-an-email", "Secret123!");
        assertThat(login.showsMessage("Enter a valid email")).isTrue();
    }

    @Test(groups = {"regression", "security"})
    @Description("Sign-in is protected by a CAPTCHA: credentials alone must not get past the form")
    public void signInWithoutCaptchaIsBlocked() {
        LoginPage login = new LoginPage(driver()).open().signIn("qa.nonexistent@example.com", "WrongPass123!");
        assertThat(login.stillOnLogin()).isTrue();
        assertThat(login.showsMessage("Required")).as("CAPTCHA required message").isTrue();
    }

    @Test(groups = {"regression", "security"})
    public void passwordIsMaskedUntilToggled() {
        LoginPage login = new LoginPage(driver()).open().typePassword("Secret123!");
        assertThat(login.passwordFieldType()).isEqualTo("password");
        login.toggleShowPassword();
        assertThat(login.passwordFieldType()).isEqualTo("text");
    }

    @Test(groups = {"regression"})
    public void staySignedInIsOnByDefault() {
        assertThat(new LoginPage(driver()).open().staySignedInChecked()).isTrue();
    }

    @Test(groups = {"regression"})
    public void forgotPasswordLinkNavigates() {
        ForgotPasswordPage page = new LoginPage(driver()).open().goToForgotPassword();
        assertThat(page.heading()).isEqualTo("Forgot Password?");
    }

    @Test(groups = {"regression"})
    public void signUpLinkNavigates() {
        SignupPage page = new LoginPage(driver()).open().goToSignUp();
        assertThat(page.heading()).isEqualTo("Create a Vobb account");
    }

    @Test(groups = {"known-defect"})
    @Issue("DEF-004")
    @Description("WCAG 1.3.1 / 4.1.2: the password field and the show-password button need accessible names")
    public void passwordControlsHaveAccessibleNames() {
        LoginPage login = new LoginPage(driver()).open();
        assertThat(login.passwordHasAccessibleLabel()).as("password input has a label").isTrue();
        assertThat(login.buttonsWithoutAccessibleName()).as("unnamed buttons").isEmpty();
    }
}
