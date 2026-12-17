package ph.com.guanzongroup.cas.porc.integration;

import java.sql.SQLException;
import org.junit.BeforeClass;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;

/**
 * WI-0021 Appliances receiving (11) against the TEST database (steps in
 * {@link ReceivingSerialItBase}): serialized rules (RC-ISS-03), one test unit
 * (ZZAP26000001), records tagged "cas-porc integration test AP". Self-confirmation
 * follows the draft, so the "preparer refused" step is skipped.
 *
 * <pre>mvn -o test -Dtest=ReceivingApplianceIT -Dsurefire.failIfNoSpecifiedTests=false -Dporc.it.config=D:/GGC_Maven_Systems</pre>
 */
public class ReceivingApplianceIT extends ReceivingSerialItBase {

    @BeforeClass
    public static void connect() throws SQLException {
        configure("ReceivingApplianceIT", PurchaseOrderReceivingStatus.Industry.APPLIANCES,
                PurchaseOrderReceivingStatus.Category.APPLIANCES, "ZZAP26000001", "cas-porc integration test AP");
        preparerBarred = false;
    }
}