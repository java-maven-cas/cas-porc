package ph.com.guanzongroup.cas.porc.services;

import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.LogWrapper;
import ph.com.guanzongroup.cas.porc.controller.PurchaseOrderReceiving;

/**
 * Creates the receiving controllers, set up as cas-purchasing's
 * PurchaseOrderReceivingControllers / PurchaseOrderReturnControllers did
 * (branch of the user, entry numbers verified, no parent). Each call gives a
 * new controller: the old factories kept one per factory.
 */
public class PurchaseOrderReceivingControllers {

    private final GRiderCAS poGRider;
    private final LogWrapper poLogWrapper;

    public PurchaseOrderReceivingControllers(GRiderCAS applicationDriver, LogWrapper logWrapper) {
        poGRider = applicationDriver;
        poLogWrapper = logWrapper;
    }

    public PurchaseOrderReceiving PurchaseOrderReceiving() {
        if (!driverSet("PurchaseOrderReceiving")) {
            return null;
        }
        PurchaseOrderReceiving loController = new PurchaseOrderReceiving();
        loController.setApplicationDriver(poGRider);
        loController.setBranchCode(poGRider.getBranchCode());
        loController.setVerifyEntryNo(true);
        loController.setWithParent(false);
        loController.setLogWrapper(poLogWrapper);
        return loController;
    }

    private boolean driverSet(String fsName) {
        if (poGRider == null && poLogWrapper != null) {
            poLogWrapper.severe("PurchaseOrderReceivingControllers." + fsName + ": Application driver is not set.");
        }
        return poGRider != null;
    }
}
