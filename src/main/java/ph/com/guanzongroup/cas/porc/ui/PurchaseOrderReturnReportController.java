package ph.com.guanzongroup.cas.porc.ui;

import java.net.URL;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.util.StringConverter;
import javax.swing.SwingUtilities;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;
import ph.com.guanzongroup.appdriver.agent.ShowMessageFX;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenAccess;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenFooter;
import ph.com.guanzongroup.appdriver.agent.screen.ScreenInterface;
import ph.com.guanzongroup.appdriver.base.GRiderCAS;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import ph.com.guanzongroup.cas.porc.controller.PurchaseOrderReturnReports;
import ph.com.guanzongroup.cas.porc.ui.utility.ScreenShortcuts;

/**
 * WI-0025 slice 4 (PR-FR-025, PR-BR-039): the PO return reports (register,
 * returned lines, summaries by supplier, branch, industry, category, item and
 * reason), shown in the report viewer. Copied from the cas-po report screen
 * of WI-0024.
 *
 * <p>
 * Access scope (as the quotation reports): a menu of an industry other than
 * the main or general one shows only its industry and category and the user's
 * branch; those filters are then locked and exact.</p>
 */
public class PurchaseOrderReturnReportController implements Initializable, ScreenInterface {

    static final String REGISTER = "Register";
    static final String LINES = "Returned lines (confirmed, paid, posted)";
    static final String BY = "Summary by ";
    static final String[] CHOICES = {REGISTER, LINES, BY + "supplier", BY + "branch", BY + "industry",
        BY + "category", BY + "item", BY + "reason"};

    private final String pxeModuleName = "PO Return Reports";
    private GRiderCAS oApp;
    private Runnable poOnClose;
    private String psIndustryId = "";
    private String psCompanyId = "";
    private String psCategoryId = "";
    private boolean pbScopeLocked;

    @FXML
    private AnchorPane AnchorMain, apBrowse;
    @FXML
    private ComboBox<String> cmbReport;
    @FXML
    private DatePicker dpDateFrom, dpDateTo;
    @FXML
    private TextField tfSearchIndustry, tfSearchCategory, tfSearchBranch, tfSearchSupplier, tfSearchReceivingNo;
    @FXML
    private Label lblSource, lblDescription;
    @FXML
    private Button btnPrint, btnClose;

    @Override
    public void setGRider(GRiderCAS foValue) {
        oApp = foValue;
    }

    @Override
    public void setIndustryID(String fsValue) {
        psIndustryId = fsValue == null ? "" : fsValue;
    }

    @Override
    public void setCompanyID(String fsValue) {
        psCompanyId = fsValue == null ? "" : fsValue;
    }

    @Override
    public void setCategoryID(String fsValue) {
        psCategoryId = fsValue == null ? "" : fsValue;
    }

