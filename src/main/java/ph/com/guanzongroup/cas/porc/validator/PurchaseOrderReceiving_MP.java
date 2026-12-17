package ph.com.guanzongroup.cas.porc.validator;

/**
 * Mobile phone receiving rules (WI-0021, owner decisions of 2026-12-14). They are
 * the MC rules today (RC-ISS-09: a direct receiving needs a reason in Remarks), so
 * MP shares them; MP has no registration data (RC-BR-023 is MC and Vehicle only).
 * Kept as its own class so MP-only rules have a place.
 */
public class PurchaseOrderReceiving_MP extends PurchaseOrderReceiving_MC {
}
