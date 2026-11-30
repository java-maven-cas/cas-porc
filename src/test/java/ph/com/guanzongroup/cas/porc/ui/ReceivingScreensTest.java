package ph.com.guanzongroup.cas.porc.ui;

import java.util.ServiceLoader;
import org.guanzon.appdriver.agent.screen.ScreenEntry;
import org.guanzon.appdriver.agent.screen.ScreenProvider;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReceivingScreensTest {

    @Test
    public void providerIsRegistered() {
        boolean found = false;
        for (ScreenProvider provider : ServiceLoader.load(ScreenProvider.class)) {
            found |= provider instanceof ReceivingScreens;
        }
        assertTrue(found);
    }

    @Test
    public void everyScreenHasItsFxml() {
        ReceivingScreens screens = new ReceivingScreens();
        assertEquals("cas-porc", screens.getModule());
        assertEquals(9, screens.getScreens().size());
        for (ScreenEntry entry : screens.getScreens()) {
            assertNotNull(entry.getFxml(), ReceivingScreens.class.getResource(entry.getFxml()));
            assertTrue(entry.getKeys().toString(), entry.getKeys().stream().anyMatch(k -> k.startsWith("ph.com.guanzongroup.integsys.views.")));
        }
    }

    @Test
    public void stylesArePackaged() {
        assertNotNull(ReceivingScreens.class.getResource("/ph/com/guanzongroup/cas/porc/css/StyleSheet.css"));
        assertNotNull(ReceivingScreens.class.getResource("/ph/com/guanzongroup/cas/porc/css/Tables.css"));
    }

    @Test
    public void actionsMatchWhatTheScreensHide() throws Exception {
        //the keys declared for user access are the ones each screen passes to ScreenAccess
        java.io.File loDir = new java.io.File(System.getProperty("porc.src", "src/main/java"), "ph/com/guanzongroup/cas/porc/ui");
        org.junit.Assume.assumeTrue("sources not found from " + new java.io.File(".").getAbsolutePath(), loDir.isDirectory());
        for (ScreenEntry entry : new ReceivingScreens().getScreens()) {
            String lsSource = new String(java.nio.file.Files.readAllBytes(
                    new java.io.File(loDir, entry.getControllerClass().getSimpleName() + ".java").toPath()), "UTF-8");
            java.util.Set<String> laDeclared = new java.util.TreeSet<>();
            for (org.guanzon.appdriver.agent.screen.ScreenAction action : entry.getActions()) {
                laDeclared.add(action.getKey());
            }
            java.util.Set<String> laUsed = new java.util.TreeSet<>();
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\.action\\(\"([A-Z]+)\"").matcher(lsSource);
            while (m.find()) {
                laUsed.add(m.group(1));
            }
            assertEquals(entry.getControllerClass().getSimpleName(), laDeclared, laUsed);
        }
    }

    @Test
    public void entryOpensFromPurchaseOrderHistory() throws Exception {
        ScreenEntry loEntry = new ReceivingScreens().getScreens().get(0);
        assertEquals(DeliveryAcceptance_EntryController.class, loEntry.getControllerClass());
        assertTrue(loEntry.getKeys().contains(ph.com.guanzongroup.cas.po.controller.PurchaseOrderReceivingCheck.SCREEN_KEY));
        //the method PO History calls on the opened screen
        assertNotNull(DeliveryAcceptance_EntryController.class.getMethod(
                ph.com.guanzongroup.cas.po.controller.PurchaseOrderReceivingCheck.RECEIVE_METHOD, String.class));
    }

    @Test
    public void historyOpensTheReceivingMonitors() throws Exception {
        ScreenEntry loHistory = new ReceivingScreens().getScreens().get(2);
        assertEquals(DeliveryAcceptance_HistoryController.class, loHistory.getControllerClass());
        assertTrue(loHistory.opensMonitor("Unposted PO Receiving"));
        assertTrue(loHistory.opensMonitor("Unpaid PO Receiving"));
        assertNotNull(DeliveryAcceptance_HistoryController.class.getMethod("retrieveBySystemMonitor", String.class));
    }

    @Test
    public void serialWindowIsPackaged() {
        assertNotNull(ReceivingScreens.class.getResource("/ph/com/guanzongroup/cas/porc/ui/DeliveryAcceptance_Serial.fxml"));
    }

    @Test
    public void siPostingScreensAndTheAttachmentWindowArePackaged() {
        for (String lsFxml : new String[]{"SIPosting_Entry", "SIPosting_Confirmation", "SIPosting_Verification", "SIPosting", "SIPosting_History", "AttachmentDialog"}) {
            assertNotNull(lsFxml, ReceivingScreens.class.getResource("/ph/com/guanzongroup/cas/porc/ui/" + lsFxml + ".fxml"));
        }
    }
}
