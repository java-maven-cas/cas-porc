package ph.com.guanzongroup.cas.porc.integration;

import java.sql.SQLException;
import org.junit.BeforeClass;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;

/**
 * WI-0021 Vehicle receiving (Nissan, 05) against the TEST database (steps in
 * {@link ReceivingSerialItBase}): one test unit (ZZVH26000002) with a test CS No,
 * records tagged "cas-porc integration test VN".
 *
 * <pre>mvn -o test -Dtest=ReceivingVehicleNissanIT -Dsurefire.failIfNoSpecifiedTests=false -Dporc.it.config=D:/GGC_Maven_Systems</pre>
 */
public class ReceivingVehicleNissanIT extends ReceivingSerialItBase {

    @BeforeClass
    public static void connect() throws SQLException {
        configure("ReceivingVehicleNissanIT", PurchaseOrderReceivingStatus.Industry.CAR_Nissan,
                PurchaseOrderReceivingStatus.Category.CAR, "ZZVH26000002", "cas-porc integration test VN");
    }
}