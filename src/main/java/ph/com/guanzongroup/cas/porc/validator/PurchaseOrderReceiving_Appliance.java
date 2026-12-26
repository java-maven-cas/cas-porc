package ph.com.guanzongroup.cas.porc.validator;

/**
 * Appliances receiving rules (industry 11; WI-0021, RC-ISS-03 decided 2026-12-14):
 * the serialized rules the draft gives APL. A direct receiving needs a reason in
 * Remarks (RC-ISS-09, from the MC rules); serials are held until Confirm (in the
 * controller). No unit type or registration. Self-confirmation follows the draft
 * (RC-ISS-05 limits it for MC, MP and Vehicle only).
 */
public class PurchaseOrderReceiving_Appliance extends PurchaseOrderReceiving_MC {
}