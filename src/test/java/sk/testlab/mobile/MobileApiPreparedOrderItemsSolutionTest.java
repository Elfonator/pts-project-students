package sk.testlab.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import sk.testlab.api.ApiFixtureHelper;
import sk.testlab.api.ApiOrderFixture;
import sk.testlab.mobile.screens.LoginScreen;
import sk.testlab.mobile.screens.OrderDetailScreenSolution;
import sk.testlab.mobile.screens.OrdersScreen;
import sk.testlab.mobile.support.MobileUi;
import sk.testlab.support.TestConfig;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

// SOLUTION for {@link MobileApiPreparedOrderItemsTaskTest}
@Tag("mobile")
@org.junit.jupiter.api.Disabled("Enable when Appium + emulator + backend are ready")
class MobileApiPreparedOrderItemsSolutionTest {
    private static final String KEYBOARD = "KB-001";
    private static final String MOUSE = "MS-001";

    private TestConfig config;
    private MobileConfig mobile;
    private ApiFixtureHelper.Workspace workspace;
    private String bearer;
    private String orderId;
    private AndroidDriver driver;

    @Test
    @DisplayName("SOLUTION: API order → mobile detail + item quantities")
    void apiPreparedOrderShowsItemQuantities() {
        config = TestConfig.load();
        mobile = MobileConfig.load();
        workspace = ApiFixtureHelper.acquire(config);
        bearer = ApiFixtureHelper.login(config, workspace);
        orderId = ApiOrderFixture.createReferenceOrder(config, bearer);

        driver = AndroidDriverFactory.create(mobile);
        MobileUi ui = MobileUi.create(driver, mobile);

        LoginScreen login = new LoginScreen(ui);
        OrdersScreen orders = new OrdersScreen(ui);
        OrderDetailScreenSolution detail = new OrderDetailScreenSolution(ui);

        login.openAccountTab();
        login.login(workspace.email(), workspace.password());
        login.waitUntilSignedIn();

        orders.openOrdersTab();
        orders.openByUuid(orderId);
        detail.waitUntilReady();

        assertAll(
                () -> assertEquals(orderId, detail.getOrderId()),
                () -> assertEquals("created", detail.getStatus()),
                () -> assertEquals("8563", detail.getTotalCents()),
                () -> assertEquals("2", detail.itemQuantity(KEYBOARD)),
                () -> assertEquals("1", detail.itemQuantity(MOUSE))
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
