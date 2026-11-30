/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ph.com.guanzongroup.cas.porc.validator;

import ph.com.guanzongroup.cas.porc.model.Model_POR_Master;
import ph.com.guanzongroup.cas.porc.model.Model_POReturn_Master;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReturnStatus;
import org.json.simple.JSONObject;


/**
 *
 * @author Administrator
 */
public class StatusChangeValidator {
    public static JSONObject validatePORcvdStatChange(Model_POR_Master foMaster, String fsTranStat){
        Model_POR_Master poMaster = foMaster;
        String psTranStat = fsTranStat;
        String lsCurrStat = poMaster.getTransactionStatus();
        JSONObject poJson = new JSONObject();

        lsCurrStat = lsCurrStat.toUpperCase();
        if("ABCDEFGHIJ".contains(lsCurrStat)){
            lsCurrStat = String.valueOf(lsCurrStat.getBytes()[0] - 64);
        }
        
        switch (psTranStat){
            case PurchaseOrderReceivingStatus.CONFIRMED:
                if(psTranStat.equalsIgnoreCase(lsCurrStat)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction was already confirmed.");
                    return poJson;
                }
                else if(!lsCurrStat.equalsIgnoreCase(PurchaseOrderReceivingStatus.OPEN)
                        && !lsCurrStat.equalsIgnoreCase(PurchaseOrderReceivingStatus.RETURNED)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction confirmation failed! Please check transaction status.");
                    return poJson;
                }
                break;
            case PurchaseOrderReceivingStatus.CONFIRMED_I: //Added by arsiela 06-25-2026
                if(psTranStat.equalsIgnoreCase(lsCurrStat)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction was already confirmed.");
                    return poJson;
                }
                //Allow CONFIRMED_I to the the only transaction status to be CONFIRMED
                else if(!lsCurrStat.equalsIgnoreCase(PurchaseOrderReceivingStatus.CONFIRMED)
                    && !lsCurrStat.equalsIgnoreCase(PurchaseOrderReceivingStatus.RETURNED_I)){ 
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction confirmation failed! Please check transaction status.");
                    return poJson;
                }
                break;
            case PurchaseOrderReceivingStatus.VERIFIED: //Added by arsiela 06-25-2026
                if(psTranStat.equalsIgnoreCase(lsCurrStat)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction was already verified.");
                    return poJson;
                }
                //Allow VERIFIED to the the only transaction status to be CONFIRMED_I
                else if(!lsCurrStat.equalsIgnoreCase(PurchaseOrderReceivingStatus.CONFIRMED_I)){  
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction verification failed! Please check transaction status.");
                    return poJson;
                }
                break;
            case PurchaseOrderReceivingStatus.RETURNED_I: //Added by arsiela 06-25-2026
                if(psTranStat.equalsIgnoreCase(lsCurrStat)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction was already returned.");
                    return poJson;
                }
                //Allow RETURNED_I to the the only transaction status to be VERIFIED
                else if(!lsCurrStat.equalsIgnoreCase(PurchaseOrderReceivingStatus.VERIFIED)){  
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction return failed! Please check transaction status.");
                    return poJson;
                }
                break;
            case PurchaseOrderReceivingStatus.POSTED:
                if(psTranStat.equalsIgnoreCase(lsCurrStat)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction was already posted.");
                    return poJson;
                }
                //Allow confirmed to the the only transaction status to be posted
                else if(!lsCurrStat.equalsIgnoreCase(PurchaseOrderReceivingStatus.VERIFIED)){ //changed from CONFIRMED into VERIFIED //Updated by arsiela 06-25-2026
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction posting failed! Please check transaction status.");
                    return poJson;
                }
                break;
            case PurchaseOrderReceivingStatus.PAID:
                if(psTranStat.equalsIgnoreCase(lsCurrStat)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction was already tagged PAID.");
                    return poJson;
                }
                //Allow posted to the the only transaction status to be paid
                else if(!lsCurrStat.equalsIgnoreCase(PurchaseOrderReceivingStatus.POSTED)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction tagging to PAID failed! Please check transaction status.");
                    return poJson;
                }
                break;
            case PurchaseOrderReceivingStatus.CANCELLED:
                if(psTranStat.equalsIgnoreCase(lsCurrStat)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction was already CANCELLED.");
                    return poJson;
                }
                //Allow confirmed to the the only transaction status to be cancelled
                else if(!lsCurrStat.equalsIgnoreCase(PurchaseOrderReceivingStatus.CONFIRMED)
                        && !lsCurrStat.equalsIgnoreCase(PurchaseOrderReceivingStatus.RETURNED)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction CANCELLATION failed! Please check transaction status.");
                    return poJson;
                }
                break;
            case PurchaseOrderReceivingStatus.VOID:
                if(psTranStat.equalsIgnoreCase(lsCurrStat)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction was already tagged VOID.");
                    return poJson;
                }
                //Allow open to the the only transaction status to be cancelled
                else if(!lsCurrStat.equalsIgnoreCase(PurchaseOrderReceivingStatus.OPEN)
                        && !lsCurrStat.equalsIgnoreCase(PurchaseOrderReceivingStatus.RETURNED)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction tagging to VOID failed! Please check transaction status.");
                    return poJson;
                }
                break;
        }

        poJson.put("result", "success");
        return poJson;
    }
    
