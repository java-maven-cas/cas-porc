-- WI-0021 step 01: holding columns on PO_Receiving_Serial
-- Decision: RC-ISS-02 / RC-ISS-04, owner (Michael Cuison, Lead Developer), 2026-12-14, in chat.
-- Purpose : while a receiving is Open, its serial data stays on the receiving.
--           Inv_Serial, Inv_Serial_Registration and Inv_Serial_Ledger rows are
--           written on Confirm (or approval), not on Save.
-- Status  : RUN on the test DB (gcasys_dbf) 2026-12-14. NOT run on production.
--           Production needs its own approval and goes in the deploy list.
-- Types   : copied from the target columns in the test DB (2026-12-14):
--           Inv_Serial.sSerial01/02 varchar(64), sWHouseID varchar(4),
--           cUnitType/cConditnx char(1); Inv_Serial_Registration.sPNPClrNo /
--           sCSRValNo varchar(50), sCStckrNo varchar(10), sPlateNoP varchar(8).
-- Not held: warehouse section. Inv_Serial has no section column; that is
--           still an open issue in "PO Receiving - Final Rules.xlsx".
-- sSerialID stays in the primary key: the Inv_Serial ID is assigned on Save
--           and the Inv_Serial row with that ID is inserted on Confirm.
-- After running: the PO_Receiving_Serial metadata XML on every client PC
--           (sys.default.path.metadata) must list the new columns.
-- Additive only: no column is dropped or changed; existing rows get NULLs.

ALTER TABLE PO_Receiving_Serial
    ADD COLUMN sSerial01 VARCHAR(64) NULL AFTER sSerialID,
    ADD COLUMN sSerial02 VARCHAR(64) NULL AFTER sSerial01,
    ADD COLUMN sWHouseID VARCHAR(4)  NULL AFTER sLocatnID,
    ADD COLUMN cUnitType CHAR(1)     NULL AFTER sWHouseID,
    ADD COLUMN cConditnx CHAR(1)     NULL AFTER cUnitType,
    ADD COLUMN sPNPClrNo VARCHAR(50) NULL AFTER cConditnx,
    ADD COLUMN sCSRValNo VARCHAR(50) NULL AFTER sPNPClrNo,
    ADD COLUMN sCStckrNo VARCHAR(10) NULL AFTER sCSRValNo,
    ADD COLUMN sPlateNoP VARCHAR(8)  NULL AFTER sCStckrNo;

-- Backfill: receivings still Open (cTranStat = '0') already wrote Inv_Serial on
-- Save under the old flow. Copy those values into the holding columns so the
-- new Confirm step has them. Rows of other statuses are left NULL.
UPDATE PO_Receiving_Serial s
    JOIN PO_Receiving_Master m ON m.sTransNox = s.sTransNox
    JOIN Inv_Serial i ON i.sSerialID = s.sSerialID
    LEFT JOIN Inv_Serial_Registration r ON r.sSerialID = s.sSerialID
SET s.sSerial01 = i.sSerial01,
    s.sSerial02 = i.sSerial02,
    s.sWHouseID = i.sWHouseID,
    s.cUnitType = i.cUnitType,
    s.cConditnx = i.cConditnx,
    s.sPNPClrNo = r.sPNPClrNo,
    s.sCSRValNo = r.sCSRValNo,
    s.sCStckrNo = r.sCStckrNo,
    s.sPlateNoP = r.sPlateNoP
WHERE m.cTranStat = '0';

-- Check after running (expect the 9 new columns, all NULL-able):
-- SHOW COLUMNS FROM PO_Receiving_Serial;

-- Backout (only if nothing has been saved into the new columns yet):
-- ALTER TABLE PO_Receiving_Serial
--     DROP COLUMN sSerial01, DROP COLUMN sSerial02, DROP COLUMN sWHouseID,
--     DROP COLUMN cUnitType, DROP COLUMN cConditnx, DROP COLUMN sPNPClrNo,
--     DROP COLUMN sCSRValNo, DROP COLUMN sCStckrNo, DROP COLUMN sPlateNoP;
