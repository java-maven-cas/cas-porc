package ph.com.guanzongroup.cas.porc.validator;

import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.json.simple.JSONObject;
import ph.com.guanzongroup.appdriver.constant.UserRight;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReceivingStatus;
import ph.com.guanzongroup.cas.porc.status.PurchaseOrderReturnStatus;

/**
 * PO Return rules that need no database (WI-0025, owner decisions D1-D13 of
 * 2026-12-23 in docs/requirements/WI-0025-po-return-rules.md).
 */
public final class PurchaseOrderReturnRules {

    /** D2: only a confirmed receiving can be returned (not posted, paid or returned). */
    public static final String RECEIVING_STATUS = PurchaseOrderReceivingStatus.CONFIRMED;

    /** D3: returns that already took the quantity out of a receiving. */
    public static final List<String> COUNTED_STATUSES = Collections.unmodifiableList(Arrays.asList(
            PurchaseOrderReturnStatus.CONFIRMED, PurchaseOrderReturnStatus.PAID, PurchaseOrderReturnStatus.POSTED));

    /** D3: a serial on one of these returns cannot go on another one. */
    public static final List<String> SERIAL_HOLD_STATUSES = Collections.unmodifiableList(Arrays.asList(
            PurchaseOrderReturnStatus.OPEN, PurchaseOrderReturnStatus.CONFIRMED));

    /** Inv_Serial.cLocation of a unit still in stock: 0 Warehouse, 1 Branch (PR-BR-012). */
    public static final List<String> IN_STOCK_LOCATIONS = Collections.unmodifiableList(Arrays.asList("0", "1"));

    /** Inv_Serial.cLocation 2 Supplier: where a confirmed return puts the serial (PR-BR-022). */
    public static final String AT_SUPPLIER = "2";

    public static final String CONFIRMED_LOCKED = "A confirmed return can no longer be changed.";
    public static final String NEED_REASON = "Please enter the reason for the cancellation.";
    public static final String IN_PROCESS = "This return is already being processed by Finance and can no longer be cancelled.";
    public static final String RETURN_NOT_USED = "Sending a PO return back to the encoder is not used. Void an open return or cancel a confirmed one.";
    public static final String NOT_APPROVER = "User is not an authorized approving officer.";

    private static final DecimalFormat QTY = new DecimalFormat("#,##0.##");

    private PurchaseOrderReturnRules() {
    }

    /** Statuses as an SQL list, e.g. '1', '2', '6'. The codes are fixed one-character constants. */
    public static String sqlList(List<String> faStatuses) {
        StringBuilder loSQL = new StringBuilder();
        for (String lsStatus : faStatuses) {
            if (loSQL.length() > 0) {
                loSQL.append(", ");
            }
            loSQL.append('\'').append(lsStatus).append('\'');
        }
        return loSQL.toString();
    }

    /**
     * D6: only an open return is edited by Purchasing. Finance still edits a
     * confirmed return on the posting screen, and printing only sets the
     * printed flag (both as before).
     */
    public static JSONObject checkUpdate(String fsStatus, boolean fbFinance, boolean fbPrinting) {
        String lsStatus = fsStatus == null ? "" : fsStatus;
        if (PurchaseOrderReturnStatus.OPEN.equals(lsStatus) || fbPrinting) {
            return ok();
        }
        switch (lsStatus) {
            case PurchaseOrderReturnStatus.CONFIRMED:
                return fbFinance ? ok() : error(CONFIRMED_LOCKED);
            case PurchaseOrderReturnStatus.POSTED:
                return error("A posted return is locked and can no longer be changed.");
            case PurchaseOrderReturnStatus.PAID:
                return error("A paid return is locked and can no longer be changed.");
            case PurchaseOrderReturnStatus.CANCELLED:
                return error("Transaction was already cancelled.");
            case PurchaseOrderReturnStatus.VOID:
                return error("Transaction was already voided.");
            default:
                return error("A return with status " + lsStatus + " can no longer be changed.");
        }
    }

