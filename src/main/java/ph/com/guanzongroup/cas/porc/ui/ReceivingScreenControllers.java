package ph.com.guanzongroup.cas.porc.ui;

import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.LogWrapper;
import ph.com.guanzongroup.cas.porc.controller.PurchaseOrderReceiving;
import ph.com.guanzongroup.cas.porc.services.PurchaseOrderReceivingControllers;

/**
 * The one purchase order receiving a receiving screen works on. The screens
 * call {@code PurchaseOrderReceiving()} many times and expect the same object
 * (cas-purchasing's factory kept one per factory; cas-porc's gives a new one
 * per call), so the screen keeps it here.
 */
public class ReceivingScreenControllers {

    private final GRiderCAS poGRider;
    private final LogWrapper poLogWrapper;
    private PurchaseOrderReceiving poReceiving;

    public ReceivingScreenControllers(GRiderCAS foGRider, LogWrapper foLogWrapper) {
        poGRider = foGRider;
        poLogWrapper = foLogWrapper;
    }

    public PurchaseOrderReceiving PurchaseOrderReceiving() {
        if (poReceiving == null) {
            poReceiving = new PurchaseOrderReceivingControllers(poGRider, poLogWrapper).PurchaseOrderReceiving();
        }
        return poReceiving;
    }
}
