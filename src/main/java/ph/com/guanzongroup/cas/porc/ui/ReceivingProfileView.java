package ph.com.guanzongroup.cas.porc.ui;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

/**
 * Lays out the item part of a receiving or SI Posting screen for its
 * {@link ReceivingProfile} (what integsys' industry copies showed).
 */
final class ReceivingProfileView {

    private ReceivingProfileView() {
    }

    /** Purchase Receiving Entry / Confirmation / History. */
    static void receiving(ReceivingProfile foProfile,
            Label lblBarcode, TextField tfBarcode, Label lblDescription, TextField tfDescription,
            Label lblBrand, TextField tfBrand, Label lblModel, TextField tfModel,
            Label lblSupersede, TextField tfSupersede, Label lblExpiry, DatePicker dpExpiryDate,
            Label lblModelVariant, TextField tfModelVariant, CheckBox cbPreOwned,
            Button btnSerials, TableColumn<?, ?> tblBarcodeDetail) {
        if (!foProfile.hasBarcode()) {
            //MC / Car: Brand / Model take the Barcode / Description places
            show(false, tfBarcode, tfDescription, lblBrand, lblModel);
            lblBarcode.setText("Brand");
            lblDescription.setText("Model");
            moveTo(tfBrand, tfBarcode);
            moveTo(tfModel, tfDescription);
            tblBarcodeDetail.setText("Brand");
        }
        show(foProfile.hasSupersede(), lblSupersede, tfSupersede);
        show(foProfile.hasExpiry(), lblExpiry, dpExpiryDate);
        show(foProfile.isUnits(), lblModelVariant, tfModelVariant);
        show(foProfile.hasPreOwned(), cbPreOwned);
        if (!foProfile.hasSerials()) {
            show(false, btnSerials);
        }
    }

    /** SI Posting screens: units show the brand (MC / Car where the barcode is, MP / Appliances where the measure is). */
    static void siPosting(ReceivingProfile foProfile,
            Label lblBarcode, Label lblSupersede, TextField tfSupersede, Label lblMeasure, TextField tfMeasure,
            Label lblExpiry, DatePicker dpExpiryDate, Button btnSerials, TableColumn<?, ?> tblBarcodeDetail) {
        if (!foProfile.hasBarcode()) {
            lblBarcode.setText("Brand");
        }
        if (foProfile.isUnits()) {
            tblBarcodeDetail.setText("Brand");
        }
        if (foProfile.getItemEntry() == ReceivingProfile.ItemEntry.BARCODE_BRAND_MODEL) {
            lblMeasure.setText("Brand");
        } else {
            show(foProfile.hasMeasure(), lblMeasure, tfMeasure);
        }
        show(foProfile.hasSupersede(), lblSupersede, tfSupersede);
        show(foProfile.hasExpiry(), lblExpiry, dpExpiryDate);
        if (!foProfile.hasSerials()) {
            show(false, btnSerials);
        }
    }

    /**
     * PO Return Entry / Confirmation / History: units return by serial (integsys PurchaseOrderReturn_EntryMC / Car / MP).
     * MC / Car: engine / frame in place of barcode / description, plate (and CS for cars); MP / Appliances: IMEI.
     */
    static void poReturn(ReceivingProfile foProfile,
            Label lblBarcode, TextField tfBarcode, Label lblDescription, TextField tfDescription,
            Label lblMeasure, TextField tfMeasure, Label lblEngineNo, TextField tfEngineNo,
            Label lblFrameNo, TextField tfFrameNo, Label lblPlateNo, TextField tfPlateNo,
            Label lblCSNo, TextField tfCSNo, Label lblIMEINo, TextField tfIMEINo,
            Label lblModelVariant, TextField tfModelVariant, TableColumn<?, ?> tblBarcodeDetail) {
        boolean lbEngine = isEngineFrame(foProfile);
        show(!lbEngine, lblBarcode, tfBarcode, lblDescription, tfDescription);
        serials(foProfile, lblEngineNo, tfEngineNo, lblFrameNo, tfFrameNo, lblPlateNo, tfPlateNo,
                lblCSNo, tfCSNo, lblIMEINo, tfIMEINo, lblModelVariant, tfModelVariant, tblBarcodeDetail);
        show(foProfile.hasMeasure(), lblMeasure, tfMeasure);
    }

    /** PO Return Posting / History: the serials shown read-only where the measure is (units have none). */
    static void returnPosting(ReceivingProfile foProfile, Label lblMeasure, TextField tfMeasure,
            Label lblEngineNo, TextField tfEngineNo, Label lblFrameNo, TextField tfFrameNo,
            Label lblPlateNo, TextField tfPlateNo, Label lblCSNo, TextField tfCSNo,
            Label lblIMEINo, TextField tfIMEINo, Label lblModelVariant, TextField tfModelVariant,
            TableColumn<?, ?> tblBarcodeDetail) {
        serials(foProfile, lblEngineNo, tfEngineNo, lblFrameNo, tfFrameNo, lblPlateNo, tfPlateNo,
                lblCSNo, tfCSNo, lblIMEINo, tfIMEINo, lblModelVariant, tfModelVariant, tblBarcodeDetail);
        show(foProfile.hasMeasure(), lblMeasure, tfMeasure);
    }

    /** MC (engine / frame) and Car (vehicle) units. */
    static boolean isEngineFrame(ReceivingProfile foProfile) {
        return foProfile.getSerials() == ReceivingProfile.Serials.ENGINE_FRAME
                || foProfile.getSerials() == ReceivingProfile.Serials.VEHICLE;
    }

    private static void serials(ReceivingProfile foProfile, Label lblEngineNo, TextField tfEngineNo,
            Label lblFrameNo, TextField tfFrameNo, Label lblPlateNo, TextField tfPlateNo,
            Label lblCSNo, TextField tfCSNo, Label lblIMEINo, TextField tfIMEINo,
            Label lblModelVariant, TextField tfModelVariant, TableColumn<?, ?> tblBarcodeDetail) {
        boolean lbEngine = isEngineFrame(foProfile);
        boolean lbIMEI = foProfile.getSerials() == ReceivingProfile.Serials.IMEI;
        show(lbEngine, lblEngineNo, tfEngineNo, lblFrameNo, tfFrameNo, lblPlateNo, tfPlateNo);
        show(foProfile.getSerials() == ReceivingProfile.Serials.VEHICLE, lblCSNo, tfCSNo);
        show(lbIMEI, lblIMEINo, tfIMEINo);
        show(foProfile.isUnits(), lblModelVariant, tfModelVariant);
        if (lbEngine) {
            tblBarcodeDetail.setText("Engine No");
        } else if (lbIMEI) {
            tblBarcodeDetail.setText("Barcode / IMEI");
        }
    }

    private static void moveTo(Node foNode, Node foPlace) {
        Integer lnCol = GridPane.getColumnIndex(foPlace);
        Integer lnRow = GridPane.getRowIndex(foPlace);
        GridPane.setConstraints(foNode, lnCol == null ? 0 : lnCol, lnRow == null ? 0 : lnRow);
        Integer lnSpan = GridPane.getColumnSpan(foPlace);
        if (lnSpan != null) {
            GridPane.setColumnSpan(foNode, lnSpan);
        }
        if (foNode instanceof TextField) {
            ((TextField) foNode).setMaxWidth(Double.MAX_VALUE);
        }
    }

    static void show(boolean fbShow, Node... faNodes) {
        for (Node loNode : faNodes) {
            if (loNode != null) {
                loNode.setVisible(fbShow);
                loNode.setManaged(fbShow);
            }
        }
    }
}