    /** D5, PR-BR-028, PR-BR-029: a reason is needed and Finance must not have picked it up. */
    public static JSONObject checkCancel(String fsReason, boolean fbProcessed) {
        if (fsReason == null || fsReason.trim().isEmpty()) {
            return error(NEED_REASON);
        }
        if (fbProcessed) {
            return error(IN_PROCESS);
        }
        return ok();
    }

    /** D5: supervisor level or higher confirms and cancels. */
    public static boolean isApprover(int fnUserLevel) {
        return fnUserLevel > UserRight.ENCODER;
    }

    /**
     * PR-BR-010, D3: the quantity must be above zero and within what the
     * receiving still has (received less other confirmed, paid or posted
     * returns). Returns the problem, or null when the line is fine.
     */
    public static String lineProblem(String fsItem, String fsReceivingNo, double fnQuantity,
            double fnReceived, double fnReturnedBefore) {
        if (fnQuantity <= 0) {
            return "The quantity of " + fsItem + " to return must be more than zero.";
        }
        double lnReturnable = fnReceived - fnReturnedBefore;
        if (fnQuantity > lnReturnable + 0.00001) {
            return "The quantity of " + fsItem + " to return (" + QTY.format(fnQuantity)
                    + ") is more than what can still be returned from receiving " + fsReceivingNo
                    + " (" + QTY.format(Math.max(lnReturnable, 0)) + ": received " + QTY.format(fnReceived)
                    + ", returned before " + QTY.format(fnReturnedBefore) + ").";
        }
        return null;
    }

    /** F3, PR-BR-023: stock on hand at the branch must cover the quantity. Null when it does. */
    public static String stockProblem(String fsItem, String fsBranch, double fnNeeded, double fnOnHand) {
        if (fnNeeded <= fnOnHand + 0.00001) {
            return null;
        }
        return "Only " + QTY.format(Math.max(fnOnHand, 0)) + " of " + fsItem + " is on hand at branch " + fsBranch
                + "; " + QTY.format(fnNeeded) + " cannot be returned.";
    }

    /** D7: a cancelled return needs every serial still at the supplier. */
    public static String notAtSupplier(String fsItem, String fsLocation) {
        return fsItem + " is no longer at the supplier (location " + (fsLocation == null ? "unknown" : fsLocation)
                + "), so the return cannot be cancelled.";
    }

    /** PR-BR-040: what an attachment change needs. */
    public static final String ATTACH_REMOVE = "Attachments can be removed or retyped only while an open return is being edited.";
    public static final String ATTACH_ADD = "Attachments can be added while an open return is being edited, or to a confirmed return that Finance has not yet processed.";

    /**
     * PR-BR-040: files are added, removed and retyped while a new or open
     * return is being edited; a confirmed return not yet processed by Finance
     * takes new files (saved at once) outside editing; nothing else changes.
     */
    public static JSONObject checkAttachment(boolean fbNew, boolean fbEditing, String fsStatus, boolean fbProcessed, boolean fbRemove) {
        if (fbNew || (fbEditing && PurchaseOrderReturnStatus.OPEN.equals(fsStatus))) {
            return ok();
        }
        if (fbRemove) {
            return error(ATTACH_REMOVE);
        }
        if (!fbEditing && PurchaseOrderReturnStatus.CONFIRMED.equals(fsStatus) && !fbProcessed) {
            return ok();
        }
        return error(ATTACH_ADD);
    }

    /** PR-BR-019: every problem in one message. */
    public static JSONObject problems(String fsHeading, List<String> faProblems) {
        if (faProblems == null || faProblems.isEmpty()) {
            return ok();
        }
        StringBuilder loMessage = new StringBuilder(fsHeading);
        for (String lsProblem : faProblems) {
            loMessage.append("\n- ").append(lsProblem);
        }
        return error(loMessage.toString());
    }

    public static JSONObject ok() {
        JSONObject loJSON = new JSONObject();
        loJSON.put("result", "success");
        return loJSON;
    }

    public static JSONObject error(String fsMessage) {
        JSONObject loJSON = new JSONObject();
        loJSON.put("result", "error");
        loJSON.put("message", fsMessage);
        return loJSON;
    }
}
