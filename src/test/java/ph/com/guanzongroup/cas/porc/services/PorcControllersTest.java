package ph.com.guanzongroup.cas.porc.services;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.LogWrapper;
import org.junit.Test;

public class PorcControllersTest {

    @Test
    public void controllersAreNewOnEachCall() {
        GRiderCAS loDriver = mock(GRiderCAS.class);
        when(loDriver.getBranchCode()).thenReturn("M001");
        PurchaseOrderReceivingControllers loReceiving = new PurchaseOrderReceivingControllers(loDriver, null);
        assertNotNull(loReceiving.PurchaseOrderReceiving());
        assertNotSame(loReceiving.PurchaseOrderReceiving(), loReceiving.PurchaseOrderReceiving());
        PurchaseOrderReturnControllers loReturn = new PurchaseOrderReturnControllers(loDriver, null);
        assertNotNull(loReturn.PurchaseOrderReturn());
        assertNotSame(loReturn.PurchaseOrderReturn(), loReturn.PurchaseOrderReturn());
    }

    @Test
    public void withoutTheDriverControllersAreNullAndLogged() {
        LogWrapper loLog = mock(LogWrapper.class);
        assertNull(new PurchaseOrderReceivingControllers(null, loLog).PurchaseOrderReceiving());
        assertNull(new PurchaseOrderReturnControllers(null, loLog).PurchaseOrderReturn());
        verify(loLog).severe(contains("PurchaseOrderReceivingControllers.PurchaseOrderReceiving:"));
        verify(loLog).severe(contains("PurchaseOrderReturnControllers.PurchaseOrderReturn:"));
        //no log: no failure either (the old factories threw a NullPointerException)
        assertNull(new PurchaseOrderReceivingControllers(null, null).PurchaseOrderReceiving());
    }
}
