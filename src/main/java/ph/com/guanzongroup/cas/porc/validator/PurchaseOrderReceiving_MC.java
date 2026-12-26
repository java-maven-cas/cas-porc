package ph.com.guanzongroup.cas.porc.validator;

import java.util.ArrayList;
import java.util.List;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.cas.porc.model.Model_POR_Detail;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;

/**
 * Motorcycle receiving rules: the shared rules plus the MC decisions of
 * WI-0021 (owner, 2026-12-14). RC-ISS-09: a direct receiving needs a reason
 * in Remarks before it can be confirmed.
 */
public class PurchaseOrderReceiving_MC extends PurchaseOrderReceivingValidator {

    @Override
    public JSONObject validate() {
        JSONObject loJSON = super.validate();
        if (loJSON == null || !"success".equals((String) loJSON.get("result"))
                || !PurchaseOrderReceivingStatus.CONFIRMED.equals(psTranStat)) {
            return loJSON;
        }

        List<String> laStockIds = new ArrayList<>();
        List<String> laOrderNos = new ArrayList<>();
        for (Model_POR_Detail loDetail : poDetail) {
            laStockIds.add(loDetail.getStockId());
            laOrderNos.add(loDetail.getOrderNo());
        }
        return ReceivingLineRules.checkDirectReason(poMaster.getPurpose(), laStockIds, laOrderNos,
                poMaster.getRemarks());
    }
}
