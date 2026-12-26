package ph.com.guanzongroup.cas.porc.integration;

import java.sql.SQLException;
import org.junit.BeforeClass;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;

/**
 * WI-0021 MP receiving against the TEST database (steps in {@link ReceivingSerialItBase}):
 * one MP test unit (ZZMP26000001), records tagged "cas-porc integration test MP".
 *
 * <pre>mvn -o test -Dtest=ReceivingMobilePhoneIT -Dsurefire.failIfNoSpecifiedTests=false -Dporc.it.config=D:/GGC_Maven_Systems</pre>
 */
public class ReceivingMobilePhoneIT extends ReceivingSerialItBase {

    @BeforeClass
    public static void connect() throws SQLException {
        configure("ReceivingMobilePhoneIT", PurchaseOrderReceivingStatus.Industry.MOBILEPHONE,
                PurchaseOrderReceivingStatus.Category.MOBILEPHONE, "ZZMP26000001", "cas-porc integration test MP");
    }
}