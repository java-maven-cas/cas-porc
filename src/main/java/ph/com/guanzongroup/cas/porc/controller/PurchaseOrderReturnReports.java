package ph.com.guanzongroup.cas.porc.controller;

import static ph.com.guanzongroup.cas.porc.controller.ReturnReportLayout.text;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import ph.com.guanzongroup.cas.porc.controller.ReturnReportLayout.Column;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReturnStatus;
import ph.com.guanzongroup.cas.porc.validator.PurchaseOrderReturnRules;

/**
 * WI-0025 slice 4 (rules section 8; PR-FR-025, PR-BR-039): the PO return
 * reports, as the PO cancellation reports (WI-0024).
 * <ul>
 * <li>Register: one row per return of the period, every status.</li>
 * <li>Returned lines: the lines of returns at Confirmed, Paid or Posted.</li>
 * <li>Summary by supplier, branch, industry, category, item or reason: the
 * returned quantity and amount of those returns.</li>
 * </ul>
 *
 * <p>
 * The amount is the returned quantity times the line's unit cost as saved on
 * the return (no VAT or discount: Proposed, as WI-0024 decision 13). Lines
 * marked removed (cReversex "-") are left out. The date range is on the
 * return date. The access scope is the report screen's.</p>
 */
public final class PurchaseOrderReturnReports {

    private PurchaseOrderReturnReports() {
    }

    /** How the summary groups the returned lines. */
    public enum GroupBy {
        SUPPLIER("Supplier", "IFNULL(c.sCompnyNm, '')"),
        BRANCH("Branch", "IFNULL(g.sBranchNm, '')"),
        INDUSTRY("Industry", "IFNULL(d.sDescript, '')"),
        CATEGORY("Category", "IFNULL(j.sDescript, '')"),
        ITEM("Item", "TRIM(CONCAT(IFNULL(i.sBarCodex, ''), ' ', IFNULL(i.sDescript, '')))"),
        REASON("Reason", "IFNULL(a.sRemarksx, '')");

        final String heading;
        final String column;

        GroupBy(String fsHeading, String fsColumn) {
            heading = fsHeading;
            column = fsColumn;
        }

        public String getHeading() {
            return heading;
        }
    }

    /** The report screen's filters; an empty value: any. */
    public static final class Filter {

        final String dateFrom;
        final String dateTo;
        String industryCode = "";
        String categoryCode = "";
        String branchCode = "";
        String industry = "";
        String category = "";
        String branch = "";
        String supplier = "";
        String receivingNo = "";

        /**
         * @param fsDateFrom yyyy-MM-dd
         * @param fsDateTo yyyy-MM-dd
         */
        public Filter(String fsDateFrom, String fsDateTo) {
            dateFrom = fsDateFrom;
            dateTo = fsDateTo;
        }

        /** The menu's industry and category and the user's branch (exact codes). */
        public Filter scope(String fsIndustryCode, String fsCategoryCode, String fsBranchCode) {
            industryCode = nvl(fsIndustryCode);
            categoryCode = nvl(fsCategoryCode);
            branchCode = nvl(fsBranchCode);
            return this;
        }

        /** Name filters (contains); used when the screen is not scoped. */
        public Filter names(String fsIndustry, String fsCategory, String fsBranch) {
            industry = nvl(fsIndustry);
            category = nvl(fsCategory);
            branch = nvl(fsBranch);
            return this;
        }

        public Filter supplier(String fsSupplier) {
            supplier = nvl(fsSupplier);
            return this;
        }

        /** Receiving number (contains). */
        public Filter receivingNo(String fsReceivingNo) {
            receivingNo = nvl(fsReceivingNo);
            return this;
        }

        String condition() {
            return "a.dTransact BETWEEN " + SQLUtil.toSQL(dateFrom) + " AND " + SQLUtil.toSQL(dateTo)
                    + equal("a.sIndstCdx", industryCode)
                    + equal("a.sCategrCd", categoryCode)
                    + equal("a.sBranchCd", branchCode)
                    + like("d.sDescript", industry)
                    + like("j.sDescript", category)
                    + like("g.sBranchNm", branch)
                    + like("c.sCompnyNm", supplier)
                    + like("a.sSourceNo", receivingNo);
        }

        private static String equal(String fsColumn, String fsValue) {
            return fsValue == null || fsValue.trim().isEmpty()
                    ? "" : " AND " + fsColumn + " = " + SQLUtil.toSQL(fsValue.trim());
        }

