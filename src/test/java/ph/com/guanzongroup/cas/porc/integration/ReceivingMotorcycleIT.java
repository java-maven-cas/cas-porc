package ph.com.guanzongroup.cas.porc.integration;

import java.sql.SQLException;
import org.junit.BeforeClass;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;

/**
 * WI-0021 MC receiving against the TEST database (steps in {@link ReceivingSerialItBase}):
 * one MC test unit (ZZMC26000001), records tagged "cas-porc integration test".
 *
 * <pre>mvn -o test -Dtest=ReceivingMotorcycleIT -Dsurefire.failIfNoSpecifiedTests=false -Dporc.it.config=D:/GGC_Maven_Systems</pre>
 */
public class ReceivingMotorcycleIT extends ReceivingSerialItBase {

    @BeforeClass
    public static void connect() throws SQLException {
        configure("ReceivingMotorcycleIT", PurchaseOrderReceivingStatus.Industry.MOTORCYCLE,
                PurchaseOrderReceivingStatus.Category.MOTORCYCLE, "ZZMC26000001", "cas-porc integration test");
    }
}