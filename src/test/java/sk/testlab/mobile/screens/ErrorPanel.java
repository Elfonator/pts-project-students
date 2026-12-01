package sk.testlab.mobile.screens;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import sk.testlab.mobile.support.MobileUi;

// Shared error strip at the top of the shell
public final class ErrorPanel {
    private final MobileUi ui;
    public ErrorPanel(AndroidDriver driver, WebDriverWait wait) {
        this.ui = new MobileUi(driver, wait);
    }
    public ErrorPanel(MobileUi ui) {
        this.ui = ui;
    }
    public void waitUntilVisible() {
        ui.visible("error_panel");
    }

    public String code() {
        return ui.visible("error_code").getText().trim();
    }
    public String message() {
        return ui.visible("error_message").getText().trim();
    }
}
