package ph.com.guanzongroup.cas.porc.validator;

/**
 * Vehicle receiving rules (Honda 02, Nissan 05, Auto-Any 06; WI-0021, owner
 * decisions of 2026-12-14). They are the MC rules today (RC-ISS-09: a direct
 * receiving needs a reason in Remarks); a vehicle also needs a CS or Plate No,
 * which the receiving already checks. Kept as its own class so Vehicle-only
 * rules have a place.
 */
public class PurchaseOrderReceiving_Vehicle extends PurchaseOrderReceiving_MC {
}