    @Override
    public void setOnClose(Runnable foOnClose) {
        poOnClose = foOnClose;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cmbReport.setItems(FXCollections.observableArrayList(CHOICES));
        cmbReport.valueProperty().addListener((obs, oldValue, newValue) -> lblDescription.setText(description(newValue)));
        cmbReport.getSelectionModel().select(REGISTER);
        dateFormat(dpDateFrom, dpDateTo);
        ScreenShortcuts.on(AnchorMain).add(btnPrint, "Shortcut+P");

        Platform.runLater(() -> {
            try {
                LocalDate ldToday = toLocalDate(oApp.getServerDate());
                dpDateFrom.setValue(ldToday.withDayOfMonth(1));
                dpDateTo.setValue(ldToday);
                ScreenFooter.showCompany(lblSource, oApp, psCompanyId);
                if (isScoped(psIndustryId)) {
                    pbScopeLocked = true;
                    tfSearchIndustry.setText(lookup("SELECT sDescript FROM Industry WHERE sIndstCdx = " + SQLUtil.toSQL(psIndustryId)));
                    tfSearchCategory.setText(lookup("SELECT sDescript FROM Category WHERE sCategrCd = " + SQLUtil.toSQL(psCategoryId)));
                    tfSearchBranch.setText(oApp.getBranchName());
                    tfSearchIndustry.setDisable(true);
                    tfSearchCategory.setDisable(true);
                    tfSearchBranch.setDisable(true);
                }
            } catch (SQLException ex) {
                Logger.getLogger(getClass().getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
                ShowMessageFX.Error(null, pxeModuleName, MiscUtil.getException(ex));
            }
        });

        //user access: hide the buttons of the actions this user may not use (keys as in PurchaseOrderScreens)
        ScreenAccess.of(oApp, this)
                .action("PRINT", btnPrint)
                .apply();
    }

    /** As the quotation reports: the main and general industries see every industry. */
    static boolean isScoped(String fsIndustryId) {
        return !fsIndustryId.equals(System.getProperty("sys.main.industry"))
                && !fsIndustryId.equals(System.getProperty("sys.general.industry"));
    }

    /** The summary grouping of a choice; null for the register and the lines. */
    static PurchaseOrderReturnReports.GroupBy groupOf(String fsChoice) {
        if (fsChoice == null || !fsChoice.startsWith(BY)) {
            return null;
        }
        String lsGroup = fsChoice.substring(BY.length()).toUpperCase();
        return PurchaseOrderReturnReports.GroupBy.valueOf(lsGroup);
    }

    static String description(String fsChoice) {
        if (LINES.equals(fsChoice)) {
            return "The lines of confirmed, paid and posted returns of the period: receiving, PO, item, serial,"
                    + " returned quantity, unit cost and the amount.";
        }
        if (groupOf(fsChoice) != null) {
            return "The returned quantity and amount of confirmed, paid and posted returns of the period, per "
                    + groupOf(fsChoice).getHeading().toLowerCase() + ", with the total.";
        }
        return "One row per return of the period, every status, with its total and remarks.";
    }

    @FXML
    private void cmdButton_Click(ActionEvent event) {
        String lsButton = ((Button) event.getSource()).getId();
        switch (lsButton) {
            case "btnPrint":
                showReport();
                break;
            case "btnClose":
                if (ShowMessageFX.YesNo(null, "Close Tab", "Are you sure you want to close this Tab?")) {
                    if (poOnClose != null) {
                        poOnClose.run();
                    } else if (AnchorMain.getScene() != null) {
                        ((javafx.stage.Stage) AnchorMain.getScene().getWindow()).close();
                    }
                }
                break;
            default:
                ShowMessageFX.Warning(null, pxeModuleName, "Button with name " + lsButton + " not registered.");
                break;
        }
    }

    private void showReport() {
        if (dpDateFrom.getValue() == null || dpDateTo.getValue() == null) {
            ShowMessageFX.Warning(null, pxeModuleName, "Please set the date range.");
            return;
        }
        if (dpDateFrom.getValue().isAfter(dpDateTo.getValue())) {
            ShowMessageFX.Warning(null, pxeModuleName, "The 'From' date cannot be after the 'To' date.");
            return;
        }
        String lsFrom = dpDateFrom.getValue().toString();
        String lsTo = dpDateTo.getValue().toString();
        PurchaseOrderReturnReports.Filter loFilter = new PurchaseOrderReturnReports.Filter(lsFrom, lsTo)
                .supplier(tfSearchSupplier.getText())
                .receivingNo(tfSearchReceivingNo.getText());
        if (pbScopeLocked) {
            loFilter.scope(psIndustryId, psCategoryId, oApp.getBranchCode());
        } else {
            loFilter.names(tfSearchIndustry.getText(), tfSearchCategory.getText(), tfSearchBranch.getText());
        }
        String lsChoice = cmbReport.getValue();
        String lsCompany = lblSource.getText();
        String lsSubtitle = subtitle(lsFrom, lsTo);
        try {
            JasperPrint loPrint;
            int lnRows;
            PurchaseOrderReturnReports.GroupBy loGroup = groupOf(lsChoice);
            if (loGroup != null) {
                List<PurchaseOrderReturnReports.SummaryLine> laRows = PurchaseOrderReturnReports.summary(oApp, loFilter, loGroup);
                lnRows = laRows.size();
                loPrint = PurchaseOrderReturnReports.fillSummary(lsCompany, lsSubtitle, loGroup, laRows);
            } else if (LINES.equals(lsChoice)) {
                List<PurchaseOrderReturnReports.ReturnedLine> laRows = PurchaseOrderReturnReports.returnedLines(oApp, loFilter);
                lnRows = laRows.size();
                loPrint = PurchaseOrderReturnReports.fillReturnedLines(lsCompany, lsSubtitle, laRows);
            } else {
                List<PurchaseOrderReturnReports.RegisterLine> laRows = PurchaseOrderReturnReports.register(oApp, loFilter);
                lnRows = laRows.size();
                loPrint = PurchaseOrderReturnReports.fillRegister(lsCompany, lsSubtitle, laRows);
            }
            if (lnRows == 0) {
                ShowMessageFX.Information(null, pxeModuleName, "No record found.");
                return;
            }
            SwingUtilities.invokeLater(() -> JasperViewer.viewReport(loPrint, false));
        } catch (SQLException | JRException ex) {
            Logger.getLogger(getClass().getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
            ShowMessageFX.Error(null, pxeModuleName, MiscUtil.getException(ex));
        }
    }

    private String subtitle(String fsFrom, String fsTo) {
        DateTimeFormatter loOut = DateTimeFormatter.ofPattern("MMMM d, yyyy");
        StringBuilder loText = new StringBuilder("Returns dated ")
                .append(LocalDate.parse(fsFrom).format(loOut)).append(" - ")
                .append(LocalDate.parse(fsTo).format(loOut));
        filter(loText, "Industry", tfSearchIndustry.getText());
        filter(loText, "Category", tfSearchCategory.getText());
        filter(loText, "Branch", tfSearchBranch.getText());
        filter(loText, "Supplier", tfSearchSupplier.getText());
        filter(loText, "Receiving No", tfSearchReceivingNo.getText());
        return loText.toString();
    }

    private static void filter(StringBuilder foText, String fsName, String fsValue) {
        if (fsValue != null && !fsValue.trim().isEmpty()) {
            foText.append("; ").append(fsName).append(": ").append(fsValue.trim());
        }
    }

    private String lookup(String fsSQL) throws SQLException {
        ResultSet loRS = oApp.executeQuery(fsSQL);
        if (loRS == null) {
            throw new SQLException("Unable to load the report filters.");
        }
        try {
            return loRS.next() ? loRS.getString(1) : "";
        } finally {
            MiscUtil.close(loRS);
        }
    }

    private static void dateFormat(DatePicker... faPickers) {
        DateTimeFormatter loFormat = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        for (DatePicker loPicker : faPickers) {
            loPicker.setConverter(new StringConverter<LocalDate>() {
                @Override
                public String toString(LocalDate fdValue) {
                    return fdValue == null ? "" : loFormat.format(fdValue);
                }

                @Override
                public LocalDate fromString(String fsValue) {
                    return fsValue == null || fsValue.trim().isEmpty() ? null : LocalDate.parse(fsValue.trim(), loFormat);
                }
            });
        }
    }

    private static LocalDate toLocalDate(java.util.Date fdValue) {
        if (fdValue instanceof java.sql.Date) {
            return ((java.sql.Date) fdValue).toLocalDate();
        }
        return fdValue.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