        private static String like(String fsColumn, String fsValue) {
            return fsValue == null || fsValue.trim().isEmpty()
                    ? "" : " AND " + fsColumn + " LIKE " + SQLUtil.toSQL("%" + fsValue.trim() + "%");
        }
    }

    // =====================================================================
    // Rows (bean properties are the report columns)
    // =====================================================================
    /** One return. */
    public static final class RegisterLine {

        String transactionNo = "";
        Date transactionDate;
        String receivingNo = "";
        String branch = "";
        String industry = "";
        String category = "";
        String supplier = "";
        int lines;
        double total;
        String status = "";
        String remarks = "";

        public String getTransactionNo() {
            return transactionNo;
        }

        public String getTransactionDate() {
            return ReturnReportLayout.date(transactionDate);
        }

        public String getReceivingNo() {
            return receivingNo;
        }

        public String getBranch() {
            return branch;
        }

        public String getIndustry() {
            return industry;
        }

        public String getCategory() {
            return category;
        }

        public String getSupplier() {
            return supplier;
        }

        public Integer getLines() {
            return lines;
        }

        public Double getTotal() {
            return total;
        }

        public String getStatus() {
            return status;
        }

        public String getRemarks() {
            return remarks;
        }
    }

    /** One returned line. */
    public static final class ReturnedLine {

        String transactionNo = "";
        Date transactionDate;
        String receivingNo = "";
        String orderNo = "";
        String branch = "";
        String supplier = "";
        String barcode = "";
        String item = "";
        String serial = "";
        double quantity;
        double unitPrice;
        String status = "";

        public String getTransactionNo() {
            return transactionNo;
        }

        public String getTransactionDate() {
            return ReturnReportLayout.date(transactionDate);
        }

        public String getReceivingNo() {
            return receivingNo;
        }

        public String getOrderNo() {
            return orderNo;
        }

        public String getBranch() {
            return branch;
        }

        public String getSupplier() {
            return supplier;
        }

        public String getBarcode() {
            return barcode;
        }

        public String getItem() {
            return item;
        }

        public String getSerial() {
            return serial;
        }

        public Double getQuantity() {
            return quantity;
        }

        public Double getUnitPrice() {
            return unitPrice;
        }

        public Double getAmount() {
            return quantity * unitPrice;
        }

        public String getStatus() {
            return status;
        }
    }

    /** One group of the summary. */
    public static final class SummaryLine {

        String group = "";
        int returns;
        double quantity;
        double amount;

        public String getGroup() {
            return group;
        }

        public Integer getReturns() {
            return returns;
        }

        public Double getQuantity() {
            return quantity;
        }

        public Double getAmount() {
            return amount;
        }
    }

    // =====================================================================
    // SQL
    // =====================================================================
    private static final String JOINS
            = " LEFT JOIN Client_Master c ON c.sClientID = a.sSupplier"
            + " LEFT JOIN Industry d ON d.sIndstCdx = a.sIndstCdx"
            + " LEFT JOIN Category j ON j.sCategrCd = a.sCategrCd"
            + " LEFT JOIN Branch g ON g.sBranchCd = a.sBranchCd";

    /** Lines kept on the return (removed lines are marked "-"). */
    static final String KEPT_LINE = " AND IFNULL(b.cReversex, '+') <> '-'";

    /** Confirmed, Paid and Posted: the returns whose goods went back (PR-BR-039). */
    static String returnedStatuses() {
        return " AND a.cTranStat IN (" + PurchaseOrderReturnRules.sqlList(PurchaseOrderReturnRules.COUNTED_STATUSES) + ")";
    }

    static String registerSQL(Filter foFilter) {
        return "SELECT a.sTransNox, a.dTransact, a.sSourceNo, a.nEntryNox, a.nTranTotl, a.cTranStat, a.sRemarksx,"
                + " IFNULL(c.sCompnyNm, '') xSupplier, IFNULL(d.sDescript, '') xIndustry,"
                + " IFNULL(j.sDescript, '') xCategory, IFNULL(g.sBranchNm, '') xBranchNm"
                + " FROM PO_Return_Master a" + JOINS
                + " WHERE " + foFilter.condition()
                + " ORDER BY a.dTransact, a.sTransNox";
    }

