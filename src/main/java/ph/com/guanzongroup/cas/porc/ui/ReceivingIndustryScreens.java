package ph.com.guanzongroup.cas.porc.ui;

/**
 * The industries' Purchase Receiving, SI Posting, PO Return, Return Posting and PO
 * Replacement screens: the General screens
 * with an industry {@link ReceivingProfile} (integsys had a copy of each screen per
 * industry). cas-app creates a screen from its class, so each profile has a small
 * class per screen; {@link ReceivingScreens} registers them under the industries'
 * integsys menu objects.
 */
public final class ReceivingIndustryScreens {

    private ReceivingIndustryScreens() {
    }

    /** SP Car, SP MC, Monarch Hospitality: DeliveryAcceptance_Entry. */
    public static class ReceivingEntrySpareParts extends DeliveryAcceptance_EntryController {

        public ReceivingEntrySpareParts() {
            super(ReceivingProfile.SPARE_PARTS);
        }
    }

    /** SP Car, SP MC, Monarch Hospitality: DeliveryAcceptance_Confirmation. */
    public static class ReceivingConfirmationSpareParts extends DeliveryAcceptance_ConfirmationController {

        public ReceivingConfirmationSpareParts() {
            super(ReceivingProfile.SPARE_PARTS);
        }
    }

    /** SP Car, SP MC, Monarch Hospitality: DeliveryAcceptance_History. */
    public static class ReceivingHistorySpareParts extends DeliveryAcceptance_HistoryController {

        public ReceivingHistorySpareParts() {
            super(ReceivingProfile.SPARE_PARTS);
        }
    }

    /** SP Car, SP MC, Monarch Hospitality: SIPosting_Entry. */
    public static class SIPostingEntrySpareParts extends SIPosting_EntryController {

        public SIPostingEntrySpareParts() {
            super(ReceivingProfile.SPARE_PARTS);
        }
    }

    /** SP Car, SP MC, Monarch Hospitality: SIPosting_Confirmation. */
    public static class SIPostingConfirmationSpareParts extends SIPosting_ConfirmationController {

        public SIPostingConfirmationSpareParts() {
            super(ReceivingProfile.SPARE_PARTS);
        }
    }

    /** SP Car, SP MC, Monarch Hospitality: SIPosting_Verification. */
    public static class SIPostingVerificationSpareParts extends SIPosting_VerificationController {

        public SIPostingVerificationSpareParts() {
            super(ReceivingProfile.SPARE_PARTS);
        }
    }

    /** SP Car, SP MC, Monarch Hospitality: SIPosting_. */
    public static class SIPostingPostingSpareParts extends SIPosting_Controller {

        public SIPostingPostingSpareParts() {
            super(ReceivingProfile.SPARE_PARTS);
        }
    }

    /** SP Car, SP MC, Monarch Hospitality: SIPosting_History. */
    public static class SIPostingHistorySpareParts extends SIPosting_HistoryController {

        public SIPostingHistorySpareParts() {
            super(ReceivingProfile.SPARE_PARTS);
        }
    }

    /** LP, Monarch Food: DeliveryAcceptance_Entry. */
    public static class ReceivingEntryFood extends DeliveryAcceptance_EntryController {

        public ReceivingEntryFood() {
            super(ReceivingProfile.FOOD);
        }
    }

    /** LP, Monarch Food: DeliveryAcceptance_Confirmation. */
    public static class ReceivingConfirmationFood extends DeliveryAcceptance_ConfirmationController {

        public ReceivingConfirmationFood() {
            super(ReceivingProfile.FOOD);
        }
    }

    /** LP, Monarch Food: DeliveryAcceptance_History. */
    public static class ReceivingHistoryFood extends DeliveryAcceptance_HistoryController {

        public ReceivingHistoryFood() {
            super(ReceivingProfile.FOOD);
        }
    }

    /** LP, Monarch Food: SIPosting_Entry. */
    public static class SIPostingEntryFood extends SIPosting_EntryController {

        public SIPostingEntryFood() {
            super(ReceivingProfile.FOOD);
        }
    }

    /** LP, Monarch Food: SIPosting_Confirmation. */
    public static class SIPostingConfirmationFood extends SIPosting_ConfirmationController {

        public SIPostingConfirmationFood() {
            super(ReceivingProfile.FOOD);
        }
    }

    /** LP, Monarch Food: SIPosting_Verification. */
    public static class SIPostingVerificationFood extends SIPosting_VerificationController {

