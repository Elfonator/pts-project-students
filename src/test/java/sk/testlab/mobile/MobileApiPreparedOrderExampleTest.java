package sk.testlab.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import sk.testlab.api.ApiFixtureHelper;
import sk.testlab.api.ApiOrderFixture;
import sk.testlab.mobile.screens.LoginScreen;
import sk.testlab.mobile.screens.OrderDetailScreen;
import sk.testlab.mobile.screens.OrdersScreen;
import sk.testlab.mobile.support.MobileUi;
import sk.testlab.support.TestConfig;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// EXAMPLE - API prepares the order, Appium verifies the detail
@Tag("mobile")
//@org.junit.jupiter.api.Disabled("Enable when Appium + emulator + backend are ready")
class MobileApiPreparedOrderExampleTest {
    private static final String EXPECTED_TOTAL_CENTS = "8563";
    private static final String EXPECTED_STATUS = "created";
    private static final String EXPECTED_TOTAL_FRAGMENT = "85,63";

    private TestConfig config;
    private MobileConfig mobile;
    private ApiFixtureHelper.Workspace workspace;
    private String bearer;
    private String orderId;
    private AndroidDriver driver;

    @Test
    @DisplayName("EXAMPLE: API create → mobile detail (UUID, status, total)")
    void apiPreparedOrderVisibleInMobileDetail() {
        config = TestConfig.load();
        mobile = MobileConfig.load();
        workspace = ApiFixtureHelper.acquire(config);
        bearer = ApiFixtureHelper.login(config, workspace);
        orderId = ApiOrderFixture.createReferenceOrder(config, bearer);

        driver = AndroidDriverFactory.create(mobile);
        MobileUi ui = MobileUi.create(driver, mobile);

        LoginScreen login = new LoginScreen(ui);
        OrdersScreen orders = new OrdersScreen(ui);
        OrderDetailScreen detail = new OrderDetailScreen(ui);

        login.openAccountTab();
        login.login(workspace.email(), workspace.password());
        login.waitUntilSignedIn();

        orders.openOrdersTab();
        orders.openByUuid(orderId);
        detail.waitUntilReady();

        assertAll(
                "API-prepared order in mobile detail",
                () -> assertEquals(orderId, detail.getOrderId()),
                () -> assertEquals(EXPECTED_STATUS, detail.getStatus()),
                () -> assertEquals(EXPECTED_TOTAL_CENTS, detail.getTotalCents()),
                () -> assertTrue(
                        detail.getTotalVisible().contains(EXPECTED_TOTAL_FRAGMENT),
                        () -> "Visible total should contain " + EXPECTED_TOTAL_FRAGMENT
                                + " but was: " + detail.getTotalVisible())
        );
    }

    @AfterEach
    void cleanup() {
        try {
            if (config != null && bearer != null && orderId != null) {
                ApiOrderFixture.cancelOrder(config, bearer, orderId);
            }
        } catch (Exception e) {
            System.err.println("Order cleanup failed: " + e.getClass().getSimpleName());
        }
        try {
            if (config != null && workspace != null) {
                ApiFixtureHelper.release(config, workspace);
            }
        } catch (Exception e) {
            System.err.println("Fixture cleanup failed: " + e.getClass().getSimpleName());
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }
}
