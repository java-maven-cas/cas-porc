package ph.com.guanzongroup.cas.porc.services;

import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.cas.porc.model.Model_POReturn_Master;
import ph.com.guanzongroup.cas.porc.model.Model_POReturn_Detail;

/**
 * Creates the return models (same names as cas-purchasing's PurchaseOrderReturnModels). Each call gives
 * a new model: the old factory kept one per factory, so two callers of the
 * same factory shared one record.
 */
public class PurchaseOrderReturnModels {

    private final GRiderCAS poGRider;

    public PurchaseOrderReturnModels(GRiderCAS applicationDriver) {
        poGRider = applicationDriver;
    }

    public Model_POReturn_Master PurchaseOrderReturnMaster() {
        return init(new Model_POReturn_Master(), "Model_PO_Return_Master", "PO_Return_Master");
    }

    public Model_POReturn_Detail PurchaseOrderReturnDetails() {
        return init(new Model_POReturn_Detail(), "Model_PO_Return_Detail", "PO_Return_Detail");
    }

    private <T extends Model> T init(T foModel, String fsXML, String fsTable) {
        if (poGRider == null) {
            System.err.println("PurchaseOrderReturnModels." + fsTable + ": Application driver is not set.");
            return null;
        }
        foModel.setApplicationDriver(poGRider);
        foModel.setXML(fsXML);
        foModel.setTableName(fsTable);
        foModel.initialize();
        return foModel;
    }
}
