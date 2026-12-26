package ph.com.guanzongroup.cas.porc.validator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus.Industry;

public class ValidatorFactoriesTest {

    private static final String[] OWN_RULES = {Industry.MOBILEPHONE, Industry.MOTORCYCLE, Industry.CAR, Industry.CAR_Nissan,
        Industry.CAR_Any, Industry.HOSPITALITY, Industry.LPFOOD};
    private static final String[] SHARED_RECEIVING = {
        Industry.HOSPITALITY, Industry.LPFOOD};
    private static final String[] GENERAL = {Industry.GENERAL, Industry.MAINOFFICE, Industry.ENGINEERING,
        Industry.GUANZON_Service, ""};

    /** RC-ISS-13: the live Industry table codes, as cas-po PurchaseOrderStatus.IndustryCode. */
    @Test
    public void industryCodesAreTheLiveCodes() {
        assertEquals("00", Industry.MOBILEPHONE);
        assertEquals("01", Industry.MOTORCYCLE);
        assertEquals("02", Industry.CAR);
        assertEquals("03", Industry.HOSPITALITY);
        assertEquals("04", Industry.LPFOOD);
        assertEquals("05", Industry.CAR_Nissan);
        assertEquals("06", Industry.CAR_Any);
        assertEquals("07", Industry.GUANZON_Service);
        assertEquals("08", Industry.MAINOFFICE);
        assertEquals("09", Industry.GENERAL);
        assertEquals("10", Industry.ENGINEERING);
        assertEquals("11", Industry.APPLIANCES);
    }

    @Test
    public void receivingIndustriesShareTheRules() {
        for (String lsIndustry : SHARED_RECEIVING) {
            assertEquals(lsIndustry, PurchaseOrderReceivingValidator.class,
                    PurchaseOrderReceivingValidatorFactory.make(lsIndustry).getClass());
        }
        assertEquals(PurchaseOrderReceiving_MC.class,
                PurchaseOrderReceivingValidatorFactory.make(Industry.MOTORCYCLE).getClass());
        assertTrue(PurchaseOrderReceivingValidatorFactory.make(Industry.MOTORCYCLE) instanceof PurchaseOrderReceivingValidator);
        //WI-0021: MP has its own class with the MC rules (direct receiving needs Remarks)
        assertEquals(PurchaseOrderReceiving_MP.class,
                PurchaseOrderReceivingValidatorFactory.make(Industry.MOBILEPHONE).getClass());
        assertTrue(PurchaseOrderReceivingValidatorFactory.make(Industry.MOBILEPHONE) instanceof PurchaseOrderReceiving_MC);
        assertEquals(PurchaseOrderReceiving_Appliance.class,
                PurchaseOrderReceivingValidatorFactory.make(Industry.APPLIANCES).getClass());
        for (String lsIndustry : new String[] {Industry.CAR, Industry.CAR_Nissan, Industry.CAR_Any}) {
            assertEquals(lsIndustry, PurchaseOrderReceiving_Vehicle.class,
                    PurchaseOrderReceivingValidatorFactory.make(lsIndustry).getClass());
        }
        for (String lsIndustry : GENERAL) {
            assertEquals(lsIndustry, PurchaseOrderReceiving_General.class,
                    PurchaseOrderReceivingValidatorFactory.make(lsIndustry).getClass());
        }
    }

    @Test
    public void returnIndustriesShareTheRules() {
        for (String lsIndustry : OWN_RULES) {
            assertEquals(lsIndustry, PurchaseOrderReturnValidator.class,
                    PurchaseOrderReturnValidatorFactory.make(lsIndustry).getClass());
        }
        for (String lsIndustry : GENERAL) {
            assertEquals(lsIndustry, PurchaseOrderReturn_General.class,
                    PurchaseOrderReturnValidatorFactory.make(lsIndustry).getClass());
        }
    }

    @Test
    public void onlyGeneralReturnSkipsTheIndustryCheck() {
        assertTrue(new PurchaseOrderReturnValidator().checksIndustry());
        assertFalse(new PurchaseOrderReturn_General().checksIndustry());
    }
}
