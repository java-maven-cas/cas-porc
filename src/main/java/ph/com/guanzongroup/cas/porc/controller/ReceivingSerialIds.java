package ph.com.guanzongroup.cas.porc.controller;

/**
 * Serial IDs for serials held on an Open receiving (WI-0021 RC-ISS-02/04).
 * They follow the Inv_Serial ID format (branch + 2-digit year + sequence) and
 * continue after the highest ID in Inv_Serial and PO_Receiving_Serial, so a
 * held ID does not point at another unit's serial. On Confirm the Inv_Serial
 * row gets its own ID and the receiving row is re-keyed to it.
 */
public final class ReceivingSerialIds {

    private ReceivingSerialIds() {
    }

    /** The ID after fsLastId (or the first one), padded to fnWidth characters. */
    public static String next(String fsPrefix, String fsLastId, int fnWidth) {
        if (fsPrefix == null || fsPrefix.isEmpty() || fnWidth <= fsPrefix.length()) {
            throw new IllegalArgumentException("Invalid serial ID prefix or width.");
        }
        long lnLast = 0;
        if (fsLastId != null && fsLastId.startsWith(fsPrefix) && fsLastId.length() > fsPrefix.length()) {
            lnLast = Long.parseLong(fsLastId.substring(fsPrefix.length()).trim());
        }
        String lsSequence = String.valueOf(lnLast + 1);
        int lnDigits = fnWidth - fsPrefix.length();
        if (lsSequence.length() > lnDigits) {
            throw new IllegalStateException("Serial ID sequence is full for prefix " + fsPrefix + ".");
        }
        StringBuilder loID = new StringBuilder(fsPrefix);
        for (int lnCtr = lsSequence.length(); lnCtr < lnDigits; lnCtr++) {
            loID.append('0');
        }
        return loID.append(lsSequence).toString();
    }

    /** The higher of two IDs of the same prefix (either may be null). */
    public static String higher(String fsFirst, String fsSecond) {
        if (fsFirst == null || fsFirst.isEmpty()) {
            return fsSecond;
        }
        if (fsSecond == null || fsSecond.isEmpty()) {
            return fsFirst;
        }
        return fsFirst.compareTo(fsSecond) >= 0 ? fsFirst : fsSecond;
    }
}
