package io.github.daminaj.vobb.tests;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.daminaj.vobb.core.BaseTest;
import io.github.daminaj.vobb.pages.SignupPage;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

@Feature("Sign up")
public class SignupValidationTest extends BaseTest {

    @DataProvider(name = "invalidSignups", parallel = true)
    public Object[][] invalidSignups() {
        return new Object[][] {
            {"", "", "Required"},
            {"bad-email", "Secret123!", "Enter a valid email"},
            {"qa@example.com", "short", "at least 8 characters long"},
            {"qa@example.com", "abcdefgh", "uppercase"},
        };
    }

    @Test(dataProvider = "invalidSignups", groups = {"regression"})
    public void invalidInputIsRejected(String email, String password, String expectedMessage) {
        SignupPage page = new SignupPage(driver()).open().submit(email, password);
        assertThat(page.showsMessage(expectedMessage)).as("shows '%s'", expectedMessage).isTrue();
        assertThat(page.currentPath()).startsWith("/signup");
    }

    @Test(groups = {"known-defect"})
    @Issue("DEF-005")
    public void passwordHintMatchesTheRulesEnforced() {
        SignupPage page = new SignupPage(driver()).open();
        String hint = page.mainText();
        // The validator demands an uppercase letter, so the hint must say so.
        assertThat(hint.toLowerCase()).as("password hint mentions uppercase").contains("uppercase");
    }

    @Test(groups = {"regression"})
    public void signInLinkReturnsToLogin() {
        assertThat(new SignupPage(driver()).open().backToSignIn().heading()).isEqualTo("Sign in to your account");
    }
}
