package ph.com.guanzongroup.cas.porc.validator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import org.junit.Test;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus.Industry;

/** RC-BR-024 / RC-ISS-12 code lists (owner chose the draft's lists, 2026-12-14). */
public class ReceivingUnitTypesTest {

    @Test
    public void mobilePhoneList() {
        assertEquals(Arrays.asList("Regular", "LDU", "RDU", "Service"), ReceivingUnitTypes.labels(Industry.MOBILEPHONE));
    }

    @Test
    public void motorcycleAndVehicleList() {
        for (String lsIndustry : new String[]{Industry.MOTORCYCLE, Industry.CAR, Industry.CAR_Nissan, Industry.CAR_Any}) {
            assertEquals(lsIndustry, Arrays.asList("Brand New", "Repo", "BNOS"), ReceivingUnitTypes.labels(lsIndustry));
        }
    }

    @Test
    public void otherIndustriesHaveNone() {
        for (String lsIndustry : new String[]{Industry.APPLIANCES, Industry.HOSPITALITY, Industry.LPFOOD, Industry.GENERAL,
                Industry.GUANZON_Service, Industry.MAINOFFICE, Industry.ENGINEERING, null, ""}) {
            assertTrue(String.valueOf(lsIndustry), ReceivingUnitTypes.labels(lsIndustry).isEmpty());
        }
    }

    @Test
    public void codesAreListPositions() {
        assertEquals(3, ReceivingUnitTypes.indexOf(Industry.MOBILEPHONE, "3"));
        assertEquals(-1, ReceivingUnitTypes.indexOf(Industry.MOTORCYCLE, "3"));
        assertEquals(2, ReceivingUnitTypes.indexOf(Industry.CAR, " 2 "));
        assertTrue(ReceivingUnitTypes.isValid(Industry.MOTORCYCLE, "0"));
        assertFalse(ReceivingUnitTypes.isValid(Industry.MOTORCYCLE, "6"));
        assertFalse(ReceivingUnitTypes.isValid(Industry.MOBILEPHONE, ""));
        assertFalse(ReceivingUnitTypes.isValid(Industry.MOBILEPHONE, null));
        assertFalse(ReceivingUnitTypes.isValid(Industry.MOBILEPHONE, "10"));
        assertFalse(ReceivingUnitTypes.isValid(Industry.APPLIANCES, "0"));
    }
}