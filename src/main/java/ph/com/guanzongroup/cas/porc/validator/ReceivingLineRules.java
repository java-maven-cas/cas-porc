package ph.com.guanzongroup.cas.porc.validator;

import java.util.List;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;

/**
 * Industry receiving rules that need no database (WI-0021, owner decisions
 * 2026-12-14 in "PO Receiving - Final Rules.xlsx").
 */
public final class ReceivingLineRules {

    /** RC-ISS-09: same wording style as the direct-PO rule in cas-po. */
    public static final String DIRECT_REASON = "A direct receiving needs a reason. Please enter it in Remarks.";

    private ReceivingLineRules() {
    }

    /**
     * A regular receiving is direct when none of its item lines comes from a
     * purchase order. Lines with no item are ignored. Replacement and the other
     * purposes have their own source documents, so they are never direct.
     */
    public static boolean isDirect(String fsPurpose, List<String> faStockIds, List<String> faOrderNos) {
        if (fsPurpose != null && !fsPurpose.isEmpty()
                && !PurchaseOrderReceivingStatus.Purpose.REGULAR.equals(fsPurpose)) {
            return false;
        }
        boolean lbHasItem = false;
        for (int lnCtr = 0; lnCtr < faStockIds.size(); lnCtr++) {
            if (isBlank(faStockIds.get(lnCtr))) {
                continue;
            }
            lbHasItem = true;
            if (!isBlank(faOrderNos.get(lnCtr))) {
                return false;
            }
        }
        return lbHasItem;
    }

    /** RC-ISS-09: a direct receiving must carry a reason in Remarks. */
    public static JSONObject checkDirectReason(String fsPurpose, List<String> faStockIds, List<String> faOrderNos,
            String fsRemarks) {
        JSONObject loJSON = new JSONObject();
        if (isDirect(fsPurpose, faStockIds, faOrderNos) && isBlank(fsRemarks)) {
            loJSON.put("result", "error");
            loJSON.put("message", DIRECT_REASON);
            return loJSON;
        }
        loJSON.put("result", "success");
        return loJSON;
    }

    private static boolean isBlank(String fsValue) {
        return fsValue == null || fsValue.trim().isEmpty();
    }
}
