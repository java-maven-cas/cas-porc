package ph.com.guanzongroup.cas.porc.services;

import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.cas.porc.model.Model_POR_Master;
import ph.com.guanzongroup.cas.porc.model.Model_POR_Detail;
import ph.com.guanzongroup.cas.porc.model.Model_POR_Serial;

/**
 * Creates the receiving models (same names as cas-purchasing's PurchaseOrderReceivingModels). Each call gives
 * a new model: the old factory kept one per factory, so two callers of the
 * same factory shared one record.
 */
public class PurchaseOrderReceivingModels {

    private final GRiderCAS poGRider;

    public PurchaseOrderReceivingModels(GRiderCAS applicationDriver) {
        poGRider = applicationDriver;
    }

    public Model_POR_Master PurchaseOrderReceivingMaster() {
        return init(new Model_POR_Master(), "Model_PO_Receiving_Master", "PO_Receiving_Master");
    }

    public Model_POR_Detail PurchaseOrderReceivingDetails() {
        return init(new Model_POR_Detail(), "Model_PO_Receiving_Detail", "PO_Receiving_Detail");
    }

    public Model_POR_Serial PurchaseOrderReceivingSerial() {
        return init(new Model_POR_Serial(), "Model_PO_Receiving_Serial", "PO_Receiving_Serial");
    }

    private <T extends Model> T init(T foModel, String fsXML, String fsTable) {
        if (poGRider == null) {
            System.err.println("PurchaseOrderReceivingModels." + fsTable + ": Application driver is not set.");
            return null;
        }
        foModel.setApplicationDriver(poGRider);
        foModel.setXML(fsXML);
        foModel.setTableName(fsTable);
        foModel.initialize();
        return foModel;
    }
}
