package io.github.daminaj.vobb.tests;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.daminaj.vobb.core.BaseTest;
import io.github.daminaj.vobb.pages.ForgotPasswordPage;
import io.qameta.allure.Feature;
import org.testng.annotations.Test;

@Feature("Password reset")
public class ForgotPasswordTest extends BaseTest {

    @Test(groups = {"smoke"})
    public void emptyEmailIsRequired() {
        assertThat(new ForgotPasswordPage(driver()).open().request("").showsMessage("Required")).isTrue();
    }

    @Test(groups = {"regression"})
    public void invalidEmailIsRejected() {
        assertThat(new ForgotPasswordPage(driver()).open().request("bad").showsMessage("Enter a valid email")).isTrue();
    }

    @Test(groups = {"regression"})
    public void backToLoginReturnsToSignIn() {
        assertThat(new ForgotPasswordPage(driver()).open().backToLogin().heading()).isEqualTo("Sign in to your account");
    }
}
