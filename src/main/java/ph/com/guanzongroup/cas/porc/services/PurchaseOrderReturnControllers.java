package ph.com.guanzongroup.cas.porc.services;

import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.LogWrapper;
import ph.com.guanzongroup.cas.porc.controller.PurchaseOrderReturn;

/**
 * Creates the receiving controllers, set up as cas-purchasing's
 * PurchaseOrderReceivingControllers / PurchaseOrderReturnControllers did
 * (branch of the user, entry numbers verified, no parent). Each call gives a
 * new controller: the old factories kept one per factory.
 */
public class PurchaseOrderReturnControllers {

    private final GRiderCAS poGRider;
    private final LogWrapper poLogWrapper;

    public PurchaseOrderReturnControllers(GRiderCAS applicationDriver, LogWrapper logWrapper) {
        poGRider = applicationDriver;
        poLogWrapper = logWrapper;
    }

    public PurchaseOrderReturn PurchaseOrderReturn() {
        if (!driverSet("PurchaseOrderReturn")) {
            return null;
        }
        PurchaseOrderReturn loController = new PurchaseOrderReturn();
        loController.setApplicationDriver(poGRider);
        loController.setBranchCode(poGRider.getBranchCode());
        loController.setVerifyEntryNo(true);
        loController.setWithParent(false);
        loController.setLogWrapper(poLogWrapper);
        return loController;
    }

    private boolean driverSet(String fsName) {
        if (poGRider == null && poLogWrapper != null) {
            poLogWrapper.severe("PurchaseOrderReturnControllers." + fsName + ": Application driver is not set.");
        }
        return poGRider != null;
    }
}
