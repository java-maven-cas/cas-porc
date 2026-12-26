package ph.com.guanzongroup.cas.porc.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.sql.Date;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.sf.jasperreports.engine.JasperPrint;
import org.junit.Test;

/** WI-0025 slice 4: the PO return printout built in code. */
public class PurchaseOrderReturnPrintTest {

    @Test
    public void theMarkFollowsTheStatus() {
        assertEquals("DRAFT", PurchaseOrderReturnPrint.mark("0", false));
        assertEquals("APPROVED", PurchaseOrderReturnPrint.mark("1", false));
        assertEquals("APPROVED - REPRINT", PurchaseOrderReturnPrint.mark("1", true));
        assertEquals("APPROVED", PurchaseOrderReturnPrint.mark("2", false));
        assertEquals("APPROVED - REPRINT", PurchaseOrderReturnPrint.mark("6", true));
        assertEquals("CANCELLED", PurchaseOrderReturnPrint.mark("3", false));
        assertEquals("VOID", PurchaseOrderReturnPrint.mark("4", false));
        assertEquals("DRAFT", PurchaseOrderReturnPrint.mark(null, false));
    }

    private static Map<String, Object> parameters() {
        Map<String, Object> laParams = new HashMap<>();
        laParams.put("sCompnyNm", "Guanzon Merchandising");
        laParams.put("sBranchNm", "Main");
        laParams.put("sSupplierNm", "Acme Trading");
        laParams.put("sTransNox", "R1");
        laParams.put("sReferNox", "RC1");
        laParams.put("dTransDte", Date.valueOf("2026-12-23"));
        laParams.put("dReferDte", Date.valueOf("2026-12-20"));
        laParams.put("sPreparedBy", "Prepared by: Ana Encoder 12/23/2026");
        laParams.put("sApprovedBy", "");
        laParams.put("sMark", "DRAFT");
        laParams.put("watermarkImagePath", "ignored");
        return laParams;
    }

    @Test
    public void bothLayoutsFill() throws Exception {
        JasperPrint loPlain = PurchaseOrderReturnPrint.fill(parameters(), Arrays.asList(
                new PurchaseOrderReturn.TransactionDetail(1, "RC1", "OF-01", "OIL FILTER", "PC", 100.0, 2.0, 200.0)),
                false, 200.0);
        assertTrue(loPlain.getPages().size() >= 1);
        JasperPrint loUnits = PurchaseOrderReturnPrint.fill(parameters(), Arrays.asList(
                new PurchaseOrderReturn.TransactionDetail(1, "RC1", "HONDA", "CLICK 125\nKF123456", 80000.0, 1.0, 80000.0)),
                true, 80000.0);
        assertTrue(loUnits.getPages().size() >= 1);
    }
}