    static String linesSQL(Filter foFilter) {
        return "SELECT a.sTransNox, a.dTransact, a.sSourceNo, a.cTranStat, b.nEntryNox, b.sSourceNo xOrderNo,"
                + " b.nQuantity, b.nUnitPrce, IFNULL(i.sBarCodex, '') xBarCodex, IFNULL(i.sDescript, '') xDescript,"
                + " IFNULL(s.sSerial01, '') xSerial01, IFNULL(c.sCompnyNm, '') xSupplier, IFNULL(g.sBranchNm, '') xBranchNm"
                + " FROM PO_Return_Master a"
                + " JOIN PO_Return_Detail b ON b.sTransNox = a.sTransNox"
                + " LEFT JOIN Inventory i ON i.sStockIDx = b.sStockIDx"
                + " LEFT JOIN Inv_Serial s ON s.sSerialID = b.sSerialID AND IFNULL(b.sSerialID, '') <> ''"
                + JOINS
                + " WHERE " + foFilter.condition()
                + returnedStatuses() + KEPT_LINE
                + " ORDER BY a.dTransact, a.sTransNox, b.nEntryNox";
    }

    static String summarySQL(Filter foFilter, GroupBy foGroup) {
        return "SELECT " + foGroup.column + " xGroup, COUNT(DISTINCT a.sTransNox) nReturns,"
                + " SUM(b.nQuantity) nQuantity, SUM(b.nQuantity * b.nUnitPrce) nAmountxx"
                + " FROM PO_Return_Master a"
                + " JOIN PO_Return_Detail b ON b.sTransNox = a.sTransNox"
                + " LEFT JOIN Inventory i ON i.sStockIDx = b.sStockIDx"
                + JOINS
                + " WHERE " + foFilter.condition()
                + returnedStatuses() + KEPT_LINE
                + " GROUP BY " + foGroup.column
                + " ORDER BY " + foGroup.column;
    }

    /** The status name in normal case ("Confirmed"); the code itself when unknown. */
    public static String statusName(String fsStatus) {
        switch (text(fsStatus)) {
            case PurchaseOrderReturnStatus.OPEN:
                return "Open";
            case PurchaseOrderReturnStatus.CONFIRMED:
                return "Confirmed";
            case PurchaseOrderReturnStatus.PAID:
                return "Paid";
            case PurchaseOrderReturnStatus.CANCELLED:
                return "Cancelled";
            case PurchaseOrderReturnStatus.VOID:
                return "Void";
            case PurchaseOrderReturnStatus.POSTED:
                return "Posted";
            case PurchaseOrderReturnStatus.RETURNED:
                return "Returned";
            default:
                return text(fsStatus);
        }
    }

    // =====================================================================
    // Loading
    // =====================================================================
    public static List<RegisterLine> register(GRiderCAS foGRider, Filter foFilter) throws SQLException {
        List<RegisterLine> laRows = new ArrayList<>();
        ResultSet loRS = ReturnReportLayout.query(foGRider, registerSQL(foFilter));
        try {
            while (loRS.next()) {
                RegisterLine loRow = new RegisterLine();
                loRow.transactionNo = text(loRS.getString("sTransNox"));
                loRow.transactionDate = loRS.getDate("dTransact");
                loRow.receivingNo = text(loRS.getString("sSourceNo"));
                loRow.branch = text(loRS.getString("xBranchNm"));
                loRow.industry = text(loRS.getString("xIndustry"));
                loRow.category = text(loRS.getString("xCategory"));
                loRow.supplier = text(loRS.getString("xSupplier"));
                loRow.lines = loRS.getInt("nEntryNox");
                loRow.total = loRS.getDouble("nTranTotl");
                loRow.status = statusName(loRS.getString("cTranStat"));
                loRow.remarks = text(loRS.getString("sRemarksx"));
                laRows.add(loRow);
            }
        } finally {
            MiscUtil.close(loRS);
        }
        return laRows;
    }

    public static List<ReturnedLine> returnedLines(GRiderCAS foGRider, Filter foFilter) throws SQLException {
        List<ReturnedLine> laRows = new ArrayList<>();
        ResultSet loRS = ReturnReportLayout.query(foGRider, linesSQL(foFilter));
        try {
            while (loRS.next()) {
                ReturnedLine loRow = new ReturnedLine();
                loRow.transactionNo = text(loRS.getString("sTransNox"));
                loRow.transactionDate = loRS.getDate("dTransact");
                loRow.receivingNo = text(loRS.getString("sSourceNo"));
                loRow.orderNo = text(loRS.getString("xOrderNo"));
                loRow.branch = text(loRS.getString("xBranchNm"));
                loRow.supplier = text(loRS.getString("xSupplier"));
                loRow.barcode = text(loRS.getString("xBarCodex"));
                loRow.item = text(loRS.getString("xDescript"));
                loRow.serial = text(loRS.getString("xSerial01"));
                loRow.quantity = loRS.getDouble("nQuantity");
                loRow.unitPrice = loRS.getDouble("nUnitPrce");
                loRow.status = statusName(loRS.getString("cTranStat"));
                laRows.add(loRow);
            }
        } finally {
            MiscUtil.close(loRS);
        }
        return laRows;
    }

