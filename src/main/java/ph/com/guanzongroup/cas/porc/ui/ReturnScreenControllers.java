package ph.com.guanzongroup.cas.porc.ui;

import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.LogWrapper;
import ph.com.guanzongroup.cas.porc.controller.PurchaseOrderReturn;
import ph.com.guanzongroup.cas.porc.services.PurchaseOrderReturnControllers;

/**
 * The one purchase order return a PO Return screen works on. The screens call
 * {@code PurchaseOrderReturn()} many times and expect the same object
 * (cas-purchasing's factory kept one per factory; cas-porc's gives a new one
 * per call), so the screen keeps it here.
 */
public class ReturnScreenControllers {

    private final GRiderCAS poGRider;
    private final LogWrapper poLogWrapper;
    private PurchaseOrderReturn poReturn;

    public ReturnScreenControllers(GRiderCAS foGRider, LogWrapper foLogWrapper) {
        poGRider = foGRider;
        poLogWrapper = foLogWrapper;
    }

    public PurchaseOrderReturn PurchaseOrderReturn() {
        if (poReturn == null) {
            poReturn = new PurchaseOrderReturnControllers(poGRider, poLogWrapper).PurchaseOrderReturn();
        }
        return poReturn;
    }
}
