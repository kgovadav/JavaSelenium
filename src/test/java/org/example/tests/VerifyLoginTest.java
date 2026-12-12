package org.example.tests;

import org.example.base.BaseTest;
import org.example.pages.HomePage;
import org.example.pages.LoginPage;
import org.example.utils.ConfigReader;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class VerifyLoginTest extends BaseTest {

    @Test
    public void verifyValidLogin() {
        HomePage homePage = new HomePage(driver);
        LoginPage loginPage = homePage.clickFormAuthentication();

        loginPage.loginAs(ConfigReader.get("username"), ConfigReader.get("password"));

        String message = loginPage.getFlashMessageText();
        assertTrue(message.contains("You logged into a secure area!"),
                "Expected success banner but got: " + message);
    }
    @Test
    public void verifyInvalidLogin() {
        HomePage homePage = new HomePage(driver);
        LoginPage loginPage = homePage.clickFormAuthentication();

        loginPage.loginAs("test", "test123");

        String message = loginPage.getFlashMessageText();
        assertTrue(message.contains("Your username is invalid!"),
                "Expected failure banner but got: " + message);
    }
}
