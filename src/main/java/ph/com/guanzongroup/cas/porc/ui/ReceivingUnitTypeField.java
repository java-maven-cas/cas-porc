package ph.com.guanzongroup.cas.porc.ui;

import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.appdriver.agent.ShowMessageFX;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import ph.com.guanzongroup.cas.porc.controller.PurchaseOrderReceiving;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;
import ph.com.guanzongroup.cas.porc.validator.ReceivingUnitTypes;

/**
 * The Unit Type field of a receiving line (WI-0021 RC-ISS-12, RC-SF-013): shown for
 * serialized MC, MP and Vehicle lines, changeable while the receiving is Open and
 * being edited. The controller checks the same again ({@code setLineUnitType}).
 */
final class ReceivingUnitTypeField {

    /** Set while the field is being filled, so its own selection is not taken as a pick. */
    private static final String LOADING = "porc.unitType.loading";

    private ReceivingUnitTypeField() {
    }

    /** Wires the user's pick to the selected line. */
    static void init(ComboBox<String> foField, Supplier<PurchaseOrderReceiving> foTrans, IntSupplier foRow,
            String fsTitle) {
        foField.setOnAction(event -> {
            if (Boolean.TRUE.equals(foField.getProperties().get(LOADING))) {
                return;
            }
            int lnIndex = foField.getSelectionModel().getSelectedIndex();
            if (lnIndex < 0) {
                return;
            }
            JSONObject loJSON = foTrans.get().setLineUnitType(foRow.getAsInt(), String.valueOf(lnIndex));
            if (!"success".equals((String) loJSON.get("result"))) {
                ShowMessageFX.Warning(null, fsTitle, (String) loJSON.get("message"));
                load(null, foField, foTrans.get(), foRow.getAsInt());
            }
        });
    }

    /** Shows the line's unit type, or hides the field when the line has none. */
    static void load(Label foLabel, ComboBox<String> foField, PurchaseOrderReceiving foTrans, int fnRow) {
        boolean lbShow = foTrans.hasUnitType(fnRow);
        if (foLabel != null) {
            ReceivingProfileView.show(lbShow, foLabel, foField);
        }
        if (!lbShow) {
            return;
        }
        String lsIndustry = foTrans.Master().getIndustryId();
        List<String> laLabels = ReceivingUnitTypes.labels(lsIndustry);
        foField.getProperties().put(LOADING, Boolean.TRUE);
        try {
            if (!laLabels.equals(foField.getItems())) {
                foField.setItems(FXCollections.observableArrayList(laLabels));
            }
            //a code outside the list (e.g. an item-master code) shows blank until a type is picked
            int lnIndex = ReceivingUnitTypes.indexOf(lsIndustry, foTrans.Detail(fnRow).getUnitType());
            if (lnIndex < 0) {
                foField.getSelectionModel().clearSelection();
            } else {
                foField.getSelectionModel().select(lnIndex);
            }
        } finally {
            foField.getProperties().remove(LOADING);
        }
        foField.setDisable(!isChangeable(foTrans));
    }

    /** Hides the field (no line selected). */
    static void clear(Label foLabel, ComboBox<String> foField) {
        foField.getProperties().put(LOADING, Boolean.TRUE);
        try {
            foField.getSelectionModel().clearSelection();
        } finally {
            foField.getProperties().remove(LOADING);
        }
        ReceivingProfileView.show(false, foLabel, foField);
    }

    private static boolean isChangeable(PurchaseOrderReceiving foTrans) {
        return (foTrans.getEditMode() == EditMode.ADDNEW || foTrans.getEditMode() == EditMode.UPDATE)
                && PurchaseOrderReceivingStatus.OPEN.equals(foTrans.Master().getTransactionStatus());
    }
}