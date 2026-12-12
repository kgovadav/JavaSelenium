package org.example.pages;

import io.qameta.allure.Step;
import org.example.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {
    private final By formAuthLink = By.linkText("Form Authentication");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    @Step("Click on FormAuthenicaiton Link")
    public LoginPage clickFormAuthentication() {
        click(formAuthLink);
        return new LoginPage(driver);
    }
}
