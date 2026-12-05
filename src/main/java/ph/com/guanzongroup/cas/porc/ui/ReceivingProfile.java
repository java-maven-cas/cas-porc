package ph.com.guanzongroup.cas.porc.ui;

/**
 * What differs between the industries' Purchase Receiving and SI Posting
 * screens. integsys had a copy of each screen per industry
 * (DeliveryAcceptance_EntryMC, SIPosting_EntryMP, ...), all on the same
 * receiving controller; the copies differed only in these points. cas-porc has
 * one set of screens and registers them under every industry's menu object
 * with the profile below (see {@link ReceivingScreens}).
 */
public enum ReceivingProfile {

    /** integsys DeliveryAcceptance_* / SIPosting_* (General). */
    GENERAL(ItemEntry.BARCODE, true, true, Serials.SERIAL, true, false),
    /** SP Car, SP MC, Monarch Hospitality: no expiry date, no serials. */
    SPARE_PARTS(ItemEntry.BARCODE, true, false, Serials.NONE, false, false),
    /** LP, Monarch Food: expiry date, no serials. */
    FOOD(ItemEntry.BARCODE, true, true, Serials.NONE, false, false),
    /** MC: items by Brand then Model; engine / frame numbers. */
    UNITS(ItemEntry.BRAND_MODEL, false, false, Serials.ENGINE_FRAME, false, false),
    /** Car: as MC, engine / frame / CS / plate numbers; the receiving's Pre-Owned flag shown. */
    UNITS_PRE_OWNED(ItemEntry.BRAND_MODEL, false, false, Serials.VEHICLE, false, true),
    /** MP, Appliances: barcode and Brand / Model; IMEI 1 and 2. */
    UNITS_BARCODE(ItemEntry.BARCODE_BRAND_MODEL, false, false, Serials.IMEI, false, false);

    /** How the user picks the item of a line. */
    public enum ItemEntry {
        /** Barcode / Description (and Supersede where shown). */
        BARCODE,
        /** Barcode / Description, plus Brand and Model searches. */
        BARCODE_BRAND_MODEL,
        /** Brand, then Model (no barcode / description). */
        BRAND_MODEL
    }

    /** The serial window of a serialized line. */
    public enum Serials {
        /** No serial window (the Serials button is hidden). */
        NONE,
        /** Serial 1 / Serial 2 (DeliveryAcceptance_Serial). */
        SERIAL,
        /** IMEI 1 / IMEI 2, both required (DeliveryAcceptance_Serial as integsys' SerialMP / SerialAppliances). */
        IMEI,
        /** Engine / frame number and location (DeliveryAcceptance_SerialMC). */
        ENGINE_FRAME,
        /** Engine / frame, CS and plate numbers, location (DeliveryAcceptance_SerialCar). */
        VEHICLE
    }

    private final ItemEntry peItemEntry;
    private final boolean pbSupersede;
    private final boolean pbExpiry;
    private final Serials peSerials;
    private final boolean pbMeasure;
    private final boolean pbPreOwned;

    ReceivingProfile(ItemEntry feItemEntry, boolean fbSupersede, boolean fbExpiry, Serials feSerials,
            boolean fbMeasure, boolean fbPreOwned) {
        peItemEntry = feItemEntry;
        pbSupersede = fbSupersede;
        pbExpiry = fbExpiry;
        peSerials = feSerials;
        pbMeasure = fbMeasure;
        pbPreOwned = fbPreOwned;
    }

    public ItemEntry getItemEntry() {
        return peItemEntry;
    }

    /** Barcode / Description fields are used (not for MC / Car). */
    public boolean hasBarcode() {
        return peItemEntry != ItemEntry.BRAND_MODEL;
    }

    /** Brand / Model are searchable (units). */
    public boolean searchesBrandModel() {
        return peItemEntry != ItemEntry.BARCODE;
    }

    /** Units show the model variant; whole-number quantities. */
    public boolean isUnits() {
        return peItemEntry != ItemEntry.BARCODE;
    }

    /** The Supersede item field. */
    public boolean hasSupersede() {
        return pbSupersede;
    }

    /** The expiry date of a line. */
    public boolean hasExpiry() {
        return pbExpiry;
    }

    public Serials getSerials() {
        return peSerials;
    }

    /** Lines can have serials (the Serials button). */
    public boolean hasSerials() {
        return peSerials != Serials.NONE;
    }

    /** SI Posting shows the unit of measure (General only). */
    public boolean hasMeasure() {
        return pbMeasure;
    }

    /** The receiving's Pre-Owned check box (Car). */
    public boolean hasPreOwned() {
        return pbPreOwned;
    }
}
