package ph.com.guanzongroup.cas.porc.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;

import java.io.File;
import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import org.junit.BeforeClass;
import org.junit.Test;
import ph.com.guanzongroup.cas.porc.Metadata;

public class PorcModelsTest {

    @BeforeClass
    public static void metadata() throws Exception {
        File loDir = Metadata.folder();
        Metadata.write(loDir, "Model_PO_Receiving_Master", "sTransNox", "sIndstCdx", "sBranchCd", "sSupplier", "sTrucking",
                "dTransact", "dRefernce", "dSalesInv", "dTermDuex", "dDueDatex", "dModified", "nEntryNox", "nDiscount",
                "nAddDiscx", "nTranTotl", "nVATRatex", "nTWithHld", "nAmtPaidx", "nFreightx", "nVATSales", "nVATAmtxx",
                "nZroVATSl", "nVATExmpt", "cPrintxxx", "cProcessd", "cTranStat", "cPurposex");
        Metadata.write(loDir, "Model_PO_Receiving_Detail", "sTransNox", "sStockIDx", "sOrderNox", "dExpiryDt", "dModified",
                "cSerialze", "nEntryNox", "nWHCountx", "nQuantity", "nOrderQty", "nUnitPrce", "nFreightx", "nDiscount",
                "nAddDiscx", "cReversex", "nTranTotl");
        Metadata.write(loDir, "Model_PO_Receiving_Serial", "sTransNox", "nEntryNox", "sSerialID", "dModified");
        Metadata.write(loDir, "Model_PO_Return_Master", "sTransNox", "sIndstCdx", "dTransact", "dModified", "nEntryNox",
                "nDiscount", "nAddDiscx", "nTranTotl", "nVATRatex", "nTWithHld", "nAmtPaidx", "nFreightx", "cPrintxxx",
                "cProcessd", "cTranStat", "nVATSales", "nVATAmtxx", "nZroVATSl", "nVATExmpt");
        Metadata.write(loDir, "Model_PO_Return_Detail", "sTransNox", "sStockIDx", "dModified", "nEntryNox", "nQuantity",
                "nReceived", "nUnitPrce", "nFreightx", "cReversex");
    }

    @Test
    public void receivingModelsAreNewOnEachCall() {
        PurchaseOrderReceivingModels loModels = new PurchaseOrderReceivingModels(mock(GRiderCAS.class));
        checkNew(loModels.PurchaseOrderReceivingMaster(), loModels.PurchaseOrderReceivingMaster(), "PO_Receiving_Master");
        checkNew(loModels.PurchaseOrderReceivingDetails(), loModels.PurchaseOrderReceivingDetails(), "PO_Receiving_Detail");
        checkNew(loModels.PurchaseOrderReceivingSerial(), loModels.PurchaseOrderReceivingSerial(), "PO_Receiving_Serial");
    }

    @Test
    public void returnModelsAreNewOnEachCall() {
        PurchaseOrderReturnModels loModels = new PurchaseOrderReturnModels(mock(GRiderCAS.class));
        checkNew(loModels.PurchaseOrderReturnMaster(), loModels.PurchaseOrderReturnMaster(), "PO_Return_Master");
        checkNew(loModels.PurchaseOrderReturnDetails(), loModels.PurchaseOrderReturnDetails(), "PO_Return_Detail");
    }

    @Test
    public void withoutTheDriverModelsAreNull() {
        assertNull(new PurchaseOrderReceivingModels(null).PurchaseOrderReceivingMaster());
        assertNull(new PurchaseOrderReturnModels(null).PurchaseOrderReturnDetails());
    }

    @Test
    public void openingReceivingTouchesNoReference() throws Exception {
        //references (branch, supplier, PO, inventory...) are built on first use only
        PurchaseOrderReceivingModels loModels = new PurchaseOrderReceivingModels(mock(GRiderCAS.class));
        assertNotNull(loModels.PurchaseOrderReceivingMaster());
        assertNotNull(loModels.PurchaseOrderReceivingDetails());
    }

    private static void checkNew(Model foFirst, Model foSecond, String fsTable) {
        assertNotNull(foFirst);
        assertNotSame(foFirst, foSecond);
        assertEquals(fsTable, foFirst.getTable());
        assertEquals(EditMode.UNKNOWN, foFirst.getEditMode());
    }
}
