package ph.com.guanzongroup.cas.porc.ui;

import java.util.ServiceLoader;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenEntry;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenProvider;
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
        assertEquals(98, screens.getScreens().size()); //18 General (WI-0025: return reports) + 80 industry
        for (ScreenEntry entry : screens.getScreens()) {
            assertNotNull(entry.getFxml(), ReceivingScreens.class.getResource(entry.getFxml()));
            assertTrue(entry.getKeys().toString(), entry.getKeys().stream().anyMatch(k -> k.startsWith("ph.com.guanzongroup.integsys.views.")));
        }
    }

    @Test
    public void everyReturnMenuObjectOpensAScreen() {
        //WI-0025: the menu objects of the return menus already on the DB and of WI-0025-02-return-menus.sql
        String[] laIndustries = {"", "MP", "MC", "SPMC", "Car", "SPCar", "MonarchFood", "LP", "Appliances"};
        for (String lsStep : new String[]{"Entry", "Confirmation", "History"}) {
            for (String lsIndustry : laIndustries) {
                String lsKey = "ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_" + lsStep + lsIndustry + "Controller";
                long lnScreens = new ReceivingScreens().getScreens().stream().filter(e -> e.getKeys().contains(lsKey)).count();
                assertEquals(lsKey, 1, lnScreens);
            }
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
            //an industry screen (ReceivingIndustryScreens) is its General screen's code
            Class<?> loCode = entry.getControllerClass().getEnclosingClass() == null
                    ? entry.getControllerClass() : entry.getControllerClass().getSuperclass();
            String lsSource = new String(java.nio.file.Files.readAllBytes(
                    new java.io.File(loDir, loCode.getSimpleName() + ".java").toPath()), "UTF-8");
            java.util.Set<String> laDeclared = new java.util.TreeSet<>();
            for (ph.com.guanzongroup.appdriver.agent.screen.ScreenAction action : entry.getActions()) {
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
    public void returnAndReplacementHistoriesOpenTheirMonitors() throws Exception {
        ScreenEntry loReturn = find(PurchaseOrderReturn_HistoryController.class);
        assertTrue(loReturn.opensMonitor("UnPosted PO Return"));
        assertTrue(loReturn.opensMonitor("UnSettled PO Return"));
        assertNotNull(PurchaseOrderReturn_HistoryController.class.getMethod("retrieveBySystemMonitor", String.class));
        ScreenEntry loReplacement = find(POReplacement_HistoryController.class);
        assertTrue(loReplacement.opensMonitor("UnPosted PO Replacement"));
        assertNotNull(POReplacement_HistoryController.class.getMethod("retrieveBySystemMonitor", String.class));
    }

    private static ScreenEntry find(Class<?> foController) {
        for (ScreenEntry loEntry : new ReceivingScreens().getScreens()) {
            if (loEntry.getControllerClass() == foController) {
                return loEntry;
            }
        }
        throw new AssertionError(foController.getSimpleName() + " not registered");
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