        public SIPostingVerificationFood() {
            super(ReceivingProfile.FOOD);
        }
    }

    /** LP, Monarch Food: SIPosting_. */
    public static class SIPostingPostingFood extends SIPosting_Controller {

        public SIPostingPostingFood() {
            super(ReceivingProfile.FOOD);
        }
    }

    /** LP, Monarch Food: SIPosting_History. */
    public static class SIPostingHistoryFood extends SIPosting_HistoryController {

        public SIPostingHistoryFood() {
            super(ReceivingProfile.FOOD);
        }
    }

    /** MC: DeliveryAcceptance_Entry. */
    public static class ReceivingEntryUnits extends DeliveryAcceptance_EntryController {

        public ReceivingEntryUnits() {
            super(ReceivingProfile.UNITS);
        }
    }

    /** MC: DeliveryAcceptance_Confirmation. */
    public static class ReceivingConfirmationUnits extends DeliveryAcceptance_ConfirmationController {

        public ReceivingConfirmationUnits() {
            super(ReceivingProfile.UNITS);
        }
    }

    /** MC: DeliveryAcceptance_History. */
    public static class ReceivingHistoryUnits extends DeliveryAcceptance_HistoryController {

        public ReceivingHistoryUnits() {
            super(ReceivingProfile.UNITS);
        }
    }

    /** MC: SIPosting_Entry. */
    public static class SIPostingEntryUnits extends SIPosting_EntryController {

        public SIPostingEntryUnits() {
            super(ReceivingProfile.UNITS);
        }
    }

    /** MC: SIPosting_Confirmation. */
    public static class SIPostingConfirmationUnits extends SIPosting_ConfirmationController {

        public SIPostingConfirmationUnits() {
            super(ReceivingProfile.UNITS);
        }
    }

    /** MC: SIPosting_Verification. */
    public static class SIPostingVerificationUnits extends SIPosting_VerificationController {

        public SIPostingVerificationUnits() {
            super(ReceivingProfile.UNITS);
        }
    }

    /** MC: SIPosting_. */
    public static class SIPostingPostingUnits extends SIPosting_Controller {

        public SIPostingPostingUnits() {
            super(ReceivingProfile.UNITS);
        }
    }

    /** MC: SIPosting_History. */
    public static class SIPostingHistoryUnits extends SIPosting_HistoryController {

        public SIPostingHistoryUnits() {
            super(ReceivingProfile.UNITS);
        }
    }

    /** Car: DeliveryAcceptance_Entry. */
    public static class ReceivingEntryUnitsPreOwned extends DeliveryAcceptance_EntryController {

        public ReceivingEntryUnitsPreOwned() {
            super(ReceivingProfile.UNITS_PRE_OWNED);
        }
    }

    /** Car: DeliveryAcceptance_Confirmation. */
    public static class ReceivingConfirmationUnitsPreOwned extends DeliveryAcceptance_ConfirmationController {

        public ReceivingConfirmationUnitsPreOwned() {
            super(ReceivingProfile.UNITS_PRE_OWNED);
        }
    }

    /** Car: DeliveryAcceptance_History. */
    public static class ReceivingHistoryUnitsPreOwned extends DeliveryAcceptance_HistoryController {

        public ReceivingHistoryUnitsPreOwned() {
            super(ReceivingProfile.UNITS_PRE_OWNED);
        }
    }

    /** Car: SIPosting_Entry. */
    public static class SIPostingEntryUnitsPreOwned extends SIPosting_EntryController {

        public SIPostingEntryUnitsPreOwned() {
            super(ReceivingProfile.UNITS_PRE_OWNED);
        }
    }

    /** Car: SIPosting_Confirmation. */
    public static class SIPostingConfirmationUnitsPreOwned extends SIPosting_ConfirmationController {

        public SIPostingConfirmationUnitsPreOwned() {
            super(ReceivingProfile.UNITS_PRE_OWNED);
        }
    }

    /** Car: SIPosting_Verification. */
    public static class SIPostingVerificationUnitsPreOwned extends SIPosting_VerificationController {

        public SIPostingVerificationUnitsPreOwned() {
            super(ReceivingProfile.UNITS_PRE_OWNED);
        }
    }

    /** Car: SIPosting_. */
    public static class SIPostingPostingUnitsPreOwned extends SIPosting_Controller {

        public SIPostingPostingUnitsPreOwned() {
            super(ReceivingProfile.UNITS_PRE_OWNED);
        }
    }

