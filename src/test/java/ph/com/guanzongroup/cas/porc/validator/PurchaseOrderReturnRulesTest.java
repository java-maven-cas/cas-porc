package ph.com.guanzongroup.cas.porc.validator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Collections;
import org.json.simple.JSONObject;
import org.junit.Test;
import ph.com.guanzongroup.appdriver.constant.UserRight;
import ph.com.guanzongroup.cas.porc.model.Model_POReturn_Master;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReturnStatus;

/** WI-0025 PO Return rules (owner decisions D1-D13, 2026-12-23). */
public class PurchaseOrderReturnRulesTest {

    @Test
    public void onlyConfirmedReceivingsAreReturned() {
        assertEquals(PurchaseOrderReceivingStatus.CONFIRMED, PurchaseOrderReturnRules.RECEIVING_STATUS);
        assertEquals("1", PurchaseOrderReturnRules.RECEIVING_STATUS);
    }

    @Test
    public void confirmedPaidAndPostedReturnsCountAsReturned() {
        assertEquals("'1', '2', '6'", PurchaseOrderReturnRules.sqlList(PurchaseOrderReturnRules.COUNTED_STATUSES));
        assertEquals("'0', '1'", PurchaseOrderReturnRules.sqlList(PurchaseOrderReturnRules.SERIAL_HOLD_STATUSES));
        assertEquals("'0', '1'", PurchaseOrderReturnRules.sqlList(PurchaseOrderReturnRules.IN_STOCK_LOCATIONS));
        assertEquals("", PurchaseOrderReturnRules.sqlList(Collections.<String>emptyList()));
    }

    @Test
    public void purchasingEditsOnlyAnOpenReturn() {
        assertOk(PurchaseOrderReturnRules.checkUpdate(PurchaseOrderReturnStatus.OPEN, false, false));
        assertError(PurchaseOrderReturnRules.CONFIRMED_LOCKED,
                PurchaseOrderReturnRules.checkUpdate(PurchaseOrderReturnStatus.CONFIRMED, false, false));
        assertError("A posted return is locked and can no longer be changed.",
                PurchaseOrderReturnRules.checkUpdate(PurchaseOrderReturnStatus.POSTED, false, false));
        assertError("A paid return is locked and can no longer be changed.",
                PurchaseOrderReturnRules.checkUpdate(PurchaseOrderReturnStatus.PAID, false, false));
        assertError("Transaction was already cancelled.",
                PurchaseOrderReturnRules.checkUpdate(PurchaseOrderReturnStatus.CANCELLED, false, false));
        assertError("Transaction was already voided.",
                PurchaseOrderReturnRules.checkUpdate(PurchaseOrderReturnStatus.VOID, false, false));
        assertError("A return with status 7 can no longer be changed.",
                PurchaseOrderReturnRules.checkUpdate(PurchaseOrderReturnStatus.RETURNED, false, false));
    }

    @Test
    public void financeAndPrintingKeepTheirUpdates() {
        assertOk(PurchaseOrderReturnRules.checkUpdate(PurchaseOrderReturnStatus.CONFIRMED, true, false));
        assertError("A posted return is locked and can no longer be changed.",
                PurchaseOrderReturnRules.checkUpdate(PurchaseOrderReturnStatus.POSTED, true, false));
        assertOk(PurchaseOrderReturnRules.checkUpdate(PurchaseOrderReturnStatus.CONFIRMED, false, true));
        assertOk(PurchaseOrderReturnRules.checkUpdate(PurchaseOrderReturnStatus.POSTED, false, true));
        assertOk(PurchaseOrderReturnRules.checkUpdate(PurchaseOrderReturnStatus.PAID, false, true));
    }

    @Test
    public void cancelNeedsAReasonAndNoFinanceProcessing() {
        assertError(PurchaseOrderReturnRules.NEED_REASON, PurchaseOrderReturnRules.checkCancel(null, false));
        assertError(PurchaseOrderReturnRules.NEED_REASON, PurchaseOrderReturnRules.checkCancel("  ", false));
        assertError(PurchaseOrderReturnRules.IN_PROCESS, PurchaseOrderReturnRules.checkCancel("Wrong item", true));
        assertOk(PurchaseOrderReturnRules.checkCancel("Supplier sent a replacement", false));
    }

    @Test
    public void supervisorLevelOrHigherApproves() {
        assertFalse(PurchaseOrderReturnRules.isApprover(UserRight.ENCODER));
        assertFalse(PurchaseOrderReturnRules.isApprover(UserRight.ENCODER - 1));
        assertTrue(PurchaseOrderReturnRules.isApprover(UserRight.ENCODER + 1));
    }

    @Test
    public void quantityMustBeWithinWhatIsLeft() {
        assertNull(PurchaseOrderReturnRules.lineProblem("PULLBOX", "M00126000001", 3, 5, 2));
        assertEquals("The quantity of PULLBOX to return must be more than zero.",
                PurchaseOrderReturnRules.lineProblem("PULLBOX", "M00126000001", 0, 5, 0));
        assertEquals("The quantity of PULLBOX to return (4) is more than what can still be returned from receiving"
                + " M00126000001 (3: received 5, returned before 2).",
                PurchaseOrderReturnRules.lineProblem("PULLBOX", "M00126000001", 4, 5, 2));
        assertEquals("The quantity of serial ABC to return (1) is more than what can still be returned from receiving"
                + " M00126000001 (0: received 1, returned before 1).",
                PurchaseOrderReturnRules.lineProblem("serial ABC", "M00126000001", 1, 1, 1));
    }

