package ph.com.guanzongroup.cas.porc.ui;

import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.cas.porc.controller.PurchaseOrderReceiving;

/**
 * The serial window of a receiving line for a {@link ReceivingProfile}: Serial 1 / 2
 * (General), IMEI 1 / 2 (MP, Appliances), engine / frame (MC), engine / frame /
 * CS / plate (Car).
 */
final class ReceivingSerials {

    private static final String VIEWS = "/ph/com/guanzongroup/cas/porc/ui/";

    private ReceivingSerials() {
    }

    /** The window's FXML resource path. */
    static String fxml(ReceivingProfile foProfile) {
        switch (foProfile.getSerials()) {
            case ENGINE_FRAME:
                return VIEWS + "DeliveryAcceptance_SerialMC.fxml";
            case VEHICLE:
                return VIEWS + "DeliveryAcceptance_SerialCar.fxml";
            default:
                return VIEWS + "DeliveryAcceptance_Serial.fxml";
        }
    }

    /**
     * The window's controller, set up for the line.
     *
     * @param fbFinancing as the screens' isFinancing(true) (view only: SI Posting, History)
     */
    static Object controller(ReceivingProfile foProfile, GRiderCAS foApp, PurchaseOrderReceiving foReceiving,
            int fnEntryNo, boolean fbFinancing) {
        switch (foProfile.getSerials()) {
            case ENGINE_FRAME: {
                DeliveryAcceptance_SerialMCController loController = new DeliveryAcceptance_SerialMCController();
                loController.setGRider(foApp);
                loController.setObject(foReceiving);
                loController.setEntryNo(fnEntryNo);
                if (fbFinancing) {
                    loController.isFinancing(true);
                }
                return loController;
            }
            case VEHICLE: {
                DeliveryAcceptance_SerialCarController loController = new DeliveryAcceptance_SerialCarController();
                loController.setGRider(foApp);
                loController.setObject(foReceiving);
                loController.setEntryNo(fnEntryNo);
                if (fbFinancing) {
                    loController.isFinancing(true);
                }
                return loController;
            }
            default: {
                DeliveryAcceptance_SerialController loController = new DeliveryAcceptance_SerialController();
                loController.setGRider(foApp);
                loController.setObject(foReceiving);
                loController.setEntryNo(fnEntryNo);
                loController.setImei(foProfile.getSerials() == ReceivingProfile.Serials.IMEI);
                if (fbFinancing) {
                    loController.isFinancing(true);
                }
                return loController;
            }
        }
    }
}
