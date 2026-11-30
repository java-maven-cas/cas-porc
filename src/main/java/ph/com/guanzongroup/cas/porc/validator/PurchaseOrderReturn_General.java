package ph.com.guanzongroup.cas.porc.validator;

/**
 * PO Return rules for General and any industry without its own: the shared
 * rules without the industry check (commented out in cas-purchasing's
 * PurchaseOrderReturn_General).
 */
public class PurchaseOrderReturn_General extends PurchaseOrderReturnValidator {

    @Override
    protected boolean checksIndustry() {
        return false;
    }
}
