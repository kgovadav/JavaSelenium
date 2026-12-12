package org.example.utils;

import io.qameta.allure.Allure;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ScreenshotWatcher implements TestWatcher, AfterTestExecutionCallback {
    private static final Logger log = LoggerFactory.getLogger(ScreenshotWatcher.class);
    private final Supplier<WebDriver> driverSupplier;

    public ScreenshotWatcher(Supplier<WebDriver> driverSupplier) {
        this.driverSupplier = driverSupplier;
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        WebDriver driver = driverSupplier.get();
        // Capture screenshot immediately if the test failed, while driver is still open
        if (context.getExecutionException().isPresent() && driver != null) {
            byte[] screenshotBytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

            // 1. Embed directly into the Allure Report
            Allure.addAttachment("Failure Screenshot", "image/png",
                    new ByteArrayInputStream(screenshotBytes), ".png");

            // 2. Also save to target/screenshots/ as a backup file
            saveToDisk(screenshotBytes, context.getDisplayName());
        }
    }

    private void saveToDisk(byte[] screenshotBytes, String testName) {
        try {
            String cleanName = testName.replaceAll("[^a-zA-Z0-9.-]", "_");
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Path destinationDir = Paths.get("target", "screenshots");
            Files.createDirectories(destinationDir);

            Path destinationFile = destinationDir.resolve(cleanName + "_" + timestamp + ".png");
            Files.write(destinationFile, screenshotBytes);
        } catch (IOException e) {
            System.err.println("Failed to save screenshot: " + e.getMessage());
        }
    }

    @Override
    public void testDisabled(ExtensionContext context, java.util.Optional<String> reason) {}

    @Override
    public void testSuccessful(ExtensionContext context) {}

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {}

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        // Screenshot is already saved in afterTestExecution before @AfterEach quits the driver
    }

    private void takeScreenshot(WebDriver driver, String testName) {
        try {
            File sourceFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String cleanName = testName.replaceAll("[^a-zA-Z0-9.-]", "_");
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));

            Path destinationDir = Paths.get("target", "screenshots");
            Files.createDirectories(destinationDir);

            Path destinationFile = destinationDir.resolve(cleanName + "_" + timestamp + ".png");
            Files.copy(sourceFile.toPath(), destinationFile, StandardCopyOption.REPLACE_EXISTING);

            log.info("Saved failure screenshot: {}", destinationFile.toAbsolutePath());
        } catch (IOException e) {
            log.error("Failed to save screenshot for test '{}'", testName, e);
        }
    }
}
