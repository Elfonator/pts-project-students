package sk.testlab.mobile.screens;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import sk.testlab.mobile.support.MobileUi;

// SOLUTION for {@link CatalogScreen} TODOs
public final class CatalogScreenSolution {
    private final MobileUi ui;
    public CatalogScreenSolution(AndroidDriver driver, WebDriverWait wait) {
        this.ui = new MobileUi(driver, wait);
    }
    public CatalogScreenSolution(MobileUi ui) {
        this.ui = ui;
    }
    public void openCatalogTab() {
        ui.click("nav_catalog");
    }

    public void waitUntilReady() {
        ui.waitUntilGone("loading_overlay");
        ui.visible("catalog_ready");
    }
    public void search(String query) {
        ui.type("search_input", query);
        ui.click("search_submit");
        waitUntilReady();
    }
    public String productPrice(String sku) {
        return ui.visible("product_price_" + skuToIdSuffix(sku)).getText();
    }
    public String productStock(String sku) {
        return ui.visible("product_stock_" + skuToIdSuffix(sku)).getText();
    }
    public static String skuToIdSuffix(String sku) {
        return sku.trim().toLowerCase().replace('-', '_');
    }
}
