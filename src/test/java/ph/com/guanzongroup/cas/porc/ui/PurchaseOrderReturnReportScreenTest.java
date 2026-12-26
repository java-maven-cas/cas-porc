package ph.com.guanzongroup.cas.porc.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import javafx.fxml.FXML;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.Test;
import org.xml.sax.InputSource;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenEntry;
import ph.com.guanzongroup.cas.porc.controller.PurchaseOrderReturnReports.GroupBy;

/** WI-0025 slice 4: the PO return report screen. */
public class PurchaseOrderReturnReportScreenTest {

    private static String fxml(String fsScreen) throws Exception {
        try (InputStream loIn = PurchaseOrderReturnReportScreenTest.class.getResourceAsStream(fsScreen + ".fxml")) {
            assertNotNull(fsScreen, loIn);
            try (Scanner loScan = new Scanner(loIn, StandardCharsets.UTF_8.name()).useDelimiter("\\A")) {
                return loScan.hasNext() ? loScan.next() : "";
            }
        }
    }

    @Test
    public void theReportScreenHasItsControls() throws Exception {
        String lsFxml = fxml("PurchaseOrderReturnReport");
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new InputSource(new StringReader(lsFxml)));
        for (String lsId : new String[]{"AnchorMain", "apBrowse", "cmbReport", "dpDateFrom", "dpDateTo", "tfSearchIndustry",
            "tfSearchCategory", "tfSearchBranch", "tfSearchSupplier", "tfSearchReceivingNo", "lblSource", "lblDescription",
            "btnPrint", "btnClose"}) {
            assertTrue(lsId, lsFxml.contains("fx:id=\"" + lsId + "\""));
            assertNotNull(lsId, PurchaseOrderReturnReportController.class.getDeclaredField(lsId).getAnnotation(FXML.class));
        }
    }

    @Test
    public void theReportScreenIsRegisteredUnderItsMenuObject() {
        ScreenEntry loFound = null;
        for (ScreenEntry loEntry : new ReceivingScreens().getScreens()) {
            if (loEntry.getControllerClass() == PurchaseOrderReturnReportController.class) {
                loFound = loEntry;
            }
        }
        assertNotNull(loFound);
        assertTrue(loFound.getKeys().contains("ph.com.guanzongroup.integsys.views.PurchaseOrderReturnReportController"));
        assertEquals("/ph/com/guanzongroup/cas/porc/ui/PurchaseOrderReturnReport.fxml", loFound.getFxml());
    }

    @Test
    public void everySummaryChoiceHasItsGrouping() {
        assertNull(PurchaseOrderReturnReportController.groupOf(PurchaseOrderReturnReportController.REGISTER));
        assertNull(PurchaseOrderReturnReportController.groupOf(PurchaseOrderReturnReportController.LINES));
        int lnSummaries = 0;
        for (String lsChoice : PurchaseOrderReturnReportController.CHOICES) {
            GroupBy loGroup = PurchaseOrderReturnReportController.groupOf(lsChoice);
            if (loGroup != null) {
                lnSummaries++;
                assertTrue(lsChoice, PurchaseOrderReturnReportController.description(lsChoice).contains("per "));
            }
        }
        assertEquals(GroupBy.values().length, lnSummaries);
        assertEquals(GroupBy.REASON, PurchaseOrderReturnReportController.groupOf("Summary by reason"));
    }

    @Test
    public void theReturnScreensHaveTheAttachmentsTab() throws Exception {
        for (String lsScreen : new String[]{"PurchaseOrderReturn_Entry", "PurchaseOrderReturn_Confirmation", "PurchaseOrderReturn_History"}) {
            String lsFxml = fxml(lsScreen);
            DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new InputSource(new StringReader(lsFxml)));
            for (String lsId : new String[]{"tabAttachments", "tblAttachments", "btnAddAttachment", "tblReturnableDetail"}) {
                assertTrue(lsScreen + " " + lsId, lsFxml.contains("fx:id=\"" + lsId + "\""));
            }
        }
    }
}