    /** Car: SIPosting_History. */
    public static class SIPostingHistoryUnitsPreOwned extends SIPosting_HistoryController {

        public SIPostingHistoryUnitsPreOwned() {
            super(ReceivingProfile.UNITS_PRE_OWNED);
        }
    }

    /** MP, Appliances: DeliveryAcceptance_Entry. */
    public static class ReceivingEntryUnitsBarcode extends DeliveryAcceptance_EntryController {

        public ReceivingEntryUnitsBarcode() {
            super(ReceivingProfile.UNITS_BARCODE);
        }
    }

    /** MP, Appliances: DeliveryAcceptance_Confirmation. */
    public static class ReceivingConfirmationUnitsBarcode extends DeliveryAcceptance_ConfirmationController {

        public ReceivingConfirmationUnitsBarcode() {
            super(ReceivingProfile.UNITS_BARCODE);
        }
    }

    /** MP, Appliances: DeliveryAcceptance_History. */
    public static class ReceivingHistoryUnitsBarcode extends DeliveryAcceptance_HistoryController {

        public ReceivingHistoryUnitsBarcode() {
            super(ReceivingProfile.UNITS_BARCODE);
        }
    }

    /** MP, Appliances: SIPosting_Entry. */
    public static class SIPostingEntryUnitsBarcode extends SIPosting_EntryController {

        public SIPostingEntryUnitsBarcode() {
            super(ReceivingProfile.UNITS_BARCODE);
        }
    }

    /** MP, Appliances: SIPosting_Confirmation. */
    public static class SIPostingConfirmationUnitsBarcode extends SIPosting_ConfirmationController {

        public SIPostingConfirmationUnitsBarcode() {
            super(ReceivingProfile.UNITS_BARCODE);
        }
    }

    /** MP, Appliances: SIPosting_Verification. */
    public static class SIPostingVerificationUnitsBarcode extends SIPosting_VerificationController {

        public SIPostingVerificationUnitsBarcode() {
            super(ReceivingProfile.UNITS_BARCODE);
        }
    }

    /** MP, Appliances: SIPosting_. */
    public static class SIPostingPostingUnitsBarcode extends SIPosting_Controller {

        public SIPostingPostingUnitsBarcode() {
            super(ReceivingProfile.UNITS_BARCODE);
        }
    }

    /** MP, Appliances: SIPosting_History. */
    public static class SIPostingHistoryUnitsBarcode extends SIPosting_HistoryController {

        public SIPostingHistoryUnitsBarcode() {
            super(ReceivingProfile.UNITS_BARCODE);
        }
    }

    /** SP Car, SP MC, Monarch Hospitality: PurchaseOrderReturn_Entry. */
    public static class ReturnEntrySpareParts extends PurchaseOrderReturn_EntryController {

        public ReturnEntrySpareParts() {
            super(ReceivingProfile.SPARE_PARTS);
        }
    }

    /** SP Car, SP MC, Monarch Hospitality: PurchaseOrderReturn_Confirmation. */
    public static class ReturnConfirmationSpareParts extends PurchaseOrderReturn_ConfirmationController {

        public ReturnConfirmationSpareParts() {
            super(ReceivingProfile.SPARE_PARTS);
        }
    }

    /** SP Car, SP MC, Monarch Hospitality: PurchaseOrderReturn_History. */
    public static class ReturnHistorySpareParts extends PurchaseOrderReturn_HistoryController {

        public ReturnHistorySpareParts() {
            super(ReceivingProfile.SPARE_PARTS);
        }
    }

    /** SP Car, SP MC, Monarch Hospitality: POReturnPosting. */
    public static class ReturnPostingSpareParts extends POReturnPosting_Controller {

        public ReturnPostingSpareParts() {
            super(ReceivingProfile.SPARE_PARTS);
        }
    }

    /** SP Car, SP MC, Monarch Hospitality: POReturnPosting_History. */
    public static class ReturnPostingHistorySpareParts extends POReturnPosting_HistoryController {

        public ReturnPostingHistorySpareParts() {
            super(ReceivingProfile.SPARE_PARTS);
        }
    }

    /** SP Car, SP MC, Monarch Hospitality: POReplacement_Entry. */
    public static class ReplacementEntrySpareParts extends POReplacement_EntryController {

        public ReplacementEntrySpareParts() {
            super(ReceivingProfile.SPARE_PARTS);
        }
    }

    /** SP Car, SP MC, Monarch Hospitality: POReplacement_Confirmation. */
    public static class ReplacementConfirmationSpareParts extends POReplacement_ConfirmationController {

