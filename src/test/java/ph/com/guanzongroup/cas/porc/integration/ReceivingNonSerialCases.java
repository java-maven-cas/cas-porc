package ph.com.guanzongroup.cas.porc.integration;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static ph.com.guanzongroup.cas.porc.integration.ReceivingSerialItBase.assertOk;
import static ph.com.guanzongroup.cas.porc.integration.ReceivingSerialItBase.confirmAsOfficer;
import static ph.com.guanzongroup.cas.porc.integration.ReceivingSerialItBase.controller;
import static ph.com.guanzongroup.cas.porc.integration.ReceivingSerialItBase.open;
import static ph.com.guanzongroup.cas.porc.integration.ReceivingSerialItBase.scalar;
import static ph.com.guanzongroup.cas.porc.integration.ReceivingSerialItBase.useCase;

import java.sql.SQLException;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import ph.com.guanzongroup.cas.porc.controller.PurchaseOrderReceiving;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;
import ph.com.guanzongroup.cas.porc.validator.ReceivingLineRules;

/**
 * Steps for a non-serialized receiving against the TEST database, shared by
 * ReceivingSparePartsIT and ReceivingFoodGeneralIT (connection from
 * {@link ReceivingSerialItBase#configure}).
 */
final class ReceivingNonSerialCases {

    private static final String SOURCE_CODE = "PODA";

    private ReceivingNonSerialCases() {
    }
    /**
     * Saves a direct receiving of 2 pieces and checks Confirm: refused without Remarks
     * (RC-ISS-09); the preparer refused when fbPreparerBarred (RC-ISS-05), otherwise a
     * supervisor-level preparer confirms it (draft); else another officer confirms.
     */
    static void runCase(String fsName, String fsRemarks, String fsIndustry, String fsCategory, String fsStock,
            boolean fbPreparerBarred) throws Exception {
        runCase(fsName, fsRemarks, fsIndustry, fsCategory, fsStock, fbPreparerBarred, true);
    }