    @Test
    public void stockOnHandMustCoverTheReturn() {
        assertNull(PurchaseOrderReturnRules.stockProblem("PULLBOX", "M001", 5, 5));
        assertEquals("Only 3 of PULLBOX is on hand at branch M001; 5 cannot be returned.",
                PurchaseOrderReturnRules.stockProblem("PULLBOX", "M001", 5, 3));
        assertEquals("Only 0 of PULLBOX is on hand at branch M001; 1 cannot be returned.",
                PurchaseOrderReturnRules.stockProblem("PULLBOX", "M001", 1, -2));
    }

    @Test
    public void cancelNeedsTheSerialAtTheSupplier() {
        assertEquals("2", PurchaseOrderReturnRules.AT_SUPPLIER);
        assertEquals("serial ABC is no longer at the supplier (location 3), so the return cannot be cancelled.",
                PurchaseOrderReturnRules.notAtSupplier("serial ABC", "3"));
        assertEquals("serial ABC is no longer at the supplier (location unknown), so the return cannot be cancelled.",
                PurchaseOrderReturnRules.notAtSupplier("serial ABC", null));
    }

    @Test
    public void attachmentsFollowTheStatus() {
        //new or open being edited: add, remove, retype
        assertEquals("success", PurchaseOrderReturnRules.checkAttachment(true, false, "0", false, true).get("result"));
        assertEquals("success", PurchaseOrderReturnRules.checkAttachment(false, true, "0", false, true).get("result"));
        //open but not being edited: nothing
        assertEquals(PurchaseOrderReturnRules.ATTACH_ADD, PurchaseOrderReturnRules.checkAttachment(false, false, "0", false, false).get("message"));
        //confirmed, not processed, not edited: add only
        assertEquals("success", PurchaseOrderReturnRules.checkAttachment(false, false, "1", false, false).get("result"));
        assertEquals(PurchaseOrderReturnRules.ATTACH_REMOVE, PurchaseOrderReturnRules.checkAttachment(false, false, "1", false, true).get("message"));
        //confirmed and processed by Finance, or edited by Finance: no add
        assertEquals(PurchaseOrderReturnRules.ATTACH_ADD, PurchaseOrderReturnRules.checkAttachment(false, false, "1", true, false).get("message"));
        assertEquals(PurchaseOrderReturnRules.ATTACH_ADD, PurchaseOrderReturnRules.checkAttachment(false, true, "1", false, false).get("message"));
        //posted, paid, cancelled, void: no add
        for (String lsStatus : new String[]{"2", "3", "4", "6"}) {
            assertEquals("error", PurchaseOrderReturnRules.checkAttachment(false, false, lsStatus, false, false).get("result"));
        }
    }

    @Test
    public void allProblemsInOneMessage() {
        assertOk(PurchaseOrderReturnRules.problems("Cannot confirm:", Collections.<String>emptyList()));
        assertError("Cannot confirm:\n- one\n- two",
                PurchaseOrderReturnRules.problems("Cannot confirm:", Arrays.asList("one", "two")));
    }

    @Test
    public void statusSevenNoLongerConfirmsVoidsOrCancels() {
        Model_POReturn_Master loMaster = mock(Model_POReturn_Master.class);
        when(loMaster.getTransactionStatus()).thenReturn(PurchaseOrderReturnStatus.RETURNED);
        assertEquals("error", StatusChangeValidator.validatePOReturnStatChange(loMaster, PurchaseOrderReturnStatus.CONFIRMED).get("result"));
        assertEquals("error", StatusChangeValidator.validatePOReturnStatChange(loMaster, PurchaseOrderReturnStatus.VOID).get("result"));
        assertEquals("error", StatusChangeValidator.validatePOReturnStatChange(loMaster, PurchaseOrderReturnStatus.CANCELLED).get("result"));
    }

    @Test
    public void openConfirmsAndVoidsConfirmedCancels() {
        Model_POReturn_Master loMaster = mock(Model_POReturn_Master.class);
        when(loMaster.getTransactionStatus()).thenReturn(PurchaseOrderReturnStatus.OPEN);
        assertEquals("success", StatusChangeValidator.validatePOReturnStatChange(loMaster, PurchaseOrderReturnStatus.CONFIRMED).get("result"));
        assertEquals("success", StatusChangeValidator.validatePOReturnStatChange(loMaster, PurchaseOrderReturnStatus.VOID).get("result"));
        assertEquals("error", StatusChangeValidator.validatePOReturnStatChange(loMaster, PurchaseOrderReturnStatus.CANCELLED).get("result"));
        when(loMaster.getTransactionStatus()).thenReturn(PurchaseOrderReturnStatus.CONFIRMED);
        assertEquals("success", StatusChangeValidator.validatePOReturnStatChange(loMaster, PurchaseOrderReturnStatus.CANCELLED).get("result"));
        assertEquals("error", StatusChangeValidator.validatePOReturnStatChange(loMaster, PurchaseOrderReturnStatus.VOID).get("result"));
    }

    @Test
    public void noIndustryUsesTheGeneralRules() {
        assertEquals(PurchaseOrderReturn_General.class, PurchaseOrderReturnValidatorFactory.make(null).getClass());
    }

    private static void assertOk(JSONObject foJSON) {
        assertEquals(foJSON.toJSONString(), "success", foJSON.get("result"));
    }

    private static void assertError(String fsMessage, JSONObject foJSON) {
        assertEquals("error", foJSON.get("result"));
        assertEquals(fsMessage, foJSON.get("message"));
    }
}
