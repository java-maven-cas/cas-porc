package ph.com.guanzongroup.cas.porc.integration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.sql.SQLException;
import org.json.simple.JSONObject;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import ph.com.guanzongroup.cas.porc.controller.PurchaseOrderReceiving;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;
import ph.com.guanzongroup.cas.porc.validator.ReceivingLineRules;
import ph.com.guanzongroup.cas.porc.validator.ReceivingUnitTypes;

/**
 * WI-0021 serialized receiving against the TEST database, shared by the industry
 * tests (ReceivingMotorcycleIT, ReceivingMobilePhoneIT, ReceivingVehicle*IT): a direct receiving of one
 * test unit is saved with its serial held on the receiving, reopened, refused on
 * Confirm without Remarks and when the preparer confirms, then confirmed.
 * Each subclass calls {@link #configure} from its own @BeforeClass.
 *
 * <p>It writes real records (left Confirmed, Remarks "cas-porc integration
 * test" plus the industry tag). It stops before writing unless PO_Receiving_Serial has the WI-0021
 * columns, which only the test database has.</p>
 *
 * <pre>mvn -o test -Dtest=ReceivingMotorcycleIT,ReceivingMobilePhoneIT -Dporc.it.config=D:/GGC_Maven_Systems</pre>
 *
 * <p>The approving-officer dialog is answered by the test (requestUserApproval),
 * with a sysadmin-level user of the test database; the dialog itself is not shown.</p>
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public abstract class ReceivingSerialItBase {

    static final String SUPPLIER = "M00105000001";

    /** Set by the industry test before anything runs. */
    static String REMARKS;
    static String STOCK;
    static String industry;
    static String category;
    static String label;
    /** Whether the preparer is barred from confirming (RC-ISS-05: MC, MP, Vehicle). */
    static boolean preparerBarred = true;

    static GRiderCAS app;
    static String company;
    static String location;
    private static String serial01;
    private static String serial02;
    private static String transNo;

    /**
     * Connects and sets the industry under test. Call it from the subclass's @BeforeClass.
     * @param fsLabel name used in the output, fsRemarks the Remarks that tag its records
     */
    protected static void configure(String fsLabel, String fsIndustry, String fsCategory, String fsStock,
            String fsRemarks) throws SQLException {
        label = fsLabel;
        industry = fsIndustry;
        category = fsCategory;
        STOCK = fsStock;
        REMARKS = fsRemarks;
        preparerBarred = true;
        app = ItDatabase.connect();
        String lsHolding = ItDatabase.scalar(app, "SELECT COUNT(*) n FROM information_schema.COLUMNS"
                + " WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'PO_Receiving_Serial'"
                + " AND COLUMN_NAME IN ('sSerial01','sSerial02','cUnitType','sPlateNoP')", "n");
        if (!"4".equals(lsHolding)) {
            fail("PO_Receiving_Serial has no WI-0021 columns: this is not the prepared test database. Nothing written.");
        }
        System.setProperty("user.selected.industry", industry);
        company = ItDatabase.scalar(app, "SELECT sCompnyID FROM Company ORDER BY sCompnyID LIMIT 1", "sCompnyID");
        location = ItDatabase.scalar(app, "SELECT sLocatnID FROM Inv_Location ORDER BY sLocatnID LIMIT 1", "sLocatnID");
        assertNotNull("No company in the test database", company);
        assertNotNull("No inventory location in the test database", location);
        officer = ItDatabase.scalar(app, "SELECT sUserIDxx FROM xxxSysUser WHERE nUserLevl = 64"
                + " AND sUserIDxx <> " + SQLUtil.toSQL(app.getUserID()) + " ORDER BY sUserIDxx LIMIT 1", "sUserIDxx");
        assertNotNull("No sysadmin-level officer in the test database", officer);
        System.out.println(label + " user " + app.getUserID() + " (level " + app.getUserLevel()
                + "), officer " + officer);
        long lnStamp = System.currentTimeMillis() % 100000000L;
        serial01 = "ZZIT-E" + lnStamp;
        serial02 = "ZZIT-F" + lnStamp;
    }

    /**
     * Switches the industry, category, item and Remarks tag without reconnecting
     * (ReceivingSparePartsIT runs several cases on one connection).
     */
    static void useCase(String fsLabel, String fsIndustry, String fsCategory, String fsStock, String fsRemarks) {
        label = fsLabel;
        industry = fsIndustry;
        category = fsCategory;
        STOCK = fsStock;
        REMARKS = fsRemarks;
        System.setProperty("user.selected.industry", industry);
    }

    /** The user the approval dialog answers with (the dialog itself is not shown). */
    static String dialogUser;
    static int dialogLevel;
    static String officer;

    /** A receiving whose approval dialog answers with dialogUser / dialogLevel. */
    static PurchaseOrderReceiving controller() {
        PurchaseOrderReceiving loCtl = new PurchaseOrderReceiving() {
            @Override
            protected JSONObject requestUserApproval() {
                JSONObject loJSON = new JSONObject();
                if (dialogUser == null) {
                    loJSON.put("result", "error");
                    loJSON.put("message", "No approving officer in this test step.");
                    return loJSON;
                }
                loJSON.put("result", "success");
                loJSON.put("sUserIDxx", dialogUser);
                loJSON.put("nUserLevl", String.valueOf(dialogLevel));
                return loJSON;
            }

            @Override
            protected void showWarning(String fsMessage, String fsTitle) {
                System.out.println(label + " warning: " + fsMessage);
            }
        };
        //set up as PurchaseOrderReceivingControllers does
        loCtl.setApplicationDriver(app);
        loCtl.setBranchCode(app.getBranchCode());
        loCtl.setVerifyEntryNo(true);
        loCtl.setWithParent(false);
        loCtl.setLogWrapper(null);
        assertOk(loCtl.InitTransaction());
        loCtl.setIndustryId(industry);
        loCtl.setCompanyId(company);
        loCtl.setCategoryId(category);
        return loCtl;
    }

    /** Opens the receiving and loads each line's serials, as the Confirmation screen does. */
    private static void open(PurchaseOrderReceiving foCtl) throws Exception {
        open(foCtl, transNo);
    }

    static void open(PurchaseOrderReceiving foCtl, String fsTransNo) throws Exception {
        assertOk(foCtl.OpenTransaction(fsTransNo));
        for (int lnCtr = 0; lnCtr < foCtl.getDetailCount(); lnCtr++) {
            if (foCtl.Detail(lnCtr).getStockId() != null && !foCtl.Detail(lnCtr).getStockId().isEmpty()) {
                assertOk(foCtl.getPurchaseOrderReceivingSerial(foCtl.Detail(lnCtr).getEntryNo()));
            }
        }
    }

    static void assertOk(JSONObject foJSON) {
        assertNotNull(foJSON);
        assertEquals(String.valueOf(foJSON.get("message")), "success", foJSON.get("result"));
    }

    static String scalar(String fsSQL, String fsColumn) throws SQLException {
        return ItDatabase.scalar(app, fsSQL, fsColumn);
    }

    /** A test CS No for a unit (Inv_Serial_Registration.sCStckrNo is 10 characters). */
    private static String csFor(String fsSerial01) {
        return "ZC" + String.format("%08d", Math.abs(fsSerial01.hashCode() % 100000000));
    }

    /** Saves a direct receiving of one serialized unit (Open) and returns its number. */
    private static String saveReceiving(String fsSerial01, String fsSerial02) throws Exception {
        PurchaseOrderReceiving loCtl = controller();
        assertOk(loCtl.NewTransaction());
        loCtl.Master().setIndustryId(industry);
        loCtl.Master().setCompanyId(company);
        loCtl.Master().setCategoryCode(category);
        loCtl.Master().setSupplierId(SUPPLIER);
        loCtl.Master().setReferenceNo("ZZIT" + (System.currentTimeMillis() % 100000000L));
        loCtl.Master().setRemarks(REMARKS);

        loCtl.Detail(0).setStockId(STOCK);
        loCtl.Detail(0).setUnitType("0");
        loCtl.Detail(0).isSerialized(true);
        loCtl.Detail(0).setQuantity(1);
        loCtl.Detail(0).setUnitPrce(1000);
        assertOk(loCtl.getPurchaseOrderReceivingSerial(1));
        assertEquals(1, loCtl.getPurchaseOrderReceivingSerialCount());
        loCtl.PurchaseOrderReceivingSerialList(0).setSerial01(fsSerial01);
        loCtl.PurchaseOrderReceivingSerialList(0).setSerial02(fsSerial02);
        loCtl.PurchaseOrderReceivingSerialList(0).setLocationId(location);
        if (PurchaseOrderReceivingStatus.Category.CAR.equals(category)) {
            //a vehicle needs a CS or Plate No (existing rule)
            loCtl.PurchaseOrderReceivingSerialList(0).setConductionStickerNo(csFor(fsSerial01));
        }

        dialogUser = officer; //a direct receiving saved by an encoder asks for an officer (existing rule)
        dialogLevel = 64;
        assertOk(loCtl.SaveTransaction());
        dialogUser = null;
        System.out.println(label + " receiving " + loCtl.Master().getTransactionNo() + ", serial " + fsSerial01);
        return loCtl.Master().getTransactionNo();
    }

    /** Confirms a receiving as an officer who did not prepare it. */
    static JSONObject confirmAsOfficer(String fsTransNo) throws Exception {
        PurchaseOrderReceiving loCtl = controller();
        open(loCtl, fsTransNo);
        dialogUser = officer;
        dialogLevel = 64;
        try {
            return loCtl.ConfirmTransaction(REMARKS);
        } finally {
            dialogUser = null;
        }
    }

    @Test(timeout = 120000)
    public void t1_saveHoldsTheSerialOnTheReceiving() throws Exception {
        transNo = saveReceiving(serial01, serial02);

        assertNull("Inv_Serial must not exist before Confirm",
                scalar("SELECT sSerialID FROM Inv_Serial WHERE sSerial01 = " + SQLUtil.toSQL(serial01), "sSerialID"));
        assertEquals(serial01, scalar("SELECT sSerial01 FROM PO_Receiving_Serial WHERE sTransNox = "
                + SQLUtil.toSQL(transNo), "sSerial01"));
        assertEquals(serial02, scalar("SELECT sSerial02 FROM PO_Receiving_Serial WHERE sTransNox = "
                + SQLUtil.toSQL(transNo), "sSerial02"));
        assertEquals("0", scalar("SELECT cUnitType FROM PO_Receiving_Serial WHERE sTransNox = "
                + SQLUtil.toSQL(transNo), "cUnitType"));
        //who prepared it is known to the self-confirmation check
        assertNotNull(scalar("SELECT sModified FROM xxxAuditLogMaster WHERE sSourceNo = " + SQLUtil.toSQL(transNo)
                + " AND sEventNme LIKE 'ADD%NEW' AND sRemarksx = 'PO_Receiving_Master'", "sModified"));
    }

    @Test(timeout = 120000)
    public void t2_reopenShowsTheHeldSerial() throws Exception {
        assertNotNull("t1 did not save", transNo);
        PurchaseOrderReceiving loCtl = controller();
        open(loCtl);
        assertTrue(loCtl.getPurchaseOrderReceivingSerialCount() >= 1);
        assertEquals(serial01, loCtl.PurchaseOrderReceivingSerialList(0).getSerial01());
        assertEquals(serial02, loCtl.PurchaseOrderReceivingSerialList(0).getSerial02());
    }

    /** RC-ISS-12: the unit type of an MC / MP / Vehicle line is changed while Open; others have none. */
    @Test(timeout = 120000)
    public void t2b_unitTypeChangesWhileOpen() throws Exception {
        assertNotNull("t1 did not save", transNo);
        PurchaseOrderReceiving loCtl = controller();
        open(loCtl);
        if (ReceivingUnitTypes.labels(industry).isEmpty()) {
            org.junit.Assert.assertFalse("no unit type for this industry", loCtl.hasUnitType(0));
            return;
        }
        assertTrue(loCtl.hasUnitType(0));
        assertEquals("not being edited", "error", loCtl.setLineUnitType(0, "1").get("result"));
        assertOk(loCtl.UpdateTransaction());
        assertEquals("a code outside the list", "error", loCtl.setLineUnitType(0, "9").get("result"));
        assertOk(loCtl.setLineUnitType(0, "1"));
        dialogUser = officer; //as on Save of a direct receiving
        dialogLevel = 64;
        try {
            assertOk(loCtl.SaveTransaction());
        } finally {
            dialogUser = null;
        }
        assertEquals("1", scalar("SELECT cUnitType FROM PO_Receiving_Detail WHERE sTransNox = "
                + SQLUtil.toSQL(transNo) + " AND nEntryNox = 1", "cUnitType"));
        assertEquals("the held serial takes it", "1", scalar("SELECT cUnitType FROM PO_Receiving_Serial WHERE sTransNox = "
                + SQLUtil.toSQL(transNo), "cUnitType"));
    }
    @Test(timeout = 120000)
    public void t3_directReceivingWithoutRemarksCannotBeConfirmed() throws Exception {
        assertNotNull("t1 did not save", transNo);
        PurchaseOrderReceiving loCtl = controller();
        open(loCtl);
        loCtl.Master().setRemarks("");
        JSONObject loJSON = loCtl.ConfirmTransaction("");
        assertEquals("error", loJSON.get("result"));
        assertEquals(ReceivingLineRules.DIRECT_REASON, loJSON.get("message"));
        assertEquals(PurchaseOrderReceivingStatus.OPEN, scalar("SELECT cTranStat FROM PO_Receiving_Master WHERE sTransNox = "
                + SQLUtil.toSQL(transNo), "cTranStat"));
    }

    @Test(timeout = 120000)
    public void t4_preparerCannotConfirm() throws Exception {
        org.junit.Assume.assumeTrue("self-confirmation follows the draft for this industry", preparerBarred);
        assertNotNull("t1 did not save", transNo);
        PurchaseOrderReceiving loCtl = controller();
        open(loCtl);
        dialogUser = app.getUserID(); //the preparer answers the officer dialog
        dialogLevel = 64;
        JSONObject loJSON = loCtl.ConfirmTransaction(REMARKS);
        dialogUser = null;
        assertEquals("error", loJSON.get("result"));
        assertEquals("The user who prepared this receiving cannot confirm it. Another approving officer must confirm it.",
                loJSON.get("message"));
        assertEquals(PurchaseOrderReceivingStatus.OPEN, scalar("SELECT cTranStat FROM PO_Receiving_Master WHERE sTransNox = "
                + SQLUtil.toSQL(transNo), "cTranStat"));
        assertNull("nothing written on a refused Confirm",
                scalar("SELECT sSerialID FROM Inv_Serial WHERE sSerial01 = " + SQLUtil.toSQL(serial01), "sSerialID"));
    }

    @Test(timeout = 120000)
    public void t5_confirmWritesTheSerialRecords() throws Exception {
        assertNotNull("t1 did not save", transNo);
        PurchaseOrderReceiving loCtl = controller();
        open(loCtl);
        dialogUser = officer; //another authorized officer confirms
        dialogLevel = 64;
        JSONObject loJSON = loCtl.ConfirmTransaction(REMARKS);
        dialogUser = null;
        assertOk(loJSON);

        assertEquals(PurchaseOrderReceivingStatus.CONFIRMED, scalar("SELECT cTranStat FROM PO_Receiving_Master WHERE sTransNox = "
                + SQLUtil.toSQL(transNo), "cTranStat"));
        String lsSerialId = scalar("SELECT sSerialID FROM Inv_Serial WHERE sSerial01 = " + SQLUtil.toSQL(serial01), "sSerialID");
        assertNotNull("Confirm must create Inv_Serial", lsSerialId);
        assertEquals("receiving row points at the Inv_Serial ID", lsSerialId,
                scalar("SELECT sSerialID FROM PO_Receiving_Serial WHERE sTransNox = " + SQLUtil.toSQL(transNo), "sSerialID"));
        assertEquals(serial02, scalar("SELECT sSerial02 FROM Inv_Serial WHERE sSerialID = " + SQLUtil.toSQL(lsSerialId), "sSerial02"));
        assertNotNull("registration row", scalar("SELECT sSerialID FROM Inv_Serial_Registration WHERE sSerialID = "
                + SQLUtil.toSQL(lsSerialId), "sSerialID"));
        if (PurchaseOrderReceivingStatus.Category.CAR.equals(category)) {
            assertEquals("held CS No goes to the registration", csFor(serial01), scalar("SELECT sCStckrNo FROM Inv_Serial_Registration WHERE sSerialID = "
                    + SQLUtil.toSQL(lsSerialId), "sCStckrNo"));
        }
        assertNotNull("serial ledger row", scalar("SELECT sSourceNo FROM Inv_Serial_Ledger WHERE sSerialID = "
                + SQLUtil.toSQL(lsSerialId) + " AND sSourceNo = " + SQLUtil.toSQL(transNo), "sSourceNo"));
        String lsUnitType = ReceivingUnitTypes.labels(industry).isEmpty() ? "0" : "1";
        assertEquals("Inv_Serial takes the line's unit type", lsUnitType,
                scalar("SELECT cUnitType FROM Inv_Serial WHERE sSerialID = " + SQLUtil.toSQL(lsSerialId), "cUnitType"));
        open(loCtl, transNo);
        loCtl.UpdateTransaction(); //may itself be refused once confirmed; either way no change
        JSONObject loChange = loCtl.setLineUnitType(0, "0");
        assertEquals("unit type is fixed once confirmed", "error", loChange.get("result"));
        System.out.println(label + " confirmed " + transNo + ", Inv_Serial " + lsSerialId);
    }

    /**
     * A held serial ID is not reserved in Inv_Serial: confirming receiving B can give
     * Inv_Serial the ID receiving A still holds. Confirming A must then write A's own
     * record and leave B's unit as it was (it once overwrote it).
     */
    /** The test units already in Inv_Serial: serial ID -> engine|frame. */
    private static java.util.Map<String, String> testUnits() throws SQLException {
        java.util.Map<String, String> loUnits = new java.util.TreeMap<>();
        java.sql.ResultSet loRS = app.executeQuery("SELECT sSerialID, sSerial01, sSerial02 FROM Inv_Serial WHERE sSerial01 LIKE 'ZZIT-%'");
        assertNotNull(app.getMessage(), loRS);
        try {
            while (loRS.next()) {
                loUnits.put(loRS.getString("sSerialID"), loRS.getString("sSerial01") + "|" + loRS.getString("sSerial02"));
            }
        } finally {
            loRS.close();
        }
        return loUnits;
    }

    /** Confirms and checks that every unit written before is unchanged. */
    private static void confirmKeepingOtherUnits(String fsTransNo) throws Exception {
        java.util.Map<String, String> loBefore = testUnits();
        assertOk(confirmAsOfficer(fsTransNo));
        java.util.Map<String, String> loAfter = testUnits();
        for (java.util.Map.Entry<String, String> loUnit : loBefore.entrySet()) {
            assertEquals("Confirm of " + fsTransNo + " changed unit " + loUnit.getKey(), loUnit.getValue(), loAfter.get(loUnit.getKey()));
        }
        assertEquals("Confirm of " + fsTransNo + " adds one unit", loBefore.size() + 1, loAfter.size());
    }

    @Test(timeout = 300000)
    public void t6_heldIdTakenByAnotherUnitIsNotOverwritten() throws Exception {
        //Open test receivings left by earlier runs: their held IDs may now be other units' IDs
        java.util.List<String> laOpen = new java.util.ArrayList<>();
        java.sql.ResultSet loRS = app.executeQuery("SELECT sTransNox FROM PO_Receiving_Master WHERE sRemarksx = "
                + SQLUtil.toSQL(REMARKS) + " AND cTranStat = " + SQLUtil.toSQL(PurchaseOrderReceivingStatus.OPEN) + " ORDER BY sTransNox");
        assertNotNull(app.getMessage(), loRS);
        try {
            while (loRS.next()) {
                laOpen.add(loRS.getString("sTransNox"));
            }
        } finally {
            loRS.close();
        }
        for (String lsOpen : laOpen) {
            System.out.println(label + " t6 confirming earlier receiving " + lsOpen);
            confirmKeepingOtherUnits(lsOpen);
        }

        String lsStamp = String.valueOf(System.currentTimeMillis() % 100000000L);
        String lsA01 = "ZZIT-EA" + lsStamp, lsA02 = "ZZIT-FA" + lsStamp;
        String lsB01 = "ZZIT-EB" + lsStamp, lsB02 = "ZZIT-FB" + lsStamp;
        String lsTransA = saveReceiving(lsA01, lsA02);
        String lsTransB = saveReceiving(lsB01, lsB02);
        System.out.println(label + " t6 held ids A " + scalar("SELECT sSerialID FROM PO_Receiving_Serial WHERE sTransNox = "
                + SQLUtil.toSQL(lsTransA), "sSerialID") + ", B " + scalar("SELECT sSerialID FROM PO_Receiving_Serial WHERE sTransNox = "
                + SQLUtil.toSQL(lsTransB), "sSerialID"));

        confirmKeepingOtherUnits(lsTransB);
        String lsIdB = scalar("SELECT sSerialID FROM Inv_Serial WHERE sSerial01 = " + SQLUtil.toSQL(lsB01), "sSerialID");
        assertNotNull(lsIdB);

        confirmKeepingOtherUnits(lsTransA);
        String lsIdA = scalar("SELECT sSerialID FROM Inv_Serial WHERE sSerial01 = " + SQLUtil.toSQL(lsA01), "sSerialID");
        assertNotNull("A gets its own Inv_Serial", lsIdA);
        assertNotEquals("A and B are different units", lsIdA, lsIdB);
        assertEquals("B's unit is unchanged", lsB01, scalar("SELECT sSerial01 FROM Inv_Serial WHERE sSerialID = "
                + SQLUtil.toSQL(lsIdB), "sSerial01"));
        assertEquals(lsB02, scalar("SELECT sSerial02 FROM Inv_Serial WHERE sSerialID = " + SQLUtil.toSQL(lsIdB), "sSerial02"));
        assertEquals(lsA02, scalar("SELECT sSerial02 FROM Inv_Serial WHERE sSerialID = " + SQLUtil.toSQL(lsIdA), "sSerial02"));
        assertEquals(lsIdA, scalar("SELECT sSerialID FROM PO_Receiving_Serial WHERE sTransNox = " + SQLUtil.toSQL(lsTransA), "sSerialID"));
        assertEquals(lsIdB, scalar("SELECT sSerialID FROM PO_Receiving_Serial WHERE sTransNox = " + SQLUtil.toSQL(lsTransB), "sSerialID"));
        System.out.println(label + " t6 A " + lsTransA + " -> " + lsIdA + ", B " + lsTransB + " -> " + lsIdB);
    }
}