    /**
     * As above; when fbConfirmable is false the database cannot confirm this case (the
     * General authorization matrix is not set up on the test database): after the Remarks
     * check, Confirm must fail cleanly, leaving the receiving Open and no transaction open.
     */
    static void runCase(String fsName, String fsRemarks, String fsIndustry, String fsCategory, String fsStock,
            boolean fbPreparerBarred, boolean fbConfirmable) throws Exception {
        String lsLabel = fsName + " " + fsIndustry + "/" + fsCategory;
        useCase(lsLabel, fsIndustry, fsCategory, fsStock, fsRemarks);

        //save a direct receiving of 2 pieces
        PurchaseOrderReceiving loCtl = controller();
        assertOk(loCtl.NewTransaction());
        loCtl.Master().setIndustryId(fsIndustry);
        loCtl.Master().setCompanyId(ReceivingSerialItBase.company);
        loCtl.Master().setCategoryCode(fsCategory);
        loCtl.Master().setSupplierId(ReceivingSerialItBase.SUPPLIER);
        loCtl.Master().setReferenceNo("ZZIT" + (System.currentTimeMillis() % 100000000L));
        loCtl.Master().setRemarks(fsRemarks);
        loCtl.Detail(0).setStockId(fsStock);
        loCtl.Detail(0).isSerialized(false);
        loCtl.Detail(0).setQuantity(2);
        loCtl.Detail(0).setUnitPrce(100);
        ReceivingSerialItBase.dialogUser = ReceivingSerialItBase.officer; //direct receiving saved by an encoder (existing rule)
        ReceivingSerialItBase.dialogLevel = 64;
        try {
            assertOk(loCtl.SaveTransaction());
        } finally {
            ReceivingSerialItBase.dialogUser = null;
        }
        String lsTransNo = loCtl.Master().getTransactionNo();
        System.out.println(lsLabel + " receiving " + lsTransNo);
        assertNull("no serial rows for spare parts", scalar("SELECT sTransNox FROM PO_Receiving_Serial WHERE sTransNox = "
                + SQLUtil.toSQL(lsTransNo), "sTransNox"));
        assertNull("no stock movement before Confirm", ledgerIn(lsTransNo, fsStock));

        //RC-ISS-09: no reason in Remarks
        loCtl = controller();
        open(loCtl, lsTransNo);
        loCtl.Master().setRemarks("");
        JSONObject loJSON = loCtl.ConfirmTransaction("");
        assertEquals("error", loJSON.get("result"));
        assertEquals(ReceivingLineRules.DIRECT_REASON, loJSON.get("message"));

        if (!fbConfirmable) {
            loJSON = confirmAsOfficer(lsTransNo);
            System.out.println(lsLabel + " Confirm stopped by the database setup: " + loJSON.get("message"));
            org.junit.Assert.assertNotEquals("success", loJSON.get("result"));
            assertEquals(PurchaseOrderReceivingStatus.OPEN, status(lsTransNo));
            assertNull("nothing moved", ledgerIn(lsTransNo, fsStock));
            org.junit.Assert.assertTrue("a failed Confirm must not leave a DB transaction open",
                    ReceivingSerialItBase.app.getGConnection().getConnection().getAutoCommit());
            return;
        }

        //RC-ISS-05: the preparer answers the officer dialog
        loCtl = controller();
        open(loCtl, lsTransNo);
        ReceivingSerialItBase.dialogUser = ReceivingSerialItBase.app.getUserID();
        ReceivingSerialItBase.dialogLevel = 64;
        try {
            loJSON = loCtl.ConfirmTransaction(fsRemarks);
        } finally {
            ReceivingSerialItBase.dialogUser = null;
        }
        if (!fbPreparerBarred) {
            //draft rule: a supervisor-level preparer may confirm their own receiving
            assertOk(loJSON);
            assertEquals(PurchaseOrderReceivingStatus.CONFIRMED, status(lsTransNo));
            String lsSelf = ledgerIn(lsTransNo, fsStock);
            assertNotNull("Confirm moves the stock in", lsSelf);
            assertEquals(0, new java.math.BigDecimal("2").compareTo(new java.math.BigDecimal(lsSelf)));
            System.out.println(lsLabel + " confirmed by its preparer " + lsTransNo + ", qty in " + lsSelf);
            return;
        }
        assertEquals("error", loJSON.get("result"));
        assertEquals("The user who prepared this receiving cannot confirm it. Another approving officer must confirm it.",
                loJSON.get("message"));
        assertEquals(PurchaseOrderReceivingStatus.OPEN, status(lsTransNo));
        assertNull("nothing moved on a refused Confirm", ledgerIn(lsTransNo, fsStock));

        //another officer confirms: the stock comes in
        assertOk(confirmAsOfficer(lsTransNo));
        assertEquals(PurchaseOrderReceivingStatus.CONFIRMED, status(lsTransNo));
        String lsIn = ledgerIn(lsTransNo, fsStock);
        assertNotNull("Confirm moves the stock in", lsIn);
        assertEquals(0, new java.math.BigDecimal("2").compareTo(new java.math.BigDecimal(lsIn)));
        System.out.println(lsLabel + " confirmed " + lsTransNo + ", qty in " + lsIn);
    }

    static String status(String fsTransNo) throws SQLException {
        return scalar("SELECT cTranStat FROM PO_Receiving_Master WHERE sTransNox = " + SQLUtil.toSQL(fsTransNo), "cTranStat");
    }

    static String ledgerIn(String fsTransNo, String fsStock) throws SQLException {
        return scalar("SELECT nQtyInxxx FROM Inv_Ledger WHERE sSourceCd = " + SQLUtil.toSQL(SOURCE_CODE)
                + " AND sSourceNo = " + SQLUtil.toSQL(fsTransNo) + " AND sStockIDx = " + SQLUtil.toSQL(fsStock), "nQtyInxxx");
    }

    /** A non-serialized General item of the test database (none is tagged ZZ). */
    static String generalItem() throws SQLException {
        return scalar("SELECT sStockIDx FROM Inventory WHERE sIndstCdx = " + SQLUtil.toSQL(PurchaseOrderReceivingStatus.Industry.GENERAL)
                + " AND sCategCd1 = " + SQLUtil.toSQL(PurchaseOrderReceivingStatus.Category.GENERAL)
                + " AND cSerialze = '0' AND cRecdStat = '1' ORDER BY sStockIDx LIMIT 1", "sStockIDx");
    }
}