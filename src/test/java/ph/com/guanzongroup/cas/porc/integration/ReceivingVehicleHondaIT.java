package ph.com.guanzongroup.cas.porc.integration;

import java.sql.SQLException;
import org.junit.BeforeClass;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;

/**
 * WI-0021 Vehicle receiving (Honda Cars, 02) against the TEST database (steps in
 * {@link ReceivingSerialItBase}): one test unit (ZZVH26000001) with a test CS No,
 * records tagged "cas-porc integration test VH".
 *
 * <pre>mvn -o test -Dtest=ReceivingVehicleHondaIT -Dsurefire.failIfNoSpecifiedTests=false -Dporc.it.config=D:/GGC_Maven_Systems</pre>
 */
public class ReceivingVehicleHondaIT extends ReceivingSerialItBase {

    @BeforeClass
    public static void connect() throws SQLException {
        configure("ReceivingVehicleHondaIT", PurchaseOrderReceivingStatus.Industry.CAR,
                PurchaseOrderReceivingStatus.Category.CAR, "ZZVH26000001", "cas-porc integration test VH");
    }
}