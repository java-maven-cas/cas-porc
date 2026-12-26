package ph.com.guanzongroup.cas.porc.integration;

import java.sql.SQLException;
import org.junit.BeforeClass;
import org.junit.Test;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;

/**
 * WI-0021 Food and General receiving against the TEST database (RC-ISS-03 decided
 * 2026-12-14: non-serialized rules, no serial, unit type or registration). Each case
 * saves a direct receiving of 2 pieces; Confirm without Remarks is refused (RC-ISS-09,
 * all industries); self-confirmation follows the draft (RC-ISS-05 bars it only for MC,
 * MP and Vehicle), so a supervisor-level preparer confirms it and the stock comes in.
 * General stops after the Remarks check: its Confirm raises a request on the purchase
 * order authorization matrix, which is not set up on the test database (pre-existing).
 * Records are left Confirmed, Remarks "cas-porc integration test FG".
 *
 * <pre>mvn -o test -Dtest=ReceivingFoodGeneralIT -Dsurefire.failIfNoSpecifiedTests=false -Dporc.it.config=D:/GGC_Maven_Systems</pre>
 */
public class ReceivingFoodGeneralIT {

    private static final String REMARKS = "cas-porc integration test FG";

    @BeforeClass
    public static void connect() throws SQLException {
        ReceivingSerialItBase.configure("ReceivingFoodGeneralIT", PurchaseOrderReceivingStatus.Industry.LPFOOD,
                PurchaseOrderReceivingStatus.Category.FOOD, "ZZFD26000001", REMARKS);
    }

    @Test(timeout = 180000)
    public void losPedritosFood() throws Exception {
        ReceivingNonSerialCases.runCase("ReceivingFoodGeneralIT", REMARKS, PurchaseOrderReceivingStatus.Industry.LPFOOD,
                PurchaseOrderReceivingStatus.Category.FOOD, "ZZFD26000001", false);
    }

    @Test(timeout = 180000)
    public void hospitalityFood() throws Exception {
        ReceivingNonSerialCases.runCase("ReceivingFoodGeneralIT", REMARKS, PurchaseOrderReceivingStatus.Industry.HOSPITALITY,
                PurchaseOrderReceivingStatus.Category.HOSPITALITY, "ZZFD26000003", false);
    }

    @Test(timeout = 180000)
    public void general() throws Exception {
        String lsItem = ReceivingNonSerialCases.generalItem();
        org.junit.Assert.assertNotNull("No non-serialized General item in the test database", lsItem);
        ReceivingNonSerialCases.runCase("ReceivingFoodGeneralIT", REMARKS, PurchaseOrderReceivingStatus.Industry.GENERAL,
                PurchaseOrderReceivingStatus.Category.GENERAL, lsItem, false, false);
    }
}