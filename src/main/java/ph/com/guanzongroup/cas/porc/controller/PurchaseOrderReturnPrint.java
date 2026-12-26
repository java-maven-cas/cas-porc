package ph.com.guanzongroup.cas.porc.controller;

import static ph.com.guanzongroup.cas.porc.controller.ReturnReportLayout.label;
import static ph.com.guanzongroup.cas.porc.controller.ReturnReportLayout.parameter;
import static ph.com.guanzongroup.cas.porc.controller.ReturnReportLayout.text;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.design.JRDesignBand;
import net.sf.jasperreports.engine.design.JRDesignField;
import net.sf.jasperreports.engine.design.JRDesignSection;
import net.sf.jasperreports.engine.design.JRDesignTextField;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.type.HorizontalTextAlignEnum;
import net.sf.jasperreports.engine.type.TextAdjustEnum;
import net.sf.jasperreports.engine.type.WhenNoDataTypeEnum;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReturnStatus;

/**
 * WI-0025 slice 4 (rules section 8): the PO return printout, built in code
 * instead of the report files under D:\GGC_Maven_Systems\Reports (as the PO
 * cancellation printout, WI-0024).
 *
 * <p>
 * {@link PurchaseOrderReturn#printRecord(Runnable)} still gathers the data
 * (header, lines, encoder from the audit log, confirmer from the status
 * history) and still marks the return printed when the viewer's Print button
 * prints it; only the layout comes from here. The watermark pictures are
 * replaced by a status mark at the top right.</p>
 */
public final class PurchaseOrderReturnPrint {

    private PurchaseOrderReturnPrint() {
    }

    /** The status mark: Draft while open, Approved (Reprint once printed) when confirmed, paid or posted. */
    public static String mark(String fsStatus, boolean fbPrinted) {
        if (fsStatus == null) {
            return "DRAFT";
        }
        switch (fsStatus) {
            case PurchaseOrderReturnStatus.CONFIRMED:
            case PurchaseOrderReturnStatus.PAID:
            case PurchaseOrderReturnStatus.POSTED:
                return fbPrinted ? "APPROVED - REPRINT" : "APPROVED";
            case PurchaseOrderReturnStatus.CANCELLED:
                return "CANCELLED";
            case PurchaseOrderReturnStatus.VOID:
                return "VOID";
            default:
                return "DRAFT";
        }
    }

    static final String[] TEXT_PARAMS = {"sCompnyNm", "sBranchNm", "sAddressx", "sSupplierNm", "sTransNox", "sTransact",
        "sReferNox", "sReferDate", "sRemarks", "sPreparedBy", "sApprovedBy", "sMark"};

    /**
     * Fills the printout.
     *
     * @param foParameters the parameters printRecord prepares (dTransDte and
     * dReferDte are turned into text here)
     * @param faLines the printed lines (PurchaseOrderReturn.TransactionDetail)
     * @param fbSerialized units with serials: the serial prints under the
     * description and there is no measure column
     */
    public static JasperPrint fill(Map<String, Object> foParameters, List<?> faLines, boolean fbSerialized,
            double fnTotal) throws JRException {
        Map<String, Object> loParams = new HashMap<>();
        for (String lsName : TEXT_PARAMS) {
            Object loValue = foParameters.get(lsName);
            loParams.put(lsName, loValue == null ? "" : String.valueOf(loValue));
        }
        loParams.put("sTransact", ReturnReportLayout.date((Date) foParameters.get("dTransDte")));
        loParams.put("sReferDate", ReturnReportLayout.date((Date) foParameters.get("dReferDte")));
        loParams.put("nTotal", fnTotal);
        return JasperFillManager.fillReport(JasperCompileManager.compileReport(design(fbSerialized)), loParams,
                new JRBeanCollectionDataSource(faLines));
    }

