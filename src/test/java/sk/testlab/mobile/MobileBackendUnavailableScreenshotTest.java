package sk.testlab.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import sk.testlab.mobile.screens.ErrorPanel;
import sk.testlab.mobile.screens.ServerScreen;
import sk.testlab.mobile.support.MobileUi;
import sk.testlab.support.Artifacts;

import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Backend down → capture what the app shows (screenshot + error text under target/artifacts/).
 * Useful for class demos / evidence of the agreed error criterion.
 */
@Tag("mobile")
@org.junit.jupiter.api.Disabled("Enable when Appium + emulator are ready")
class MobileBackendUnavailableScreenshotTest {
    private static final String DEAD_BACKEND = "http://10.0.2.2:9/";

    private MobileConfig mobile;
    private AndroidDriver driver;
    private Artifacts artifacts;

    @Test
    @DisplayName("Screenshot: dead backend error panel")
    void captureDeadBackendErrorScreen() throws Exception {
        mobile = MobileConfig.load();
        artifacts = new Artifacts("mobile-backend-down");
        driver = AndroidDriverFactory.create(mobile);
        MobileUi ui = MobileUi.create(driver, mobile);

        ServerScreen server = new ServerScreen(ui);
        ErrorPanel error = new ErrorPanel(ui);

        server.open();
        server.setUrl(DEAD_BACKEND);
        server.save();

        ui.click("nav_catalog");
        ui.click("catalog_refresh");

        error.waitUntilVisible();
        String code = error.code();
        String message = error.message();

        assertFalse(code.isBlank(), "error_code must not be blank");
        assertFalse(message.isBlank(), "error_message must not be blank");

        artifacts.put("error.code", code);
        artifacts.put("error.message", message);
        artifacts.capture(driver, "backend-down-error", null);
        // PNG: target/artifacts/mobile-backend-down-…/backend-down-error.png
        System.out.println("Error shown: " + code + " — " + message);
        System.out.println("Screenshot folder: " + artifacts.directory().toAbsolutePath());
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