    public static JSONObject validatePOReturnStatChange(Model_POReturn_Master foMaster, String fsTranStat){
        Model_POReturn_Master poMaster = foMaster;
        String psTranStat = fsTranStat;
        String lsCurrStat = poMaster.getTransactionStatus();
        JSONObject poJson = new JSONObject();

        lsCurrStat = lsCurrStat.toUpperCase();
        if("ABCDEFGHIJ".contains(lsCurrStat)){
            lsCurrStat = String.valueOf(lsCurrStat.getBytes()[0] - 64);
        }

        switch (psTranStat){
            case PurchaseOrderReturnStatus.CONFIRMED:
                if(psTranStat.equalsIgnoreCase(lsCurrStat)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction was already confirmed.");
                    return poJson;
                }
                else if(!lsCurrStat.equalsIgnoreCase(PurchaseOrderReturnStatus.OPEN)
                        && !lsCurrStat.equalsIgnoreCase(PurchaseOrderReturnStatus.RETURNED)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction confirmation failed! Please check transaction status.");
                    return poJson;
                }
                break;
            case PurchaseOrderReturnStatus.POSTED:
                if(psTranStat.equalsIgnoreCase(lsCurrStat)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction was already posted.");
                    return poJson;
                }
                //Allow confirmed to the the only transaction status to be posted
                else if(!lsCurrStat.equalsIgnoreCase(PurchaseOrderReturnStatus.CONFIRMED)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction posting failed! Please check transaction status.");
                    return poJson;
                }
                break;
            case PurchaseOrderReturnStatus.PAID:
                if(psTranStat.equalsIgnoreCase(lsCurrStat)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction was already tagged PAID.");
                    return poJson;
                }
                //Allow posted to the the only transaction status to be paid
                else if(!lsCurrStat.equalsIgnoreCase(PurchaseOrderReturnStatus.POSTED)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction tagging to PAID failed! Please check transaction status.");
                    return poJson;
                }
                break;
            case PurchaseOrderReturnStatus.CANCELLED:
                if(psTranStat.equalsIgnoreCase(lsCurrStat)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction was already CANCELLED.");
                    return poJson;
                }
                //Allow confirmed to the the only transaction status to be cancelled
                else if(!lsCurrStat.equalsIgnoreCase(PurchaseOrderReturnStatus.CONFIRMED)
                        && !lsCurrStat.equalsIgnoreCase(PurchaseOrderReturnStatus.RETURNED)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction CANCELLATION failed! Please check transaction status.");
                    return poJson;
                }
                break;
            case PurchaseOrderReturnStatus.VOID:
                if(psTranStat.equalsIgnoreCase(lsCurrStat)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction was already tagged VOID.");
                    return poJson;
                }
                //Allow open to the the only transaction status to be cancelled
                else if(!lsCurrStat.equalsIgnoreCase(PurchaseOrderReturnStatus.OPEN)
                        && !lsCurrStat.equalsIgnoreCase(PurchaseOrderReturnStatus.RETURNED)){
                    poJson.put("result", "error");
                    poJson.put("message", "Transaction tagging to VOID failed! Please check transaction status.");
                    return poJson;
                }
                break;
        }

        poJson.put("result", "success");
        return poJson;
    }

}

