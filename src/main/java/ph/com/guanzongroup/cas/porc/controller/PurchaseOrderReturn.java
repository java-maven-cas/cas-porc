/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ph.com.guanzongroup.cas.porc.controller;

import ph.com.guanzongroup.cas.po.controller.PurchaseOrder;
import ph.com.guanzongroup.cas.po.controller.PurchaseOrderAttachments;
import ph.com.guanzongroup.appdriver.agent.systables.TransactionAttachment;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Platform;
import javax.script.ScriptException;
import javax.sql.rowset.CachedRowSet;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.swing.JRViewer;
import net.sf.jasperreports.swing.JRViewerToolbar;
import net.sf.jasperreports.view.JasperViewer;
import ph.com.guanzongroup.appdriver.agent.ActionAuthManager;
import ph.com.guanzongroup.appdriver.agent.MatrixAuthChecker;
import ph.com.guanzongroup.appdriver.agent.ShowDialogFX;
import ph.com.guanzongroup.appdriver.agent.ShowMessageFX;
import ph.com.guanzongroup.appdriver.agent.services.Model;
import ph.com.guanzongroup.appdriver.agent.services.Transaction;
import ph.com.guanzongroup.appdriver.base.GuanzonException;
import ph.com.guanzongroup.appdriver.base.MiscUtil;
import ph.com.guanzongroup.appdriver.base.SQLUtil;
import ph.com.guanzongroup.appdriver.constant.EditMode;
import ph.com.guanzongroup.appdriver.constant.Logical;
import ph.com.guanzongroup.appdriver.constant.RecordStatus;
import ph.com.guanzongroup.appdriver.constant.UserRight;
import ph.com.guanzongroup.appdriver.iface.GValidator;
import ph.com.guanzongroup.cas.clt.controller.AP_Client_Master;
import ph.com.guanzongroup.cas.clt.services.ClientControllers;
import ph.com.guanzongroup.cas.invx.InvSupplierPrice;
import ph.com.guanzongroup.cas.invx.InvTransCons;
import ph.com.guanzongroup.cas.invx.InventoryTransaction;
import ph.com.guanzongroup.cas.porc.model.Model_POReturn_Detail;
import ph.com.guanzongroup.cas.porc.model.Model_POReturn_Master;
import ph.com.guanzongroup.cas.porc.services.PurchaseOrderReceivingControllers;
import ph.com.guanzongroup.cas.porc.services.PurchaseOrderReturnControllers;
import ph.com.guanzongroup.cas.porc.services.PurchaseOrderReturnModels;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReturnStatus;
import ph.com.guanzongroup.cas.porc.validator.PurchaseOrderReturnRules;
import ph.com.guanzongroup.cas.porc.validator.PurchaseOrderReturnValidatorFactory;
import ph.com.guanzongroup.cas.fund.tbj.TBJEntry;
import ph.com.guanzongroup.cas.fund.tbj.TBJTransaction;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import ph.com.guanzongroup.cas.core.APTransaction;
import ph.com.guanzongroup.cas.core.GLTransaction;
import ph.com.guanzongroup.cas.fund.controller.CachePayable;
import ph.com.guanzongroup.cas.fund.controller.Journal;
import ph.com.guanzongroup.cas.fund.model.Model_Journal_Master;
import ph.com.guanzongroup.cas.fund.services.FundControllers;
import ph.com.guanzongroup.cas.fund.services.FundModels;
import ph.com.guanzongroup.cas.fund.status.CachePayableStatus;

/**
 *
 * @author Arsiela 04-28-2025
 */
public class PurchaseOrderReturn extends Transaction{
    private boolean pbIsFinance = false;
    private boolean pbIsPrint = false;
    //WI-0025 (D5): user level of the officer who approved in the current Confirm / Cancel
    //Return, so seekSupervisor does not ask a second time (tester: approval appeared twice)
    private int pnApprovingLevel = 0;
    private String psIndustryId = "";
    private String psCompanyId = "";
    private String psCategorCd = "";
    private String psTransNox = "";
    
    private Journal poJournal;
    private CachePayable poCachePayable;
    List<Model_POReturn_Master> paPORMaster;
    List<InventoryTransaction> paInventoryTransaction;
    List<Model> paDetailRemoved;
    
    public JSONObject InitTransaction() {
        SOURCE_CODE = InvTransCons.PURCHASE_RETURN;

        poMaster = new PurchaseOrderReturnModels(poGRider).PurchaseOrderReturnMaster();
        poDetail = new PurchaseOrderReturnModels(poGRider).PurchaseOrderReturnDetails();

        paDetail = new ArrayList<>();
        paDetailRemoved = new ArrayList<>();
        paInventoryTransaction = new ArrayList<>();

//        psIndustryId = poGRider.getIndustry();

        return initialize();
    }
    
    /**
     * Seek Approval method 
     * @return JSON
     * @throws SQLException
     * @throws SQLException
     * @throws GuanzonException 
     */
    public JSONObject seekApproval() 
            throws SQLException, SQLException, GuanzonException{
        poJSON = new JSONObject();
        //Moved only the script for seeking of approval - Arsiela 10-15-2025 - 14:11:01
            
        //load authorization manager that evaluates current users authority for this process
        ActionAuthManager loAuth = new ActionAuthManager(poGRider, "cas-purchasing");
        poJSON = loAuth.isAuthorized();

        //check if currenty user is authorized
        if(!((String)poJSON.get("result")).equalsIgnoreCase("true")){
           //if not authorized, check the type type of authorization required 
           if(((String)poJSON.get("code")).equalsIgnoreCase("regular")){
                //show process need regular authorization
                ShowMessageFX.Warning((String)poJSON.get("warning"), "Authorization Required", null);
                //get authorization from authoried personnel
                poJSON = ShowDialogFX.getUserApproval(poGRider);
                if("error".equals((String)poJSON.get("result"))){
                    return poJSON;
                }

               //check if approving officer is authorized
               String lsUserIDxx = poJSON.get("sUserIDxx").toString();
               int lnUserLevl = Integer.parseInt(poJSON.get("nUserLevl").toString());
               poJSON = loAuth.isAuthorized(lsUserIDxx, lnUserLevl);

               //if approving is not authorized then do not continue process
               if(!((String)poJSON.get("result")).equalsIgnoreCase("true")){
                   ShowMessageFX.Warning((String)poJSON.get("warning"), "Authorization Required", null);
                    poJSON.put("result", "error");
                    poJSON.put("message", "User is not an authorized approving officer.");
                    return poJSON;
               }
               setApproving(lsUserIDxx);
               pnApprovingLevel = lnUserLevl;
            }
            //needs authorization thru authorization matrix
            else{
               //show process needs authorization through the authority matrix
               ShowMessageFX.Warning((String)poJSON.get("warning"), "Authorization Required", null);
               poJSON.put("result", "error");
               poJSON.put("message", "User is not an authorized approving officer.");
               return poJSON;
            }
        }  
        
        poJSON.put("result", "success");
        poJSON.put("message", "success");
        return poJSON;
    
    }
    
    public JSONObject NewTransaction()
            throws CloneNotSupportedException, SQLException, GuanzonException {
        
        if(!pbWthParent){
            //Replaced script above by calling of method Arsiela 10-15-2025 09:25:01
            poJSON = seekApproval();
            if("error".equalsIgnoreCase((String)poJSON.get("result"))){
                return poJSON;
            }
        }
        
        //WI-0025 (PR-BR-040): a new return starts without the previous one's attachments
        if (poAttachments != null) {
            poAttachments.reset();
        }
        return newTransaction();
    }

    public JSONObject SaveTransaction()
            throws SQLException,
            GuanzonException,
            CloneNotSupportedException {
        return saveTransaction();
    }

    public JSONObject OpenTransaction(String transactionNo)
            throws CloneNotSupportedException,
            SQLException,
            GuanzonException {
        if(!pbWthParent){
            //Replaced script above by calling of method Arsiela 10-15-2025 09:25:01
            poJSON = seekApproval();
            if("error".equalsIgnoreCase((String)poJSON.get("result"))){
                return poJSON;
            }
        }
        
        //Clear data
        resetMaster();
        Detail().clear();
        Journal();
        if (poAttachments != null) {
            poAttachments.reset();
        }
        return openTransaction(transactionNo);
    }

    public JSONObject UpdateTransaction() throws SQLException, GuanzonException {
        //WI-0025 (D6, F5): Purchasing edits only an open return; Finance and printing as before
        poJSON = PurchaseOrderReturnRules.checkUpdate(Master().getTransactionStatus(), pbIsFinance, pbIsPrint);
        if (!"success".equals((String) poJSON.get("result"))) {
            return poJSON;
        }

        if(!pbWthParent){
            //Replaced script above by calling of method Arsiela 10-15-2025 09:25:01
            poJSON = seekApproval();
            if("error".equalsIgnoreCase((String)poJSON.get("result"))){
                return poJSON;
            }
        }
        
        return updateTransaction();
    }