    public static List<SummaryLine> summary(GRiderCAS foGRider, Filter foFilter, GroupBy foGroup) throws SQLException {
        List<SummaryLine> laRows = new ArrayList<>();
        ResultSet loRS = ReturnReportLayout.query(foGRider, summarySQL(foFilter, foGroup));
        try {
            while (loRS.next()) {
                SummaryLine loRow = new SummaryLine();
                loRow.group = text(loRS.getString("xGroup"));
                loRow.returns = loRS.getInt("nReturns");
                loRow.quantity = loRS.getDouble("nQuantity");
                loRow.amount = loRS.getDouble("nAmountxx");
                laRows.add(loRow);
            }
        } finally {
            MiscUtil.close(loRS);
        }
        return laRows;
    }

    /** A total row for the summary (group "Total"). The return count may count a return in two groups. */
    public static SummaryLine total(List<SummaryLine> faRows) {
        SummaryLine loTotal = new SummaryLine();
        loTotal.group = "Total";
        for (SummaryLine loRow : faRows) {
            loTotal.returns += loRow.returns;
            loTotal.quantity += loRow.quantity;
            loTotal.amount += loRow.amount;
        }
        return loTotal;
    }

    // =====================================================================
    // Layouts
    // =====================================================================
    static final Column[] REGISTER_COLUMNS = {
        new Column("transactionNo", "Return No", 76, String.class),
        new Column("transactionDate", "Date", 52, String.class),
        new Column("receivingNo", "Receiving No", 76, String.class),
        new Column("branch", "Branch", 90, String.class),
        new Column("industry", "Industry", 66, String.class),
        new Column("category", "Category", 66, String.class),
        new Column("supplier", "Supplier", 130, String.class),
        new Column("lines", "Lines", 30, Integer.class),
        new Column("total", "Total", 70, Double.class),
        new Column("status", "Status", 56, String.class),
        new Column("remarks", "Remarks", 90, String.class)};

    static final Column[] LINE_COLUMNS = {
        new Column("transactionNo", "Return No", 70, String.class),
        new Column("transactionDate", "Date", 50, String.class),
        new Column("receivingNo", "Receiving No", 70, String.class),
        new Column("orderNo", "PO No", 66, String.class),
        new Column("branch", "Branch", 70, String.class),
        new Column("supplier", "Supplier", 96, String.class),
        new Column("barcode", "Barcode", 66, String.class),
        new Column("item", "Item", 102, String.class),
        new Column("serial", "Serial", 70, String.class),
        new Column("quantity", "Qty", 36, Double.class),
        new Column("unitPrice", "Unit Cost", 52, Double.class),
        new Column("amount", "Amount", 54, Double.class)};

    static Column[] summaryColumns(GroupBy foGroup) {
        return new Column[]{
            new Column("group", foGroup.heading, 330, String.class),
            new Column("returns", "Returns", 90, Integer.class),
            new Column("quantity", "Returned Qty", 90, Double.class),
            new Column("amount", "Returned Amount", 110, Double.class)};
    }

    public static JasperPrint fillRegister(String fsCompany, String fsSubtitle, List<RegisterLine> faRows)
            throws JRException {
        return ReturnReportLayout.fill("PO Return Register", fsCompany, fsSubtitle, REGISTER_COLUMNS, faRows);
    }

    public static JasperPrint fillReturnedLines(String fsCompany, String fsSubtitle, List<ReturnedLine> faRows)
            throws JRException {
        return ReturnReportLayout.fill("PO Returned Lines (confirmed, paid, posted)", fsCompany, fsSubtitle,
                LINE_COLUMNS, faRows);
    }

    /** The summary with its total as the last row. */
    public static JasperPrint fillSummary(String fsCompany, String fsSubtitle, GroupBy foGroup, List<SummaryLine> faRows)
            throws JRException {
        List<SummaryLine> laRows = new ArrayList<>(faRows);
        laRows.add(total(faRows));
        return ReturnReportLayout.fill("PO Return Summary by " + foGroup.heading + " (confirmed, paid, posted)",
                fsCompany, fsSubtitle, summaryColumns(foGroup), laRows);
    }

    private static String nvl(String fsValue) {
        return fsValue == null ? "" : fsValue;
    }
}
