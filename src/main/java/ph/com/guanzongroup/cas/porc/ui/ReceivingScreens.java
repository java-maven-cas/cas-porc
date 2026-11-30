package ph.com.guanzongroup.cas.porc.ui;

import java.util.ArrayList;
import java.util.List;
import org.guanzon.appdriver.agent.screen.ScreenAction;
import org.guanzon.appdriver.agent.screen.ScreenEntry;
import org.guanzon.appdriver.agent.screen.ScreenProvider;
import ph.com.guanzongroup.cas.po.controller.PurchaseOrderReceivingCheck;

/**
 * The purchase receiving screens cas-app opens (General), by the integsys menu
 * objects (xxxSysMenuOthers.sObjectNm) of the screens they replace: entry,
 * confirmation, history and the receiving reports, and the SI posting screens
 * (entry, confirmation, verification, posting, history).
 *
 * <ul>
 * <li>Entry also registers {@link PurchaseOrderReceivingCheck#SCREEN_KEY}, so
 * PO History's Receive button opens it and calls
 * {@code receivePurchaseOrder(poNo)}.</li>
 * <li>History claims the "Unposted PO Receiving" and "Unpaid PO Receiving"
 * monitors: a click there opens the receiving in History
 * ({@code retrieveBySystemMonitor}).</li>
 * </ul>
 */
public class ReceivingScreens implements ScreenProvider {

    private static final String INTEGSYS = "ph.com.guanzongroup.integsys.views.";
    private static final String FXML = "/ph/com/guanzongroup/cas/porc/ui/";

    //the buttons user access can allow or deny; each screen hides the denied ones with
    //ScreenAccess in initialize(). Keep the keys the same in both places.
    static final ScreenAction NEW = ScreenAction.of("NEW", "New");
    static final ScreenAction UPDATE = ScreenAction.of("UPDATE", "Update");
    static final ScreenAction CONFIRM = ScreenAction.of("CONFIRM", "Confirm");
    static final ScreenAction RETURN = ScreenAction.of("RETURN", "Return");
    static final ScreenAction VOID = ScreenAction.of("VOID", "Void");
    static final ScreenAction ATTACH = ScreenAction.of("ATTACH", "Add / remove attachments");
    static final ScreenAction VERIFY = ScreenAction.of("VERIFY", "Verify");
    static final ScreenAction POST = ScreenAction.of("POST", "Post");

    /** System monitors whose transactions History opens. */
    static final String[] MONITORS = {"Unposted PO Receiving", "Unpaid PO Receiving"};

    @Override
    public String getModule() {
        return "cas-porc";
    }

    @Override
    public List<ScreenEntry> getScreens() {
        List<ScreenEntry> laScreens = new ArrayList<>();
        laScreens.add(ScreenEntry.of(DeliveryAcceptance_EntryController.class,
                FXML + "DeliveryAcceptance_Entry.fxml", INTEGSYS + "DeliveryAcceptance_EntryController",
                PurchaseOrderReceivingCheck.SCREEN_KEY)
                .withActions(NEW, UPDATE, ATTACH));
        laScreens.add(ScreenEntry.of(DeliveryAcceptance_ConfirmationController.class,
                FXML + "DeliveryAcceptance_Confirmation.fxml", INTEGSYS + "DeliveryAcceptance_ConfirmationController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(DeliveryAcceptance_HistoryController.class,
                FXML + "DeliveryAcceptance_History.fxml", INTEGSYS + "DeliveryAcceptance_HistoryController")
                .withMonitors(MONITORS));
        laScreens.add(ScreenEntry.of(PurchaseOrderReceivingReportsController.class,
                FXML + "PurchaseOrderReceivingReports.fxml", INTEGSYS + "PurchaseOrderReceivingReportsController"));
        //SI posting (the supplier's invoice on a confirmed receiving, then its journal)
        laScreens.add(ScreenEntry.of(SIPosting_EntryController.class,
                FXML + "SIPosting_Entry.fxml", INTEGSYS + "SIPosting_EntryController")
                .withActions(UPDATE));
        laScreens.add(ScreenEntry.of(SIPosting_ConfirmationController.class,
                FXML + "SIPosting_Confirmation.fxml", INTEGSYS + "SIPosting_ConfirmationController")
                .withActions(UPDATE, CONFIRM));
        laScreens.add(ScreenEntry.of(SIPosting_VerificationController.class,
                FXML + "SIPosting_Verification.fxml", INTEGSYS + "SIPosting_VerificationController")
                .withActions(UPDATE, VERIFY));
        laScreens.add(ScreenEntry.of(SIPosting_Controller.class,
                FXML + "SIPosting.fxml", INTEGSYS + "SIPosting_Controller")
                .withActions(UPDATE, POST, RETURN));
        laScreens.add(ScreenEntry.of(SIPosting_HistoryController.class,
                FXML + "SIPosting_History.fxml", INTEGSYS + "SIPosting_HistoryController"));
        return laScreens;
    }
}
