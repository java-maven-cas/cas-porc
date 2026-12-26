package ph.com.guanzongroup.cas.porc.integration;


import java.sql.SQLException;
import org.junit.BeforeClass;
import org.junit.Test;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;

/**
 * WI-0021 Spare Parts receiving against the TEST database. Spare parts are not an
 * industry of their own: they are received under the MC or Vehicle industry
 * (category 0004 SPMC, 0006 SPCAR) and follow that industry's decided rules, as
 * the PO does (PurchaseOrderMC covers units and spare parts). Not serialized, so
 * the serial rules (RC-BR-020 to 024) do not apply.
 *
 * <p>Each case saves a direct receiving of 2 pieces, then checks: Confirm without
 * Remarks is refused (RC-ISS-09); the preparer cannot confirm (RC-ISS-05); another
 * officer confirms and the stock comes in (Inv_Ledger, source PODA). Records are
 * left Confirmed, Remarks "cas-porc integration test SP".</p>
 *
 * <pre>mvn -o test -Dtest=ReceivingSparePartsIT -Dsurefire.failIfNoSpecifiedTests=false -Dporc.it.config=D:/GGC_Maven_Systems</pre>
 */
public class ReceivingSparePartsIT {

    private static final String REMARKS = "cas-porc integration test SP";

    @BeforeClass
    public static void connect() throws SQLException {
        ReceivingSerialItBase.configure("ReceivingSparePartsIT", PurchaseOrderReceivingStatus.Industry.MOTORCYCLE,
                PurchaseOrderReceivingStatus.Category.SPMC, "ZZSP26000001", REMARKS);
    }

    @Test(timeout = 180000)
    public void motorcycleSpareParts() throws Exception {
        ReceivingNonSerialCases.runCase("ReceivingSparePartsIT", REMARKS, PurchaseOrderReceivingStatus.Industry.MOTORCYCLE, PurchaseOrderReceivingStatus.Category.SPMC, "ZZSP26000001", true);
    }

    @Test(timeout = 180000)
    public void hondaCarSpareParts() throws Exception {
        ReceivingNonSerialCases.runCase("ReceivingSparePartsIT", REMARKS, PurchaseOrderReceivingStatus.Industry.CAR, PurchaseOrderReceivingStatus.Category.SPCAR, "ZZSP26000003", true);
    }

    @Test(timeout = 180000)
    public void nissanCarSpareParts() throws Exception {
        ReceivingNonSerialCases.runCase("ReceivingSparePartsIT", REMARKS, PurchaseOrderReceivingStatus.Industry.CAR_Nissan, PurchaseOrderReceivingStatus.Category.SPCAR, "ZZSP26000004", true);
    }

    @Test(timeout = 180000)
    public void anyCarSpareParts() throws Exception {
        ReceivingNonSerialCases.runCase("ReceivingSparePartsIT", REMARKS, PurchaseOrderReceivingStatus.Industry.CAR_Any, PurchaseOrderReceivingStatus.Category.SPCAR, "ZZSP26000005", true);
    }
}
