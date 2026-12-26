package ph.com.guanzongroup.cas.porc.validator;

import ph.com.guanzongroup.appdriver.iface.GValidator;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReturnStatus;

/**
 *
 * @author Arsiela 04-28-2025
 */
public class PurchaseOrderReturnValidatorFactory {
    public static GValidator make(String industryId){
        //WI-0025 (F8): no industry falls back to the General rules instead of an NPE
        if (industryId == null) {
            return new PurchaseOrderReturn_General();
        }
        switch (industryId) {
            case PurchaseOrderReturnStatus.Industry.MOBILEPHONE: //Mobile Phone
                return new PurchaseOrderReturnValidator();
            case PurchaseOrderReturnStatus.Industry.MOTORCYCLE: //Motorcycle
                return new PurchaseOrderReturnValidator();
            case PurchaseOrderReturnStatus.Industry.CAR: //Vehicle
            case PurchaseOrderReturnStatus.Industry.CAR_Nissan: //Vehicle
            case PurchaseOrderReturnStatus.Industry.CAR_Any: //Vehicle
                return new PurchaseOrderReturnValidator();
            case PurchaseOrderReturnStatus.Industry.HOSPITALITY: //Hospitality
                return new PurchaseOrderReturnValidator();
            case PurchaseOrderReturnStatus.Industry.LPFOOD: //Los Pedritos
                return new PurchaseOrderReturnValidator();
            case PurchaseOrderReturnStatus.Industry.APPLIANCES: //Appliances
                return new PurchaseOrderReturnValidator();
            default:
                return new PurchaseOrderReturn_General();
        }
    }
    
}
