package sk.testlab.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;

import sk.testlab.mobile.screens.CatalogScreenSolution;
import sk.testlab.mobile.screens.LoginScreen;
import sk.testlab.support.TestConfig;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// SOLUTION for {@link MobileLoginCatalogTaskTest}
@Tag("mobile")
@Disabled("Enable when Appium + emulator + APK/app are ready")
class MobileLoginCatalogSolutionTest {
    private static final String KEYBOARD_SKU = "KB-001";
    private static final String EXPECTED_KB_PRICE_FRAGMENT = "34,90";

    private MobileConfig mobile;
    private TestConfig web;
    private AndroidDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        mobile = MobileConfig.load();
        web = TestConfig.load();
        driver = AndroidDriverFactory.create(mobile);
        wait = new WebDriverWait(driver, mobile.timeout);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("SOLUTION: mobile login + catalog price via CatalogScreenSolution")
    void loginSearchAndAssertKeyboardPrice() {
        LoginScreen login = new LoginScreen(driver, wait);
        CatalogScreenSolution catalog = new CatalogScreenSolution(driver, wait);

        login.openAccountTab();
        login.login(web.email, web.password);
        login.waitUntilSignedIn();

        // A: open catalog + ready
        catalog.openCatalogTab();
        catalog.waitUntilReady();

        // B: search
        catalog.search(KEYBOARD_SKU);

        // C: price assert (NBSP → space)
        String price = catalog.productPrice(KEYBOARD_SKU).replace('\u00a0', ' ');
        assertTrue(
                price.contains(EXPECTED_KB_PRICE_FRAGMENT),
                () -> "Expected KB-001 price to contain " + EXPECTED_KB_PRICE_FRAGMENT + " but was: " + price
        );

        // D: optional stretch - stock visible / non-empty
        String stock = catalog.productStock(KEYBOARD_SKU).trim();
        assertFalse(stock.isEmpty(), "product_stock for KB-001 should not be empty");
    }
}
