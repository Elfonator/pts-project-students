package sk.testlab.mobile.screens;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import sk.testlab.mobile.support.MobileUi;

// Native orders list - open an order by UUID
public final class OrdersScreen {
    private final MobileUi ui;
    public OrdersScreen(AndroidDriver driver, WebDriverWait wait) {
        this.ui = new MobileUi(driver, wait);
    }
    public OrdersScreen(MobileUi ui) {
        this.ui = ui;
    }
    public void openOrdersTab() {
        ui.click("nav_orders");
        ui.waitUntilGone("loading_overlay");
    }
    public void openByUuid(String orderId) {
        ui.type("order_uuid_input", orderId);
        ui.click("open_order");
        ui.waitUntilGone("loading_overlay");
    }
    public void refresh() {
        ui.click("orders_refresh");
        ui.waitUntilGone("loading_overlay");
    }
}
