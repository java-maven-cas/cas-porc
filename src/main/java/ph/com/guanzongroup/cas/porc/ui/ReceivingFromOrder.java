package ph.com.guanzongroup.cas.porc.ui;

import java.util.HashMap;
import java.util.Map;
import ph.com.guanzongroup.cas.porc.controller.PurchaseOrderReceiving;
import ph.com.guanzongroup.cas.porc.model.Model_POR_Detail;

/**
 * Receiving a PO from PO History: the receiving's rows copied from the PO keep
 * only what is still undelivered.
 */
final class ReceivingFromOrder {

    private ReceivingFromOrder() {
    }

    /**
     * Caps the rows of the PO at the undelivered quantity per stock (several
     * rows of one stock share it, in order) and drops the rows with nothing
     * left; the other rows are renumbered.
     *
     * @param faLeft undelivered quantity per stock ID (PurchaseOrderReceivingCheck.remainingByStock)
     */
    static void limitToUndelivered(PurchaseOrderReceiving foReceiving, String fsOrderNo, Map<String, Double> faLeft) {
        Map<String, Double> laLeft = new HashMap<>(faLeft);
        for (int lnRow = 0; lnRow < foReceiving.getDetailCount(); lnRow++) {
            Model_POR_Detail loRow = foReceiving.Detail(lnRow);
            if (!fsOrderNo.equals(loRow.getOrderNo())) {
                continue;
            }
            double lnLeft = laLeft.getOrDefault(loRow.getStockId(), 0.0);
            double lnQty = Math.min(number(loRow.getOrderQty()), lnLeft);
            laLeft.put(loRow.getStockId(), lnLeft - lnQty);
            if (lnQty <= 0.00001) {
                foReceiving.Detail().remove(lnRow);
                lnRow--;
                continue;
            }
            loRow.setOrderQty(lnQty);
            loRow.setWhCount(lnQty);
        }
        for (int lnRow = 0; lnRow < foReceiving.getDetailCount(); lnRow++) {
            foReceiving.Detail(lnRow).setEntryNo(lnRow + 1);
        }
    }

    private static double number(Number fnValue) {
        return fnValue == null ? 0 : fnValue.doubleValue();
    }
}
