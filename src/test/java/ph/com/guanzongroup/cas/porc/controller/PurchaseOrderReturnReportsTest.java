package ph.com.guanzongroup.cas.porc.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static ph.com.guanzongroup.cas.porc.controller.TestKit.row;
import static ph.com.guanzongroup.cas.porc.controller.TestKit.rows;

import java.sql.Date;
import java.util.List;
import org.junit.Test;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.cas.porc.controller.PurchaseOrderReturnReports.Filter;
import ph.com.guanzongroup.cas.porc.controller.PurchaseOrderReturnReports.GroupBy;

/** WI-0025 slice 4 (PR-FR-025, PR-BR-039): the PO return reports. */
public class PurchaseOrderReturnReportsTest {

    private static Filter filter() {
        return new Filter("2026-12-01", "2026-12-31");
    }

    @Test
    public void theRegisterListsEveryStatus() {
        String lsSQL = PurchaseOrderReturnReports.registerSQL(filter());
        assertTrue(lsSQL, lsSQL.contains("FROM PO_Return_Master a"));
        assertTrue(lsSQL, lsSQL.contains("a.dTransact BETWEEN '2026-12-01' AND '2026-12-31'"));
        assertFalse(lsSQL, lsSQL.contains("cTranStat IN"));
    }

    @Test
    public void linesAndSummariesCountConfirmedPaidAndPostedKeptLines() {
        String[] laSQL = {PurchaseOrderReturnReports.linesSQL(filter()),
            PurchaseOrderReturnReports.summarySQL(filter(), GroupBy.ITEM)};
        for (String lsSQL : laSQL) {
            assertTrue(lsSQL, lsSQL.contains("a.cTranStat IN ('1', '2', '6')"));
            assertTrue(lsSQL, lsSQL.contains("IFNULL(b.cReversex, '+') <> '-'"));
        }
        assertTrue(PurchaseOrderReturnReports.summarySQL(filter(), GroupBy.REASON).contains("GROUP BY IFNULL(a.sRemarksx, '')"));
    }

    @Test
    public void scopeIsExactAndNamesContain() {
        String lsScoped = filter().scope("01", "0003", "M001").condition();
        assertTrue(lsScoped, lsScoped.contains("a.sIndstCdx = '01'"));
        assertTrue(lsScoped, lsScoped.contains("a.sCategrCd = '0003'"));
        assertTrue(lsScoped, lsScoped.contains("a.sBranchCd = 'M001'"));
        String lsNamed = filter().names("Motor", "", "").supplier("Acme").receivingNo("RC").condition();
        assertTrue(lsNamed, lsNamed.contains("d.sDescript LIKE '%Motor%'"));
        assertTrue(lsNamed, lsNamed.contains("c.sCompnyNm LIKE '%Acme%'"));
        assertTrue(lsNamed, lsNamed.contains("a.sSourceNo LIKE '%RC%'"));
        assertFalse(lsNamed, lsNamed.contains("j.sDescript"));
    }

    @Test
    public void loadsAndFills() throws Exception {
        GRiderCAS loGRider = mock(GRiderCAS.class);
        when(loGRider.executeQuery(PurchaseOrderReturnReports.registerSQL(filter()))).thenReturn(rows(
                row("sTransNox", "R1", "dTransact", Date.valueOf("2026-12-23"), "sSourceNo", "RC1", "nEntryNox", 2,
                        "nTranTotl", 300.0, "cTranStat", "6", "sRemarksx", "Damaged", "xSupplier", "Acme",
                        "xIndustry", "Motorcycle", "xCategory", "MC Spareparts", "xBranchNm", "Main")));
        when(loGRider.executeQuery(PurchaseOrderReturnReports.linesSQL(filter()))).thenReturn(rows(
                row("sTransNox", "R1", "dTransact", Date.valueOf("2026-12-23"), "sSourceNo", "RC1", "cTranStat", "1",
                        "nEntryNox", 1, "xOrderNo", "PO1", "nQuantity", 2.0, "nUnitPrce", 100.0, "xBarCodex", "OF-01",
                        "xDescript", "Oil filter", "xSerial01", "", "xSupplier", "Acme", "xBranchNm", "Main")));
        when(loGRider.executeQuery(PurchaseOrderReturnReports.summarySQL(filter(), GroupBy.SUPPLIER))).thenReturn(rows(
                row("xGroup", "Acme", "nReturns", 2, "nQuantity", 3.0, "nAmountxx", 300.0),
                row("xGroup", "Beta", "nReturns", 1, "nQuantity", 1.0, "nAmountxx", 50.0)));

        List<PurchaseOrderReturnReports.RegisterLine> laRegister = PurchaseOrderReturnReports.register(loGRider, filter());
        assertEquals("Posted", laRegister.get(0).getStatus());
        assertEquals("12/23/2026", laRegister.get(0).getTransactionDate());
        List<PurchaseOrderReturnReports.ReturnedLine> laLines = PurchaseOrderReturnReports.returnedLines(loGRider, filter());
        assertEquals(200.0, laLines.get(0).getAmount(), 0.0001);
        assertEquals("PO1", laLines.get(0).getOrderNo());
        List<PurchaseOrderReturnReports.SummaryLine> laSummary = PurchaseOrderReturnReports.summary(loGRider, filter(), GroupBy.SUPPLIER);
        PurchaseOrderReturnReports.SummaryLine loTotal = PurchaseOrderReturnReports.total(laSummary);
        assertEquals("Total", loTotal.getGroup());
        assertEquals(350.0, loTotal.getAmount(), 0.0001);
        assertEquals(4.0, loTotal.getQuantity(), 0.0001);

        assertTrue(PurchaseOrderReturnReports.fillRegister("Co", "sub", laRegister).getPages().size() >= 1);
        assertTrue(PurchaseOrderReturnReports.fillReturnedLines("Co", "sub", laLines).getPages().size() >= 1);
        assertTrue(PurchaseOrderReturnReports.fillSummary("Co", "sub", GroupBy.SUPPLIER, laSummary).getPages().size() >= 1);
    }

    @Test
    public void layoutsFitTheLandscapePage() {
        int lnWidth = 0;
        for (ReturnReportLayout.Column loColumn : PurchaseOrderReturnReports.REGISTER_COLUMNS) {
            lnWidth += loColumn.getWidth();
        }
        assertTrue("register " + lnWidth, lnWidth <= 802);
        lnWidth = 0;
        for (ReturnReportLayout.Column loColumn : PurchaseOrderReturnReports.LINE_COLUMNS) {
            lnWidth += loColumn.getWidth();
        }
        assertTrue("lines " + lnWidth, lnWidth <= 802);
    }

    @Test
    public void statusNames() {
        String[][] laNames = {{"0", "Open"}, {"1", "Confirmed"}, {"2", "Paid"}, {"3", "Cancelled"}, {"4", "Void"},
            {"6", "Posted"}, {"7", "Returned"}, {"9", "9"}};
        for (String[] laName : laNames) {
            assertEquals(laName[1], PurchaseOrderReturnReports.statusName(laName[0]));
        }
        assertEquals("", PurchaseOrderReturnReports.statusName(null));
    }
}