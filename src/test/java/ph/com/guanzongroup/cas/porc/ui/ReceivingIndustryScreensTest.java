package ph.com.guanzongroup.cas.porc.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenEntry;
import org.junit.Test;

/** Every integsys receiving / SI posting / PO return / replacement menu object opens a screen with the right profile. */
public class ReceivingIndustryScreensTest {

    private static final String INTEGSYS = "ph.com.guanzongroup.integsys.views.";

    private static Map<String, ScreenEntry> byKey() {
        Map<String, ScreenEntry> laKeys = new HashMap<>();
        for (ScreenEntry entry : new ReceivingScreens().getScreens()) {
            for (String lsKey : entry.getKeys()) {
                assertTrue("key twice: " + lsKey, laKeys.put(lsKey, entry) == null);
            }
        }
        return laKeys;
    }

    private static ReceivingProfile profileOf(ScreenEntry foEntry) throws Exception {
        Object loScreen = foEntry.getControllerClass().getDeclaredConstructor().newInstance();
        for (Class<?> c = loScreen.getClass(); c != Object.class; c = c.getSuperclass()) {
            try {
                Field loField = c.getDeclaredField("poProfile");
                loField.setAccessible(true);
                return (ReceivingProfile) loField.get(loScreen);
            } catch (NoSuchFieldException ignored) {
                //look in the parent
            }
        }
        throw new AssertionError("no profile in " + foEntry);
    }

    @Test
    public void everyIndustryMenuObjectOpensItsProfile() throws Exception {
        Map<String, ScreenEntry> laKeys = byKey();
        Object[][] laIndustries = {
            {"", ReceivingProfile.GENERAL},
            {"SPCar", ReceivingProfile.SPARE_PARTS}, {"SPMC", ReceivingProfile.SPARE_PARTS},
            {"MonarchHospitality", ReceivingProfile.SPARE_PARTS},
            {"LP", ReceivingProfile.FOOD}, {"MonarchFood", ReceivingProfile.FOOD},
            {"MC", ReceivingProfile.UNITS}, {"Car", ReceivingProfile.UNITS_PRE_OWNED},
            {"MP", ReceivingProfile.UNITS_BARCODE}, {"Appliances", ReceivingProfile.UNITS_BARCODE}};
        String[] laScreens = {"DeliveryAcceptance_Entry", "DeliveryAcceptance_Confirmation", "DeliveryAcceptance_History",
            "SIPosting_Entry", "SIPosting_Confirmation", "SIPosting_Verification", "SIPosting_", "SIPosting_History",
            "PurchaseOrderReturn_Entry", "PurchaseOrderReturn_Confirmation", "PurchaseOrderReturn_History",
            "POReturnPosting_", "POReturnPosting_History",
            "POReplacement_Entry", "POReplacement_Confirmation", "POReplacement_History"};
        for (String lsScreen : laScreens) {
            for (Object[] laRow : laIndustries) {
                String lsKey = INTEGSYS + lsScreen + laRow[0] + "Controller";
                ScreenEntry loEntry = laKeys.get(lsKey);
                assertNotNull(lsKey, loEntry);
                assertEquals(lsKey, laRow[1], profileOf(loEntry));
            }
        }
    }

    @Test
    public void serialWindowsAsIntegsys() {
        assertEquals("/ph/com/guanzongroup/cas/porc/ui/DeliveryAcceptance_Serial.fxml", ReceivingSerials.fxml(ReceivingProfile.GENERAL));
        assertEquals("/ph/com/guanzongroup/cas/porc/ui/DeliveryAcceptance_Serial.fxml", ReceivingSerials.fxml(ReceivingProfile.UNITS_BARCODE));
        assertEquals("/ph/com/guanzongroup/cas/porc/ui/DeliveryAcceptance_SerialMC.fxml", ReceivingSerials.fxml(ReceivingProfile.UNITS));
        assertEquals("/ph/com/guanzongroup/cas/porc/ui/DeliveryAcceptance_SerialCar.fxml", ReceivingSerials.fxml(ReceivingProfile.UNITS_PRE_OWNED));
        for (ReceivingProfile loProfile : ReceivingProfile.values()) {
            assertNotNull(loProfile.name(), ReceivingIndustryScreensTest.class.getResource(ReceivingSerials.fxml(loProfile)));
        }
        assertTrue(ReceivingSerials.controller(ReceivingProfile.UNITS, null, null, 1, false) instanceof DeliveryAcceptance_SerialMCController);
        assertTrue(ReceivingSerials.controller(ReceivingProfile.UNITS_PRE_OWNED, null, null, 1, true) instanceof DeliveryAcceptance_SerialCarController);
        assertTrue(ReceivingSerials.controller(ReceivingProfile.UNITS_BARCODE, null, null, 1, false) instanceof DeliveryAcceptance_SerialController);
    }

    @Test
    public void profilesKeepTheIntegsysDifferences() {
        //serials: General and units only; expiry: General, LP, Monarch Food; supersede: all but units
        assertFalse(ReceivingProfile.SPARE_PARTS.hasSerials());
        assertFalse(ReceivingProfile.FOOD.hasSerials());
        assertTrue(ReceivingProfile.FOOD.hasExpiry());
        assertFalse(ReceivingProfile.SPARE_PARTS.hasExpiry());
        assertFalse(ReceivingProfile.UNITS.hasSupersede());
        assertTrue(ReceivingProfile.SPARE_PARTS.hasSupersede());
        assertFalse(ReceivingProfile.UNITS.hasBarcode());
        assertTrue(ReceivingProfile.UNITS_BARCODE.hasBarcode());
        assertTrue(ReceivingProfile.UNITS_BARCODE.searchesBrandModel());
        assertTrue(ReceivingProfile.UNITS_PRE_OWNED.hasPreOwned());
        for (ReceivingProfile loProfile : ReceivingProfile.values()) {
            assertEquals(loProfile.name(), loProfile == ReceivingProfile.GENERAL, loProfile.hasMeasure());
        }
        //PO return by serial: engine / frame for MC and Car, IMEI for MP / Appliances
        assertTrue(ReceivingProfileView.isEngineFrame(ReceivingProfile.UNITS));
        assertTrue(ReceivingProfileView.isEngineFrame(ReceivingProfile.UNITS_PRE_OWNED));
        assertFalse(ReceivingProfileView.isEngineFrame(ReceivingProfile.UNITS_BARCODE));
        assertFalse(ReceivingProfileView.isEngineFrame(ReceivingProfile.GENERAL));
    }
}