    public JSONObject ConfirmTransaction(String remarks)
            throws ParseException,
            SQLException,
            GuanzonException,
            CloneNotSupportedException {
        poJSON = new JSONObject();

        String lsStatus = PurchaseOrderReturnStatus.CONFIRMED;
        pnApprovingLevel = 0; //WI-0025 (D5): no officer has approved this call yet
        boolean lbConfirm = true;

        //Make sure edit mode is ready
        if (getEditMode() != EditMode.READY) {
            poJSON.put("result", "error");
            poJSON.put("message", "No transacton was loaded.");
            return poJSON;
        }

        //WI-0025 (PR-BR-019, D3): lines, receiving, quantities and serials, before any approval prompt
        if (PurchaseOrderReturnStatus.OPEN.equals(Master().getTransactionStatus())) {
            poJSON = checkConfirm();
            if (!"success".equals((String) poJSON.get("result"))) {
                return poJSON;
            }
        }

        MatrixAuthChecker check = null; 
        
        if(!pbWthParent){
            //validator
            poJSON = isEntryOkay(lsStatus);
            if (!"success".equals((String) poJSON.get("result"))) {
                return poJSON;
            }

            //get the matrix return from isEntryOkey
            JSONArray loMatrix = (JSONArray) poJSON.get("matrix");

            //Check if there is a authorization request
            if(loMatrix != null){
                //initialized MatrixAuthChecker object
                check = new MatrixAuthChecker(poGRider, SOURCE_CODE, Master().getTransactionNo());
                //load the current autorization matrix request
                poJSON = check.loadAuth();

                //check if loading is okey
                if (!"success".equals((String) poJSON.get("result"))) {
                    return poJSON;
                }

                //check if authorization request is already approved by all authorizing personnel
                if(!check.isAuthOkay()){
                    //check if authorization request allows system approval
                    if(!check.isAllowSys()){
                        //extract the JSONObject from JSONArray
                        JSONObject loJson = (JSONObject)loMatrix.get(0);

                        //check if current user is authorized to approved this transaction
                        poJSON = MatrixAuth.authorize(poGRider, check, (String) loJson.get("sAuthType"), poGRider.getUserID());
                        
                        //If not authorized/request system approval
                        if(!"success".equalsIgnoreCase((String)poJSON.get("result"))){
                            poJSON = ShowDialogFX.getUserApproval(poGRider);
                            if("error".equals((String)poJSON.get("result"))){
                                return poJSON;
                            }

                            //check if approving officer is authorized
                            String lsUserIDxx = poJSON.get("sUserIDxx").toString();
                            int lnOfficerLevel = Integer.parseInt(poJSON.get("nUserLevl").toString());
                            //check if current user is authorized to approved this transaction
                            poJSON = MatrixAuth.authorize(poGRider, check, (String) loJson.get("sAuthType"), lsUserIDxx);
                            //user is not authorized
                            if(!"success".equalsIgnoreCase((String)poJSON.get("result"))){
                                return poJSON;
                            }
                            setApproving(lsUserIDxx);
                            pnApprovingLevel = lnOfficerLevel; //WI-0025 (D5): seekSupervisor asks no second time
                        }
                    }

                    //check if authorization request is already approved by all authorizing personnel
                    if(!check.isAuthOkay()){
                        poGRider.beginTrans("UPDATE STATUS", "ConfirmTransaction", SOURCE_CODE, Master().getTransactionNo());

                        lsStatus = Character.toString((char)(64 + Integer.parseInt(lsStatus)));
                        poJSON = statusChange(poMaster.getTable(), (String) poMaster.getValue("sTransNox"), remarks, lsStatus, !lbConfirm, true);
                        if (!"success".equals((String) poJSON.get("result"))) {
                            poGRider.rollbackTrans();
                            return poJSON;
                        }

                        poGRider.commitTrans();
                        
                        poJSON.put("result", "matrix");
                        return poJSON;
                    }
                }
            }
            //there are no authorization event request
            else{
                //Replaced script above by calling of method Arsiela 10-15-2025 09:25:01
                poJSON = seekApproval();
                if("error".equalsIgnoreCase((String)poJSON.get("result"))){
                    return poJSON;
                }
            }

            //WI-0025 (D5, PR-BR-018): supervisor level or higher; an encoder asks for a supervisor
            poJSON = seekSupervisor();
            if (!"success".equals((String) poJSON.get("result"))) {
                return poJSON;
            }
        }
        //Set receive qty to Purchase Order
        poJSON = setValueToOthers(lsStatus);
        if (!"success".equals((String) poJSON.get("result"))) {
            return poJSON;
        }

        poGRider.beginTrans("UPDATE STATUS", "ConfirmTransaction", SOURCE_CODE, Master().getTransactionNo());
        try {
            //kalyptus - 2025.10.10 09:31am
            //Update the inventory for this Received Purchase
            InventoryTransaction loTrans = new InventoryTransaction(poGRider);
            loTrans.PurchaseReturn((String)poMaster.getValue("sTransNox"), (Date)poMaster.getValue("dTransact"), false);

            for (Model loDetail : paDetail) {
                Model_POReturn_Detail detail = (Model_POReturn_Detail) loDetail;
                //WI-0025 (F2): the serial's warehouse, not its location code
                if(detail.getSerialId().trim().length() > 0){
                    loTrans.addSerial((String)poMaster.getValue("sIndstCdx"), detail.getSerialId(), false , detail.getUnitPrce().doubleValue(), warehouseOf(detail));
                }
                else{
                    loTrans.addDetail((String)poMaster.getValue("sIndstCdx"), detail.getStockId(), conditionOf(detail), detail.getQuantity().doubleValue(), 0, detail.getUnitPrce().doubleValue()); //FIX: Changed passing of quantity value and order quantity Arsiela 10-16-2025 14:22:00
                }
            }
            loTrans.saveTransaction();


            //change status
            poJSON = statusChange(poMaster.getTable(), (String) poMaster.getValue("sTransNox"), remarks, lsStatus, !lbConfirm, true);
            if (!"success".equals((String) poJSON.get("result"))) {
                poGRider.rollbackTrans();
                return poJSON;
            }

            if(check != null){
                check.postAuth();
            }

            poGRider.commitTrans();

            poJSON = new JSONObject();
            poJSON.put("result", "success");
            if (lbConfirm) {
                poJSON.put("message", "Transaction confirmed successfully.");
            } else {
                poJSON.put("message", "Transaction confirmation request submitted successfully.");
            }
            
        } catch (GuanzonException | SQLException | CloneNotSupportedException ex) {
            Logger.getLogger(getClass().getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
            poGRider.rollbackTrans();
            poJSON.put("result", "error");
            poJSON.put("message", MiscUtil.getException(ex));
        }
        
        return poJSON;
    }

    public JSONObject ReturnTransaction(String remarks)
            throws ParseException,
            SQLException,
            GuanzonException,
            CloneNotSupportedException {
        poJSON = new JSONObject();

        String lsStatus = PurchaseOrderReturnStatus.RETURNED;
        boolean lbReturn = true;

        //WI-0025 (D1, F9): 7 Returned is not used; the method stays for callers
        if (lbReturn) {
            return PurchaseOrderReturnRules.error(PurchaseOrderReturnRules.RETURN_NOT_USED);
        }

        if (getEditMode() != EditMode.READY) {
            poJSON.put("result", "error");
            poJSON.put("message", "No transacton was loaded.");
            return poJSON;
        }

        if (lsStatus.equals((String) poMaster.getValue("cTranStat"))) {
            poJSON.put("result", "error");
            poJSON.put("message", "Transaction was already returned.");
            return poJSON;
        }

        //validator
        poJSON = isEntryOkay(PurchaseOrderReturnStatus.RETURNED);
        if (!"success".equals((String) poJSON.get("result"))) {
            return poJSON;
        }

        if (PurchaseOrderReturnStatus.CONFIRMED.equals(Master().getTransactionStatus())) {
            //Validate return
            poJSON = setValueToOthers(lsStatus);
            if (!"success".equals((String) poJSON.get("result"))) {
                return poJSON;
            }
            
            if (poGRider.getUserLevel() <= UserRight.ENCODER) {
                poJSON = ShowDialogFX.getUserApproval(poGRider);
                if (!"success".equals((String) poJSON.get("result"))) {
                    return poJSON;
                } else {
                    if(Integer.parseInt(poJSON.get("nUserLevl").toString())<= UserRight.ENCODER){
                        poJSON.put("result", "error");
                        poJSON.put("message", "User is not an authorized approving officer.");
                        return poJSON;
                    }
                }
                setApproving((String) poJSON.get("sUserIDxx"));
            }
        }

        poGRider.beginTrans("UPDATE STATUS", "ReturnTransaction", SOURCE_CODE, Master().getTransactionNo());

        //change status
        poJSON = statusChange(poMaster.getTable(), (String) poMaster.getValue("sTransNox"), remarks, lsStatus, !lbReturn, true);
        if (!"success".equals((String) poJSON.get("result"))) {
            poGRider.rollbackTrans();
            return poJSON;
        }
        
//        if (PurchaseOrderReturnStatus.CONFIRMED.equals(Master().getTransactionStatus())) {
//            //Update Inventory, Serial Ledger
//            poJSON = saveUpdateOthers(PurchaseOrderReturnStatus.RETURNED);
//            if (!"success".equals((String) poJSON.get("result"))) {
//                poGRider.rollbackTrans();
//                return poJSON;
//            }
//        }

        poGRider.commitTrans();

        poJSON = new JSONObject();
        poJSON.put("result", "success");
        if (lbReturn) {
            poJSON.put("message", "Transaction returned successfully.");
        } else {
            poJSON.put("message", "Transaction return request submitted successfully.");
        }

        return poJSON;
    }

    public JSONObject PostTransaction(String remarks)
            throws ParseException,
            SQLException,
            GuanzonException,
            CloneNotSupportedException {
        poJSON = new JSONObject();

        String lsStatus = PurchaseOrderReturnStatus.POSTED;
        boolean lbPosted = true;

        if (getEditMode() != EditMode.READY) {
            poJSON.put("result", "error");
            poJSON.put("message", "No transacton was loaded.");
            return poJSON;
        }

        computeFields(); //Recompute
        MatrixAuthChecker check = null; 
        
        if(!pbWthParent){
            //validator
            poJSON = isEntryOkay(lsStatus);
            if (!"success".equals((String) poJSON.get("result"))) {
                return poJSON;
            }

            //get the matrix return from isEntryOkey
            JSONArray loMatrix = (JSONArray) poJSON.get("matrix");

            //Check if there is a authorization request
            if(loMatrix != null){
                //initialized MatrixAuthChecker object
                check = new MatrixAuthChecker(poGRider, SOURCE_CODE, Master().getTransactionNo());
                //load the current autorization matrix request
                poJSON = check.loadAuth();

                //check if loading is okey
                if (!"success".equals((String) poJSON.get("result"))) {
                    return poJSON;
                }

                //check if authorization request is already approved by all authorizing personnel
                if(!check.isAuthOkay()){
                    //check if authorization request allows system approval
                    if(!check.isAllowSys()){
                        //extract the JSONObject from JSONArray
                        JSONObject loJson = (JSONObject)loMatrix.get(0);

                        //check if current user is authorized to approved this transaction
                        poJSON = MatrixAuth.authorize(poGRider, check, (String) loJson.get("sAuthType"), poGRider.getUserID());
                        
                        //If not authorized/request system approval
                        if(!"success".equalsIgnoreCase((String)poJSON.get("result"))){
                            poJSON = ShowDialogFX.getUserApproval(poGRider);
                            if("error".equals((String)poJSON.get("result"))){
                                return poJSON;
                            }

                            //check if approving officer is authorized
                            String lsUserIDxx = poJSON.get("sUserIDxx").toString();
                            //check if current user is authorized to approved this transaction
                            poJSON = MatrixAuth.authorize(poGRider, check, (String) loJson.get("sAuthType"), lsUserIDxx);
                            //user is not authorized
                            if(!"success".equalsIgnoreCase((String)poJSON.get("result"))){
                                return poJSON;
                            }
                            setApproving(lsUserIDxx);
                        }
                    }

                    //check if authorization request is already approved by all authorizing personnel
                    if(!check.isAuthOkay()){
                        poGRider.beginTrans("UPDATE STATUS", "PostTransaction", SOURCE_CODE, Master().getTransactionNo());

                        lsStatus = Character.toString((char)(64 + Integer.parseInt(lsStatus)));
                        poJSON = statusChange(poMaster.getTable(), (String) poMaster.getValue("sTransNox"), remarks, lsStatus, !lbPosted, true);
                        if (!"success".equals((String) poJSON.get("result"))) {
                            poGRider.rollbackTrans();
                            return poJSON;
                        }

                        poGRider.commitTrans();
                        
                        poJSON.put("result", "matrix");
                        return poJSON;
                    }
                }
            }
            //there are no authorization event request
            else{
                //Replaced script above by calling of method Arsiela 10-15-2025 09:25:01
                poJSON = seekApproval();
                if("error".equalsIgnoreCase((String)poJSON.get("result"))){
                    return poJSON;
                }
            }
        }
        
        //check JE
        if(poJournal == null){
            poJSON.put("result", "error");
            poJSON.put("message", "Please review journal entry before posting.");
            return poJSON;
        } else {
            switch(poJournal.getEditMode()){
                case EditMode.ADDNEW:
                case EditMode.UPDATE:
                break;
                case EditMode.READY:
                    if(poJournal.Master().getTransactionNo() != null && !"".equals(poJournal.Master().getTransactionNo())){
                        //poJournal.UpdateTransaction();
                    } else {
                        poJSON.put("result", "error");
                        poJSON.put("message", "Please review journal entry before posting.");
                        return poJSON; 
                    }
                break;
                default:
                    poJSON.put("result", "error");
                    poJSON.put("message", "Please review journal entry before posting.");
                    return poJSON;
            }
        }
        
        poJSON = validateJournal();
        if ("error".equals((String) poJSON.get("result"))) {
            return poJSON;
        }

        //populate cache payable
        poJSON = populateCachePayable();
        if (!"success".equals((String) poJSON.get("result"))) {
            return poJSON;
        }
        
        poGRider.beginTrans("UPDATE STATUS", "PostTransaction", SOURCE_CODE, Master().getTransactionNo());
        
        try {
            double ldblAmountPaid = poCachePayable.Master().getAmountPaid();
            boolean lbIsPaid = Master().getNetTotal() == ldblAmountPaid;
            if(!lbIsPaid){
                poCachePayable.setWithParent(true);
                poJSON = poCachePayable.SaveTransaction();
                if (!"success".equals((String) poJSON.get("result"))) {
                    poGRider.rollbackTrans();
                    return poJSON;
                }
            }

            poJournal.setWithParent(true);
            poJournal.setWithUI(false);
            poJSON = poJournal.ConfirmTransaction("");
            if ("error".equals((String) poJSON.get("result"))) {
                //WI-0025 (F6): undo the cache payable saved above
                poGRider.rollbackTrans();
                return poJSON;
            }

            InvSupplierPrice loTrans = new InvSupplierPrice(poGRider, Master().getBranchCode(), Master().getSupplierId(), poGRider.getUserID());
            loTrans.initTransaction(Master().getTransactionNo());
            for(int lnCtr = 0; lnCtr <= getDetailCount() - 1; lnCtr++){
                loTrans.addDetail(Master().getIndustryId(), 
                        Detail(lnCtr).getStockId(), 
                        Detail(lnCtr).getQuantity().doubleValue(), 
                        Detail(lnCtr).getUnitPrce().doubleValue());

            }
            loTrans.saveTransaction();

            //Insert AP Client
            APTransaction loAPTrans = new APTransaction(poGRider, Master().getBranchCode());
            poJSON = loAPTrans.PurchaseReturn(Master().getSupplierId(), 
                    "",
                    Master().getTransactionNo(),
                    Master().getTransactionDate(),  
                    Master().getNetTotal(), 
                    false);
            if ("error".equals((String) poJSON.get("result"))) {
                poGRider.rollbackTrans();
                return poJSON;
            }

            //GL Transaction Account Ledger
            GLTransaction loGLTrans = new GLTransaction(poGRider,Master().getBranchCode());
            loGLTrans.initTransaction(getSourceCode(), Master().getTransactionNo());
            for(int lnCtr = 0; lnCtr <= Journal().getDetailCount() - 1; lnCtr++){
//                if(Journal().Detail(lnCtr).getCreditAmount() > 0.0000 || Journal().Detail(lnCtr).getDebitAmount() > 0.0000){
                if(Journal().Detail(lnCtr).isReverse()){ //Added by Arsiela 05-16-2026 04:24PM
                    loGLTrans.addDetail(Journal().Master().getBranchCode(), 
                            Journal().Detail(lnCtr).getAccountCode(),
                            SQLUtil.toDate(xsDateShort(Journal().Detail(lnCtr).getForMonthOf()), SQLUtil.FORMAT_SHORT_DATE) , 
                            Journal().Detail(lnCtr).getDebitAmount(), 
                            Journal().Detail(lnCtr).getCreditAmount());
                }
            }
            loGLTrans.saveTransaction();
             
            //Update process in PO Receiving Master
            poJSON = Master().openRecord(Master().getTransactionNo());
            if (!"success".equals((String) poJSON.get("result"))) {
                poGRider.rollbackTrans();
                return poJSON;
            }

            poJSON = Master().updateRecord();
            if (!"success".equals((String) poJSON.get("result"))) {
                poGRider.rollbackTrans();
                return poJSON;
            }
            Master().isProcessed(true);
            Master().setModifyingId(poGRider.Encrypt(poGRider.getUserID()));
            Master().setModifiedDate(poGRider.getServerDate());
            poJSON = Master().saveRecord();
            if (!"success".equals((String) poJSON.get("result"))) {
                poGRider.rollbackTrans();
                return poJSON;
            }
            
            //change status
            poJSON = statusChange(poMaster.getTable(), (String) poMaster.getValue("sTransNox"), remarks, lsStatus, !lbPosted, true);
            if (!"success".equals((String) poJSON.get("result"))) {
                poGRider.rollbackTrans();
                return poJSON;
            }

            if(check != null){
                check.postAuth();
            }
            
            poGRider.commitTrans();

            poJSON = new JSONObject();
            poJSON.put("result", "success");
            if (lbPosted) {
                poJSON.put("message", "Transaction posted successfully.");
            } else {
                poJSON.put("message", "Transaction posting request submitted successfully.");
            }
        
        } catch (GuanzonException | SQLException | CloneNotSupportedException ex) {
            Logger.getLogger(getClass().getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
            poGRider.rollbackTrans();
            poJSON.put("result", "error");
            poJSON.put("message", MiscUtil.getException(ex));
        } catch (NullPointerException npe) {
            Logger.getLogger(getClass().getName()).log(Level.SEVERE, MiscUtil.getException(npe), npe);
            poGRider.rollbackTrans();
            poJSON.put("result", "error");
            poJSON.put("message", MiscUtil.getException(npe));
        }

        return poJSON;
    }
    
    /**
     * Paid the transaction
     * @param remarks
     * @return JSON
     * @throws ParseException
     * @throws SQLException
     * @throws GuanzonException
     * @throws CloneNotSupportedException 
     */
    public JSONObject PaidTransaction(String remarks)
            throws ParseException,
            SQLException,
            GuanzonException,
            CloneNotSupportedException {
        poJSON = new JSONObject();

        String lsStatus = PurchaseOrderReturnStatus.PAID;
        boolean lbPaid = true;

        if (getEditMode() != EditMode.READY) {
            poJSON.put("result", "error");
            poJSON.put("message", "No transacton was loaded.");
            return poJSON;
        }

        MatrixAuthChecker check = null; 
        
        if(!pbWthParent){
            //validator
            poJSON = isEntryOkay(lsStatus);
            if (!"success".equals((String) poJSON.get("result"))) {
                return poJSON;
            }

            //get the matrix return from isEntryOkey
            JSONArray loMatrix = (JSONArray) poJSON.get("matrix");

            //Check if there is a authorization request
            if(loMatrix != null){
                //initialized MatrixAuthChecker object
                check = new MatrixAuthChecker(poGRider, SOURCE_CODE, Master().getTransactionNo());
                //load the current autorization matrix request
                poJSON = check.loadAuth();

                //check if loading is okey
                if (!"success".equals((String) poJSON.get("result"))) {
                    return poJSON;
                }

                //check if authorization request is already approved by all authorizing personnel
                if(!check.isAuthOkay()){
                    //check if authorization request allows system approval
                    if(!check.isAllowSys()){
                        //extract the JSONObject from JSONArray
                        JSONObject loJson = (JSONObject)loMatrix.get(0);

                        //check if current user is authorized to approved this transaction
                        poJSON = MatrixAuth.authorize(poGRider, check, (String) loJson.get("sAuthType"), poGRider.getUserID());
                        
                        //If not authorized/request system approval
                        if(!"success".equalsIgnoreCase((String)poJSON.get("result"))){
                            poJSON = ShowDialogFX.getUserApproval(poGRider);
                            if("error".equals((String)poJSON.get("result"))){
                                return poJSON;
                            }

                            //check if approving officer is authorized
                            String lsUserIDxx = poJSON.get("sUserIDxx").toString();
                            //check if current user is authorized to approved this transaction
                            poJSON = MatrixAuth.authorize(poGRider, check, (String) loJson.get("sAuthType"), lsUserIDxx);
                            //user is not authorized
                            if(!"success".equalsIgnoreCase((String)poJSON.get("result"))){
                                return poJSON;
                            }
                            
                            setApproving(lsUserIDxx);
                        }
                    }

                    //check if authorization request is already approved by all authorizing personnel
                    if(!check.isAuthOkay()){
                        poGRider.beginTrans("UPDATE STATUS", "PaidTransaction", SOURCE_CODE, Master().getTransactionNo());

                        lsStatus = Character.toString((char)(64 + Integer.parseInt(lsStatus)));
                        poJSON = statusChange(poMaster.getTable(), (String) poMaster.getValue("sTransNox"), remarks, lsStatus, !lbPaid, true);
                        if (!"success".equals((String) poJSON.get("result"))) {
                            poGRider.rollbackTrans();
                            return poJSON;
                        }

                        poGRider.commitTrans();
                        
                        poJSON.put("result", "matrix");
                        return poJSON;
                    }
                }
            }
            //there are no authorization event request
            else{
                //Replaced script above by calling of method Arsiela 10-15-2025 09:25:01
                poJSON = seekApproval();
                if("error".equalsIgnoreCase((String)poJSON.get("result"))){
                    return poJSON;
                }
            }
        }

        //poGRider.beginTrans("UPDATE STATUS", "PaidTransaction", SOURCE_CODE, Master().getTransactionNo());
        
        //change status
        poJSON = statusChange(poMaster.getTable(), (String) poMaster.getValue("sTransNox"), remarks, lsStatus, !lbPaid, pbWthParent);
        if (!"success".equals((String) poJSON.get("result"))) {
            return poJSON;
        }

        if(check != null){
            check.postAuth();
        }
        
        //poGRider.commitTrans();
        
        poJSON = new JSONObject();
        poJSON.put("result", "success");
        if (lbPaid) {
            poJSON.put("message", "Transaction paid successfully.");
        } else {
            poJSON.put("message", "Transaction paid request submitted successfully.");
        }

        return poJSON;
    }
    
    public JSONObject CancelTransaction(String remarks)
            throws ParseException,
            SQLException,
            GuanzonException,
            CloneNotSupportedException {
        poJSON = new JSONObject();

        String lsStatus = PurchaseOrderReturnStatus.CANCELLED;
        pnApprovingLevel = 0; //WI-0025 (D5): no officer has approved this call yet
        boolean lbCancelled = true;

        //Make sure that edit mode is ready
        if (getEditMode() != EditMode.READY) {
            poJSON.put("result", "error");
            poJSON.put("message", "No transacton was loaded.");
            return poJSON;
        }

        //WI-0025 (D5, PR-BR-028, PR-BR-029): a reason, and not yet picked up by Finance
        poJSON = PurchaseOrderReturnRules.checkCancel(remarks, Master().isProcessed());
        if (!"success".equals((String) poJSON.get("result"))) {
            return poJSON;
        }

        //WI-0025 (D7, PR-FR-016): every returned serial must still be at the supplier
        if (PurchaseOrderReturnStatus.CONFIRMED.equals(Master().getTransactionStatus())) {
            poJSON = checkSerialsAtSupplier();
            if (!"success".equals((String) poJSON.get("result"))) {
                return poJSON;
            }
        }

        MatrixAuthChecker check = null; 
        
        if(!pbWthParent){
            //validator
            poJSON = isEntryOkay(lsStatus);
            if (!"success".equals((String) poJSON.get("result"))) {
                return poJSON;
            }

            //get the matrix return from isEntryOkey
            JSONArray loMatrix = (JSONArray) poJSON.get("matrix");

            //Check if there is a authorization request
            if(loMatrix != null){
                //initialized MatrixAuthChecker object
                check = new MatrixAuthChecker(poGRider, SOURCE_CODE, Master().getTransactionNo());
                //load the current autorization matrix request
                poJSON = check.loadAuth();

                //check if loading is okey
                if (!"success".equals((String) poJSON.get("result"))) {
                    return poJSON;
                }

                //check if authorization request is already approved by all authorizing personnel
                if(!check.isAuthOkay()){
                    //check if authorization request allows system approval
                    if(!check.isAllowSys()){
                        //extract the JSONObject from JSONArray
                        JSONObject loJson = (JSONObject)loMatrix.get(0);

                        //check if current user is authorized to approved this transaction
                        poJSON = MatrixAuth.authorize(poGRider, check, (String) loJson.get("sAuthType"), poGRider.getUserID());
                        
                        //If not authorized/request system approval
                        if(!"success".equalsIgnoreCase((String)poJSON.get("result"))){
                            poJSON = ShowDialogFX.getUserApproval(poGRider);
                            if("error".equals((String)poJSON.get("result"))){
                                return poJSON;
                            }

                            //check if approving officer is authorized
                            String lsUserIDxx = poJSON.get("sUserIDxx").toString();
                            int lnOfficerLevel = Integer.parseInt(poJSON.get("nUserLevl").toString());
                            //check if current user is authorized to approved this transaction
                            poJSON = MatrixAuth.authorize(poGRider, check, (String) loJson.get("sAuthType"), lsUserIDxx);
                            //user is not authorized
                            if(!"success".equalsIgnoreCase((String)poJSON.get("result"))){
                                return poJSON;
                            }
                            setApproving(lsUserIDxx);
                            pnApprovingLevel = lnOfficerLevel; //WI-0025 (D5): seekSupervisor asks no second time
                        }
                    }

                    //check if authorization request is already approved by all authorizing personnel
                    if(!check.isAuthOkay()){
                        poGRider.beginTrans("UPDATE STATUS", "Cancel Transaction", SOURCE_CODE, Master().getTransactionNo());

                        lsStatus = Character.toString((char)(64 + Integer.parseInt(lsStatus)));
                        poJSON = statusChange(poMaster.getTable(), (String) poMaster.getValue("sTransNox"), remarks, lsStatus, !lbCancelled, true);
                        if (!"success".equals((String) poJSON.get("result"))) {
                            poGRider.rollbackTrans();
                            return poJSON;
                        }

                        poGRider.commitTrans();
                        
                        poJSON.put("result", "matrix");
                        return poJSON;
                    }
                }
            }
            //there are no authorization event request
            else{
                //Replaced script above by calling of method Arsiela 10-15-2025 09:25:01
                poJSON = seekApproval();
                if("error".equalsIgnoreCase((String)poJSON.get("result"))){
                    return poJSON;
                }
            }

            //WI-0025 (D5): supervisor level or higher cancels
            poJSON = seekSupervisor();
            if (!"success".equals((String) poJSON.get("result"))) {
                return poJSON;
            }
        }

        if (PurchaseOrderReturnStatus.CONFIRMED.equals(Master().getTransactionStatus())) {
            //update Purchase Order
            poJSON = setValueToOthers(lsStatus);
            if (!"success".equals((String) poJSON.get("result"))) {
                return poJSON;
            }
        }

        poGRider.beginTrans("UPDATE STATUS", "CancelledTransaction", SOURCE_CODE, Master().getTransactionNo());
        
        try {
            //kalyptus - 2025.10.10 09:31am
            //Update the inventory for this Received Purchase
            InventoryTransaction loTrans = new InventoryTransaction(poGRider);
            loTrans.PurchaseReturn((String)poMaster.getValue("sTransNox"), (Date)poMaster.getValue("dTransact"), true);

            for (Model loDetail : paDetail) {
                Model_POReturn_Detail detail = (Model_POReturn_Detail) loDetail;
                //WI-0025 (F2): same warehouse and condition as the confirm, so the same Inv_Master row is credited
                if(detail.getSerialId().trim().length() > 0){
                    loTrans.addSerial((String)poMaster.getValue("sIndstCdx"), detail.getSerialId(), false , detail.getUnitPrce().doubleValue(), warehouseOf(detail));
                }
                else{
                    loTrans.addDetail((String)poMaster.getValue("sIndstCdx"), detail.getStockId(), conditionOf(detail), detail.getQuantity().doubleValue(),0 , detail.getUnitPrce().doubleValue()); //FIX: Changed passing of quantity value and order quantity Arsiela 10-16-2025 14:22:00
                }
            }
            loTrans.saveTransaction();

            //WI-0025 (D7): each serial goes back to where it was before the return
            restoreSerialLocations();

            //change status
            poJSON = statusChange(poMaster.getTable(), (String) poMaster.getValue("sTransNox"), remarks, lsStatus, !lbCancelled, true);
            if (!"success".equals((String) poJSON.get("result"))) {
                poGRider.rollbackTrans();
                return poJSON;
            }

            if(check != null){
                check.postAuth();
            }

            poGRider.commitTrans();

            poJSON = new JSONObject();
            poJSON.put("result", "success");
            if (lbCancelled) {
                poJSON.put("message", "Transaction cancelled successfully.");
            } else {
                poJSON.put("message", "Transaction cancellation request submitted successfully.");
            }
        
        } catch (GuanzonException | SQLException | CloneNotSupportedException ex) {
            Logger.getLogger(getClass().getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
            poGRider.rollbackTrans();
            poJSON.put("result", "error");
            poJSON.put("message", MiscUtil.getException(ex));
        }

        return poJSON;
    }

    public JSONObject VoidTransaction(String remarks)
            throws ParseException,
            SQLException,
            GuanzonException,
            CloneNotSupportedException {
        poJSON = new JSONObject();

        String lsStatus = PurchaseOrderReturnStatus.VOID;
        boolean lbVoid = true;

        if (getEditMode() != EditMode.READY) {
            poJSON.put("result", "error");
            poJSON.put("message", "No transacton was loaded.");
            return poJSON;
        }

        MatrixAuthChecker check = null; 
        
        if(!pbWthParent){
            //validator
            poJSON = isEntryOkay(lsStatus);
            if (!"success".equals((String) poJSON.get("result"))) {
                return poJSON;
            }

            //get the matrix return from isEntryOkey
            JSONArray loMatrix = (JSONArray) poJSON.get("matrix");

            //Check if there is a authorization request
            if(loMatrix != null){
                //initialized MatrixAuthChecker object
                check = new MatrixAuthChecker(poGRider, SOURCE_CODE, Master().getTransactionNo());
                //load the current autorization matrix request
                poJSON = check.loadAuth();

                //check if loading is okey
                if (!"success".equals((String) poJSON.get("result"))) {
                    return poJSON;
                }

                //check if authorization request is already approved by all authorizing personnel
                if(!check.isAuthOkay()){
                    //check if authorization request allows system approval
                    if(!check.isAllowSys()){
                        //extract the JSONObject from JSONArray
                        JSONObject loJson = (JSONObject)loMatrix.get(0);

                        //check if current user is authorized to approved this transaction
                        poJSON = MatrixAuth.authorize(poGRider, check, (String) loJson.get("sAuthType"), poGRider.getUserID());
                        
                        //If not authorized/request system approval
                        if(!"success".equalsIgnoreCase((String)poJSON.get("result"))){
                            poJSON = ShowDialogFX.getUserApproval(poGRider);
                            if("error".equals((String)poJSON.get("result"))){
                                return poJSON;
                            }

                            //check if approving officer is authorized
                            String lsUserIDxx = poJSON.get("sUserIDxx").toString();
                            //check if current user is authorized to approved this transaction
                            poJSON = MatrixAuth.authorize(poGRider, check, (String) loJson.get("sAuthType"), lsUserIDxx);
                            //user is not authorized
                            if(!"success".equalsIgnoreCase((String)poJSON.get("result"))){
                                return poJSON;
                            }
                            setApproving(lsUserIDxx);
                        }
                    }

                    //check if authorization request is already approved by all authorizing personnel
                    if(!check.isAuthOkay()){
                        poGRider.beginTrans("UPDATE STATUS", "VoidTransaction", SOURCE_CODE, Master().getTransactionNo());

                        lsStatus = Character.toString((char)(64 + Integer.parseInt(lsStatus)));
                        poJSON = statusChange(poMaster.getTable(), (String) poMaster.getValue("sTransNox"), remarks, lsStatus, !lbVoid, true);
                        if (!"success".equals((String) poJSON.get("result"))) {
                            poGRider.rollbackTrans();
                            return poJSON;
                        }

                        poGRider.commitTrans();
                        
                        poJSON.put("result", "matrix");
                        return poJSON;
                    }
                }
            }
            //there are no authorization event request
            else{
                //Replaced script above by calling of method Arsiela 10-15-2025 09:25:01
                poJSON = seekApproval();
                if("error".equalsIgnoreCase((String)poJSON.get("result"))){
                    return poJSON;
                }
            }
        }
        
        if (PurchaseOrderReturnStatus.CONFIRMED.equals(Master().getTransactionStatus())) {
            //update Purchase Order
            poJSON = setValueToOthers(lsStatus);
            if (!"success".equals((String) poJSON.get("result"))) {
                return poJSON;
            }
        }

        poGRider.beginTrans("UPDATE STATUS", "VoidTransaction", SOURCE_CODE, Master().getTransactionNo());

        //change status
        poJSON = statusChange(poMaster.getTable(), (String) poMaster.getValue("sTransNox"), remarks, lsStatus, !lbVoid, true);
        if (!"success".equals((String) poJSON.get("result"))) {
            poGRider.rollbackTrans();
            return poJSON;
        }

        if(check != null){
            check.postAuth();
        }
        
        poGRider.commitTrans();

        poJSON = new JSONObject();
        poJSON.put("result", "success");
        if (lbVoid) {
            poJSON.put("message", "Transaction voided successfully.");
        } else {
            poJSON.put("message", "Transaction voiding request submitted successfully.");
        }

        return poJSON;
    }
    
    public JSONObject searchTransaction()
            throws CloneNotSupportedException,
            SQLException,
            GuanzonException {
        poJSON = new JSONObject();
        String lsTransStat = "";
        if (psTranStat != null) {
            if (psTranStat.length() > 1) {
                for (int lnCtr = 0; lnCtr <= psTranStat.length() - 1; lnCtr++) {
                    lsTransStat += ", " + SQLUtil.toSQL(Character.toString(psTranStat.charAt(lnCtr)));
                }
                lsTransStat = " AND a.cTranStat IN (" + lsTransStat.substring(2) + ")";
            } else {
                lsTransStat = " AND a.cTranStat = " + SQLUtil.toSQL(psTranStat);
            }
        }

        initSQL();
        String lsSQL = MiscUtil.addCondition(SQL_BROWSE, " a.sIndstCdx = " + SQLUtil.toSQL(psIndustryId)
                + " AND a.sCompnyID = " + SQLUtil.toSQL(psCompanyId)
                + " AND a.sCategrCd = " + SQLUtil.toSQL(psCategorCd)
                + " AND a.sBranchCD = " + SQLUtil.toSQL(poGRider.getBranchCode()));
//                + " AND a.sSupplier LIKE " + SQLUtil.toSQL("%" + Master().getSupplierId()));
        if (psTranStat != null && !"".equals(psTranStat)) {
            lsSQL = lsSQL + lsTransStat;
        }

        poJSON = ShowDialogFX.Browse(poGRider,
                lsSQL,
                "",
                "Transaction Date»Transaction No»Industry»Company»Supplier",
                "dTransact»sTransNox»sIndustry»sCompnyNm»sSupplrNm",
                "a.dTransact»a.sTransNox»d.sDescript»c.sCompnyNm»b.sCompnyNm",
                1);

        if (poJSON != null) {
            return OpenTransaction((String) poJSON.get("sTransNox"));
        } else {
            poJSON = new JSONObject();
            poJSON.put("result", "error");
            poJSON.put("message", "No record loaded.");
            return poJSON;
        }
    }
    
    public JSONObject searchTransaction(String industryId, String companyId, String categoryId, String supplier, String sReferenceNo)
            throws CloneNotSupportedException,
            SQLException,
            GuanzonException {
        if(supplier == null){
            supplier = "";
        }
        if(sReferenceNo == null){
            sReferenceNo = "";
        }
        
        if(industryId == null || "".equals(industryId)){
            industryId = psIndustryId;
        }
        
        if(companyId == null || "".equals(companyId)){
            companyId = psCompanyId;
        }
        
        if(categoryId == null || "".equals(categoryId)){
            categoryId = psCategorCd;
        }
        
        poJSON = new JSONObject();
        String lsTransStat = "";
        if (psTranStat != null) {
            if (psTranStat.length() > 1) {
                for (int lnCtr = 0; lnCtr <= psTranStat.length() - 1; lnCtr++) {
                    lsTransStat += ", " + SQLUtil.toSQL(Character.toString(psTranStat.charAt(lnCtr)));
                }
                lsTransStat = " AND a.cTranStat IN (" + lsTransStat.substring(2) + ")";
            } else {
                lsTransStat = " AND a.cTranStat = " + SQLUtil.toSQL(psTranStat);
            }
        }

        initSQL();
        String lsSQL = MiscUtil.addCondition(SQL_BROWSE, " a.sIndstCdx = " + SQLUtil.toSQL(industryId)
                + " AND a.sCompnyID = " + SQLUtil.toSQL(companyId)
                + " AND a.sCategrCd = " + SQLUtil.toSQL(categoryId)
                + " AND a.sBranchCD = " + SQLUtil.toSQL(poGRider.getBranchCode())
                + " AND b.sCompnyNm  LIKE " + SQLUtil.toSQL("%" + supplier)
                + " AND a.sTransNox LIKE " + SQLUtil.toSQL("%" + sReferenceNo));
        if (psTranStat != null && !"".equals(psTranStat)) {
            lsSQL = lsSQL + lsTransStat;
        }

        poJSON = ShowDialogFX.Browse(poGRider,
                lsSQL,
                "",
                "Transaction Date»Transaction No»Industry»Company»Supplier",
                "dTransact»sTransNox»sIndustry»sCompnyNm»sSupplrNm",
                "a.dTransact»a.sTransNox»d.sDescript»c.sCompnyNm»b.sCompnyNm",
                1);

        if (poJSON != null) {
            return OpenTransaction((String) poJSON.get("sTransNox"));
        } else {
            poJSON = new JSONObject();
            poJSON.put("result", "error");
            poJSON.put("message", "No record loaded.");
            return poJSON;
        }
    }
    
    /**
    * Searches transaction records using supplier name and reference number.
    * Applies optional transaction status, company, and category filters.
    * Returns the selected transaction details or an error message if no record is found.
    *
    * @param supplier Supplier name filter.
    * @param sReferenceNo Transaction reference number filter.
    * @return JSONObject containing transaction data or error details.
    * @throws CloneNotSupportedException
    * @throws SQLException
    * @throws GuanzonException
    */
    public JSONObject searchTransaction(String supplier, String sReferenceNo)
            throws CloneNotSupportedException,
            SQLException,
            GuanzonException {
        poJSON = new JSONObject();
        String lsTransStat = "";
        if (psTranStat != null) {
            if (psTranStat.length() > 1) {
                for (int lnCtr = 0; lnCtr <= psTranStat.length() - 1; lnCtr++) {
                    lsTransStat += ", " + SQLUtil.toSQL(Character.toString(psTranStat.charAt(lnCtr)));
                }
                lsTransStat = " AND a.cTranStat IN (" + lsTransStat.substring(2) + ")";
            } else {
                lsTransStat = " AND a.cTranStat = " + SQLUtil.toSQL(psTranStat);
            }
        }
        
        if(supplier == null){
            supplier = "";
        }
        if(sReferenceNo == null){
            sReferenceNo = "";
        }
        String lsFilter = "";
        if(psCompanyId != null && !"".equals(psCompanyId)){
            lsFilter = lsFilter + " AND a.sCompnyID = " + SQLUtil.toSQL(psCompanyId);
        }
        if(psCategorCd != null && !"".equals(psCategorCd)){
            lsFilter = lsFilter + " AND a.sCategrCd = " + SQLUtil.toSQL(psCategorCd);
        }
        
        initSQL();
        String lsSQL = MiscUtil.addCondition(SQL_BROWSE, " b.sCompnyNm  LIKE " + SQLUtil.toSQL("%" + supplier)
                                                            + " AND a.sTransNox LIKE " + SQLUtil.toSQL("%" + sReferenceNo));
        if (psTranStat != null && !"".equals(psTranStat)) {
            lsSQL = lsSQL + lsTransStat;
        }
        if (lsFilter != null && !"".equals(lsFilter)) {
            lsSQL = lsSQL + lsFilter;
        }

        poJSON = ShowDialogFX.Browse(poGRider,
                lsSQL,
                "",
                "Transaction Date»Transaction No»Industry»Company»Supplier",
                "dTransact»sTransNox»sIndustry»sCompnyNm»sSupplrNm",
                "a.dTransact»a.sTransNox»d.sDescript»c.sCompnyNm»b.sCompnyNm",
                1);

        if (poJSON != null) {
            return OpenTransaction((String) poJSON.get("sTransNox"));
        } else {
            poJSON = new JSONObject();
            poJSON.put("result", "error");
            poJSON.put("message", "No record loaded.");
            return poJSON;
        }
    }

    public void setIndustryId(String industryId) {
        psIndustryId = industryId;
    }

    public void setCompanyId(String companyId) {
        psCompanyId = companyId;
    }

    public void setCategoryId(String categoryId) {
        psCategorCd = categoryId;
    }

    public void isFinance(boolean isFinance) {
        pbIsFinance = isFinance;
    }
    
    public void resetMaster() {
        poMaster = new PurchaseOrderReturnModels(poGRider).PurchaseOrderReturnMaster();
    }
    
    public void resetJournal() {
        try {
            poJournal = new FundControllers(poGRider, logwrapr).Journal();
            poJournal.InitTransaction();
        } catch (SQLException | GuanzonException ex) {
            Logger.getLogger(getClass().getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
        }
    }
    
    @Override
    public String getSourceCode() {
        return SOURCE_CODE;
    }

    @Override
    public Model_POReturn_Master Master() {
        return (Model_POReturn_Master) poMaster;
    }

    @Override
    public Model_POReturn_Detail Detail(int row) {
        return (Model_POReturn_Detail) paDetail.get(row);
    }
    
    @Override
    public int getDetailCount() {
        if (paDetail == null) {
            paDetail = new ArrayList<>();
        }

        return paDetail.size();
    }
    
    public JSONObject AddDetail()
            throws CloneNotSupportedException {
        poJSON = new JSONObject();

        if (getDetailCount() > 0) {
            if (Detail(getDetailCount() - 1).getStockId() != null) {
                if (Detail(getDetailCount() - 1).getStockId().isEmpty()) {
                    poJSON.put("result", "error");
                    poJSON.put("message", "Last row has empty item.");
                    return poJSON;
                }
            }
        }

        return addDetail();
    }

    public int getDetailRemovedCount() {
        if (paDetailRemoved == null) {
            paDetailRemoved = new ArrayList<>();
        }

        return paDetailRemoved.size();
    }

    public Model_POReturn_Detail DetailRemove(int row) {
        return (Model_POReturn_Detail) paDetailRemoved.get(row);
    }
    
    public JSONObject SearchSupplier(String value, boolean byCode)
            throws SQLException,
            GuanzonException {
        poJSON = new JSONObject();

        
        AP_Client_Master object = new ClientControllers(poGRider, logwrapr).APClientMaster();
        object.setRecordStatus(RecordStatus.ACTIVE);
        poJSON = object.searchRecord(value, byCode);
        if ("success".equals((String) poJSON.get("result"))) {
            Master().setSupplierId(object.getModel().getClientId());
            Master().setAddressId(object.getModel().ClientAddress().getAddressId()); 
            Master().setContactId(object.getModel().ClientInstitutionContact().getContactPId()); 
        }

        return poJSON;
    }
    
    public JSONObject SearchPOReceiving(String value, boolean byCode)
            throws SQLException,
            GuanzonException,
            CloneNotSupportedException {
        poJSON = new JSONObject();

        PurchaseOrderReceiving object = new PurchaseOrderReceivingControllers(poGRider, logwrapr).PurchaseOrderReceiving();
        object.InitTransaction();
        //WI-0025 (D2, PR-BR-001): confirmed receivings only (the receiving's own status code);
        //posted, paid and returned receivings are no longer offered
        object.setTransactionStatus(PurchaseOrderReturnRules.RECEIVING_STATUS);
        
        if(byCode){
            poJSON = object.searchTransaction(psIndustryId, psCompanyId, psCategorCd, Master().getSupplierId(), value, null);
        } else {
            poJSON = object.searchTransaction(psIndustryId, psCompanyId, psCategorCd, Master().getSupplierId(), null, value);
        }
        
        if ("success".equals((String) poJSON.get("result"))) {
            //WI-0025 (D2): a receiving with nothing left to return is refused
            if (returnableLineCount(object.Master().getTransactionNo()) <= 0) {
                return PurchaseOrderReturnRules.error("Receiving " + object.Master().getTransactionNo()
                        + " has nothing left to return: everything received is already on confirmed, posted or paid returns.");
            }
            Master().setSourceNo(object.Master().getTransactionNo());
            Master().setSupplierId(object.Master().getSupplierId());
            Master().setAddressId(object.Master().getAddressId()); 
            Master().setContactId(object.Master().getContactId()); 
            //WI-0025 (PR-BR-005): the rest of the header comes from the receiving. The receiving's
            //discount amount is not copied: a part return would get all of it (rate only, Proposed)
            Master().setCompanyId(object.Master().getCompanyId());
            Master().setIndustryId(object.Master().getIndustryId());
            Master().setCategoryCode(object.Master().getCategoryCode());
            Master().isVatTaxable(object.Master().isVatTaxable());
            Master().setDiscountRate(object.Master().getDiscountRate());
            Master().isWithHoldingTax(object.Master().isTaxWithHold());
            Master().setWithHoldingTax(object.Master().getWithHoldingTax());
        }

        return poJSON;
    }
    
    public JSONObject SearchBarcode(String value, int row)
            throws SQLException,
            GuanzonException {
        poJSON = new JSONObject();
        poJSON.put("row", row);
        
        if(Master().getSourceNo() == null || "".equals(Master().getSourceNo())){
            poJSON.put("result", "error");
            poJSON.put("message", "PO Receiving No is not set.");
            return poJSON;
        }
        
        PurchaseOrderReceiving object = new PurchaseOrderReceivingControllers(poGRider, logwrapr).PurchaseOrderReceiving();
        object.InitTransaction();
        object.setIndustryId(psIndustryId);
        object.setCompanyId(psCompanyId);
        object.setCategoryId(psCategorCd);
        poJSON = object.searchBarcodePORDetail(value, Master().getSourceNo());
        if ("success".equals((String) poJSON.get("result"))) {
            poJSON = populateDetail(object, (String) poJSON.get("sSerialID"), (String) poJSON.get("sStockIDx"), row);
            if ("error".equals((String) poJSON.get("result"))) {
                return poJSON;
            }
        }
        
        poJSON.put("row", row);
        return poJSON;
    }
    
    public JSONObject SearchDescription(String value, int row)
            throws SQLException,
            GuanzonException {
        poJSON = new JSONObject();
        poJSON.put("row", row);
        
        if(Master().getSourceNo() == null || "".equals(Master().getSourceNo())){
            poJSON.put("result", "error");
            poJSON.put("message", "PO Receiving No is not set.");
            return poJSON;
        }
        
        PurchaseOrderReceiving object = new PurchaseOrderReceivingControllers(poGRider, logwrapr).PurchaseOrderReceiving();
        object.InitTransaction();
        object.setIndustryId(psIndustryId);
        object.setCompanyId(psCompanyId);
        object.setCategoryId(psCategorCd);
        poJSON = object.searchDescriptionPORDetail(value, Master().getSourceNo());
        poJSON.put("row", row);
        if ("success".equals((String) poJSON.get("result"))) {
            poJSON = populateDetail(object, (String) poJSON.get("sSerialID"), (String) poJSON.get("sStockIDx"), row);
            if ("error".equals((String) poJSON.get("result"))) {
                return poJSON;
            }
        }
        
        poJSON.put("row", row);
        return poJSON;
    }
    
    public JSONObject SearchEngineNo(String value, int row)
            throws SQLException,
            GuanzonException {
        poJSON = new JSONObject();
        poJSON.put("row", row);
        
        if(Master().getSourceNo() == null || "".equals(Master().getSourceNo())){
            poJSON.put("result", "error");
            poJSON.put("message", "PO Receiving No is not set.");
            return poJSON;
        }
        
        PurchaseOrderReceiving object = new PurchaseOrderReceivingControllers(poGRider, logwrapr).PurchaseOrderReceiving();
        object.InitTransaction();
        object.setIndustryId(psIndustryId);
        object.setCompanyId(psCompanyId);
        object.setCategoryId(psCategorCd);
        poJSON = object.searchEnginePORDetail(value, Master().getSourceNo());
        poJSON.put("row", row);
        if ("success".equals((String) poJSON.get("result"))) {
            poJSON = populateDetail(object, (String) poJSON.get("sSerialID"), (String) poJSON.get("sStockIDx"), row);
            if ("error".equals((String) poJSON.get("result"))) {
                return poJSON;
            }
        }
        
        poJSON.put("row", row);
        return poJSON;
    }
    
    public JSONObject SearchFrameNo(String value, int row)
            throws SQLException,
            GuanzonException {
        poJSON = new JSONObject();
        poJSON.put("row", row);
        
        if(Master().getSourceNo() == null || "".equals(Master().getSourceNo())){
            poJSON.put("result", "error");
            poJSON.put("message", "PO Receiving No is not set.");
            return poJSON;
        }
        
        PurchaseOrderReceiving object = new PurchaseOrderReceivingControllers(poGRider, logwrapr).PurchaseOrderReceiving();
        object.InitTransaction();
        object.setIndustryId(psIndustryId);
        object.setCompanyId(psCompanyId);
        object.setCategoryId(psCategorCd);
        poJSON = object.searchFramePORDetail(value, Master().getSourceNo());
        poJSON.put("row", row);
        if ("success".equals((String) poJSON.get("result"))) {
            poJSON = populateDetail(object, (String) poJSON.get("sSerialID"), (String) poJSON.get("sStockIDx"), row);
            if ("error".equals((String) poJSON.get("result"))) {
                return poJSON;
            }
        }
        
        poJSON.put("row", row);
        return poJSON;
    }
    
    public JSONObject SearchIMEINo(String value, int row)
            throws SQLException,
            GuanzonException {
        poJSON = new JSONObject();
        poJSON.put("row", row);
        
        if(Master().getSourceNo() == null || "".equals(Master().getSourceNo())){
            poJSON.put("result", "error");
            poJSON.put("message", "PO Receiving No is not set.");
            return poJSON;
        }
        
        PurchaseOrderReceiving object = new PurchaseOrderReceivingControllers(poGRider, logwrapr).PurchaseOrderReceiving();
        object.InitTransaction();
        object.setIndustryId(psIndustryId);
        object.setCompanyId(psCompanyId);
        object.setCategoryId(psCategorCd);
        poJSON = object.searchImeiPORDetail(value, Master().getSourceNo());
        poJSON.put("row", row);
        if ("success".equals((String) poJSON.get("result"))) {
            poJSON = populateDetail(object, (String) poJSON.get("sSerialID"), (String) poJSON.get("sStockIDx"), row);
            if ("error".equals((String) poJSON.get("result"))) {
                return poJSON;
            }
        }
        
        poJSON.put("row", row);
        return poJSON;
    }
    
    public JSONObject SearchPlateNo(String value, int row)
            throws SQLException,
            GuanzonException {
        poJSON = new JSONObject();
        poJSON.put("row", row);
        
        if(Master().getSourceNo() == null || "".equals(Master().getSourceNo())){
            poJSON.put("result", "error");
            poJSON.put("message", "PO Receiving No is not set.");
            return poJSON;
        }
        
        PurchaseOrderReceiving object = new PurchaseOrderReceivingControllers(poGRider, logwrapr).PurchaseOrderReceiving();
        object.InitTransaction();
        poJSON = object.searchPlatePORDetail(value, Master().getSourceNo());
        poJSON.put("row", row);
        if ("success".equals((String) poJSON.get("result"))) {
            poJSON = populateDetail(object, (String) poJSON.get("sSerialID"), (String) poJSON.get("sStockIDx"), row);
            if ("error".equals((String) poJSON.get("result"))) {
                return poJSON;
            }
        }
        
        poJSON.put("row", row);
        return poJSON;
    }
    
    public JSONObject SearchCSNo(String value, int row)
            throws SQLException,
            GuanzonException {
        poJSON = new JSONObject();
        poJSON.put("row", row);
        
        if(Master().getSourceNo() == null || "".equals(Master().getSourceNo())){
            poJSON.put("result", "error");
            poJSON.put("message", "PO Receiving No is not set.");
            return poJSON;
        }
        
        PurchaseOrderReceiving object = new PurchaseOrderReceivingControllers(poGRider, logwrapr).PurchaseOrderReceiving();
        object.InitTransaction();
        poJSON = object.searchConductionStickerNoPORDetail(value, Master().getSourceNo());
        poJSON.put("row", row);
        if ("success".equals((String) poJSON.get("result"))) {
            poJSON = populateDetail(object, (String) poJSON.get("sSerialID"), (String) poJSON.get("sStockIDx"), row);
            if ("error".equals((String) poJSON.get("result"))) {
                return poJSON;
            }
        }
        
        poJSON.put("row", row);
        return poJSON;
    }
    
    private JSONObject populateDetail(PurchaseOrderReceiving object, String serialId, String stockId, int row) throws SQLException, GuanzonException{
        String lsSerialId = "";
        String lsStockId = "";
        String lsUnitType = "";
        String lsDescription = "";
        String lsSourceNo = "";
        Double ldblUnitPrice = 0.00;
        boolean lbVatable = false;
        
        if(stockId == null){
            poJSON.put("row", row);
            poJSON.put("result", "error");
            poJSON.put("message", "Stock ID cannot be empty.");
            return poJSON;
        }
        
        if(serialId != null && !"".equals(serialId)){
            poJSON = object.getSerial().openRecord(Master().getSourceNo(), serialId);
            if ("error".equals((String) poJSON.get("result"))) {
                poJSON.put("row", row);
                return poJSON;
            }

            lsSerialId = object.getSerial().getSerialId();
            lsStockId = object.getSerial().getStockId();
            lsDescription = object.getSerial().Inventory().getDescription();
            lsUnitType = object.getSerial().PurchaseOrderReceivingDetails().getUnitType();
            ldblUnitPrice = object.getSerial().PurchaseOrderReceivingDetails().getUnitPrce().doubleValue();
            lsSourceNo = object.getSerial().PurchaseOrderReceivingDetails().getOrderNo();
            lbVatable = object.getSerial().PurchaseOrderReceivingDetails().isVatable();
        } else {
            poJSON = object.getDetail().openRecord(Master().getSourceNo(), stockId);
            if ("error".equals((String) poJSON.get("result"))) {
                poJSON.put("row", row);
                return poJSON;
            }
            
            if(object.getDetail().getReplaceId() != null && !"".equals(object.getDetail().getReplaceId())){
                lsStockId = object.getDetail().getReplaceId();
            } else {
                lsStockId = object.getDetail().getStockId();
            }
            
            lsUnitType = object.getDetail().getUnitType();
            lsDescription = object.getDetail().Inventory().getDescription();
            ldblUnitPrice = object.getDetail().getUnitPrce().doubleValue();
            lsSourceNo = object.getDetail().getOrderNo();
            lbVatable = object.getDetail().isVatable();
        }

        poJSON = checkExistingStock(lsStockId, lsSerialId,lsDescription, row, false);
        if ("error".equals((String) poJSON.get("result"))) {
            return poJSON;
        }

        Detail(row).setSerialId(lsSerialId);
        Detail(row).setStockId(lsStockId);
        Detail(row).setUnitPrce(ldblUnitPrice);
        Detail(row).setUnitType(lsUnitType);
        Detail(row).setSourceNo(lsSourceNo);
        Detail(row).isVatable(lbVatable); //WI-0025 (PR-BR-014): the receiving line's VAT flag
        
        poJSON.put("result", "success");
        return poJSON;
    }
    
    public Number getReceiveQty(int row) {
        poJSON = new JSONObject();
        double lnRecQty = 0;
        try {
            
            if(Master().getSourceNo() == null || "".equals(Master().getSourceNo())
             || Detail(row).getStockId() == null || "".equals(Detail(row).getStockId())){
                return 0;
            }
            
            return receivedQuantity(row);
        } catch (SQLException ex) {
            //WI-0025 (F4): the screens only show this number; the save and confirm checks use
            //receivedQuantity, which reports the error
            Logger.getLogger(PurchaseOrderReturn.class.getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
        }
        
        return lnRecQty;
    }

    /** Quantity received on the source receiving for the line's item (1 for a serial). */
    private double receivedQuantity(int row) throws SQLException {
        if(Master().getSourceNo() == null || "".equals(Master().getSourceNo())
         || Detail(row).getStockId() == null || "".equals(Detail(row).getStockId())){
            return 0;
        }
        if(Detail(row).getSerialId() != null && !"".equals(Detail(row).getSerialId())){
            return 1;
        }
        String lsSQL = " SELECT IFNULL(SUM(a.nQuantity), 0) AS nQuantity FROM PO_Receiving_Detail a "
                + " WHERE a.sTransNox = " + SQLUtil.toSQL(Master().getSourceNo())
                + " AND (a.sStockIDx = " + SQLUtil.toSQL(Detail(row).getStockId())
                + " OR a.sReplacID = " + SQLUtil.toSQL(Detail(row).getStockId()) + " ) ";
        return sumOf(lsSQL);
    }

    /**
     * WI-0025 (D3): quantity of the item (or serial) already on other confirmed,
     * paid or posted returns of the same receiving.
     */
    private double returnedBefore(String stockId, String serialId) throws SQLException {
        String lsSQL = " SELECT IFNULL(SUM(b.nQuantity), 0) AS nQuantity "
                + " FROM PO_Return_Master a "
                + " JOIN PO_Return_Detail b ON b.sTransNox = a.sTransNox "
                + " WHERE a.cTranStat IN (" + PurchaseOrderReturnRules.sqlList(PurchaseOrderReturnRules.COUNTED_STATUSES) + ")"
                + " AND a.sSourceNo = " + SQLUtil.toSQL(Master().getSourceNo())
                + " AND a.sTransNox <> " + SQLUtil.toSQL(Master().getTransactionNo() == null ? "" : Master().getTransactionNo())
                + " AND b.sStockIDx = " + SQLUtil.toSQL(stockId);
        if (serialId != null && !"".equals(serialId)) {
            lsSQL = lsSQL + " AND b.sSerialID = " + SQLUtil.toSQL(serialId);
        }
        return sumOf(lsSQL);
    }

    /** WI-0025 (D2): lines of a receiving that still have something to return. */
    private int returnableLineCount(String receivingNo) throws SQLException {
        String lsSQL = " SELECT COUNT(*) AS nQuantity FROM PO_Receiving_Detail a "
                + " WHERE a.sTransNox = " + SQLUtil.toSQL(receivingNo)
                + " AND a.nQuantity > IFNULL((SELECT SUM(d.nQuantity) FROM PO_Return_Master m "
                + "     JOIN PO_Return_Detail d ON d.sTransNox = m.sTransNox "
                + "     WHERE m.sSourceNo = a.sTransNox "
                + "     AND m.cTranStat IN (" + PurchaseOrderReturnRules.sqlList(PurchaseOrderReturnRules.COUNTED_STATUSES) + ")"
                + "     AND d.sStockIDx = IF(IFNULL(a.sReplacID, '') = '', a.sStockIDx, a.sReplacID)), 0)";
        return (int) sumOf(lsSQL);
    }

    private double sumOf(String fsSQL) throws SQLException {
        ResultSet loRS = poGRider.executeQuery(fsSQL);
        if (loRS == null) {
            throw new SQLException("Unable to read: " + poGRider.getMessage());
        }
        try {
            return loRS.next() ? loRS.getDouble("nQuantity") : 0;
        } finally {
            MiscUtil.close(loRS);
        }
    }

    /**
     * WI-0025 (D3, PR-BR-011): problems with a serial: not in stock at the
     * returning branch, or already on another open or confirmed return.
     */
    private List<String> serialProblems(String serialId, String label) throws SQLException {
        List<String> laProblems = new ArrayList<>();
        String lsSQL = " SELECT COUNT(*) AS nQuantity FROM Inv_Serial "
                + " WHERE sSerialID = " + SQLUtil.toSQL(serialId)
                + " AND sBranchCd = " + SQLUtil.toSQL(Master().getBranchCode())
                + " AND cLocation IN (" + PurchaseOrderReturnRules.sqlList(PurchaseOrderReturnRules.IN_STOCK_LOCATIONS) + ")";
        if (sumOf(lsSQL) <= 0) {
            laProblems.add(label + " is no longer in stock at branch " + Master().getBranchCode() + ".");
        }
        lsSQL = " SELECT a.sTransNox FROM PO_Return_Master a "
                + " JOIN PO_Return_Detail b ON b.sTransNox = a.sTransNox "
                + " WHERE b.sSerialID = " + SQLUtil.toSQL(serialId)
                + " AND a.cTranStat IN (" + PurchaseOrderReturnRules.sqlList(PurchaseOrderReturnRules.SERIAL_HOLD_STATUSES) + ")"
                + " AND a.sTransNox <> " + SQLUtil.toSQL(Master().getTransactionNo() == null ? "" : Master().getTransactionNo());
        ResultSet loRS = poGRider.executeQuery(lsSQL);
        if (loRS == null) {
            throw new SQLException("Unable to read: " + poGRider.getMessage());
        }
        try {
            while (loRS.next()) {
                laProblems.add(label + " is already on return " + loRS.getString("sTransNox") + ".");
            }
        } finally {
            MiscUtil.close(loRS);
        }
        return laProblems;
    }

    /** WI-0025 (PR-BR-019): what Confirm checks, all problems in one message. */
    private JSONObject checkConfirm() throws SQLException, GuanzonException {
        List<String> laProblems = new ArrayList<>();
        String lsReceivingStatus = Master().PurchaseOrderReceivingMaster().getTransactionStatus();
        if (!PurchaseOrderReturnRules.RECEIVING_STATUS.equals(lsReceivingStatus)) {
            laProblems.add("Receiving " + Master().getSourceNo() + " is no longer confirmed (status "
                    + lsReceivingStatus + "); its items can no longer be returned.");
        }
        int lnLines = 0;
        for (int lnRow = 0; lnRow <= getDetailCount() - 1; lnRow++) {
            if (Detail(lnRow).getStockId() == null || "".equals(Detail(lnRow).getStockId())) {
                continue;
            }
            lnLines++;
            laProblems.addAll(lineProblems(lnRow));
        }
        if (lnLines == 0) {
            laProblems.add("There is no item to return.");
        }
        laProblems.addAll(stockProblems());
        return PurchaseOrderReturnRules.problems("The return cannot be confirmed:", laProblems);
    }

    /**
     * WI-0025 (F3, PR-BR-023): stock on hand at the returning branch must cover
     * the quantity of each item returned by quantity (serials are checked one by one).
     */
    private List<String> stockProblems() throws SQLException, GuanzonException {
        Map<String, Double> laNeeded = new HashMap<>();
        Map<String, String> laLabel = new HashMap<>();
        for (int lnRow = 0; lnRow <= getDetailCount() - 1; lnRow++) {
            Model_POReturn_Detail loDetail = Detail(lnRow);
            if (loDetail.getStockId() == null || "".equals(loDetail.getStockId())
                    || (loDetail.getSerialId() != null && !"".equals(loDetail.getSerialId()))) {
                continue;
            }
            String lsKey = loDetail.getStockId() + "\t" + conditionOf(loDetail);
            laNeeded.put(lsKey, laNeeded.getOrDefault(lsKey, 0.0) + loDetail.getQuantity().doubleValue());
            laLabel.put(lsKey, itemLabel(lnRow));
        }
        List<String> laProblems = new ArrayList<>();
        for (Map.Entry<String, Double> loNeed : laNeeded.entrySet()) {
            String[] laKey = loNeed.getKey().split("\t");
            String lsSQL = " SELECT IFNULL(SUM(nQtyOnHnd), 0) AS nQuantity FROM Inv_Master "
                    + " WHERE sBranchCd = " + SQLUtil.toSQL(Master().getBranchCode())
                    + " AND sStockIDx = " + SQLUtil.toSQL(laKey[0])
                    + " AND sIndstCdx = " + SQLUtil.toSQL(Master().getIndustryId())
                    + " AND cConditnx = " + SQLUtil.toSQL(laKey[1]);
            String lsProblem = PurchaseOrderReturnRules.stockProblem(laLabel.get(loNeed.getKey()),
                    Master().getBranchCode(), loNeed.getValue(), sumOf(lsSQL));
            if (lsProblem != null) {
                laProblems.add(lsProblem);
            }
        }
        return laProblems;
    }

    /** WI-0025 (PR-BR-010): quantity of the row's item already on confirmed, paid or posted returns of the receiving. */
    public double getReturnedBefore(int row) throws SQLException {
        return returnedBefore(Detail(row).getStockId(), Detail(row).getSerialId());
    }

    // =====================================================================
    // WI-0025 (rules section 8, PR-BR-040): attachments. Shown at every
    // status; added, removed or retyped while a new or open return is being
    // edited and saved with it; added to a confirmed return that Finance has
    // not processed and saved at once. A saved file is never deleted:
    // removing it makes it inactive.
    // =====================================================================
    private PurchaseOrderAttachments poAttachments;

    public PurchaseOrderAttachments Attachments() {
        if (poAttachments == null) {
            poAttachments = new PurchaseOrderAttachments(poGRider, SOURCE_CODE);
        }
        return poAttachments;
    }

    public int getTransactionAttachmentCount() {
        return poAttachments == null ? 0 : poAttachments.getCount();
    }

    public TransactionAttachment TransactionAttachmentList(int row) {
        return Attachments().get(row);
    }

    /** Whether a file may be added (fbRemove false) or removed / retyped (true) now. */
    public JSONObject checkAttachmentChange(boolean fbRemove) {
        return PurchaseOrderReturnRules.checkAttachment(getEditMode() == EditMode.ADDNEW, getEditMode() == EditMode.UPDATE,
                Master().getTransactionStatus(), Master().isProcessed(), fbRemove);
    }

    /** Loads (and downloads) the saved attachments; a new return has none. */
    public JSONObject loadAttachments() throws SQLException, GuanzonException {
        String lsTransNo = Master().getTransactionNo();
        if (getEditMode() == EditMode.ADDNEW || lsTransNo == null || lsTransNo.isEmpty()) {
            Attachments().reset();
            return PurchaseOrderReturnRules.ok();
        }
        return Attachments().load(lsTransNo, getEditMode() == EditMode.UPDATE);
    }

    /** While editing: adds a file already copied to the attachment folder; -1 when it may not be added now. */
    public int addAttachment(String fsFileName) throws SQLException, GuanzonException {
        if (getEditMode() != EditMode.ADDNEW && getEditMode() != EditMode.UPDATE) {
            return -1;
        }
        if (!"success".equals(checkAttachmentChange(false).get("result")) || fsFileName == null || fsFileName.trim().isEmpty()) {
            return -1;
        }
        return Attachments().add(fsFileName, Master().getTransactionNo());
    }

    public JSONObject removeAttachment(int row) {
        JSONObject loJSON = checkAttachmentChange(true);
        if (!"success".equals(loJSON.get("result"))) {
            return loJSON;
        }
        return Attachments().remove(row);
    }

    public JSONObject setAttachmentType(int row, String fsType) {
        JSONObject loJSON = checkAttachmentChange(true);
        if (!"success".equals(loJSON.get("result"))) {
            return loJSON;
        }
        if (row < 0 || row >= getTransactionAttachmentCount()) {
            return PurchaseOrderReturnRules.error("No transaction attachment selected.");
        }
        Attachments().get(row).getModel().setDocumentType(fsType);
        return PurchaseOrderReturnRules.ok();
    }

    /**
     * A confirmed return not yet processed by Finance (not being edited):
     * adds the file with its type, uploads it and saves it at once in its
     * own DB transaction. The list is read again afterwards.
     */
    public JSONObject addAttachmentNow(String fsFileName, String fsType)
            throws SQLException, GuanzonException, CloneNotSupportedException {
        if (getEditMode() != EditMode.READY) {
            return PurchaseOrderReturnRules.error("Attachments added while editing are kept when the return is saved.");
        }
        JSONObject loJSON = checkAttachmentChange(false);
        if (!"success".equals(loJSON.get("result"))) {
            return loJSON;
        }
        if (fsFileName == null || fsFileName.trim().isEmpty()) {
            return PurchaseOrderReturnRules.error("No file was chosen.");
        }
        String lsTransNo = Master().getTransactionNo();
        int lnRow = Attachments().add(fsFileName, lsTransNo);
        if (lnRow < 0) {
            return PurchaseOrderReturnRules.error("Unable to add the attachment " + fsFileName + ".");
        }
        Attachments().get(lnRow).getModel().setDocumentType(fsType);
        loJSON = Attachments().prepareForSave(lsTransNo, Master().getBranchCode());
        if (!"success".equals(loJSON.get("result"))) {
            Attachments().load(lsTransNo, false);
            return loJSON;
        }
        poGRider.beginTrans("UPDATE ATTACHMENTS", "addAttachmentNow", SOURCE_CODE, lsTransNo);
        loJSON = Attachments().save();
        if (!"success".equals(loJSON.get("result"))) {
            poGRider.rollbackTrans();
            Attachments().load(lsTransNo, false);
            return loJSON;
        }
        poGRider.commitTrans();
        loJSON = Attachments().load(lsTransNo, false);
        if (!"success".equals(loJSON.get("result"))) {
            return loJSON;
        }
        loJSON = PurchaseOrderReturnRules.ok();
        loJSON.put("message", "The attachment " + fsFileName + " was saved with return " + lsTransNo + ".");
        return loJSON;
    }

    /** WI-0025 (F2): Inv_Master condition used for the line, the same on confirm and cancel. */
    private String conditionOf(Model_POReturn_Detail foDetail) throws SQLException, GuanzonException {
        return foDetail.PurchaseOrderMaster().getPreOwned() ? "1" : "0";
    }

    /** WI-0025 (F2): the serial's own warehouse; blank lets the inventory routine use the branch's. */
    private String warehouseOf(Model_POReturn_Detail foDetail) throws SQLException, GuanzonException {
        String lsWarehouse = foDetail.InventorySerial().getWarehouseId();
        return lsWarehouse == null ? "" : lsWarehouse;
    }

    /** WI-0025 (D7): refuse the cancel when a returned serial is no longer at the supplier. */
    private JSONObject checkSerialsAtSupplier() throws SQLException, GuanzonException {
        List<String> laProblems = new ArrayList<>();
        for (int lnRow = 0; lnRow <= getDetailCount() - 1; lnRow++) {
            String lsSerialId = Detail(lnRow).getSerialId();
            if (lsSerialId == null || "".equals(lsSerialId)) {
                continue;
            }
            //read the current location, not the copy loaded with the return
            String lsLocation = null;
            ResultSet loRS = poGRider.executeQuery("SELECT cLocation FROM Inv_Serial WHERE sSerialID = "
                    + SQLUtil.toSQL(lsSerialId) + " AND sIndstCdx = " + SQLUtil.toSQL(Master().getIndustryId()));
            if (loRS == null) {
                throw new SQLException("Unable to read: " + poGRider.getMessage());
            }
            try {
                if (loRS.next()) {
                    lsLocation = loRS.getString("cLocation");
                }
            } finally {
                MiscUtil.close(loRS);
            }
            if (!PurchaseOrderReturnRules.AT_SUPPLIER.equals(lsLocation)) {
                laProblems.add(PurchaseOrderReturnRules.notAtSupplier(itemLabel(lnRow), lsLocation));
            }
        }
        return PurchaseOrderReturnRules.problems("The return cannot be cancelled:", laProblems);
    }

    /**
     * WI-0025 (D7): after the reversal, put each serial back to the location its
     * ledger shows just before this return, on Inv_Serial and on the reversing
     * ledger line. The inventory routine alone sets branch or warehouse by the
     * user's branch type.
     */
    private void restoreSerialLocations() throws SQLException, GuanzonException {
        String lsTransNo = Master().getTransactionNo();
        String lsIndustry = Master().getIndustryId();
        for (int lnRow = 0; lnRow <= getDetailCount() - 1; lnRow++) {
            String lsSerialId = Detail(lnRow).getSerialId();
            if (lsSerialId == null || "".equals(lsSerialId)) {
                continue;
            }
            String lsSQL = " SELECT b.cLocation FROM Inv_Serial_Ledger b "
                    + " WHERE b.sSerialID = " + SQLUtil.toSQL(lsSerialId)
                    + " AND b.sIndstCdx = " + SQLUtil.toSQL(lsIndustry)
                    + " AND b.nLedgerNo < (SELECT MAX(a.nLedgerNo) FROM Inv_Serial_Ledger a "
                    + "     WHERE a.sSerialID = b.sSerialID AND a.sIndstCdx = b.sIndstCdx "
                    + "     AND a.sSourceCd = " + SQLUtil.toSQL(SOURCE_CODE)
                    + "     AND a.sSourceNo = " + SQLUtil.toSQL(lsTransNo)
                    + "     AND a.cReversex = '0')"
                    + " ORDER BY b.nLedgerNo DESC LIMIT 1";
            String lsPrior = null;
            ResultSet loRS = poGRider.executeQuery(lsSQL);
            if (loRS == null) {
                throw new SQLException("Unable to read: " + poGRider.getMessage());
            }
            try {
                if (loRS.next()) {
                    lsPrior = loRS.getString("cLocation");
                }
            } finally {
                MiscUtil.close(loRS);
            }
            if (lsPrior == null || "".equals(lsPrior)) {
                //no earlier ledger line: keep what the inventory routine set
                continue;
            }
            lsSQL = "UPDATE Inv_Serial SET cLocation = " + SQLUtil.toSQL(lsPrior)
                    + " WHERE sSerialID = " + SQLUtil.toSQL(lsSerialId)
                    + " AND sIndstCdx = " + SQLUtil.toSQL(lsIndustry);
            poGRider.executeQuery(lsSQL, "Inv_Serial", Master().getBranchCode(), "", lsIndustry);
            lsSQL = "UPDATE Inv_Serial_Ledger SET cLocation = " + SQLUtil.toSQL(lsPrior)
                    + " WHERE sSerialID = " + SQLUtil.toSQL(lsSerialId)
                    + " AND sIndstCdx = " + SQLUtil.toSQL(lsIndustry)
                    + " AND sSourceCd = " + SQLUtil.toSQL(SOURCE_CODE)
                    + " AND sSourceNo = " + SQLUtil.toSQL(lsTransNo)
                    + " AND cReversex = '1'";
            poGRider.executeQuery(lsSQL, "Inv_Serial_Ledger", Master().getBranchCode(), "", lsIndustry);
        }
    }

    /** Quantity and serial problems of one line (save and confirm). */
    private List<String> lineProblems(int row) throws SQLException, GuanzonException {
        List<String> laProblems = new ArrayList<>();
        String lsSerialId = Detail(row).getSerialId() == null ? "" : Detail(row).getSerialId();
        String lsItem = itemLabel(row);
        String lsProblem = PurchaseOrderReturnRules.lineProblem(lsItem, Master().getSourceNo(),
                Detail(row).getQuantity().doubleValue(), receivedQuantity(row),
                returnedBefore(Detail(row).getStockId(), lsSerialId));
        if (lsProblem != null) {
            laProblems.add(lsProblem);
        }
        if (!"".equals(lsSerialId)) {
            laProblems.addAll(serialProblems(lsSerialId, lsItem));
        }
        return laProblems;
    }

    private String itemLabel(int row) throws SQLException, GuanzonException {
        String lsSerialId = Detail(row).getSerialId() == null ? "" : Detail(row).getSerialId();
        if (!"".equals(lsSerialId)) {
            return "serial " + Detail(row).InventorySerial().getSerial01();
        }
        return Detail(row).Inventory().getDescription();
    }

    /**
     * WI-0025 (D5): supervisor level or higher, as in PO Cancellation; an
     * encoder enters a supervisor's credentials.
     */
    private JSONObject seekSupervisor() {
        if (PurchaseOrderReturnRules.isApprover(poGRider.getUserLevel())) {
            return PurchaseOrderReturnRules.ok();
        }
        //an officer of supervisor level already approved this Confirm / Cancel Return: ask once only
        if (PurchaseOrderReturnRules.isApprover(pnApprovingLevel)) {
            return PurchaseOrderReturnRules.ok();
        }
        JSONObject loJSON = ShowDialogFX.getUserApproval(poGRider);
        if (!"success".equals((String) loJSON.get("result"))) {
            return loJSON;
        }
        if (!PurchaseOrderReturnRules.isApprover(Integer.parseInt(loJSON.get("nUserLevl").toString()))) {
            return PurchaseOrderReturnRules.error(PurchaseOrderReturnRules.NOT_APPROVER);
        }
        setApproving((String) loJSON.get("sUserIDxx"));
        return PurchaseOrderReturnRules.ok();
    }
    
    public Number getReturnQty(String stockId, String serialId, boolean isAdd)
            throws SQLException,
            GuanzonException {
        poJSON = new JSONObject();
        
        if(Master().getSourceNo() == null || "".equals(Master().getSourceNo())){
            return 0;
        }
        
        double lnRetQty = 0;
        String lsSQL = " SELECT "
                + "  a.sTransNox "
                + " ,b.nQuantity AS nQuantity "
                + " FROM PO_Return_Master a "
                + " LEFT JOIN PO_Return_Detail b ON b.sTransNox = a.sTransNox " ;
        //WI-0025 (D3): confirmed, paid and posted returns all took the quantity out
        lsSQL = MiscUtil.addCondition(lsSQL, " a.cTranStat IN (" + PurchaseOrderReturnRules.sqlList(PurchaseOrderReturnRules.COUNTED_STATUSES) + ")"
                                                + " AND a.sSourceNo = " + SQLUtil.toSQL(Master().getSourceNo())
                                                + " AND b.sStockIDx = " + SQLUtil.toSQL(stockId));
        
        if(serialId != null && !"".equals(serialId)){
            lsSQL = lsSQL + " AND b.sSerialID = " + SQLUtil.toSQL(serialId);
        }
        
        if (isAdd) {
            lsSQL = lsSQL + " AND a.sTransNox <> " + SQLUtil.toSQL(Master().getTransactionNo());
        }

        ResultSet loRS = poGRider.executeQuery(lsSQL);
        try {
            if (MiscUtil.RecordCount(loRS) >= 0) {
                while (loRS.next()) {
                    lnRetQty = lnRetQty + loRS.getDouble("nQuantity");
                    if(psTransNox.isEmpty()){
                        psTransNox = loRS.getString("sTransNox");
                    } else {
                        psTransNox = psTransNox + ", " + loRS.getString("sTransNox");
                    }
                }
            }
            MiscUtil.close(loRS);
        } catch (SQLException e) {
            //WI-0025 (F4): report it instead of reading it as nothing returned
            MiscUtil.close(loRS);
            throw e;
        }
        
        return lnRetQty;
    }
    
    public JSONObject checkExistingStock(String stockId, String serialId, String description, int row, boolean isSave) throws SQLException, GuanzonException {
        for(int lnRow = 0; lnRow <= getDetailCount() - 1; lnRow++){
            if(lnRow != row ){
                if (stockId.equals(Detail(lnRow).getStockId()) && serialId.equals(Detail(lnRow).getSerialId())) {
                    if(!"".equals(serialId)){
                        poJSON.put("message", Detail(lnRow).InventorySerial().getSerial01() + " " + description+ " already exists in table at row " + (lnRow+1) + ".");
                    } else {
                        poJSON.put("message", description+ " already exists in table at row " + (lnRow+1) + ".");
                    }
                    poJSON.put("result", "error");
                    poJSON.put("row", lnRow);
                    return poJSON;
                } 
            }
        }
        
        poJSON.put("result", "success");
        return poJSON;
    }
    
    public JSONObject removeDetails() {
        poJSON = new JSONObject();
        Iterator<Model> detail = Detail().iterator();
        while (detail.hasNext()) {
            Model item = detail.next();
            detail.remove();
        }

        poJSON.put("result", "success");
        poJSON.put("message", "success");
        return poJSON;
    }
    
    //Added by Arsiela 05-12-2026
    //Implement this for PO Return Posting
    public JSONObject computeDiscountRate(double discount) {
        poJSON = new JSONObject();
        Double ldblTotal = 0.00;
        Double ldblDiscRate = 0.00;

        for (int lnCtr = 0; lnCtr <= getDetailCount() - 1; lnCtr++) {
            ldblTotal += (Detail(lnCtr).getUnitPrce().doubleValue() * Detail(lnCtr).getQuantity().doubleValue());
        }
        
        if (discount < 0 || discount > ldblTotal) {
            Master().setDiscount(0.00);
            computeDiscountRate(0.00);
            poJSON.put("result", "error");
            poJSON.put("message", "Discount amount cannot be negative or exceed the transaction total.");
            return poJSON;
        } else {
            ldblTotal = ldblTotal - (discount + ((Master().getDiscountRate().doubleValue() / 100.00) * ldblTotal));
            if(ldblTotal < 0 ){
                poJSON.put("result", "error");
                poJSON.put("message", "Invalid transaction net total.");
                return poJSON;
            }
        }
        poJSON.put("result", "success");
        poJSON.put("message", "success");
        return poJSON;
    }

    public JSONObject computeDiscount(double discountRate) {
        poJSON = new JSONObject();
        Double ldblTotal = 0.00;
        Double ldblDiscount = 0.00;

        for (int lnCtr = 0; lnCtr <= getDetailCount() - 1; lnCtr++) {
            ldblTotal += (Detail(lnCtr).getUnitPrce().doubleValue() * Detail(lnCtr).getQuantity().doubleValue());
        }

        if (discountRate < 0 || discountRate > 100.00) {
            Master().setDiscountRate(0.00);
            computeDiscount(0.00);
            poJSON.put("result", "error");
            poJSON.put("message", "Discount rate cannot be negative or exceed 100.00");
            return poJSON;
        } else {

            ldblTotal = ldblTotal - (Master().getDiscount().doubleValue() + ((discountRate / 100.00) * ldblTotal));
            if(ldblTotal < 0 ){
                poJSON.put("result", "error");
                poJSON.put("message", "Invalid transaction net total.");
                return poJSON;
            }
        }

        poJSON.put("result", "success");
        poJSON.put("message", "success");
        return poJSON;
    }
    
    public JSONObject computeFields()
            throws SQLException,
            GuanzonException {
        poJSON = new JSONObject();

        //Compute Transaction Total
        Double ldblTotal = 0.00;
        Double ldblFreightTotal = 0.00;
        for (int lnCtr = 0; lnCtr <= getDetailCount() - 1; lnCtr++) {
            ldblTotal += (Detail(lnCtr).getUnitPrce().doubleValue() * Detail(lnCtr).getQuantity().doubleValue());
            ldblFreightTotal += Detail(lnCtr).getFreight().doubleValue();
        }
        
        Master().setTransactionTotal(ldblTotal);
        
        //Added by Arsiela 05-12-2026
        //Implement this for PO Return Posting
        /*Compute VAT Amount*/
        if(pbIsFinance){
            Master().setFreight(ldblFreightTotal);
            Double ldblDiscount = Master().getDiscount().doubleValue();
            Double ldblDiscountRate = Master().getDiscountRate().doubleValue();
            if(ldblDiscountRate > 0){
                ldblDiscountRate = ldblTotal * (ldblDiscountRate / 100);
            }
            double ldblDiscountTotal = ldblDiscountRate + ldblDiscount;
            boolean lbIsWithVat = false;
            double ldblVatSales = 0.0000;
            double ldblVatAmount = 0.0000;
            double ldblVatExemptSales = 0.0000;
            double ldblDiscountVatAmount = 0.0000;
            double ldblFreightVatAmount = 0.0000;
            double ldblDetailVatAmount = 0.0000;
            double ldblDetailVatSales = 0.0000;
            double ldblDetailTotal = 0.0000;
            for (int lnCtr = 0; lnCtr <= getDetailCount() - 1; lnCtr++) {
                if(Detail(lnCtr).isVatable()){
                    lbIsWithVat = true;
                    ldblDetailTotal = Detail(lnCtr).getUnitPrce().doubleValue() * Detail(lnCtr).getQuantity().doubleValue();
                    if(Master().isVatTaxable()){
                        ldblDetailVatAmount = ldblDetailTotal - (ldblDetailTotal / 1.12);
                        ldblDetailVatSales = ldblDetailTotal - ldblDetailVatAmount; 
                    } else {
                        ldblDetailVatAmount = ldblDetailTotal * 0.12;
                        ldblDetailVatSales = ldblDetailTotal;  
                    }
                    
                    ldblVatAmount = ldblVatAmount + ldblDetailVatAmount;
                    ldblVatSales = ldblVatSales + ldblDetailVatSales;
                } else {
                    ldblVatExemptSales += (Detail(lnCtr).getUnitPrce().doubleValue() * Detail(lnCtr).getQuantity().doubleValue());
                }
            }
            
            //Do not set to vat inclusive when all item was tagged as non vatable. Arsiela 06-26-2026
            if(!lbIsWithVat && Master().isVatTaxable()){
                Master().isVatTaxable(false); 
            }
            
            
            //If all items are non vatable no vatable sales and vat amount will be computed.
            if(lbIsWithVat){
                if(Master().isVatTaxable()){
                    ldblFreightVatAmount = Master().getFreight().doubleValue() - (Master().getFreight().doubleValue() / 1.12);
                    ldblDiscountVatAmount = ldblDiscountTotal - (ldblDiscountTotal / 1.12);
                    
                    ldblVatAmount = (ldblVatAmount + ldblFreightVatAmount) - ldblDiscountVatAmount;
                    ldblVatSales = (ldblVatSales 
                                    + (Master().getFreight().doubleValue() - ldblFreightVatAmount))
                                    - (ldblDiscountTotal - ldblDiscountVatAmount);
                } else {
                    ldblFreightVatAmount = Master().getFreight().doubleValue() * 0.12;
                    ldblDiscountVatAmount = ldblDiscountTotal * 0.12;
                    
                    ldblVatAmount = (ldblVatAmount + ldblFreightVatAmount) - ldblDiscountVatAmount;
                    ldblVatSales = (ldblVatSales 
                                    + Master().getFreight().doubleValue())
                                    - (ldblDiscountTotal);
                }
            } 
                    
            poJSON = Master().setVatSales(ldblVatSales);
            poJSON = Master().setVatAmount(ldblVatAmount);
            poJSON = Master().setVatExemptSales(ldblVatExemptSales);
            poJSON = Master().setZeroVatSales(0.00); //TODO
            if(Master().getVatRate().doubleValue() == 0.00){
                if(getEditMode() == EditMode.UNKNOWN || Master().getEditMode() == EditMode.UNKNOWN){
                    poJSON = Master().setVatRate(0.00); //Set default value
                } else {
                    poJSON = Master().setVatRate(12.00); //Set default value
                }
            }
        }

        return poJSON;
    }
    
    //Added by Arsiela 05-12-2026
    //Implement this for PO Return Posting
    public Double getNetTotal(){
         //Net Total = Vat Amount - Tax Amount
        Double ldblNetTotal = 0.00;
        Double ldblTotal =  Master().getTransactionTotal().doubleValue();
        Double ldblDiscount = Master().getDiscount().doubleValue();
        Double ldblDiscountRate = Master().getDiscountRate().doubleValue();
        Double ldblDiscountVatAmount = 0.0000;
        if(ldblDiscountRate > 0){
            ldblDiscountRate = ldblTotal * (ldblDiscountRate / 100);
        }
        ldblDiscount = ldblDiscount + ldblDiscountRate;
        if (Master().isVatTaxable()) {
//            ldblDiscountVatAmount = ldblDiscount - (ldblDiscount / 1.12);
            ldblNetTotal = (Master().getVatSales().doubleValue()
                        + Master().getVatAmount().doubleValue()
                        + Master().getVatExemptSales().doubleValue());
        } else {
//            ldblDiscountVatAmount = ldblDiscount * 0.12;
            ldblNetTotal = (ldblTotal + Master().getVatAmount().doubleValue() + Master().getFreight().doubleValue()) - ldblDiscount;
        }
        
        DecimalFormat format = new DecimalFormat("###0.0000");
        return Double.valueOf(format.format(ldblNetTotal));
    }
    
    public JSONObject loadPurchaseOrderReturn(String formName, String supplierId, String referenceNo) {
        try {
            if (supplierId == null) {
                supplierId = "";
            }
            if (referenceNo == null) {
                referenceNo = "";
            }
            initSQL();
            String lsSQL = MiscUtil.addCondition(SQL_BROWSE, //" a.sIndstCdx = " + SQLUtil.toSQL(psIndustryId)
                    " a.sCompnyID = " + SQLUtil.toSQL(psCompanyId)
                    + " AND a.sCategrCd = "+ SQLUtil.toSQL(psCategorCd)
                    + " AND a.sSupplier LIKE " + SQLUtil.toSQL("%" + supplierId)
                    + " AND a.sTransNox LIKE " + SQLUtil.toSQL("%" + referenceNo)
            );
            switch (formName) {
                case "confirmation":
                    lsSQL = lsSQL  + " AND a.sBranchCd = " + SQLUtil.toSQL(poGRider.getBranchCode())
                                   + " AND ( a.cTranStat = " + SQLUtil.toSQL(PurchaseOrderReturnStatus.OPEN)
                                   + " OR a.cTranStat = " + SQLUtil.toSQL(PurchaseOrderReturnStatus.CONFIRMED) + " ) "
                                   + " AND a.cProcessd = " + SQLUtil.toSQL("0");
                    if(psIndustryId != null && !"".equals(psIndustryId)){
                        lsSQL = lsSQL + " AND a.sIndstCdx = " + SQLUtil.toSQL(psIndustryId);
                    }
                    break;
                case "history":
                    //load all purchase order return
                    lsSQL = lsSQL  + " AND a.sBranchCd = " + SQLUtil.toSQL(poGRider.getBranchCode());
                    if(psIndustryId != null && !"".equals(psIndustryId)){
                        lsSQL = lsSQL + " AND a.sIndstCdx = " + SQLUtil.toSQL(psIndustryId);
                    }
                    break; //WI-0025 (F1): History lists every status, not only those waiting for posting
                case "posting":
                    lsSQL = lsSQL + " AND a.cTranStat = " + SQLUtil.toSQL(PurchaseOrderReturnStatus.CONFIRMED)
                                  + " AND a.cProcessd = " + SQLUtil.toSQL("0");
                    break;
            }
            
            lsSQL = lsSQL + " ORDER BY a.dTransact,b.sCompnyNm,a.sTransNox ASC "; //sort data into ascending according to ma'am she 05-28-2026 : Arsiela - 05-28-2026 03:43 PM

            ResultSet loRS = poGRider.executeQuery(lsSQL);
            poJSON = new JSONObject();

            int lnctr = 0;

            if (MiscUtil.RecordCount(loRS) >= 0) {
                paPORMaster = new ArrayList<>();
                while (loRS.next()) {
                    // Print the result set

                    paPORMaster.add(PurchaseOrderReturnMaster());
                    paPORMaster.get(paPORMaster.size() - 1).openRecord(loRS.getString("sTransNox"));
                    lnctr++;
                }

                poJSON.put("result", "success");
                poJSON.put("message", "Record loaded successfully.");
            } else {
                paPORMaster = new ArrayList<>();
                paPORMaster.add(PurchaseOrderReturnMaster());
                poJSON.put("result", "error");
                poJSON.put("continue", true);
                poJSON.put("message", "No record found .");
            }
            MiscUtil.close(loRS);
        } catch (SQLException e) {
            poJSON.put("result", "error");
            poJSON.put("message", e.getMessage());
        } catch (GuanzonException ex) {
            Logger.getLogger(PurchaseOrderReturn.class.getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
            poJSON.put("result", "error");
            poJSON.put("message", MiscUtil.getException(ex));
        }
        return poJSON;
    }

    private Model_POReturn_Master PurchaseOrderReturnMaster() {
        return new PurchaseOrderReturnModels(poGRider).PurchaseOrderReturnMaster();
    }

    public Model_POReturn_Master PurchaseOrderReturnList(int row) {
        return (Model_POReturn_Master) paPORMaster.get(row);
    }

    public int getPurchaseOrderReturnCount() {
        return this.paPORMaster.size();
    }
    
    @Override
    public JSONObject willSave()
            throws SQLException,
            GuanzonException,
            CloneNotSupportedException {
        /*Put system validations and other assignments here*/
        poJSON = new JSONObject();
        boolean lbUpdated = false;
        
        if (paDetailRemoved == null) {
            paDetailRemoved = new ArrayList<>();
        }

        if(Master().getEditMode() == EditMode.ADDNEW){
            Master().setTransactionNo(Master().getNextCode());
        }
        
        Master().setModifyingId(poGRider.Encrypt(poGRider.getUserID()));
        Master().setModifiedDate(poGRider.getServerDate());
        
        boolean lbHasQty = false;
        for (int lnCtr = 0; lnCtr <= getDetailCount() - 1; lnCtr++) {
            if (Detail(lnCtr).getQuantity().doubleValue() > 0.00) {
                lbHasQty = true;
                break;
            }
        }
        
        if(!lbHasQty){
            poJSON.put("result", "error");
            poJSON.put("message", "Your transaction cannot be zero quantity.");
            return poJSON;
        }
        
        Iterator<Model> detail = Detail().iterator();
        String lsQuantity = "0.00";
        while (detail.hasNext()) {
            Model item = detail.next();
            if(item.getValue("nQuantity") != null && !"".equals(item.getValue("nQuantity"))){
                lsQuantity = item.getValue("nQuantity").toString();
            }

            if ("".equals((String) item.getValue("sStockIDx"))
                    || Double.valueOf(lsQuantity) <= 0.00) {
                detail.remove();
                paDetailRemoved.add(item);
                //TODO
//                if (item.getEditMode() == EditMode.ADDNEW) {
//                    detail.remove();
//                } else {
//                    if (!"".equals((String) item.getValue("sOrderNox")) && (String) item.getValue("sOrderNox") != null) {
//                        paDetailRemoved.add(item);
//                    }
//                    item.setValue("cReversex", PurchaseOrderReturnStatus.Reverse.EXCLUDE);
//                }
            }
            
            lsQuantity = "0.00";
        }
        
        //Validate detail after removing all zero qty and empty stock Id
        if (getDetailCount() <= 0) {
            poJSON.put("result", "error");
            poJSON.put("message", "No transaction detail to be save.");
            return poJSON;
        }

        if (getDetailCount() == 1) {
            //do not allow a single item detail with no quantity order
            if (Detail(0).getQuantity().doubleValue() == 0.00) {
                poJSON.put("result", "error");
                poJSON.put("message", "Your transaction has zero quantity.");
                return poJSON;
            }
        }
        
        if (getEditMode() == EditMode.UPDATE && !pbIsFinance) {
            PurchaseOrderReturn loRecord = new PurchaseOrderReturnControllers(poGRider, null).PurchaseOrderReturn();
            loRecord.InitTransaction();
            loRecord.OpenTransaction(Master().getTransactionNo());
            
            //Set original supplier Id
            if(!Master().getSupplierId().equals(loRecord.Master().getSupplierId())){
                Master().setSupplierId(loRecord.Master().getSupplierId());
                Master().setAddressId(loRecord.Master().getAddressId()); 
                Master().setContactId(loRecord.Master().getContactId()); 
            }
            
            //seek approval when user changed trasanction date
            if(!pbIsPrint && !pbWthParent){
                if(PurchaseOrderReturnStatus.CONFIRMED.equals(Master().getTransactionStatus())) {
                    if (poGRider.getUserLevel() <= UserRight.ENCODER) {
                        poJSON = ShowDialogFX.getUserApproval(poGRider);
                        if (!"success".equals((String) poJSON.get("result"))) {
                            return poJSON;
                        } else {
                            if(Integer.parseInt(poJSON.get("nUserLevl").toString())<= UserRight.ENCODER){
                                poJSON.put("result", "error");
                                poJSON.put("message", "User is not an authorized approving officer.");
                                return poJSON;
                            }
                        }
                        setApproving((String) poJSON.get("sUserIDxx"));
                    }
                }
            
                if(PurchaseOrderReturnStatus.RETURNED.equals(Master().getTransactionStatus())){
                    lbUpdated = loRecord.getDetailCount() == getDetailCount();
                    if (lbUpdated) {
                        lbUpdated = loRecord.Master().getTransactionTotal().doubleValue() == Master().getTransactionTotal().doubleValue();
                    }

                    if (lbUpdated) {
                        lbUpdated = loRecord.Master().getRemarks().equals(Master().getRemarks());
                    }

                    if (lbUpdated) {
                        for (int lnCtr = 0; lnCtr <= loRecord.getDetailCount() - 1; lnCtr++) {
                            lbUpdated = loRecord.Detail(lnCtr).getStockId().equals(Detail(lnCtr).getStockId());
                            if (lbUpdated) {
                                lbUpdated = loRecord.Detail(lnCtr).getQuantity().doubleValue() == Detail(lnCtr).getQuantity().doubleValue();
                            } 

                            if (!lbUpdated) {
                                break;
                            }
                        }
                    }

                    if (lbUpdated) {
                        poJSON.put("result", "error");
                        poJSON.put("message", "No update has been made.");
                        return poJSON;
                    }

                    Master().setPrint("0"); 
                    Master().setTransactionStatus(PurchaseOrderReturnStatus.OPEN); //If edited update trasaction status into open
                }
            }
        }

        //assign other info on detail
        for (int lnCtr = 0; lnCtr <= getDetailCount() - 1; lnCtr++) {
            if(!pbIsFinance){
                //WI-0025 (PR-BR-010, D3): within what the receiving still has
                String lsProblem = PurchaseOrderReturnRules.lineProblem(itemLabel(lnCtr), Master().getSourceNo(),
                        Detail(lnCtr).getQuantity().doubleValue(), receivedQuantity(lnCtr),
                        returnedBefore(Detail(lnCtr).getStockId(), Detail(lnCtr).getSerialId()));
                if (lsProblem != null) {
                    return PurchaseOrderReturnRules.error(lsProblem);
                }
            }

            //Set value to por detail
            Detail(lnCtr).setTransactionNo(Master().getTransactionNo());
            Detail(lnCtr).setEntryNo(lnCtr + 1);
            Detail(lnCtr).setModifiedDate(poGRider.getServerDate());
        }
        
        //WI-0025 (PR-BR-040): link the attachments to this return, rename duplicates, upload unsent files
        if (!pbIsFinance && poAttachments != null && poAttachments.getCount() > 0) {
            poJSON = poAttachments.prepareForSave(Master().getTransactionNo(), Master().getBranchCode());
            if (!"success".equals((String) poJSON.get("result"))) {
                return poJSON;
            }
        }

        if(pbIsFinance){
            if(poJournal != null){
                if(poJournal.getEditMode() == EditMode.ADDNEW || poJournal.getEditMode() == EditMode.UPDATE){
                    poJSON = validateJournal();
                    if ("error".equals((String) poJSON.get("result"))) {
                        return poJSON;
                    }
                }
            }
        } else {
            //Allow the user to edit details but seek an approval from the approving officer
            if (PurchaseOrderReturnStatus.CONFIRMED.equals(Master().getTransactionStatus())) {
                poJSON = setValueToOthers(Master().getTransactionStatus());
                if (!"success".equals((String) poJSON.get("result"))) {
                    return poJSON;
                }
            }
        }

        poJSON.put("result", "success");
        return poJSON;
    }
    
    private JSONObject validateJournal(){
        poJSON = new JSONObject();
        double ldblCreditAmt = 0.0000;
        double ldblDebitAmt = 0.0000;
        for(int lnCtr = 0; lnCtr <= poJournal.getDetailCount()-1; lnCtr++){
            if(poJournal.Detail(lnCtr).isReverse()){ //Added by Arsiela 05-16-2026 04:24PM
                ldblDebitAmt += poJournal.Detail(lnCtr).getDebitAmount();
                ldblCreditAmt += poJournal.Detail(lnCtr).getCreditAmount();

                if(poJournal.Detail(lnCtr).getCreditAmount() > 0.0000 ||  poJournal.Detail(lnCtr).getDebitAmount() > 0.0000){
                    if(poJournal.Detail(lnCtr).getAccountCode() != null && !"".equals(poJournal.Detail(lnCtr).getAccountCode())){
                        if(poJournal.Detail(lnCtr).getForMonthOf() == null || "1900-01-01".equals(xsDateShort(poJournal.Detail(lnCtr).getForMonthOf()))){
                            poJSON.put("result", "error");
                            poJSON.put("message", "Invalid reporting date of journal at row "+(lnCtr+1)+" .");
                            return poJSON;
                        }
                    }
                }
            }
        }
        
        if(ldblDebitAmt == 0.0000 ){
            poJSON.put("result", "error");
            poJSON.put("message", "Invalid journal entry debit amount.");
            return poJSON;
        }
        
        if(ldblCreditAmt == 0.0000){
            poJSON.put("result", "error");
            poJSON.put("message", "Invalid journal entry credit amount.");
            return poJSON;
        }
        ldblDebitAmt = BigDecimal.valueOf(ldblDebitAmt)
                .setScale(4, RoundingMode.HALF_UP)
                .doubleValue();
        ldblCreditAmt = BigDecimal.valueOf(ldblCreditAmt)
                .setScale(4, RoundingMode.HALF_UP)
                .doubleValue();
        if(ldblDebitAmt < ldblCreditAmt || ldblDebitAmt > ldblCreditAmt){
            poJSON.put("result", "error");
            poJSON.put("message", "Debit should be equal to credit amount.");
            return poJSON;
        }
        
//        if(ldblDebitAmt < Master().getTransactionTotal().doubleValue() || ldblDebitAmt > Master().getTransactionTotal().doubleValue()){
//            poJSON.put("result", "error");
//            poJSON.put("message", "Debit and credit amount should be equal to transaction total.");
//            return poJSON;
//        }
        
        poJSON.put("result", "success");
        poJSON.put("message", "success");
        return poJSON;
    }

    
    private static String xsDateShort(Date fdValue) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String date = sdf.format(fdValue);
        return date;
    }

    @Override
    public JSONObject save() {
        /*Put saving business rules here*/
        return isEntryOkay(PurchaseOrderReturnStatus.OPEN);
    }

    @Override
    public JSONObject saveOthers() {
        /*Only modify this if there are other tables to modify except the master and detail tables*/
        poJSON = new JSONObject();
        try {
             //Skip Updating others when transaction triggered at SI Posting
            if(pbIsFinance){
                if(poJournal != null){
                    if(poJournal.getEditMode() == EditMode.ADDNEW || poJournal.getEditMode() == EditMode.UPDATE){
                        poJournal.setWithParent(true);
                        poJournal.Master().setModifiedDate(poGRider.getServerDate());
                        poJSON = poJournal.SaveTransaction();
                        if ("error".equals((String) poJSON.get("result"))) {
                            return poJSON;
                        }
                    }
                }
                poJSON.put("result", "success");
                return poJSON; 
            }
            
            //WI-0025 (PR-BR-040): the changed attachment rows, inside the return's DB transaction
            if (poAttachments != null && poAttachments.getCount() > 0) {
                poJSON = poAttachments.save();
                if (!"success".equals((String) poJSON.get("result"))) {
                    return poJSON;
                }
            }

            //Save Serial Ledger, Inventory
//            if (PurchaseOrderReturnStatus.CONFIRMED.equals(Master().getTransactionStatus())) {
//                poJSON = saveUpdateOthers(PurchaseOrderReturnStatus.CONFIRMED);
//                if (!"success".equals((String) poJSON.get("result"))) {
//                    return poJSON;
//                }
//            }

        } catch (SQLException | GuanzonException | CloneNotSupportedException ex) {
            Logger.getLogger(getClass().getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
            poJSON.put("result", "error");
            poJSON.put("message", MiscUtil.getException(ex));
            return poJSON;
        } catch (Exception ex) {
            Logger.getLogger(getClass().getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
            poJSON.put("result", "error");
            poJSON.put("message", MiscUtil.getException(ex));
            return poJSON;
        }
        poJSON.put("result", "success");
        return poJSON;
    }
    
    /**
     * Validate value of return quantity
     * @param status
     * @return
     * @throws CloneNotSupportedException
     * @throws SQLException
     * @throws GuanzonException 
     */
    private JSONObject setValueToOthers(String status)
            throws CloneNotSupportedException,
            SQLException,
            GuanzonException {
        poJSON = new JSONObject();
        paInventoryTransaction = new ArrayList<>();
        int lnCtr;
        double lnRetQty = 0;
        double lnRecQty = 0;

        for (lnCtr = 0; lnCtr <= getDetailCount() - 1; lnCtr++) {
            
            lnRecQty = receivedQuantity(lnCtr); //WI-0025 (F4)
            switch (status) {
                case PurchaseOrderReturnStatus.CONFIRMED:
//                case PurchaseOrderReturnStatus.PAID:
//                case PurchaseOrderReturnStatus.POSTED:
                    //Total return qty for specific po receiving
                    lnRetQty = getReturnQty( Detail(lnCtr).getStockId(),Detail(lnCtr).getSerialId(), true).doubleValue();
                    lnRetQty = lnRetQty + Detail(lnCtr).getQuantity().doubleValue();

                    if(lnRetQty > lnRecQty){
                        poJSON.put("result", "error");
//                        poJSON.put("message", "Confirmed return quantity cannot be greater than the receive quantity for PO Receiving No. " + Master().getSourceNo() 
//                                + ".\nHas been linked to PO Return No. " + psTransNox);
                        poJSON.put("message", 
                                    "The confirmed return quantity cannot exceed the received quantity for PO Receiving No. " + Master().getSourceNo() +
                                    ".\nThis transaction is linked to PO Return No. " + psTransNox + ".");

                        psTransNox = "";
                        return poJSON;
                    }
                    break;
            }
            
            //Inventory Transaction
//            updateInventoryTransaction(status, Detail(lnCtr).getStockId(), Detail(lnCtr).getQuantity().doubleValue());
        }

        //Update inventory removed in purchase order return
//        for (lnCtr = 0; lnCtr <= getDetailRemovedCount() - 1; lnCtr++) {
//            //Inventory Transaction 
//            updateInventoryTransaction(status, DetailRemove(lnCtr).getStockId(), DetailRemove(lnCtr).getQuantity().doubleValue());
//        }

        poJSON.put("result", "success");
        return poJSON;
    }

    //TODO
//    private void updateInventoryTransaction(String status, String stockId, double quantity)
//            throws GuanzonException,
//            SQLException,
//            CloneNotSupportedException {
//        int lnRow, lnList;
//        int lnRetQty = 0;
//        int lnQtyOnHnd = 0;
//        boolean lbExist = false;
//        //1.check if stock Id is already exist
//        for(lnRow= 0;lnRow <= paInventoryTransaction.size() - 1; lnRow++){
//            if(paInventoryTransaction.get(lnRow).Master().getStockId() != null){
//                if( paInventoryTransaction.get(lnRow).Master().getStockId().equals(stockId)){
//                    lbExist = true; 
//                    break;
//                }
//            } 
//        }
//
//        //2. If stock id is not exist add it on inventory transaction array list then open the transaction
//        if(!lbExist){
//            paInventoryTransaction.add(InventoryTransaction());
//            paInventoryTransaction.get(paInventoryTransaction.size() - 1).InitTransaction();
//            paInventoryTransaction.get(paInventoryTransaction.size() - 1).OpenTransaction(stockId);
//            paInventoryTransaction.get(paInventoryTransaction.size() - 1).UpdateTransaction();
//            lnList = paInventoryTransaction.size() - 1;
//        } else {
//            //if already exist, get the row no of stock id
//            lnList = lnRow;
//        }
//          TODO
//        if(stockId.equals(paInventoryTransaction.get(lnList).Master().getStockID())){
//            switch(status){
//                case PurchaseOrderReturnStatus.CONFIRMED:
//                case PurchaseOrderReturnStatus.PAID:
//                case PurchaseOrderReturnStatus.POSTED:
                      //Total return qty
//                    //lnRetQty = getReturnQty(stockId, true, true);
//                    lnQtyOnHnd = paInventoryTransaction.get(lnList).Master().getQuantityOnHand() - quantity;
//                        if(lnQtyOnHnd < 0){
////                        poJSON.put("result", "error");
////                        poJSON.put("message", "Descrepancy for quantity on hand of Barcode <" + paInventoryTransaction.get(lnList).Master().getBarcode() + ">.\n Contact System Administrator.");
////                        return poJSON;
////                    }

//                    break;
//                case PurchaseOrderReturnStatus.VOID:
//                case PurchaseOrderReturnStatus.RETURNED: 
                      //Total return qty
//                    //lnRetQty = getReturnQty(stockId, false, true);
//                    lnQtyOnHnd = paInventoryTransaction.get(lnList).Master().getQuantityOnHand() + quantity;
//                    break;
//            }
//            //set value to Inventory Transaction
//            paInventoryTransaction.get(lnList).Master().setQuantityOnHand(lnQtyOnHnd);
//            paInventoryTransaction.get(lnList).Master().setModifiedDate(poGRider.getServerDate());
//        }
//    }
    
    

//    private JSONObject saveUpdateOthers(String status)
//            throws CloneNotSupportedException {
//        /*Only modify this if there are other tables to modify except the master and detail tables*/
//        poJSON = new JSONObject();
//        int lnCtr, lnRow;
//        try {
//            InvSerial loInvSerial = new InvControllers(poGRider, logwrapr).InventorySerial();
//            loInvSerial.setWithParentClass(true);
//            for(lnCtr = 0; lnCtr < getDetailCount(); lnCtr++ ){
//                if(Detail(lnCtr).getSerialId() != null && !"".equals(Detail(lnCtr).getSerialId())){
//                    poJSON = loInvSerial.openRecord(Detail(lnCtr).getSerialId());
//                    if ("error".equals((String) poJSON.get("result"))) {
//                        return poJSON;
//                    }
//                    poJSON = loInvSerial.updateRecord();
//                    if ("error".equals((String) poJSON.get("result"))) {
//                        return poJSON;
//                    }
//                    if(status.equals(PurchaseOrderReturnStatus.CONFIRMED) 
//                            || status.equals(PurchaseOrderReturnStatus.POSTED)
//                            || status.equals(PurchaseOrderReturnStatus.PAID)){
//                        loInvSerial.getModel().setLocation("2"); //Return to Supplier
//                    } else {
//                        loInvSerial.getModel().setLocation("1"); 
//                    }
//                    poJSON = loInvSerial.saveRecord();
//                    if ("error".equals((String) poJSON.get("result"))) {
//                        return poJSON;
//                    }
//                    
//                }
//            }
//            
//            //1. Save Inventory Transaction TODO
//            for (lnCtr = 0; lnCtr <= paInventoryTransaction.size() - 1; lnCtr++) {
////                paInventoryTransaction.get(lnCtr).Master().setModifiedDate(poGRider.getServerDate());
////                paInventoryTransaction.get(lnCtr).setWithParent(true);
////                poJSON = paInventoryTransaction.get(lnCtr).SaveTransaction();
//                if ("error".equals((String) poJSON.get("result"))) {
//                    return poJSON;
//                }
//            }
//
//            //3. Save Inventory Serial Ledger TODO
//            if (PurchaseOrderReturnStatus.CONFIRMED.equals(Master().getTransactionStatus())
//                    || PurchaseOrderReturnStatus.POSTED.equals(Master().getTransactionStatus())) {
////                InvSerial loInvSerial = new InvControllers(poGRider, logwrapr).InventorySerial();
////                loInvSerial.setWithParentClass(true);
//                //            InventoryTrans.POReturn();
//            }
//
//        } catch (SQLException | GuanzonException ex) {
//            Logger.getLogger(PurchaseOrderReturn.class.getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
//            poJSON.put("result", "error");
//            poJSON.put("message", MiscUtil.getException(ex));
//            return poJSON;
//        }
//        poJSON.put("result", "success");
//        return poJSON;
//    }
    
    @Override
    public void saveComplete() {
        /*This procedure was called when saving was complete*/
    }

    @Override
    public JSONObject initFields() {
        try {
            /*Put initial model values here*/
            poJSON = new JSONObject();
            Master().setBranchCode(poGRider.getBranchCode());
            Master().setIndustryId(psIndustryId);
            Master().setCompanyId(psCompanyId);
            Master().setCategoryCode(psCategorCd);
            Master().setTransactionDate(poGRider.getServerDate());
            Master().setTransactionStatus(PurchaseOrderReturnStatus.OPEN);
            Master().setSourceCode(SOURCE_CODE);

        } catch (SQLException ex) {
            Logger.getLogger(PurchaseOrderReturn.class.getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
            poJSON.put("result", "error");
            poJSON.put("message", MiscUtil.getException(ex));
            return poJSON;
        }

        poJSON.put("result", "success");
        return poJSON;
    }
    
    //Added by Arsiela 05-12-2026
    //Implement this for PO Return Posting
    public Journal Journal(){
        try {
            if(poJournal == null){
                poJournal = new FundControllers(poGRider, logwrapr).Journal();
                poJournal.InitTransaction();
            }
            
        } catch (SQLException | GuanzonException ex) {
            Logger.getLogger(getClass().getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
        }
        return poJournal;
    }
    
    public JSONObject populateJournal() throws SQLException, GuanzonException, CloneNotSupportedException, ScriptException{
        poJSON = new JSONObject();
        if(getEditMode() == EditMode.UNKNOWN || Master().getEditMode() == EditMode.UNKNOWN){
            poJSON.put("result", "error");
            poJSON.put("message", "No record to load");
            return poJSON;
        }
        
        if(poJournal == null || getEditMode() == EditMode.READY){
            poJournal = new FundControllers(poGRider, logwrapr).Journal();
            poJournal.InitTransaction();
        }
        
        String lsJournal = existJournal();
        if(lsJournal != null && !"".equals(lsJournal)){
            if(getEditMode() == EditMode.READY){
                poJSON = poJournal.OpenTransaction(lsJournal);
                if ("error".equals((String) poJSON.get("result"))){
                    return poJSON;
                }
            }
            
            if(getEditMode() == EditMode.UPDATE){
                if(poJournal.getEditMode() == EditMode.READY || poJournal.getEditMode() == EditMode.UNKNOWN){
                    poJSON = poJournal.OpenTransaction(lsJournal);
                    if ("error".equals((String) poJSON.get("result"))){
                        return poJSON;
                    }
                    poJournal.UpdateTransaction();
                } 
            }
        } else {
            if(getEditMode() == EditMode.UPDATE && poJournal.getEditMode() != EditMode.ADDNEW){
                poJSON = poJournal.NewTransaction();
                if ("error".equals((String) poJSON.get("result"))){
                    return poJSON;
                }
                
                //retreiving using column index
                JSONObject jsonmaster = new JSONObject();
                for (int lnCtr = 1; lnCtr <= Master().getColumnCount(); lnCtr++){
                    jsonmaster.put(Master().getColumn(lnCtr),  Master().getValue(lnCtr));
                }
                
                JSONArray jsondetails = new JSONArray();
                JSONObject jsondetail = new JSONObject();
                
                for (int lnCtr = 0; lnCtr <= Detail().size() - 1; lnCtr++){
                    jsondetail = new JSONObject();
                    for (int lnCol = 1; lnCol <= Detail(lnCtr).getColumnCount(); lnCol++){
                        jsondetail.put(Detail(lnCtr).getColumn(lnCol),  Detail(lnCtr).getValue(lnCol));
                    }
                    jsondetails.add(jsondetail);
                }

                jsondetail = new JSONObject();
                jsondetail.put("PO_Return_Master", jsonmaster);
                jsondetail.put("PO_Return_Detail", jsondetails);

                TBJTransaction tbj = new TBJTransaction(SOURCE_CODE,Master().getIndustryId(), Master().getCategoryCode());
                tbj.setGRiderCAS(poGRider);
                tbj.setData(jsondetail);
                jsonmaster = tbj.processRequest();

                if(jsonmaster.get("result").toString().equalsIgnoreCase("success")){
                    List<TBJEntry> xlist = tbj.getJournalEntries();
                    for (TBJEntry xlist1 : xlist) {
                        poJournal.Detail(poJournal.getDetailCount()-1).setForMonthOf(poGRider.getServerDate());
                        poJournal.Detail(poJournal.getDetailCount()-1).setAccountCode(xlist1.getAccount());
                        poJournal.Detail(poJournal.getDetailCount()-1).setCreditAmount(xlist1.getCredit());
                        poJournal.Detail(poJournal.getDetailCount()-1).setDebitAmount(xlist1.getDebit());
                        poJournal.AddDetail();
                    }
                } else {
                }

                //Journa Entry Master
                poJournal.Master().setAccountPerId("");
                poJournal.Master().setIndustryCode(Master().getIndustryId());
                poJournal.Master().setBranchCode(Master().getBranchCode());
                poJournal.Master().setDepartmentId(Master().PurchaseOrderReceivingMaster().getDepartmentId());
                poJournal.Master().setTransactionDate(poGRider.getServerDate()); 
                poJournal.Master().setCompanyId(Master().getCompanyId());
                poJournal.Master().setSourceCode(getSourceCode());
                poJournal.Master().setSourceNo(Master().getTransactionNo());
            } else if(getEditMode() == EditMode.UPDATE && poJournal.getEditMode() == EditMode.ADDNEW) {
                poJSON.put("result", "success");
                return poJSON;
            } else {
                poJSON.put("result", "error");
                poJSON.put("message", "No record to load");
                return poJSON;
            }
        
        }
        
        poJSON.put("result", "success");
        return poJSON;
    }
    
    public JSONObject checkExistAcctCode(int fnRow, String fsAcctCode){
        poJSON = new JSONObject();
        
        for(int lnCtr = 0;lnCtr <= poJournal.getDetailCount()-1; lnCtr++){
            if(fsAcctCode.equals(poJournal.Detail(lnCtr).getAccountCode()) && fnRow != lnCtr){
                poJSON.put("row", lnCtr);
                poJSON.put("result", "error");
                poJSON.put("message", "Account code " + fsAcctCode + " already exists at row " + (lnCtr+1) + ".");
                poJournal.Detail(fnRow).setAccountCode("");
                return poJSON;
            }
        }
        poJSON.put("row", fnRow);
        poJSON.put("result", "success");
        return poJSON;
    }
    
    private String existJournal() throws SQLException{
        Model_Journal_Master loMaster = new FundModels(poGRider).Journal_Master();
        String lsSQL = MiscUtil.makeSelect(loMaster);
        lsSQL = MiscUtil.addCondition(lsSQL,
                " sSourceNo = " + SQLUtil.toSQL(Master().getTransactionNo())
                + " AND sSourceCD = " + SQLUtil.toSQL(getSourceCode())
        );
        ResultSet loRS = poGRider.executeQuery(lsSQL);
        poJSON = new JSONObject();
        if (MiscUtil.RecordCount(loRS) > 0) {
            while (loRS.next()) {
                // Print the result set
                if(loRS.getString("sTransNox") != null && !"".equals(loRS.getString("sTransNox"))){
                    return loRS.getString("sTransNox");
                }  
            }
        }
        MiscUtil.close(loRS);

        return "";
    }
    
    private boolean pbVatableExist = false;
    private JSONObject populateCachePayable() throws SQLException, GuanzonException, CloneNotSupportedException{
        double ldblTotalDiscAmt = Master().getDiscount().doubleValue() + (Master().getTransactionTotal().doubleValue() * (Master().getDiscountRate().doubleValue() / 100));
        poJSON = new JSONObject();
        poCachePayable = new FundControllers(poGRider, logwrapr).CachePayable();
        poCachePayable.InitTransaction();
        poJSON = poCachePayable.NewTransaction();
        if ("error".equals((String) poJSON.get("result"))){
            return poJSON;
        }
        
        Double ldblGrossAmt = 0.0000;
        Double ldblTotal = 0.0000;
        Double ldblDetTotal = 0.0000;
        Double ldblVatAmountDetail = 0.0000;
        boolean lbExist = false;
        int lnCacheRow = 0;
        
        //Populate Cache Payable detail
        for (int lnCtr = 0; lnCtr <= getDetailCount() - 1; lnCtr++) {
            ldblDetTotal = (Detail(lnCtr).getUnitPrce().doubleValue() * Detail(lnCtr).getQuantity().doubleValue());
//            ldblVatAmountDetail = ldblDetTotal - (ldblDetTotal / 1.12);
            ldblGrossAmt += ldblDetTotal;   
            
            if(Detail(lnCtr).isVatable()){
                pbVatableExist = true;
                if(Master().isVatTaxable()){
                    ldblVatAmountDetail = ldblDetTotal - (ldblDetTotal / 1.12);
                } else {
                    ldblVatAmountDetail = ldblDetTotal * 0.12;
                    ldblDetTotal = ldblDetTotal + ldblVatAmountDetail; 
                }
            }
            
            ldblTotal = ldblDetTotal;
            
            //Check existing transaction type
            if(lnCtr > 0) {
                for(lnCacheRow = 0; lnCacheRow <= poCachePayable.getDetailCount()-1; lnCacheRow++){
                    if(poCachePayable.Detail(lnCacheRow).getTransactionType().equals(Detail(lnCtr).Inventory().getInventoryTypeId())){
                        ldblTotal = poCachePayable.Detail(lnCacheRow).getGrossAmount() + ldblDetTotal;
                        lbExist = true;
                        break;
                    }
                }
                
                if(!lbExist){
                    poCachePayable.AddDetail();
                    lnCacheRow = poCachePayable.getDetailCount()-1;
                }
            } 
            
            //Cache Payable Detail
            if(poCachePayable.getDetailCount() < 0){
                poCachePayable.AddDetail();
                lnCacheRow = 0;
            }
            
            if(Detail(lnCtr).Inventory().getInventoryTypeId() == null || "".equals(Detail(lnCtr).Inventory().getInventoryTypeId())){
                poJSON.put("result", "error");
                poJSON.put("message", "Inventory type cannot be empty at row "+(lnCtr+1)+".\nContact the system administrator for assistance.");
                return poJSON;
            }
            
            poCachePayable.Detail(lnCacheRow).setTransactionType(Detail(lnCtr).Inventory().getInventoryTypeId());
            poCachePayable.Detail(lnCacheRow).setGrossAmount(ldblTotal); 
            poCachePayable.Detail(lnCacheRow).setReceivables(ldblTotal); 
            lbExist = false;
        }
        
        //Update cache payable
        for(int lnCtr = 0; lnCtr <= poCachePayable.getDetailCount()-1; lnCtr++){
            //Update Discount
            if(ldblTotalDiscAmt >= poCachePayable.Detail(lnCtr).getReceivables()){
                poCachePayable.Detail(lnCtr).setDiscountAmount(poCachePayable.Detail(lnCtr).getReceivables());
                ldblTotalDiscAmt = ldblTotalDiscAmt - poCachePayable.Detail(lnCtr).getReceivables();
            } else {
                if( ldblTotalDiscAmt > 0.0000){
                    poCachePayable.Detail(lnCtr).setDiscountAmount(ldblTotalDiscAmt);
                    ldblTotalDiscAmt = 0.0000;
                }
            }
        }
        
        Double ldblVatAmount = 0.0000;
        Double ldblVatSales = 0.0000;
        Double ldblNetTotal = 0.0000;
        Double ldblFreight = 0.0000;
        Double ldblFreightVatAmount = 0.0000;
//        if((Master().getTruckingId() == null || "".equals(Master().getTruckingId())) 
//            || (Master().getSupplierId().equals(Master().getTruckingId())) ){
            ldblVatAmount = Master().getVatAmount().doubleValue();
            ldblVatSales = Master().getVatSales().doubleValue();
            ldblFreight = Master().getFreight().doubleValue();
            ldblNetTotal = getNetTotal();
            
//        } 
//        else {
//            //If all items are non vatable no vatable sales and vat amount will be computed.
//            if(pbVatableExist){
//                if(Master().isVatTaxable()){
//                    ldblFreightVatAmount = Master().getFreight().doubleValue() - (Master().getFreight().doubleValue() / 1.12);
//                    ldblVatAmount = Master().getVatAmount().doubleValue() - ldblFreightVatAmount;
//                    ldblVatSales = Master().getVatSales().doubleValue() - ( Master().getFreight().doubleValue() - ldblFreightVatAmount);
////                    ldblNetTotal =  getNetTotal() - (Master().getFreight().doubleValue() - ldblFreightVatAmount);
//                    ldblNetTotal =  getNetTotal() - Master().getFreight().doubleValue();
//                } else {
//                    ldblFreightVatAmount = Master().getFreight().doubleValue() * 0.12;
//                    ldblVatAmount = Master().getVatAmount().doubleValue() - ldblFreightVatAmount;
//                    ldblVatSales = Master().getVatSales().doubleValue() - Master().getFreight().doubleValue();
//                    ldblNetTotal =  getNetTotal() - (Master().getFreight().doubleValue() + ldblFreightVatAmount);
//                }
//            } else {
//                ldblNetTotal = getNetTotal() - Master().getFreight().doubleValue();
//            }
//        }
        
        //Cache Payable Master
        poCachePayable.Master().setDiscountAmount(Master().getDiscount().doubleValue() + (ldblGrossAmt * (Master().getDiscountRate().doubleValue() / 100)));
        poCachePayable.Master().setIndustryCode(Master().getIndustryId());
        poCachePayable.Master().setBranchCode(Master().getBranchCode());
        poCachePayable.Master().setTransactionDate(poGRider.getServerDate()); 
        poCachePayable.Master().setCompanyId(Master().getCompanyId());
        poCachePayable.Master().setClientId(Master().getSupplierId());
        poCachePayable.Master().setSourceCode(getSourceCode());
        poCachePayable.Master().setSourceNo(Master().getTransactionNo());
        poCachePayable.Master().setReferNo(Master().PurchaseOrderReceivingMaster().getReferenceNo()); 
        poCachePayable.Master().setGrossAmount(ldblGrossAmt); 
        poCachePayable.Master().setVATExempt(Master().getVatExemptSales().doubleValue());
        poCachePayable.Master().setZeroRated(Master().getZeroVatSales().doubleValue());
        poCachePayable.Master().setTaxAmount(Master().getWithHoldingTax().doubleValue());
        poCachePayable.Master().setFreight(Master().getFreight().doubleValue());
        poCachePayable.Master().setVATSales(ldblVatSales);
        poCachePayable.Master().setVATAmount(ldblVatAmount);
        poCachePayable.Master().setNetTotal(ldblNetTotal); 
        poCachePayable.Master().setReceivables(ldblNetTotal); 
        poCachePayable.Master().setTransactionStatus(CachePayableStatus.CONFIRMED); //set to 1
//        poCachePayable.Master().setModifyingId(poGRider.Encrypt(poGRider.getUserID()));
        poCachePayable.Master().setModifyingId(poGRider.getUserID());
        poCachePayable.Master().setModifiedDate(poGRider.getServerDate());
        
        poJSON.put("result", "success");
        poJSON.put("message", "success");
        return poJSON;
    }
    
    @Override
    public void initSQL() {
        SQL_BROWSE = " SELECT "
                + "   a.dTransact  "
                + " , a.sTransNox  "
                + " , a.sIndstCdx  "
                + " , a.sCompnyID  "
                + " , a.sSupplier  "
                + " , b.sCompnyNm  AS sSupplrNm"
                + " , c.sCompnyNm  AS sCompnyNm"
                + " , d.sDescript  AS sIndustry"
                + " FROM PO_Return_Master a "
                + " LEFT JOIN Client_Master b ON b.sClientID = a.sSupplier "
                + " LEFT JOIN Company c ON c.sCompnyID = a.sCompnyID "
                + " LEFT JOIN Industry d ON d.sIndstCdx = a.sIndstCdx ";
    }
    
    @Override
    protected JSONObject isEntryOkay(String status) {
        GValidator loValidator = PurchaseOrderReturnValidatorFactory.make(Master().getIndustryId());

        loValidator.setApplicationDriver(poGRider);
        loValidator.setTransactionStatus(status);
        loValidator.setMaster(poMaster);

        poJSON = loValidator.validate();

        return poJSON;
    }
    
    public JSONObject getConfirmedBy() throws SQLException, GuanzonException {
        String lsConfirm = "";
        String lsDate = "";
        String lsSQL = "SELECT b.sModified,b.dModified FROM " + Master().getTable() +" a "
                     + " LEFT JOIN Transaction_Status_History b ON b.sSourceNo = a.sTransNox AND b.sTableNme = "+ SQLUtil.toSQL(Master().getTable()) 
                     + " AND ( b.cRefrStat = "+ SQLUtil.toSQL(PurchaseOrderReturnStatus.CONFIRMED) 
                     + " OR (ASCII(b.cRefrStat) - 64)  = "+ SQLUtil.toSQL(PurchaseOrderReturnStatus.CONFIRMED) + " )";
        lsSQL = MiscUtil.addCondition(lsSQL, " a.sTransNox = " + SQLUtil.toSQL(Master().getTransactionNo())) ;
        lsSQL = lsSQL + " ORDER BY b.dModified DESC ";
        ResultSet loRS = poGRider.executeQuery(lsSQL);
        try {
          if (MiscUtil.RecordCount(loRS) > 0L) {
            if (loRS.next()) {
                if(loRS.getString("sModified") != null && !"".equals(loRS.getString("sModified"))){
                    if(loRS.getString("sModified").length() > 10){
                        lsConfirm = getSysUser(poGRider.Decrypt(loRS.getString("sModified"))); 
                    } else {
                        lsConfirm = getSysUser(loRS.getString("sModified")); 
                    }
                    // Get the LocalDateTime from your result set
                    LocalDateTime dModified = loRS.getObject("dModified", LocalDateTime.class);
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss");
                    lsDate =  dModified.format(formatter);
                }
            } 
          }
          MiscUtil.close(loRS);
        } catch (SQLException e) {
          poJSON.put("result", "error");
          poJSON.put("message", e.getMessage());
          return poJSON;
        } 
        
        poJSON.put("result", "success");
        poJSON.put("sConfirmed", lsConfirm);
        poJSON.put("sConfrmDte", lsDate);
        return poJSON;
    }
    
    private CustomJasperViewer poViewer = null;
    private String psTransactionNo = "";

    public JSONObject printRecord(Runnable onPrintedCallback) {
        poJSON = new JSONObject();
        psTransactionNo = Master().getTransactionNo();
        try {
            //Reopen Transaction to get the accurate data
            poJSON = OpenTransaction(psTransactionNo);
            if ("error".equals((String) poJSON.get("result"))) {
                poJSON.put("message", "Printing of the transaction was aborted.\n" + (String) poJSON.get("message"));
                return poJSON;
            }
            
            // 1. Prepare parameters
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("sSupplierNm", Master().Supplier().getCompanyName());
            parameters.put("sBranchNm", poGRider.getBranchName());
            parameters.put("sAddressx", poGRider.getAddress());
            parameters.put("sCompnyNm", Master().Company().getCompanyName());
            parameters.put("sTransNox", Master().getTransactionNo());
            parameters.put("dReferDte", Master().PurchaseOrderReceivingMaster().getTransactionDate());
            parameters.put("sReferNox", Master().getSourceNo());
            parameters.put("sRemarks", Master().getRemarks());
            parameters.put("dTransDte", new java.sql.Date(Master().getTransactionDate().getTime()));
            parameters.put("dDatexxx", new java.sql.Date(poGRider.getServerDate().getTime()));
            parameters.put("sPreparedBy", "");
            parameters.put("sApprovedBy", "");
            
            JSONObject loJSONEntry = getEntryBy();
            if("error".equals((String) loJSONEntry.get("result"))){
                return loJSONEntry;
            }
            
            if((String) loJSONEntry.get("sCompnyNm") != null && !"".equals((String) loJSONEntry.get("sCompnyNm"))){
                parameters.put("sPreparedBy", "Prepared by: "+ (String) loJSONEntry.get("sCompnyNm") + " " + String.valueOf((String) loJSONEntry.get("sEntryDte"))); 
            }
            
            JSONObject loJSONConfirm = getConfirmedBy();
            if("error".equals((String) loJSONConfirm.get("result"))){
                return loJSONConfirm;
            } else {
                if((String) loJSONConfirm.get("sConfirmed") != null && !"".equals((String) loJSONConfirm.get("sConfirmed"))){
                    parameters.put("sApprovedBy", "Confirmed by: "+ (String) loJSONConfirm.get("sConfirmed") + " " + String.valueOf((String) loJSONConfirm.get("sConfrmDte"))); 
                }
            }

            //WI-0025 slice 4: a status mark instead of the watermark pictures under D:\GGC_Maven_Systems\Reports
            parameters.put("sMark", PurchaseOrderReturnPrint.mark(Master().getTransactionStatus(), "1".equals(Master().getPrint())));
            List<TransactionDetail> transDetails = new ArrayList<>();
            boolean lbSerialized = false; //Food and Non Serialize
            double lnGrandTotal = 0.0;

            double lnTotal = 0.0;
            int lnRow = 1;
            String lsDescription = "";
            String lsBarcode = "";
            String lsMeasure = "";
            for (int lnCtr = 0; lnCtr <= getDetailCount() - 1; lnCtr++) {
                lnTotal = Detail(lnCtr).getUnitPrce().doubleValue() * Detail(lnCtr).getQuantity().doubleValue();
                
                
                switch(Master().getCategoryCode()){
                    case PurchaseOrderReturnStatus.Category.CAR: //"0005": //CAR
                    case PurchaseOrderReturnStatus.Category.MOTORCYCLE: //"0003": //Motorcycle
                    case PurchaseOrderReturnStatus.Category.MOBILEPHONE: //"0001": //Cellphone   
                    case PurchaseOrderReturnStatus.Category.APPLIANCES: //"0002": //Appliances  
                        lsBarcode = Detail(lnCtr).Inventory().Brand().getDescription();

                        if(Detail(lnCtr).Inventory().Model().getDescription() != null && !"".equals(Detail(lnCtr).Inventory().Model().getDescription())){
                            lsDescription = Detail(lnCtr).Inventory().Model().getDescription();
                        }
                        if(Detail(lnCtr).Inventory().Variant().getDescription() != null && !"".equals(Detail(lnCtr).Inventory().Variant().getDescription())){
                            lsDescription = lsDescription + " " + Detail(lnCtr).Inventory().Variant().getDescription();
                        }
                        if(Detail(lnCtr).Inventory().Variant().getYearModel()!= 0){
                            lsDescription = lsDescription + " " + Detail(lnCtr).Inventory().Variant().getYearModel();
                        }
                        if(Detail(lnCtr).Inventory().Color().getDescription() != null && !"".equals(Detail(lnCtr).Inventory().Color().getDescription())){
                            lsDescription = lsDescription + " " + Detail(lnCtr).Inventory().Color().getDescription();
                        }
                        if(lsDescription != null){
                            lsDescription = lsDescription.trim();
                        }
                        
                        transDetails.add(new TransactionDetail(lnRow, Master().getSourceNo(), lsBarcode, 
                                lsDescription + "\n" + Detail(lnCtr).InventorySerial().getSerial01(), Detail(lnCtr).getUnitPrce().doubleValue(), 
                                Detail(lnCtr).getQuantity().doubleValue(), lnTotal));
                        lbSerialized = true;
                    break;
                    case PurchaseOrderReturnStatus.Category.FOOD: //"0008": // Food  
                        lsBarcode = Detail(lnCtr).Inventory().getBarCode();
                        lsDescription = Detail(lnCtr).Inventory().Brand().getDescription() 
                                + " " + Detail(lnCtr).Inventory().getDescription();
                        if(lsDescription != null){
                            lsDescription = lsDescription.trim().toUpperCase();
                        }
                        if (Detail(lnCtr).Inventory().Measure().getDescription() != null && !"".equals(Detail(lnCtr).Inventory().Measure().getDescription())){
                            lsMeasure = Detail(lnCtr).Inventory().Measure().getDescription();
                        }
                        
                        transDetails.add(new TransactionDetail(lnRow, Master().getSourceNo(), 
                                lsBarcode, lsDescription,lsMeasure ,Detail(lnCtr).getUnitPrce().doubleValue(), Detail(lnCtr).getQuantity().doubleValue(), lnTotal));
                    break;
                    case PurchaseOrderReturnStatus.Category.SPCAR: //"0006": // CAR SP
                    case PurchaseOrderReturnStatus.Category.SPMC: //"0004": // Motorcycle SP
                    case PurchaseOrderReturnStatus.Category.GENERAL: //"0007": // General
                    case PurchaseOrderReturnStatus.Category.HOSPITALITY: //"0009": // Hospitality
                    default:
                        lsBarcode = Detail(lnCtr).Inventory().getBarCode();
                        
                        //Concat Description
                        if(Detail(lnCtr).Inventory().Brand().getDescription() != null && !"".equals(Detail(lnCtr).Inventory().Brand().getDescription())){
                            lsDescription = Detail(lnCtr).Inventory().Brand().getDescription();
                        }
                        if(Detail(lnCtr).Inventory().Model().getDescription() != null && !"".equals(Detail(lnCtr).Inventory().Model().getDescription())){
                            lsDescription = lsDescription + " " + Detail(lnCtr).Inventory().Model().getDescription();
                        }
                        if(Detail(lnCtr).Inventory().Color().getDescription() != null && !"".equals(Detail(lnCtr).Inventory().Color().getDescription())){
                            lsDescription = lsDescription + " " + Detail(lnCtr).Inventory().Color().getDescription();
                        }
                        if(Detail(lnCtr).Inventory().getDescription() != null && !"".equals(Detail(lnCtr).Inventory().getDescription())){
                            lsDescription = lsDescription + " " + Detail(lnCtr).Inventory().getDescription();
                        }
                        
                        if(lsDescription != null){
                            lsDescription = lsDescription.trim().toUpperCase();
                        }
                        
                        if (Detail(lnCtr).Inventory().Measure().getDescription() != null && !"".equals(Detail(lnCtr).Inventory().Measure().getDescription())){
                            lsMeasure = Detail(lnCtr).Inventory().Measure().getDescription();
                        }
                        
                        transDetails.add(new TransactionDetail(lnRow, Master().getSourceNo(), 
                                lsBarcode, lsDescription,lsMeasure ,Detail(lnCtr).getUnitPrce().doubleValue(), Detail(lnCtr).getQuantity().doubleValue(), lnTotal));
//                        transDetails.add(new TransactionDetail(lnRow, Master().getSourceNo(), lsBarcode, 
//                                lsDescription, Detail(lnCtr).getUnitPrce().doubleValue(), 
//                                Detail(lnCtr).getQuantity().doubleValue(), lnTotal));
                        break;
                }
                
//                lnTotal = Detail(lnCtr).getUnitPrce().doubleValue() * Detail(lnCtr).getQuantity().doubleValue();
//                transDetails.add(new TransactionDetail(lnRow, Master().getSourceNo(), Detail(lnCtr).Inventory().getBarCode(), 
//                        Detail(lnCtr).Inventory().getDescription(), Detail(lnCtr).getUnitPrce().doubleValue(), 
//                        Detail(lnCtr).getQuantity().doubleValue(), lnTotal));
                lnGrandTotal += lnTotal;
                lnRow++;
                lsDescription = "";
                lsBarcode = "";
            }
            
            //WI-0025 slice 4: the layout is built in code (no report file to deploy)
            JasperPrint jasperPrint = PurchaseOrderReturnPrint.fill(parameters, transDetails, lbSerialized, lnGrandTotal);

            if (poViewer != null && poViewer.isDisplayable()) {
                poViewer.dispose();
                poViewer = null;

            }
            poViewer = new CustomJasperViewer(jasperPrint, onPrintedCallback);
            poViewer.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE); 
            poViewer.setVisible(true);
            poViewer.toFront();
            
            poViewer.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    poViewer = null;
                }

                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    onPrintedCallback.run(); 
                }
            });
            
        } catch (JRException e) {
            Logger.getLogger(getClass().getName()).log(Level.SEVERE, "Error generating report: " + e.getMessage(), e);
            poJSON.put("result", "error");
            poJSON.put("message", MiscUtil.getException(e));
        } catch (SQLException | GuanzonException ex) {
            Logger.getLogger(PurchaseOrderReceiving.class.getName()).log(Level.SEVERE, MiscUtil.getException(ex), ex);
            poJSON.put("result", "error");
            poJSON.put("message", MiscUtil.getException(ex));
        } catch (CloneNotSupportedException ex) {
            Logger.getLogger(PurchaseOrderReturn.class.getName()).log(Level.SEVERE, null, ex);
        }

        return poJSON;
    }

    public static class TransactionDetail {

        private Integer nRowNo;
        private String sOrderNo;
        private String sBarcode;
        private String sDescription;
        private String sMeasure;
        private double nUprice;
        private double nOrder;
        private double nTotal;

        public TransactionDetail(Integer rowNo, String orderNo, String barcode, String description,
                double uprice, double order, double total) {
            this.nRowNo = rowNo;
            this.sOrderNo = orderNo;
            this.sBarcode = barcode;
            this.sDescription = description;
            this.nUprice = uprice;
            this.nOrder = order;
            this.nTotal = total;
        }
        
        public TransactionDetail(Integer rowNo, String orderNo, String barcode, String description, String measure,
                double uprice, double order, double total) {
            this.nRowNo = rowNo;
            this.sOrderNo = orderNo;
            this.sBarcode = barcode;
            this.sDescription = description;
            this.sMeasure = measure;
            this.nUprice = uprice;
            this.nOrder = order;
            this.nTotal = total;
        }

        public Integer getnRowNo() {
            return nRowNo;
        }

        public String getsOrderNo() {
            return sOrderNo;
        }

        public String getsBarcode() {
            return sBarcode;
        }

        public String getsDescription() {
            return sDescription;
        }

        public double getnUprice() {
            return nUprice;
        }
        
        public String getsMeasure() {
            return sMeasure;
        }

        public double getnOrder() {
            return nOrder;
        }

        public double getnTotal() {
            return nTotal;
        }
    }

    private class CustomJasperViewer extends JasperViewer {

        private final Runnable onPrintedCallback;

        public CustomJasperViewer(JasperPrint jasperPrint, Runnable onPrintedCallback) {
            super(jasperPrint, false);
            this.onPrintedCallback = onPrintedCallback;
            customizePrintButton(jasperPrint);
        }

        private void customizePrintButton(JasperPrint jasperPrint) {
            poJSON = new JSONObject();
            try {
                JRViewer viewer = findJRViewer(this);
                if (viewer == null) {
                    return;
                }

                for (int i = 0; i < viewer.getComponentCount(); i++) {
                    if (viewer.getComponent(i) instanceof JRViewerToolbar) {
                        JRViewerToolbar toolbar = (JRViewerToolbar) viewer.getComponent(i);

                        for (int j = 0; j < toolbar.getComponentCount(); j++) {
                            if (toolbar.getComponent(j) instanceof JButton) {
                                JButton button = (JButton) toolbar.getComponent(j);

                                if (button.getToolTipText() != null) {
                                    if (button.getToolTipText().equals("Save")) {
                                        button.setEnabled(false);  // Disable instead of hiding
                                        button.setVisible(false);  // Hide it completely
                                    }
                                }

                                if ("Print".equals(button.getToolTipText())) {
                                    for (ActionListener al : button.getActionListeners()) {
                                        button.removeActionListener(al);
                                    }
                                    button.addActionListener(e -> {
                                        try {
                                            boolean isPrinted = JasperPrintManager.printReport(jasperPrint, true);
                                            if (isPrinted) {
                                                PrintTransaction(true);
                                            } else {
                                                Platform.runLater(() -> {
                                                    ShowMessageFX.Warning(null, "Computerized Accounting System", "Printing was canceled by the user.");
                                                    SwingUtilities.invokeLater(() -> CustomJasperViewer.this.toFront());

                                                });
                                            }
                                        } catch (JRException ex) {
                                            Platform.runLater(() -> {
                                                ShowMessageFX.Warning(null, "Computerized Accounting System", "Print Failed: " + ex.getMessage());
                                                SwingUtilities.invokeLater(() -> CustomJasperViewer.this.toFront());
                                            });
                                        } catch (SQLException | GuanzonException | CloneNotSupportedException ex) {
                                            Logger.getLogger(PurchaseOrder.class.getName()).log(Level.SEVERE, null, ex);
                                        }
                                    });
                                }
                            }
                        }
                        // Force UI refresh after hiding the button
                        toolbar.revalidate();
                        toolbar.repaint();
                    }
                }
            } catch (Exception e) {
            }
        }

        private void PrintTransaction(boolean fbIsPrinted)
                throws SQLException,
                CloneNotSupportedException,
                GuanzonException {
            poJSON = new JSONObject();
            if (fbIsPrinted) {
//                poJSON = OpenTransaction((String) poMaster.getValue("sTransNox"));
                poJSON = OpenTransaction(psTransactionNo);
                if ("error".equals((String) poJSON.get("result"))) {
                    Platform.runLater(() -> {
                        ShowMessageFX.Warning(null, "Print Purchase Order Return", "Printing of the transaction was aborted.\n" + (String) poJSON.get("message"));
                        SwingUtilities.invokeLater(() -> CustomJasperViewer.this.toFront());
                    });
                    fbIsPrinted = false;
                }
                
                if (PurchaseOrderReturnStatus.CONFIRMED.equals(Master().getTransactionStatus())
                        || PurchaseOrderReturnStatus.POSTED.equals(Master().getTransactionStatus())
                        || PurchaseOrderReturnStatus.PAID.equals(Master().getTransactionStatus())) {
                    pbIsPrint = true; //WI-0025 (D6): printing only sets the printed flag
                    poJSON = UpdateTransaction();
                    if ("error".equals((String) poJSON.get("result"))) {
                        Platform.runLater(() -> {
                            ShowMessageFX.Warning(null, "Print Purchase Order Return", "Printing of the transaction was aborted.\n" + (String) poJSON.get("message"));
                            SwingUtilities.invokeLater(() -> CustomJasperViewer.this.toFront());
                        });
                        fbIsPrinted = false;
                    }
                    
                    poMaster.setValue("dModified", poGRider.getServerDate());
                    poMaster.setValue("sModified", poGRider.getUserID());
                    poMaster.setValue("cPrintxxx", Logical.YES);
                    pbIsPrint = fbIsPrinted;
                    poJSON = SaveTransaction();
                    if ("error".equals((String) poJSON.get("result"))) {
                        Platform.runLater(() -> {
                            ShowMessageFX.Warning(null, "Print Purchase Order Return", "Printing of the transaction was aborted.\n" + (String) poJSON.get("message"));
                            SwingUtilities.invokeLater(() -> CustomJasperViewer.this.toFront());
                        });
                        fbIsPrinted = false;
                    }

                    pbIsPrint = false;
                }
            }

            if (fbIsPrinted) {
                Platform.runLater(() -> {
                    ShowMessageFX.Information(null, "Print Purchase Order Return", "Transaction printed successfully.");
                });
            }

            if (onPrintedCallback != null) {
                poViewer = null;
                this.dispose();
//                onPrintedCallback.run();  // <- triggers controller method!
            }
            SwingUtilities.invokeLater(() -> CustomJasperViewer.this.toFront());
        }

        private JRViewer findJRViewer(Component parent) {
            if (parent instanceof JRViewer) {
                return (JRViewer) parent;
            }
            if (parent instanceof Container) {
                Component[] components = ((Container) parent).getComponents();
                for (Component component : components) {
                    JRViewer viewer = findJRViewer(component);
                    if (viewer != null) {
                        return viewer;
                    }
                }
            }
            return null;
        }
    }
    
    public void ShowStatusHistory() throws SQLException, GuanzonException, Exception{
        CachedRowSet crs = getStatusHistory();
        
        crs.beforeFirst();
        
        while(crs.next()){
            switch (crs.getString("cRefrStat")){
                case "":
                    crs.updateString("cRefrStat", "-");
                    break;
                case PurchaseOrderReturnStatus.OPEN:
                    crs.updateString("cRefrStat", "OPEN");
                    break;
                case PurchaseOrderReturnStatus.CONFIRMED:
                    crs.updateString("cRefrStat", "CONFIRMED");
                    break;
                case PurchaseOrderReturnStatus.POSTED:
                    crs.updateString("cRefrStat", "POSTED");
                    break;
                case PurchaseOrderReturnStatus.CANCELLED:
                    crs.updateString("cRefrStat", "CANCELLED");
                    break;
                case PurchaseOrderReturnStatus.VOID:
                    crs.updateString("cRefrStat", "VOID");
                    break;
                case PurchaseOrderReturnStatus.PAID:
                    crs.updateString("cRefrStat", "PAID");
                    break;
                case PurchaseOrderReturnStatus.RETURNED:
                    crs.updateString("cRefrStat", "RETURNED");
                    break;
                default:
                    char ch = crs.getString("cRefrStat").charAt(0);
                    String stat = String.valueOf((int) ch - 64);
                    
                    switch (stat){
                        case PurchaseOrderReturnStatus.OPEN:
                            crs.updateString("cRefrStat", "OPEN");
                            break;
                        case PurchaseOrderReturnStatus.CONFIRMED:
                            crs.updateString("cRefrStat", "CONFIRMED");
                            break;
                        case PurchaseOrderReturnStatus.POSTED:
                            crs.updateString("cRefrStat", "POSTED");
                            break;
                        case PurchaseOrderReturnStatus.CANCELLED:
                            crs.updateString("cRefrStat", "CANCELLED");
                            break;
                        case PurchaseOrderReturnStatus.VOID:
                            crs.updateString("cRefrStat", "VOID");
                            break;
                        case PurchaseOrderReturnStatus.PAID:
                            crs.updateString("cRefrStat", "PAID");
                            break;
                        case PurchaseOrderReturnStatus.RETURNED:
                            crs.updateString("cRefrStat", "RETURNED");
                            break;
                    }
            }
            crs.updateRow(); 
        }
        
        JSONObject loJSON  = getEntryBy();
        String entryBy = "";
        String entryDate = "";
        
        if ("success".equals((String) loJSON.get("result"))){
            entryBy = (String) loJSON.get("sCompnyNm");
            entryDate = (String) loJSON.get("sEntryDte");
        }
        
        showStatusHistoryUI("Purchase Order Return", (String) poMaster.getValue("sTransNox"), entryBy, entryDate, crs);
    }
    
    public JSONObject getEntryBy() throws SQLException, GuanzonException {
        poJSON = new JSONObject();
        String lsEntry = "";
        String lsEntryDate = "";
        String lsSQL =  " SELECT b.sModified, b.dModified " 
                        + " FROM PO_Return_Master a "
                        + " LEFT JOIN xxxAuditLogMaster b ON b.sSourceNo = a.sTransNox AND b.sEventNme LIKE 'ADD%NEW' AND b.sRemarksx = " + SQLUtil.toSQL(Master().getTable());
        lsSQL = MiscUtil.addCondition(lsSQL, " a.sTransNox =  " + SQLUtil.toSQL(Master().getTransactionNo())) ;
        lsSQL = lsSQL + " ORDER BY b.dModified DESC ";
        ResultSet loRS = poGRider.executeQuery(lsSQL);
        try {
          if (MiscUtil.RecordCount(loRS) > 0L) {
            if (loRS.next()) {
                if(loRS.getString("sModified") != null && !"".equals(loRS.getString("sModified"))){
                    if(loRS.getString("sModified").length() > 10){
                        lsEntry = getSysUser(poGRider.Decrypt(loRS.getString("sModified"))); 
                    } else {
                        lsEntry = getSysUser(loRS.getString("sModified")); 
                    }
                    // Get the LocalDateTime from your result set
                    LocalDateTime dModified = loRS.getObject("dModified", LocalDateTime.class);
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss");
                    lsEntryDate =  dModified.format(formatter);
                }
            } 
          }
          MiscUtil.close(loRS);
        } catch (SQLException e) {
          poJSON.put("result", "error");
          poJSON.put("message", e.getMessage());
          return poJSON;
        } 
        
        poJSON.put("result", "success");
        poJSON.put("sCompnyNm", lsEntry);
        poJSON.put("sEntryDte", lsEntryDate);
        return poJSON;
    }
    
    public String getSysUser(String fsId) throws SQLException, GuanzonException {
        String lsEntry = "";
        String lsSQL =   " SELECT b.sCompnyNm from xxxSysUser a " 
                       + " LEFT JOIN Client_Master b ON b.sClientID = a.sEmployNo ";
        lsSQL = MiscUtil.addCondition(lsSQL, " a.sUserIDxx =  " + SQLUtil.toSQL(fsId)) ;
        ResultSet loRS = poGRider.executeQuery(lsSQL);
        try {
          if (MiscUtil.RecordCount(loRS) > 0L) {
            if (loRS.next()) {
                lsEntry = loRS.getString("sCompnyNm");
            } 
          }
          MiscUtil.close(loRS);
        } catch (SQLException e) {
          poJSON.put("result", "error");
          poJSON.put("message", e.getMessage());
        } 
        return lsEntry;
    }
    
}
