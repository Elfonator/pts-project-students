package sk.testlab.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import sk.testlab.mobile.screens.ErrorPanel;
import sk.testlab.mobile.screens.ServerScreen;
import sk.testlab.mobile.support.MobileUi;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * EXAMPLE - curated negative scenario: unreachable backend.
 *
 * Criterion: after switching Server URL to a dead address and refreshing the catalog,
 * show an error (not a fake empty success)
 * Change URL while logged out (no “Zmeniť server?” dialog).
 */
@Tag("mobile")
@org.junit.jupiter.api.Disabled("Enable when Appium + emulator are ready")
class MobileBackendUnavailableExampleTest {
    // Nothing listens here from the emulator
    private static final String DEAD_BACKEND = "http://10.0.2.2:9/";
    private MobileConfig mobile;
    private AndroidDriver driver;

    @Test
    @DisplayName("EXAMPLE: dead backend → error panel (no false success)")
    void refreshWithDeadBackendShowsError() {
        mobile = MobileConfig.load();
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

        assertAll(
                () -> assertFalse(code.isBlank(), "error_code must not be blank"),
                () -> assertFalse(message.isBlank(), "error_message must not be blank"),
                () -> assertTrue(
                        code.equals("NETWORK_ERROR")
                                || code.equals("TIMEOUT")
                                || code.equals("DNS_ERROR")
                                || code.equals("CONNECTION_ERROR"),
                        () -> "Unexpected error_code: " + code)
        );
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
