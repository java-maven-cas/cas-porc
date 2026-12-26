package ph.com.guanzongroup.cas.porc.ui;

import java.util.ArrayList;
import java.util.List;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenAction;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenEntry;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenProvider;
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
 * <li>PO return (entry, confirmation, history), its posting (posting,
 * history) and PO replacement (entry, confirmation, history). Return History
 * claims "Unposted PO Return" and "Unsettled PO Return"; Replacement History
 * claims "Unposted PO Replacement".</li>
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
    static final ScreenAction PRINT = ScreenAction.of("PRINT", "Print");

    /** System monitors whose transactions History opens. */
    static final String[] MONITORS = {"Unposted PO Receiving", "Unpaid PO Receiving"};
    /** System monitors whose PO returns Return History opens. */
    static final String[] RETURN_MONITORS = {"Unposted PO Return", "Unsettled PO Return"};
    /** System monitor whose PO replacements Replacement History opens. */
    static final String[] REPLACEMENT_MONITORS = {"Unposted PO Replacement"};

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
        //PO return (goods sent back to the supplier), then its posting (the journal)
        laScreens.add(ScreenEntry.of(PurchaseOrderReturn_EntryController.class,
                FXML + "PurchaseOrderReturn_Entry.fxml", INTEGSYS + "PurchaseOrderReturn_EntryController")
                .withActions(NEW, UPDATE, ATTACH)); //WI-0025: ATTACH for the new Attachments tab
        laScreens.add(ScreenEntry.of(PurchaseOrderReturn_ConfirmationController.class,
                FXML + "PurchaseOrderReturn_Confirmation.fxml", INTEGSYS + "PurchaseOrderReturn_ConfirmationController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(PurchaseOrderReturn_HistoryController.class,
                FXML + "PurchaseOrderReturn_History.fxml", INTEGSYS + "PurchaseOrderReturn_HistoryController")
                .withMonitors(RETURN_MONITORS));
        laScreens.add(ScreenEntry.of(POReturnPosting_Controller.class,
                FXML + "POReturnPosting.fxml", INTEGSYS + "POReturnPosting_Controller")
                .withActions(UPDATE, POST));
        laScreens.add(ScreenEntry.of(POReturnPosting_HistoryController.class,
                FXML + "POReturnPosting_History.fxml", INTEGSYS + "POReturnPosting_HistoryController"));
        //WI-0025 slice 4: the PO return reports (Others > Reports; menu WI-0025-01-report-menu.sql)
        laScreens.add(ScreenEntry.of(PurchaseOrderReturnReportController.class,
                FXML + "PurchaseOrderReturnReport.fxml", INTEGSYS + "PurchaseOrderReturnReportController")
                .withActions(PRINT));
        //PO replacement (the supplier's replacement for returned goods, received like a receiving)
        laScreens.add(ScreenEntry.of(POReplacement_EntryController.class,
                FXML + "POReplacement_Entry.fxml", INTEGSYS + "POReplacement_EntryController")
                .withActions(NEW, UPDATE));
        laScreens.add(ScreenEntry.of(POReplacement_ConfirmationController.class,
                FXML + "POReplacement_Confirmation.fxml", INTEGSYS + "POReplacement_ConfirmationController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(POReplacement_HistoryController.class,
                FXML + "POReplacement_History.fxml", INTEGSYS + "POReplacement_HistoryController")
                .withMonitors(REPLACEMENT_MONITORS));
        //the industries' receiving and SI posting screens (integsys DeliveryAcceptance_EntryMC, SIPosting_MP, ...):
        //the General screens with the industry's profile; the monitors and "receive this PO" still open the General ones
        //SP Car, SP MC, Monarch Hospitality
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReceivingEntrySpareParts.class, FXML + "DeliveryAcceptance_Entry.fxml", INTEGSYS + "DeliveryAcceptance_EntrySPCarController", INTEGSYS + "DeliveryAcceptance_EntrySPMCController", INTEGSYS + "DeliveryAcceptance_EntryMonarchHospitalityController")
                .withActions(NEW, UPDATE, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReceivingConfirmationSpareParts.class, FXML + "DeliveryAcceptance_Confirmation.fxml", INTEGSYS + "DeliveryAcceptance_ConfirmationSPCarController", INTEGSYS + "DeliveryAcceptance_ConfirmationSPMCController", INTEGSYS + "DeliveryAcceptance_ConfirmationMonarchHospitalityController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReceivingHistorySpareParts.class, FXML + "DeliveryAcceptance_History.fxml", INTEGSYS + "DeliveryAcceptance_HistorySPCarController", INTEGSYS + "DeliveryAcceptance_HistorySPMCController", INTEGSYS + "DeliveryAcceptance_HistoryMonarchHospitalityController"));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingEntrySpareParts.class, FXML + "SIPosting_Entry.fxml", INTEGSYS + "SIPosting_EntrySPCarController", INTEGSYS + "SIPosting_EntrySPMCController", INTEGSYS + "SIPosting_EntryMonarchHospitalityController")
                .withActions(UPDATE));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingConfirmationSpareParts.class, FXML + "SIPosting_Confirmation.fxml", INTEGSYS + "SIPosting_ConfirmationSPCarController", INTEGSYS + "SIPosting_ConfirmationSPMCController", INTEGSYS + "SIPosting_ConfirmationMonarchHospitalityController")
                .withActions(UPDATE, CONFIRM));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingVerificationSpareParts.class, FXML + "SIPosting_Verification.fxml", INTEGSYS + "SIPosting_VerificationSPCarController", INTEGSYS + "SIPosting_VerificationSPMCController", INTEGSYS + "SIPosting_VerificationMonarchHospitalityController")
                .withActions(UPDATE, VERIFY));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingPostingSpareParts.class, FXML + "SIPosting.fxml", INTEGSYS + "SIPosting_SPCarController", INTEGSYS + "SIPosting_SPMCController", INTEGSYS + "SIPosting_MonarchHospitalityController")
                .withActions(UPDATE, POST, RETURN));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingHistorySpareParts.class, FXML + "SIPosting_History.fxml", INTEGSYS + "SIPosting_HistorySPCarController", INTEGSYS + "SIPosting_HistorySPMCController", INTEGSYS + "SIPosting_HistoryMonarchHospitalityController"));
        //LP, Monarch Food
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReceivingEntryFood.class, FXML + "DeliveryAcceptance_Entry.fxml", INTEGSYS + "DeliveryAcceptance_EntryLPController", INTEGSYS + "DeliveryAcceptance_EntryMonarchFoodController")
                .withActions(NEW, UPDATE, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReceivingConfirmationFood.class, FXML + "DeliveryAcceptance_Confirmation.fxml", INTEGSYS + "DeliveryAcceptance_ConfirmationLPController", INTEGSYS + "DeliveryAcceptance_ConfirmationMonarchFoodController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReceivingHistoryFood.class, FXML + "DeliveryAcceptance_History.fxml", INTEGSYS + "DeliveryAcceptance_HistoryLPController", INTEGSYS + "DeliveryAcceptance_HistoryMonarchFoodController"));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingEntryFood.class, FXML + "SIPosting_Entry.fxml", INTEGSYS + "SIPosting_EntryLPController", INTEGSYS + "SIPosting_EntryMonarchFoodController")
                .withActions(UPDATE));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingConfirmationFood.class, FXML + "SIPosting_Confirmation.fxml", INTEGSYS + "SIPosting_ConfirmationLPController", INTEGSYS + "SIPosting_ConfirmationMonarchFoodController")
                .withActions(UPDATE, CONFIRM));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingVerificationFood.class, FXML + "SIPosting_Verification.fxml", INTEGSYS + "SIPosting_VerificationLPController", INTEGSYS + "SIPosting_VerificationMonarchFoodController")
                .withActions(UPDATE, VERIFY));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingPostingFood.class, FXML + "SIPosting.fxml", INTEGSYS + "SIPosting_LPController", INTEGSYS + "SIPosting_MonarchFoodController")
                .withActions(UPDATE, POST, RETURN));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingHistoryFood.class, FXML + "SIPosting_History.fxml", INTEGSYS + "SIPosting_HistoryLPController", INTEGSYS + "SIPosting_HistoryMonarchFoodController"));
        //MC
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReceivingEntryUnits.class, FXML + "DeliveryAcceptance_Entry.fxml", INTEGSYS + "DeliveryAcceptance_EntryMCController")
                .withActions(NEW, UPDATE, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReceivingConfirmationUnits.class, FXML + "DeliveryAcceptance_Confirmation.fxml", INTEGSYS + "DeliveryAcceptance_ConfirmationMCController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReceivingHistoryUnits.class, FXML + "DeliveryAcceptance_History.fxml", INTEGSYS + "DeliveryAcceptance_HistoryMCController"));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingEntryUnits.class, FXML + "SIPosting_Entry.fxml", INTEGSYS + "SIPosting_EntryMCController")
                .withActions(UPDATE));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingConfirmationUnits.class, FXML + "SIPosting_Confirmation.fxml", INTEGSYS + "SIPosting_ConfirmationMCController")
                .withActions(UPDATE, CONFIRM));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingVerificationUnits.class, FXML + "SIPosting_Verification.fxml", INTEGSYS + "SIPosting_VerificationMCController")
                .withActions(UPDATE, VERIFY));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingPostingUnits.class, FXML + "SIPosting.fxml", INTEGSYS + "SIPosting_MCController")
                .withActions(UPDATE, POST, RETURN));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingHistoryUnits.class, FXML + "SIPosting_History.fxml", INTEGSYS + "SIPosting_HistoryMCController"));
        //Car
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReceivingEntryUnitsPreOwned.class, FXML + "DeliveryAcceptance_Entry.fxml", INTEGSYS + "DeliveryAcceptance_EntryCarController")
                .withActions(NEW, UPDATE, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReceivingConfirmationUnitsPreOwned.class, FXML + "DeliveryAcceptance_Confirmation.fxml", INTEGSYS + "DeliveryAcceptance_ConfirmationCarController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReceivingHistoryUnitsPreOwned.class, FXML + "DeliveryAcceptance_History.fxml", INTEGSYS + "DeliveryAcceptance_HistoryCarController"));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingEntryUnitsPreOwned.class, FXML + "SIPosting_Entry.fxml", INTEGSYS + "SIPosting_EntryCarController")
                .withActions(UPDATE));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingConfirmationUnitsPreOwned.class, FXML + "SIPosting_Confirmation.fxml", INTEGSYS + "SIPosting_ConfirmationCarController")
                .withActions(UPDATE, CONFIRM));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingVerificationUnitsPreOwned.class, FXML + "SIPosting_Verification.fxml", INTEGSYS + "SIPosting_VerificationCarController")
                .withActions(UPDATE, VERIFY));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingPostingUnitsPreOwned.class, FXML + "SIPosting.fxml", INTEGSYS + "SIPosting_CarController")
                .withActions(UPDATE, POST, RETURN));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingHistoryUnitsPreOwned.class, FXML + "SIPosting_History.fxml", INTEGSYS + "SIPosting_HistoryCarController"));
        //MP, Appliances
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReceivingEntryUnitsBarcode.class, FXML + "DeliveryAcceptance_Entry.fxml", INTEGSYS + "DeliveryAcceptance_EntryMPController", INTEGSYS + "DeliveryAcceptance_EntryAppliancesController")
                .withActions(NEW, UPDATE, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReceivingConfirmationUnitsBarcode.class, FXML + "DeliveryAcceptance_Confirmation.fxml", INTEGSYS + "DeliveryAcceptance_ConfirmationMPController", INTEGSYS + "DeliveryAcceptance_ConfirmationAppliancesController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReceivingHistoryUnitsBarcode.class, FXML + "DeliveryAcceptance_History.fxml", INTEGSYS + "DeliveryAcceptance_HistoryMPController", INTEGSYS + "DeliveryAcceptance_HistoryAppliancesController"));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingEntryUnitsBarcode.class, FXML + "SIPosting_Entry.fxml", INTEGSYS + "SIPosting_EntryMPController", INTEGSYS + "SIPosting_EntryAppliancesController")
                .withActions(UPDATE));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingConfirmationUnitsBarcode.class, FXML + "SIPosting_Confirmation.fxml", INTEGSYS + "SIPosting_ConfirmationMPController", INTEGSYS + "SIPosting_ConfirmationAppliancesController")
                .withActions(UPDATE, CONFIRM));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingVerificationUnitsBarcode.class, FXML + "SIPosting_Verification.fxml", INTEGSYS + "SIPosting_VerificationMPController", INTEGSYS + "SIPosting_VerificationAppliancesController")
                .withActions(UPDATE, VERIFY));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingPostingUnitsBarcode.class, FXML + "SIPosting.fxml", INTEGSYS + "SIPosting_MPController", INTEGSYS + "SIPosting_AppliancesController")
                .withActions(UPDATE, POST, RETURN));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.SIPostingHistoryUnitsBarcode.class, FXML + "SIPosting_History.fxml", INTEGSYS + "SIPosting_HistoryMPController", INTEGSYS + "SIPosting_HistoryAppliancesController"));
        //the industries' PO return, return posting and PO replacement screens (integsys PurchaseOrderReturn_EntryMC, POReturnPosting_Car, ...)
        //SP Car, SP MC, Monarch Hospitality
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnEntrySpareParts.class, FXML + "PurchaseOrderReturn_Entry.fxml", INTEGSYS + "PurchaseOrderReturn_EntrySPCarController", INTEGSYS + "PurchaseOrderReturn_EntrySPMCController", INTEGSYS + "PurchaseOrderReturn_EntryMonarchHospitalityController")
                .withActions(NEW, UPDATE, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnConfirmationSpareParts.class, FXML + "PurchaseOrderReturn_Confirmation.fxml", INTEGSYS + "PurchaseOrderReturn_ConfirmationSPCarController", INTEGSYS + "PurchaseOrderReturn_ConfirmationSPMCController", INTEGSYS + "PurchaseOrderReturn_ConfirmationMonarchHospitalityController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnHistorySpareParts.class, FXML + "PurchaseOrderReturn_History.fxml", INTEGSYS + "PurchaseOrderReturn_HistorySPCarController", INTEGSYS + "PurchaseOrderReturn_HistorySPMCController", INTEGSYS + "PurchaseOrderReturn_HistoryMonarchHospitalityController"));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnPostingSpareParts.class, FXML + "POReturnPosting.fxml", INTEGSYS + "POReturnPosting_SPCarController", INTEGSYS + "POReturnPosting_SPMCController", INTEGSYS + "POReturnPosting_MonarchHospitalityController")
                .withActions(UPDATE, POST));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnPostingHistorySpareParts.class, FXML + "POReturnPosting_History.fxml", INTEGSYS + "POReturnPosting_HistorySPCarController", INTEGSYS + "POReturnPosting_HistorySPMCController", INTEGSYS + "POReturnPosting_HistoryMonarchHospitalityController"));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReplacementEntrySpareParts.class, FXML + "POReplacement_Entry.fxml", INTEGSYS + "POReplacement_EntrySPCarController", INTEGSYS + "POReplacement_EntrySPMCController", INTEGSYS + "POReplacement_EntryMonarchHospitalityController")
                .withActions(NEW, UPDATE));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReplacementConfirmationSpareParts.class, FXML + "POReplacement_Confirmation.fxml", INTEGSYS + "POReplacement_ConfirmationSPCarController", INTEGSYS + "POReplacement_ConfirmationSPMCController", INTEGSYS + "POReplacement_ConfirmationMonarchHospitalityController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReplacementHistorySpareParts.class, FXML + "POReplacement_History.fxml", INTEGSYS + "POReplacement_HistorySPCarController", INTEGSYS + "POReplacement_HistorySPMCController", INTEGSYS + "POReplacement_HistoryMonarchHospitalityController"));
        //LP, Monarch Food
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnEntryFood.class, FXML + "PurchaseOrderReturn_Entry.fxml", INTEGSYS + "PurchaseOrderReturn_EntryLPController", INTEGSYS + "PurchaseOrderReturn_EntryMonarchFoodController")
                .withActions(NEW, UPDATE, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnConfirmationFood.class, FXML + "PurchaseOrderReturn_Confirmation.fxml", INTEGSYS + "PurchaseOrderReturn_ConfirmationLPController", INTEGSYS + "PurchaseOrderReturn_ConfirmationMonarchFoodController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnHistoryFood.class, FXML + "PurchaseOrderReturn_History.fxml", INTEGSYS + "PurchaseOrderReturn_HistoryLPController", INTEGSYS + "PurchaseOrderReturn_HistoryMonarchFoodController"));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnPostingFood.class, FXML + "POReturnPosting.fxml", INTEGSYS + "POReturnPosting_LPController", INTEGSYS + "POReturnPosting_MonarchFoodController")
                .withActions(UPDATE, POST));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnPostingHistoryFood.class, FXML + "POReturnPosting_History.fxml", INTEGSYS + "POReturnPosting_HistoryLPController", INTEGSYS + "POReturnPosting_HistoryMonarchFoodController"));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReplacementEntryFood.class, FXML + "POReplacement_Entry.fxml", INTEGSYS + "POReplacement_EntryLPController", INTEGSYS + "POReplacement_EntryMonarchFoodController")
                .withActions(NEW, UPDATE));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReplacementConfirmationFood.class, FXML + "POReplacement_Confirmation.fxml", INTEGSYS + "POReplacement_ConfirmationLPController", INTEGSYS + "POReplacement_ConfirmationMonarchFoodController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReplacementHistoryFood.class, FXML + "POReplacement_History.fxml", INTEGSYS + "POReplacement_HistoryLPController", INTEGSYS + "POReplacement_HistoryMonarchFoodController"));
        //MC
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnEntryUnits.class, FXML + "PurchaseOrderReturn_Entry.fxml", INTEGSYS + "PurchaseOrderReturn_EntryMCController")
                .withActions(NEW, UPDATE, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnConfirmationUnits.class, FXML + "PurchaseOrderReturn_Confirmation.fxml", INTEGSYS + "PurchaseOrderReturn_ConfirmationMCController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnHistoryUnits.class, FXML + "PurchaseOrderReturn_History.fxml", INTEGSYS + "PurchaseOrderReturn_HistoryMCController"));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnPostingUnits.class, FXML + "POReturnPosting.fxml", INTEGSYS + "POReturnPosting_MCController")
                .withActions(UPDATE, POST));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnPostingHistoryUnits.class, FXML + "POReturnPosting_History.fxml", INTEGSYS + "POReturnPosting_HistoryMCController"));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReplacementEntryUnits.class, FXML + "POReplacement_Entry.fxml", INTEGSYS + "POReplacement_EntryMCController")
                .withActions(NEW, UPDATE));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReplacementConfirmationUnits.class, FXML + "POReplacement_Confirmation.fxml", INTEGSYS + "POReplacement_ConfirmationMCController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReplacementHistoryUnits.class, FXML + "POReplacement_History.fxml", INTEGSYS + "POReplacement_HistoryMCController"));
        //Car
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnEntryUnitsPreOwned.class, FXML + "PurchaseOrderReturn_Entry.fxml", INTEGSYS + "PurchaseOrderReturn_EntryCarController")
                .withActions(NEW, UPDATE, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnConfirmationUnitsPreOwned.class, FXML + "PurchaseOrderReturn_Confirmation.fxml", INTEGSYS + "PurchaseOrderReturn_ConfirmationCarController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnHistoryUnitsPreOwned.class, FXML + "PurchaseOrderReturn_History.fxml", INTEGSYS + "PurchaseOrderReturn_HistoryCarController"));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnPostingUnitsPreOwned.class, FXML + "POReturnPosting.fxml", INTEGSYS + "POReturnPosting_CarController")
                .withActions(UPDATE, POST));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnPostingHistoryUnitsPreOwned.class, FXML + "POReturnPosting_History.fxml", INTEGSYS + "POReturnPosting_HistoryCarController"));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReplacementEntryUnitsPreOwned.class, FXML + "POReplacement_Entry.fxml", INTEGSYS + "POReplacement_EntryCarController")
                .withActions(NEW, UPDATE));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReplacementConfirmationUnitsPreOwned.class, FXML + "POReplacement_Confirmation.fxml", INTEGSYS + "POReplacement_ConfirmationCarController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReplacementHistoryUnitsPreOwned.class, FXML + "POReplacement_History.fxml", INTEGSYS + "POReplacement_HistoryCarController"));
        //MP, Appliances
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnEntryUnitsBarcode.class, FXML + "PurchaseOrderReturn_Entry.fxml", INTEGSYS + "PurchaseOrderReturn_EntryMPController", INTEGSYS + "PurchaseOrderReturn_EntryAppliancesController")
                .withActions(NEW, UPDATE, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnConfirmationUnitsBarcode.class, FXML + "PurchaseOrderReturn_Confirmation.fxml", INTEGSYS + "PurchaseOrderReturn_ConfirmationMPController", INTEGSYS + "PurchaseOrderReturn_ConfirmationAppliancesController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnHistoryUnitsBarcode.class, FXML + "PurchaseOrderReturn_History.fxml", INTEGSYS + "PurchaseOrderReturn_HistoryMPController", INTEGSYS + "PurchaseOrderReturn_HistoryAppliancesController"));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnPostingUnitsBarcode.class, FXML + "POReturnPosting.fxml", INTEGSYS + "POReturnPosting_MPController", INTEGSYS + "POReturnPosting_AppliancesController")
                .withActions(UPDATE, POST));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReturnPostingHistoryUnitsBarcode.class, FXML + "POReturnPosting_History.fxml", INTEGSYS + "POReturnPosting_HistoryMPController", INTEGSYS + "POReturnPosting_HistoryAppliancesController"));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReplacementEntryUnitsBarcode.class, FXML + "POReplacement_Entry.fxml", INTEGSYS + "POReplacement_EntryMPController", INTEGSYS + "POReplacement_EntryAppliancesController")
                .withActions(NEW, UPDATE));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReplacementConfirmationUnitsBarcode.class, FXML + "POReplacement_Confirmation.fxml", INTEGSYS + "POReplacement_ConfirmationMPController", INTEGSYS + "POReplacement_ConfirmationAppliancesController")
                .withActions(UPDATE, CONFIRM, RETURN, VOID, ATTACH));
        laScreens.add(ScreenEntry.of(ReceivingIndustryScreens.ReplacementHistoryUnitsBarcode.class, FXML + "POReplacement_History.fxml", INTEGSYS + "POReplacement_HistoryMPController", INTEGSYS + "POReplacement_HistoryAppliancesController"));
        return laScreens;
    }
}
