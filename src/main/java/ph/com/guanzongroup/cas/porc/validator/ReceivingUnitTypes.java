package ph.com.guanzongroup.cas.porc.validator;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;

/**
 * Unit type of a receiving line (PO_Receiving_Detail.cUnitType), RC-BR-024 / RC-SF-013.
 * RC-ISS-12 (owner, 2026-12-14): it starts from the item master and can be changed
 * per line while the receiving is Open; only MC, MP and Vehicle have it (RC-ISS-03).
 * The code is the label's position in its list. Owner decision 2026-12-14 (in chat):
 * the draft's code lists are used, although Inventory / Inv_Serial use another list
 * (0 LDU, 1 Regular, 2 Free, 3 Live, 4 Service, 5 RDU, 6 Others).
 */
public final class ReceivingUnitTypes {

    /** MP: 0 Regular, 1 LDU, 2 RDU, 3 Service. */
    public static final List<String> MOBILE_PHONE = Collections.unmodifiableList(
            Arrays.asList("Regular", "LDU", "RDU", "Service"));
    /** MC and Vehicle: 0 Brand New, 1 Repo, 2 BNOS. */
    public static final List<String> UNITS = Collections.unmodifiableList(
            Arrays.asList("Brand New", "Repo", "BNOS"));

    private ReceivingUnitTypes() {
    }

    /** The unit types of an industry; empty when its lines have none. */
    public static List<String> labels(String fsIndustry) {
        if (fsIndustry == null) {
            return Collections.emptyList();
        }
        switch (fsIndustry) {
            case PurchaseOrderReceivingStatus.Industry.MOBILEPHONE:
                return MOBILE_PHONE;
            case PurchaseOrderReceivingStatus.Industry.MOTORCYCLE:
            case PurchaseOrderReceivingStatus.Industry.CAR:
            case PurchaseOrderReceivingStatus.Industry.CAR_Nissan:
            case PurchaseOrderReceivingStatus.Industry.CAR_Any:
                return UNITS;
            default:
                return Collections.emptyList();
        }
    }

    /** The list position of a code, or -1 when the code is blank or not in the industry's list. */
    public static int indexOf(String fsIndustry, String fsCode) {
        if (fsCode == null || !fsCode.trim().matches("\\d")) {
            return -1;
        }
        int lnIndex = Integer.parseInt(fsCode.trim());
        return lnIndex < labels(fsIndustry).size() ? lnIndex : -1;
    }

    /** Whether a code is in the industry's list. */
    public static boolean isValid(String fsIndustry, String fsCode) {
        return indexOf(fsIndustry, fsCode) >= 0;
    }
}