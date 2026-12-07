package sk.testlab.mobile.screens;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import sk.testlab.mobile.support.MobileUi;

/**
 * Native order detail.
 * Quantity ids: KB-001 → {@code order_quantity_kb_001}.
 */
public final class OrderDetailScreen {
    private final MobileUi ui;
    public OrderDetailScreen(AndroidDriver driver, WebDriverWait wait) {
        this.ui = new MobileUi(driver, wait);
    }
    public OrderDetailScreen(MobileUi ui) {
        this.ui = ui;
    }

    public void waitUntilReady() {
        ui.waitUntilGone("loading_overlay");
        ui.visible("order_id");
    }
    public void refresh() {
        ui.click("order_refresh");
        waitUntilReady();
    }

    public String getOrderId() {
        return ui.visible("order_id").getText().trim();
    }

    public String getStatus() {
        return ui.visible("order_status").getText().trim();
    }

    public String getTotalCents() {
        return ui.visible("order_total_cents").getText().trim();
    }
    public String getTotalVisible() {
        return ui.visible("order_total").getText().replace('\u00a0', ' ').trim();
    }

    // CLASS TODO - return quantity text for a line SKU (items are lower on the screen → scroll)
    public String itemQuantity(String sku) {
        // TODO: return ui.scrollToVisible("order_quantity_" + skuToIdSuffix(sku)).getText().trim();
        throw new UnsupportedOperationException("TODO: itemQuantity");
    }
    public static String skuToIdSuffix(String sku) {
        return sku.trim().toLowerCase().replace('-', '_');
    }
}