        public ReplacementConfirmationSpareParts() {
            super(ReceivingProfile.SPARE_PARTS);
        }
    }

    /** SP Car, SP MC, Monarch Hospitality: POReplacement_History. */
    public static class ReplacementHistorySpareParts extends POReplacement_HistoryController {

        public ReplacementHistorySpareParts() {
            super(ReceivingProfile.SPARE_PARTS);
        }
    }

    /** LP, Monarch Food: PurchaseOrderReturn_Entry. */
    public static class ReturnEntryFood extends PurchaseOrderReturn_EntryController {

        public ReturnEntryFood() {
            super(ReceivingProfile.FOOD);
        }
    }

    /** LP, Monarch Food: PurchaseOrderReturn_Confirmation. */
    public static class ReturnConfirmationFood extends PurchaseOrderReturn_ConfirmationController {

        public ReturnConfirmationFood() {
            super(ReceivingProfile.FOOD);
        }
    }

    /** LP, Monarch Food: PurchaseOrderReturn_History. */
    public static class ReturnHistoryFood extends PurchaseOrderReturn_HistoryController {

        public ReturnHistoryFood() {
            super(ReceivingProfile.FOOD);
        }
    }

    /** LP, Monarch Food: POReturnPosting. */
    public static class ReturnPostingFood extends POReturnPosting_Controller {

        public ReturnPostingFood() {
            super(ReceivingProfile.FOOD);
        }
    }

    /** LP, Monarch Food: POReturnPosting_History. */
    public static class ReturnPostingHistoryFood extends POReturnPosting_HistoryController {

        public ReturnPostingHistoryFood() {
            super(ReceivingProfile.FOOD);
        }
    }

    /** LP, Monarch Food: POReplacement_Entry. */
    public static class ReplacementEntryFood extends POReplacement_EntryController {

        public ReplacementEntryFood() {
            super(ReceivingProfile.FOOD);
        }
    }

    /** LP, Monarch Food: POReplacement_Confirmation. */
    public static class ReplacementConfirmationFood extends POReplacement_ConfirmationController {

        public ReplacementConfirmationFood() {
            super(ReceivingProfile.FOOD);
        }
    }

    /** LP, Monarch Food: POReplacement_History. */
    public static class ReplacementHistoryFood extends POReplacement_HistoryController {

        public ReplacementHistoryFood() {
            super(ReceivingProfile.FOOD);
        }
    }

    /** MC: PurchaseOrderReturn_Entry. */
    public static class ReturnEntryUnits extends PurchaseOrderReturn_EntryController {

        public ReturnEntryUnits() {
            super(ReceivingProfile.UNITS);
        }
    }

    /** MC: PurchaseOrderReturn_Confirmation. */
    public static class ReturnConfirmationUnits extends PurchaseOrderReturn_ConfirmationController {

        public ReturnConfirmationUnits() {
            super(ReceivingProfile.UNITS);
        }
    }

    /** MC: PurchaseOrderReturn_History. */
    public static class ReturnHistoryUnits extends PurchaseOrderReturn_HistoryController {

        public ReturnHistoryUnits() {
            super(ReceivingProfile.UNITS);
        }
    }

    /** MC: POReturnPosting. */
    public static class ReturnPostingUnits extends POReturnPosting_Controller {

        public ReturnPostingUnits() {
            super(ReceivingProfile.UNITS);
        }
    }

    /** MC: POReturnPosting_History. */
    public static class ReturnPostingHistoryUnits extends POReturnPosting_HistoryController {

        public ReturnPostingHistoryUnits() {
            super(ReceivingProfile.UNITS);
        }
    }

    /** MC: POReplacement_Entry. */
    public static class ReplacementEntryUnits extends POReplacement_EntryController {

        public ReplacementEntryUnits() {
            super(ReceivingProfile.UNITS);
        }
    }

    /** MC: POReplacement_Confirmation. */
    public static class ReplacementConfirmationUnits extends POReplacement_ConfirmationController {

        public ReplacementConfirmationUnits() {
            super(ReceivingProfile.UNITS);
        }
    }

    /** MC: POReplacement_History. */
    public static class ReplacementHistoryUnits extends POReplacement_HistoryController {

        public ReplacementHistoryUnits() {
            super(ReceivingProfile.UNITS);
        }
    }

    /** Car: PurchaseOrderReturn_Entry. */
    public static class ReturnEntryUnitsPreOwned extends PurchaseOrderReturn_EntryController {

