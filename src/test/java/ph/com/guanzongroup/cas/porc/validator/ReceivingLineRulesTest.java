package ph.com.guanzongroup.cas.porc.validator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import org.json.simple.JSONObject;
import org.junit.Test;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus.Purpose;

/** RC-ISS-09 (owner, 2026-12-14): a direct receiving needs a reason in Remarks. */
public class ReceivingLineRulesTest {

    @Test
    public void receivingWithNoOrderLinesIsDirect() {
        assertTrue(ReceivingLineRules.isDirect(Purpose.REGULAR, Arrays.asList("M001", "M002"), Arrays.asList("", null)));
        assertTrue(ReceivingLineRules.isDirect(null, Arrays.asList("M001"), Arrays.asList("")));
    }

    @Test
    public void anyOrderLineMakesItNotDirect() {
        assertFalse(ReceivingLineRules.isDirect(Purpose.REGULAR, Arrays.asList("M001", "M002"),
                Arrays.asList("", "P00126000001")));
    }

    @Test
    public void blankLinesAndOtherPurposesAreIgnored() {
        assertFalse(ReceivingLineRules.isDirect(Purpose.REGULAR, Arrays.asList("", null), Arrays.asList("", "")));
        assertFalse(ReceivingLineRules.isDirect(Purpose.REGULAR, Collections.<String>emptyList(),
                Collections.<String>emptyList()));
        assertFalse(ReceivingLineRules.isDirect(Purpose.REPLACEMENT, Arrays.asList("M001"), Arrays.asList("")));
    }

    @Test
    public void directReceivingNeedsRemarks() {
        JSONObject loJSON = ReceivingLineRules.checkDirectReason(Purpose.REGULAR, Arrays.asList("M001"),
                Arrays.asList(""), "  ");
        assertEquals("error", loJSON.get("result"));
        assertEquals("A direct receiving needs a reason. Please enter it in Remarks.", loJSON.get("message"));

        loJSON = ReceivingLineRules.checkDirectReason(Purpose.REGULAR, Arrays.asList("M001"),
                Arrays.asList(""), "Supplier delivered ahead of PO");
        assertEquals("success", loJSON.get("result"));
    }

    @Test
    public void receivingFromOrderNeedsNoRemarks() {
        JSONObject loJSON = ReceivingLineRules.checkDirectReason(Purpose.REGULAR, Arrays.asList("M001"),
                Arrays.asList("P00126000001"), null);
        assertEquals("success", loJSON.get("result"));
    }
}
