package ph.com.guanzongroup.cas.porc.validator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus.Industry;

public class ValidatorFactoriesTest {

    private static final String[] OWN_RULES = {Industry.MOBILEPHONE, Industry.MOTORCYCLE, Industry.CAR, Industry.CAR_Nissan,
        Industry.CAR_Any, Industry.HOSPITALITY, Industry.LPFOOD, Industry.APPLIANCES};
    private static final String[] GENERAL = {Industry.GENERAL, Industry.MAINOFFICE, Industry.ENGINEERING,
        Industry.GUANZON_Service, ""};

    @Test
    public void receivingIndustriesShareTheRules() {
        for (String lsIndustry : OWN_RULES) {
            assertEquals(lsIndustry, PurchaseOrderReceivingValidator.class,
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