        public ReturnEntryUnitsPreOwned() {
            super(ReceivingProfile.UNITS_PRE_OWNED);
        }
    }

    /** Car: PurchaseOrderReturn_Confirmation. */
    public static class ReturnConfirmationUnitsPreOwned extends PurchaseOrderReturn_ConfirmationController {

        public ReturnConfirmationUnitsPreOwned() {
            super(ReceivingProfile.UNITS_PRE_OWNED);
        }
    }

    /** Car: PurchaseOrderReturn_History. */
    public static class ReturnHistoryUnitsPreOwned extends PurchaseOrderReturn_HistoryController {

        public ReturnHistoryUnitsPreOwned() {
            super(ReceivingProfile.UNITS_PRE_OWNED);
        }
    }

    /** Car: POReturnPosting. */
    public static class ReturnPostingUnitsPreOwned extends POReturnPosting_Controller {

        public ReturnPostingUnitsPreOwned() {
            super(ReceivingProfile.UNITS_PRE_OWNED);
        }
    }

    /** Car: POReturnPosting_History. */
    public static class ReturnPostingHistoryUnitsPreOwned extends POReturnPosting_HistoryController {

        public ReturnPostingHistoryUnitsPreOwned() {
            super(ReceivingProfile.UNITS_PRE_OWNED);
        }
    }

    /** Car: POReplacement_Entry. */
    public static class ReplacementEntryUnitsPreOwned extends POReplacement_EntryController {

        public ReplacementEntryUnitsPreOwned() {
            super(ReceivingProfile.UNITS_PRE_OWNED);
        }
    }

    /** Car: POReplacement_Confirmation. */
    public static class ReplacementConfirmationUnitsPreOwned extends POReplacement_ConfirmationController {

        public ReplacementConfirmationUnitsPreOwned() {
            super(ReceivingProfile.UNITS_PRE_OWNED);
        }
    }

    /** Car: POReplacement_History. */
    public static class ReplacementHistoryUnitsPreOwned extends POReplacement_HistoryController {

        public ReplacementHistoryUnitsPreOwned() {
            super(ReceivingProfile.UNITS_PRE_OWNED);
        }
    }

    /** MP, Appliances: PurchaseOrderReturn_Entry. */
    public static class ReturnEntryUnitsBarcode extends PurchaseOrderReturn_EntryController {

        public ReturnEntryUnitsBarcode() {
            super(ReceivingProfile.UNITS_BARCODE);
        }
    }

    /** MP, Appliances: PurchaseOrderReturn_Confirmation. */
    public static class ReturnConfirmationUnitsBarcode extends PurchaseOrderReturn_ConfirmationController {

        public ReturnConfirmationUnitsBarcode() {
            super(ReceivingProfile.UNITS_BARCODE);
        }
    }

    /** MP, Appliances: PurchaseOrderReturn_History. */
    public static class ReturnHistoryUnitsBarcode extends PurchaseOrderReturn_HistoryController {

        public ReturnHistoryUnitsBarcode() {
            super(ReceivingProfile.UNITS_BARCODE);
        }
    }

    /** MP, Appliances: POReturnPosting. */
    public static class ReturnPostingUnitsBarcode extends POReturnPosting_Controller {

        public ReturnPostingUnitsBarcode() {
            super(ReceivingProfile.UNITS_BARCODE);
        }
    }

    /** MP, Appliances: POReturnPosting_History. */
    public static class ReturnPostingHistoryUnitsBarcode extends POReturnPosting_HistoryController {

        public ReturnPostingHistoryUnitsBarcode() {
            super(ReceivingProfile.UNITS_BARCODE);
        }
    }

    /** MP, Appliances: POReplacement_Entry. */
    public static class ReplacementEntryUnitsBarcode extends POReplacement_EntryController {

        public ReplacementEntryUnitsBarcode() {
            super(ReceivingProfile.UNITS_BARCODE);
        }
    }

    /** MP, Appliances: POReplacement_Confirmation. */
    public static class ReplacementConfirmationUnitsBarcode extends POReplacement_ConfirmationController {

        public ReplacementConfirmationUnitsBarcode() {
            super(ReceivingProfile.UNITS_BARCODE);
        }
    }

    /** MP, Appliances: POReplacement_History. */
    public static class ReplacementHistoryUnitsBarcode extends POReplacement_HistoryController {

        public ReplacementHistoryUnitsBarcode() {
            super(ReceivingProfile.UNITS_BARCODE);
        }
    }
}