    static JasperDesign design(boolean fbSerialized) throws JRException {
        JasperDesign loDesign = new JasperDesign();
        loDesign.setName(fbSerialized ? "PurchaseOrderReturn_Serialize" : "PurchaseOrderReturn");
        loDesign.setPageWidth(595);
        loDesign.setPageHeight(842);
        loDesign.setLeftMargin(30);
        loDesign.setRightMargin(30);
        loDesign.setTopMargin(30);
        loDesign.setBottomMargin(30);
        loDesign.setColumnWidth(535);
        for (String lsName : TEXT_PARAMS) {
            loDesign.addParameter(parameter(lsName, String.class));
        }
        loDesign.addParameter(parameter("nTotal", Double.class));
        String[][] laFields = {{"nRowNo", "java.lang.Integer"}, {"sBarcode", "java.lang.String"},
            {"sDescription", "java.lang.String"}, {"sMeasure", "java.lang.String"}, {"nUprice", "java.lang.Double"},
            {"nOrder", "java.lang.Double"}, {"nTotal", "java.lang.Double"}};
        for (String[] laField : laFields) {
            JRDesignField loField = new JRDesignField();
            loField.setName(laField[0]);
            loField.setValueClassName(laField[1]);
            loDesign.addField(loField);
        }

        JRDesignBand loTitle = new JRDesignBand();
        loTitle.setHeight(150);
        loTitle.addElement(text("$P{sCompnyNm}", 0, 0, 385, 16, 12, true, HorizontalTextAlignEnum.LEFT, null));
        loTitle.addElement(text("$P{sMark}", 385, 0, 150, 16, 10, true, HorizontalTextAlignEnum.RIGHT, null));
        loTitle.addElement(text("$P{sBranchNm}", 0, 17, 535, 13, 9, false, HorizontalTextAlignEnum.LEFT, null));
        loTitle.addElement(text("$P{sAddressx}", 0, 30, 535, 13, 8, false, HorizontalTextAlignEnum.LEFT, null));
        loTitle.addElement(label("PURCHASE ORDER RETURN", 0, 48, 535, 16, 11, true, HorizontalTextAlignEnum.CENTER));
        String[][] laLeft = {{"Return No", "$P{sTransNox}"}, {"Date", "$P{sTransact}"}, {"Supplier", "$P{sSupplierNm}"}};
        String[][] laRight = {{"Receiving No", "$P{sReferNox}"}, {"Receiving Date", "$P{sReferDate}"}};
        for (int lnRow = 0; lnRow < laLeft.length; lnRow++) {
            int lnY = 72 + lnRow * 14;
            loTitle.addElement(label(laLeft[lnRow][0], 0, lnY, 70, 14, 9, true, HorizontalTextAlignEnum.LEFT));
            loTitle.addElement(text(laLeft[lnRow][1], 70, lnY, 230, 14, 9, false, HorizontalTextAlignEnum.LEFT, null));
        }
        for (int lnRow = 0; lnRow < laRight.length; lnRow++) {
            int lnY = 72 + lnRow * 14;
            loTitle.addElement(label(laRight[lnRow][0], 310, lnY, 85, 14, 9, true, HorizontalTextAlignEnum.LEFT));
            loTitle.addElement(text(laRight[lnRow][1], 395, lnY, 140, 14, 9, false, HorizontalTextAlignEnum.LEFT, null));
        }
        loTitle.addElement(label("Remarks", 0, 116, 70, 14, 9, true, HorizontalTextAlignEnum.LEFT));
        loTitle.addElement(text("$P{sRemarks}", 70, 116, 465, 28, 9, false, HorizontalTextAlignEnum.LEFT, null));
        loDesign.setTitle(loTitle);

        Object[][] laColumns = fbSerialized
                ? new Object[][]{{"nRowNo", "No", 24, null}, {"sBarcode", "Brand", 90, null},
                    {"sDescription", "Description / Serial", 226, null}, {"nUprice", "Unit Cost", 70, "#,##0.00"},
                    {"nOrder", "Qty", 45, "#,##0.##"}, {"nTotal", "Amount", 80, "#,##0.00"}}
                : new Object[][]{{"nRowNo", "No", 24, null}, {"sBarcode", "Barcode", 90, null},
                    {"sDescription", "Description", 176, null}, {"sMeasure", "Measure", 50, null},
                    {"nUprice", "Unit Cost", 70, "#,##0.00"}, {"nOrder", "Qty", 45, "#,##0.##"},
                    {"nTotal", "Amount", 80, "#,##0.00"}};
        int lnLine = fbSerialized ? 26 : 14;
        JRDesignBand loHeader = new JRDesignBand();
        loHeader.setHeight(16);
        JRDesignBand loDetail = new JRDesignBand();
        loDetail.setHeight(lnLine);
        int lnX = 0;
        for (Object[] laColumn : laColumns) {
            int lnWidth = (Integer) laColumn[2];
            HorizontalTextAlignEnum loAlign = laColumn[3] == null && !"nRowNo".equals(laColumn[0])
                    ? HorizontalTextAlignEnum.LEFT : HorizontalTextAlignEnum.RIGHT;
            loHeader.addElement(label((String) laColumn[1], lnX, 0, lnWidth, 16, 8, true, loAlign));
            JRDesignTextField loText = text("$F{" + laColumn[0] + "}", lnX, 0, lnWidth, lnLine, 8, false, loAlign,
                    (String) laColumn[3]);
            if ("sDescription".equals(laColumn[0])) {
                //the serial prints on the second line of the description
                loText.setTextAdjust(TextAdjustEnum.STRETCH_HEIGHT);
            }
            loDetail.addElement(loText);
            lnX += lnWidth;
        }
        loDesign.setColumnHeader(loHeader);
        ((JRDesignSection) loDesign.getDetailSection()).addBand(loDetail);

        JRDesignBand loSummary = new JRDesignBand();
        loSummary.setHeight(90);
        loSummary.addElement(label("Total", 335, 6, 120, 13, 9, true, HorizontalTextAlignEnum.LEFT));
        loSummary.addElement(text("$P{nTotal}", 455, 6, 80, 13, 9, true, HorizontalTextAlignEnum.RIGHT, "#,##0.00"));
        //printRecord already words them ("Prepared by: name date"); a step not done prints blank
        loSummary.addElement(text("$P{sPreparedBy}", 0, 50, 260, 26, 8, false, HorizontalTextAlignEnum.LEFT, null));
        loSummary.addElement(text("$P{sApprovedBy}", 275, 50, 260, 26, 8, false, HorizontalTextAlignEnum.LEFT, null));
        loDesign.setSummary(loSummary);

        JRDesignBand loFooter = new JRDesignBand();
        loFooter.setHeight(14);
        loFooter.addElement(text("\"Page \" + $V{PAGE_NUMBER}", 0, 0, 535, 14, 7, false, HorizontalTextAlignEnum.RIGHT, null));
        loDesign.setPageFooter(loFooter);
        loDesign.setWhenNoDataType(WhenNoDataTypeEnum.ALL_SECTIONS_NO_DETAIL);
        return loDesign;
    }
}
