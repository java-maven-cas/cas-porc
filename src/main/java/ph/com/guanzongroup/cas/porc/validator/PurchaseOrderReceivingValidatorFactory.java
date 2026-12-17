package ph.com.guanzongroup.cas.porc.validator;

import ph.com.guanzongroup.appdriver.iface.GValidator;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;

/**
 *
 * @author Arsiela 03-12-2025
 * 
 *  01 MC
    02 MP
    03 CAR
    04 Monarch
    05 Auto Group - Nissan (need to ask ito later. sa existing system, ginagamit siya for payrol)
    06 Auto Group - Any (need to ask ito later. sa existing system, ginagamit siya for payrol)
    07 Guanzon Service office - (need to ask ito later. sa existing system, ginagamit siya for payrol)
    08 Main Office (gamit ng finance sa CAS)
    09 General (PSD & engineering)
    10 Engineering (ask ito kung para saan)
    11 Appliances
    12 Pedritos
 */
public class PurchaseOrderReceivingValidatorFactory {
    public static GValidator make(String industryId){
        switch (industryId) {
            case PurchaseOrderReceivingStatus.Industry.MOBILEPHONE: //Mobile Phone (WI-0021 MP rules)
                return new PurchaseOrderReceiving_MP();
            case PurchaseOrderReceivingStatus.Industry.MOTORCYCLE: //Motorcycle (WI-0021 MC rules)
                return new PurchaseOrderReceiving_MC();
            case PurchaseOrderReceivingStatus.Industry.CAR: //Vehicle
            case PurchaseOrderReceivingStatus.Industry.CAR_Nissan: //Vehicle
            case PurchaseOrderReceivingStatus.Industry.CAR_Any: //Vehicle (WI-0021 Vehicle rules)
                return new PurchaseOrderReceiving_Vehicle();
            case PurchaseOrderReceivingStatus.Industry.HOSPITALITY: //Hospitality
                return new PurchaseOrderReceivingValidator();
            case PurchaseOrderReceivingStatus.Industry.LPFOOD: //Los Pedritos
                return new PurchaseOrderReceivingValidator();
            case PurchaseOrderReceivingStatus.Industry.APPLIANCES: //Appliances (WI-0021 RC-ISS-03)
                return new PurchaseOrderReceiving_Appliance();
            default:
                return new PurchaseOrderReceiving_General();
        }
    }
    
}
