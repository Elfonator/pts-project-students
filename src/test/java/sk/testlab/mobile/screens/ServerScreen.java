package sk.testlab.mobile.screens;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import sk.testlab.mobile.support.MobileUi;

// HOMEWORK helpers - change backend URL in the app (for controlled outage)
public final class ServerScreen {
    private final MobileUi ui;
    public ServerScreen(AndroidDriver driver, WebDriverWait wait) {
        this.ui = new MobileUi(driver, wait);
    }
    public ServerScreen(MobileUi ui) {
        this.ui = ui;
    }

    public void open() {
        ui.click("settings_button");
        ui.visible("server_url");
    }
    public void setUrl(String url) {
        ui.type("server_url", url);
    }

    /**
     * Saves URL. If a session exists the app shows a confirm dialog and clears local login.
     * For the outage homework, change URL while logged out to avoid that dialog.
     * After save the app typically returns to the main activity.
     */
    public void save() {
        ui.click("server_save");
    }
}
