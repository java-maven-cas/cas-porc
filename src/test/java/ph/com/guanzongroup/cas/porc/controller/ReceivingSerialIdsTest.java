package ph.com.guanzongroup.cas.porc.controller;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** WI-0021 RC-ISS-02/04: IDs for serials held on an Open receiving. */
public class ReceivingSerialIdsTest {

    @Test
    public void firstIdOfThePrefix() {
        assertEquals("M00126000001", ReceivingSerialIds.next("M00126", "", 12));
        assertEquals("M00126000001", ReceivingSerialIds.next("M00126", null, 12));
    }

    @Test
    public void continuesAfterTheLastId() {
        assertEquals("M00126000124", ReceivingSerialIds.next("M00126", "M00126000123", 12));
    }

    @Test
    public void lastIdOfAnotherPrefixStartsOver() {
        assertEquals("M00126000001", ReceivingSerialIds.next("M00126", "M00125999999", 12));
    }

    @Test(expected = IllegalStateException.class)
    public void fullSequenceIsAnError() {
        ReceivingSerialIds.next("M00126", "M00126999999", 12);
    }

    @Test
    public void higherOfInvSerialAndReceivingSerial() {
        assertEquals("M00126000009", ReceivingSerialIds.higher("M00126000009", "M00126000002"));
        assertEquals("M00126000009", ReceivingSerialIds.higher(null, "M00126000009"));
        assertEquals("M00126000009", ReceivingSerialIds.higher("M00126000009", ""));
    }
}
