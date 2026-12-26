package ph.com.guanzongroup.cas.porc.ui;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import ph.com.guanzongroup.appdriver.agent.services.Model;
import org.junit.Test;
import ph.com.guanzongroup.cas.porc.controller.PurchaseOrderReceiving;
import ph.com.guanzongroup.cas.porc.model.Model_POR_Detail;

public class ReceivingFromOrderTest {

    /** A receiving row: order no., stock, ordered quantity; entry no. and quantities recorded. */
    private static final class Row {
        String order, stock;
        double orderQty, whCount = -1;
        int entryNo;
        Model_POR_Detail model;
    }

    private final List<Model> rows = new ArrayList<>();
    private final List<Row> data = new ArrayList<>();

    private Row row(String order, String stock, double qty) {
        Row r = new Row();
        r.order = order; r.stock = stock; r.orderQty = qty;
        Model_POR_Detail m = mock(Model_POR_Detail.class);
        when(m.getOrderNo()).thenAnswer(i -> r.order);
        when(m.getStockId()).thenAnswer(i -> r.stock);
        when(m.getOrderQty()).thenAnswer(i -> r.orderQty);
        when(m.setOrderQty(org.mockito.ArgumentMatchers.any())).thenAnswer(i -> { r.orderQty = ((Number) i.getArgument(0)).doubleValue(); return null; });
        when(m.setWhCount(org.mockito.ArgumentMatchers.any())).thenAnswer(i -> { r.whCount = ((Number) i.getArgument(0)).doubleValue(); return null; });
        when(m.setEntryNo(anyInt())).thenAnswer(i -> { r.entryNo = i.getArgument(0); return null; });
        r.model = m;
        rows.add(m);
        data.add(r);
        return r;
    }

    private PurchaseOrderReceiving receiving() {
        PurchaseOrderReceiving lo = mock(PurchaseOrderReceiving.class);
        when(lo.getDetailCount()).thenAnswer(i -> rows.size());
        when(lo.Detail(anyInt())).thenAnswer(i -> rows.get((int) i.getArgument(0)));
        when(lo.Detail()).thenReturn(rows);
        return lo;
    }

    @Test
    public void rowsKeepOnlyWhatIsUndelivered() {
        Row a = row("PO1", "S1", 10);
        Row b = row("PO1", "S2", 5);
        Row c = row("PO1", "S3", 4);   //already on another receiving
        Row blank = row("", "", 0);    //the empty typing row
        Map<String, Double> left = new LinkedHashMap<>();
        left.put("S1", 6.0);
        left.put("S2", 5.0);

        ReceivingFromOrder.limitToUndelivered(receiving(), "PO1", left);

        assertEquals(3, rows.size());
        assertEquals(6.0, a.orderQty, 0.0001);
        assertEquals(6.0, a.whCount, 0.0001);
        assertEquals(5.0, b.orderQty, 0.0001);
        assertEquals(1, a.entryNo);
        assertEquals(2, b.entryNo);
        assertEquals(3, blank.entryNo);
        assertEquals(-1, c.whCount, 0.0001);
    }

    @Test
    public void rowsOfOneStockShareWhatIsLeft() {
        Row a = row("PO1", "S1", 4);
        Row b = row("PO1", "S1", 4);
        Map<String, Double> left = new LinkedHashMap<>();
        left.put("S1", 5.0);

        ReceivingFromOrder.limitToUndelivered(receiving(), "PO1", left);

        assertEquals(4.0, a.orderQty, 0.0001);
        assertEquals(1.0, b.orderQty, 0.0001);
    }

    @Test
    public void rowsOfOtherOrdersAreLeftAlone() {
        Row a = row("PO2", "S1", 9);
        ReceivingFromOrder.limitToUndelivered(receiving(), "PO1", new LinkedHashMap<>());
        assertEquals(9.0, a.orderQty, 0.0001);
        assertEquals(1, a.entryNo);
    }
}
