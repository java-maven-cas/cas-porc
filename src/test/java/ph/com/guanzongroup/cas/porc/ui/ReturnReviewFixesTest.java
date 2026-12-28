package ph.com.guanzongroup.cas.porc.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.Test;

/**
 * WI-0025, PO Return user test (Maynard, 2026-12-26): the fixes for the double
 * approval prompt, the MC / Car unit line, and the screen shortcuts. The tests
 * read the source (no JavaFX toolkit or database in unit tests).
 */
public class ReturnReviewFixesTest {

    private static final String UI = "src/main/java/ph/com/guanzongroup/cas/porc/ui/";
    private static final String CONTROLLER = "src/main/java/ph/com/guanzongroup/cas/porc/controller/PurchaseOrderReturn.java";

    private static String read(String fsPath) throws IOException {
        return new String(Files.readAllBytes(Paths.get(fsPath)), StandardCharsets.UTF_8);
    }

    private static String body(String fsSource, String fsSignature) {
        int lnStart = fsSource.indexOf(fsSignature);
        assertTrue("not found: " + fsSignature, lnStart >= 0);
        int lnOpen = fsSource.indexOf('{', lnStart);
        int lnDepth = 0;
        for (int lnPos = lnOpen; lnPos < fsSource.length(); lnPos++) {
            char lcChar = fsSource.charAt(lnPos);
            if (lcChar == '{') {
                lnDepth++;
            } else if (lcChar == '}' && --lnDepth == 0) {
                return fsSource.substring(lnStart, lnPos + 1);
            }
        }
        throw new AssertionError("unbalanced: " + fsSignature);
    }

    private static int count(String fsText, String fsPart) {
        int lnCount = 0;
        for (int lnPos = fsText.indexOf(fsPart); lnPos >= 0; lnPos = fsText.indexOf(fsPart, lnPos + 1)) {
            lnCount++;
        }
        return lnCount;
    }

    /** Fix 1: an officer of supervisor level who already approved is not asked again. */
    @Test
    public void supervisorIsNotAskedTwice() throws IOException {
        String lsSource = read(CONTROLLER);
        String lsSeek = body(lsSource, "private JSONObject seekSupervisor()");
        int lnSkip = lsSeek.indexOf("isApprover(pnApprovingLevel)");
        int lnPrompt = lsSeek.indexOf("ShowDialogFX.getUserApproval");
        assertTrue("seekSupervisor must check the officer who already approved", lnSkip >= 0);
        assertTrue("the check comes before the prompt", lnSkip < lnPrompt);

        String lsApproval = body(lsSource, "public JSONObject seekApproval()");
        assertTrue(lsApproval.contains("pnApprovingLevel = lnUserLevl;"));

        for (String lsMethod : new String[]{"public JSONObject ConfirmTransaction(", "public JSONObject CancelTransaction("}) {
            String lsBody = body(lsSource, lsMethod);
            assertEquals(lsMethod + " resets the level once", 1, count(lsBody, "pnApprovingLevel = 0;"));
            assertEquals(lsMethod + " keeps the matrix officer's level", 1, count(lsBody, "pnApprovingLevel = lnOfficerLevel;"));
            assertTrue(lsBody.indexOf("pnApprovingLevel = 0;") < lsBody.indexOf("seekApproval()"));
        }
    }

    /** Fix 2: the line's focus skips hidden fields, and Enter searches an empty unit line. */
    @Test
    public void unitLineFocusAndEnterSearch() throws IOException {
        String lsSource = read(UI + "PurchaseOrderReturn_EntryController.java");
        assertFalse("the first text field may be the hidden Barcode", lsSource.contains("JFXUtil.focusFirstTextField(apDetail)"));
        assertEquals(2, count(lsSource, "focusFirstDetailField();"));
        String lsFirst = body(lsSource, "static TextField firstUsableField(");
        assertTrue(lsFirst.contains("!loNode.isVisible() || loNode.isDisabled()"));

        String lsKeys = body(lsSource, "private void txtField_KeyPressed(");
        Matcher loEnter = Pattern.compile("KeyCode\\.ENTER && isUnitField\\(lsID\\) && lineHasNoItem\\(\\)\\)\\s*\\{\\s*"
                + "event\\.consume\\(\\);\\s*searchSerial\\(txtField, lsValue\\);").matcher(lsKeys);
        assertTrue("Enter on an empty unit line searches", loEnter.find());

        for (String lsId : new String[]{"tfEngineNo", "tfFrameNo", "tfPlateNo", "tfCSNo", "tfIMEINo"}) {
            assertTrue(lsId, PurchaseOrderReturn_EntryController.isUnitField(lsId));
        }
        assertFalse(PurchaseOrderReturn_EntryController.isUnitField("tfBarcode"));
        assertFalse(PurchaseOrderReturn_EntryController.isUnitField("tfReturnQuantity"));
    }

    /** Fix 3: the standard shortcuts on the three Return screens. */
    @Test
    public void returnScreensHaveShortcuts() throws IOException {
        String[][] laScreens = {
            {"Entry", "btnNew,Shortcut+N", "btnBrowse,Shortcut+O", "btnUpdate,Shortcut+E", "btnSave,Shortcut+S", "btnCancel,Esc", "btnPrint,Shortcut+P"},
            {"Confirmation", "btnRetrieve,Shortcut+R", "btnUpdate,Shortcut+E", "btnSave,Shortcut+S", "btnCancel,Esc", "btnConfirm,F10", "btnPrint,Shortcut+P"},
            {"History", "btnBrowse,Shortcut+O", "btnPrint,Shortcut+P"}
        };
        for (String[] laScreen : laScreens) {
            String lsInit = body(read(UI + "PurchaseOrderReturn_" + laScreen[0] + "Controller.java"), "public void initialize(");
            assertTrue(laScreen[0], lsInit.contains("ScreenShortcuts.on(apMainAnchor)"));
            for (int lnKey = 1; lnKey < laScreen.length; lnKey++) {
                String[] laPair = laScreen[lnKey].split(",");
                assertTrue(laScreen[0] + " " + laPair[0], lsInit.contains(".add(" + laPair[0] + ", \"" + laPair[1] + "\")"));
            }
        }
    }
}
