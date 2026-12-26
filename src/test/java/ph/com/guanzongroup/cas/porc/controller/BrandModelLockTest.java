package ph.com.guanzongroup.cas.porc.controller;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import org.junit.Test;
import ph.com.guanzongroup.cas.porc.model.Model_POR_Serial;

/**
 * User test 2026-12-24 (MC-03, CAR-03): Brand / Model of a direct unit line may be changed until a serial is
 * entered for it. No database: the serial rows are mocked.
 */
public class BrandModelLockTest {

    private static Model_POR_Serial serial(int fnEntryNo, String fsSerialId) {
        Model_POR_Serial loSerial = mock(Model_POR_Serial.class);
        when(loSerial.getEntryNo()).thenReturn(fnEntryNo);
        when(loSerial.getSerialId()).thenReturn(fsSerialId);
        return loSerial;
    }

    private static PurchaseOrderReceiving receivingWith(Model_POR_Serial... faSerials) {
        PurchaseOrderReceiving loTrans = new PurchaseOrderReceiving();
        loTrans.paOthers = new ArrayList<>();
        for (Model_POR_Serial loSerial : faSerials) {
            loTrans.paOthers.add(loSerial);
        }
        return loTrans;
    }

    @Test
    public void aLineWithoutSerialsCanChangeItsItem() {
        assertEquals("success", receivingWith().checkExistingSerialId(1).get("result"));
        assertEquals("success", receivingWith(serial(1, "")).checkExistingSerialId(1).get("result"));
        assertEquals("success", receivingWith(serial(1, null)).checkExistingSerialId(1).get("result"));
        assertEquals("success", receivingWith(serial(2, "SER-0002")).checkExistingSerialId(1).get("result"));
    }

    @Test
    public void aLineWithASerialKeepsItsItem() {
        assertEquals("error", receivingWith(serial(1, "SER-0001")).checkExistingSerialId(1).get("result"));
    }
}
