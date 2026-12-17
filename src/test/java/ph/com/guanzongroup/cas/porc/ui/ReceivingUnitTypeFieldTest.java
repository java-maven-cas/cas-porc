package ph.com.guanzongroup.cas.porc.ui;

import static org.junit.Assert.assertTrue;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.junit.Test;

/** WI-0021 RC-ISS-12: the receiving screens carry the Unit Type field and wire it. */
public class ReceivingUnitTypeFieldTest {

    private static final String[] SCREENS = {"Entry", "Confirmation", "History"};

    @Test
    public void fxmlHasTheField() throws Exception {
        for (String lsScreen : SCREENS) {
            String lsFxml = resource("/ph/com/guanzongroup/cas/porc/ui/DeliveryAcceptance_" + lsScreen + ".fxml");
            assertTrue(lsScreen, lsFxml.contains("fx:id=\"lblUnitType\""));
            assertTrue(lsScreen, lsFxml.contains("fx:id=\"cmbUnitType\""));
        }
    }

    @Test
    public void controllersWireTheField() throws Exception {
        for (String lsScreen : SCREENS) {
            String lsSource = new String(Files.readAllBytes(Paths.get("src/main/java/ph/com/guanzongroup/cas/porc/ui/DeliveryAcceptance_"
                    + lsScreen + "Controller.java")), StandardCharsets.UTF_8);
            assertTrue(lsScreen, lsSource.contains("private ComboBox<String> cmbUnitType;"));
            assertTrue(lsScreen, lsSource.contains("ReceivingUnitTypeField.init(cmbUnitType"));
            assertTrue(lsScreen, lsSource.contains("ReceivingUnitTypeField.load(lblUnitType, cmbUnitType"));
        }
    }

    private static String resource(String fsPath) throws Exception {
        try (InputStream loIn = ReceivingUnitTypeFieldTest.class.getResourceAsStream(fsPath)) {
            assertTrue(fsPath, loIn != null);
            return new String(loIn.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}