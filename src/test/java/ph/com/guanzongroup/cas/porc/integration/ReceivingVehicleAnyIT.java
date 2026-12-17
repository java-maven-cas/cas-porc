package ph.com.guanzongroup.cas.porc.integration;

import java.sql.SQLException;
import org.junit.BeforeClass;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;

/**
 * WI-0021 Vehicle receiving (Auto Group - Any, 06) against the TEST database (steps in
 * {@link ReceivingSerialItBase}): one test unit (ZZVH26000003) with a test CS No,
 * records tagged "cas-porc integration test VA".
 *
 * <pre>mvn -o test -Dtest=ReceivingVehicleAnyIT -Dsurefire.failIfNoSpecifiedTests=false -Dporc.it.config=D:/GGC_Maven_Systems</pre>
 */
public class ReceivingVehicleAnyIT extends ReceivingSerialItBase {

    @BeforeClass
    public static void connect() throws SQLException {
        configure("ReceivingVehicleAnyIT", PurchaseOrderReceivingStatus.Industry.CAR_Any,
                PurchaseOrderReceivingStatus.Category.CAR, "ZZVH26000003", "cas-porc integration test VA");
    }
}