package sk.testlab.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import sk.testlab.mobile.screens.CatalogScreen;
import sk.testlab.mobile.screens.ErrorPanel;
import sk.testlab.mobile.screens.ServerScreen;
import sk.testlab.mobile.support.MobileUi;

/**
 * HOMEWORK
 * Criterion: unreachable Server URL + catalog refresh → error_panel visible,
 * error_code / error_message non-blank.
 */
@Tag("mobile")
@org.junit.jupiter.api.Disabled("Enable when Appium + emulator are ready")
class MobileBackendUnavailableTaskTest {
    // Unreachable from emulator — nothing listens on this port
    private static final String DEAD_BACKEND = "http://10.0.2.2:9/";
    private MobileConfig mobile;
    private AndroidDriver driver;

    @Test
    @DisplayName("HOMEWORK: unreachable backend shows error panel")
    void refreshWithDeadBackendShowsError() {
        mobile = MobileConfig.load();
        driver = AndroidDriverFactory.create(mobile);
        MobileUi ui = MobileUi.create(driver, mobile);

        ServerScreen server = new ServerScreen(ui);
        CatalogScreen catalog = new CatalogScreen(ui);
        ErrorPanel error = new ErrorPanel(ui);

        // TODO 1: open Server settings, set URL to DEAD_BACKEND, save
        //         (not logged in → no confirm dialog; app returns to main)

        // TODO 2: open catalog tab / wait ready attempt, or tap catalog_refresh
        //         (CatalogScreen helpers if you finished them; else use MobileUi)

        // TODO 3: error.waitUntilVisible()
        //         assert error.code() and error.message() are not blank
        //         optional: code is NETWORK_ERROR / TIMEOUT / DNS_ERROR / CONNECTION_ERROR
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
