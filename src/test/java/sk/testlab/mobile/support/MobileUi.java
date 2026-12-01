package sk.testlab.mobile.support;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import sk.testlab.mobile.MobileConfig;

/**
 * Small Appium helpers shared by screen objects and example tests
 * (same idea as private helpers in Selenium {@code CreateOrderTest}).
 */
public final class MobileUi {
    public static final String ID_PREFIX = "sk.testlab.shop:id/";

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public MobileUi(AndroidDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    // Preferred entry: driver + timeout from {@link MobileConfig}
    public static MobileUi create(AndroidDriver driver, MobileConfig config) {
        return new MobileUi(driver, new WebDriverWait(driver, config.timeout));
    }

    public By id(String name) {
        return AppiumBy.id(ID_PREFIX + name);
    }

    public WebElement visible(String name) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(id(name)));
    }

    public WebElement textContaining(String name, String fragment) {
        By locator = id(name);
        wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, fragment));
        return driver.findElement(locator);
    }

    public void click(String name) {
        wait.until(ExpectedConditions.elementToBeClickable(id(name))).click();
    }

    public void type(String name, String value) {
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(id(name)));
        input.clear();
        input.sendKeys(value);
    }

    public void waitUntilGone(String name) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(id(name)));
    }

    /**
     * Scroll a scrollable container until the resource-id is in view, then wait until visible.
     * Needed on long screens (e.g. order detail items below the fold).
     */
    public WebElement scrollToVisible(String name) {
        String resourceId = ID_PREFIX + name;
        String uiAutomator =
                "new UiScrollable(new UiSelector().scrollable(true))"
                        + ".scrollIntoView(new UiSelector().resourceId(\"" + resourceId + "\"))";
        driver.findElement(AppiumBy.androidUIAutomator(uiAutomator));
        return visible(name);
    }
}
