-- WI-0025 step 01: Others > Reports > PO Return (the PO return reports)
-- Request : owner (Michael Cuison, Lead Developer), 2026-12-23, in chat
--           ("Start slice 4"; rules file section 8, PR-FR-025:
--           "New report menu under Others > Reports").
-- Purpose : a new menu item 2500000304 "PO Return" in the Reports group
--           (2500000211) of the Others module, placed for the same industry /
--           category pairs as the PO Cancellation report (menu 2500000303,
--           cas-po WI-0024-01-report-menu.sql): its rows are copied with the
--           new screen's form and object names. cas-app opens the screen by
--           the object name
--           ph.com.guanzongroup.integsys.views.PurchaseOrderReturnReportController
--           (cas-porc ReceivingScreens). The form name is for integsys only;
--           integsys has no such screen.
-- Needs   : cas-po WI-0024-01-report-menu.sql run first.
-- Status  : RUN on the test DB (gcasys_dbf) 2026-12-23 (owner: "Yes, run it"):
--           before 0 / 0 / 17, after 1 menu row, 17 placement rows.
--           NOT run on staging or production.
-- Additive only: inserts new rows; fails on a duplicate key instead of overwriting.

-- Check before running (expect 0, 0 and 17 on the test DB):
-- SELECT COUNT(*) FROM xxxSysMenu WHERE sMenuCDxx = '2500000304';
-- SELECT COUNT(*) FROM xxxSysMenuOthers WHERE sMenuCDxx = '2500000304';
-- SELECT COUNT(*) FROM xxxSysMenuOthers WHERE sMenuCDxx = '2500000303' AND cRecdStat = '1';

INSERT INTO xxxSysMenu
    (sMenuCDxx, sProdctID, sSysMdlCD, nMnuOrder, sMenuName, sMenuDesc, sRemarksx,
     sMenuGrpx, nUserRght, dCreatedx, cRecdStat, sModified, dModified)
VALUES
    ('2500000304', 'CAS', 'OTH', 9, 'PO Return', 'PO Return - Reports',
     'WI-0025: register, returned lines, summaries by supplier, branch, industry, category, item, reason',
     '2500000211', 255, CURDATE(), '1', 'WI0025-01', NOW());

INSERT INTO xxxSysMenuOthers
    (sMenuCDxx, sIndstCdx, sCategrCd, sCmdTypex, sCommandx, sFormName, sObjectNm,
     nUserRght, dCreatedx, cRecdStat, sModified, dModified)
SELECT '2500000304', m.sIndstCdx, m.sCategrCd, m.sCmdTypex, m.sCommandx,
       '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturnReport.fxml',
       'ph.com.guanzongroup.integsys.views.PurchaseOrderReturnReportController',
       m.nUserRght, CURDATE(), '1', 'WI0025-01', NOW()
  FROM xxxSysMenuOthers m
 WHERE m.sMenuCDxx = '2500000303'
   AND m.cRecdStat = '1';

-- Check after running (expect 1 and the same number as the PO Cancellation report rows):
-- SELECT COUNT(*) FROM xxxSysMenu WHERE sModified = 'WI0025-01';
-- SELECT COUNT(*) FROM xxxSysMenuOthers WHERE sModified = 'WI0025-01';

-- Backout:
-- DELETE FROM xxxSysMenuOthers WHERE sMenuCDxx = '2500000304' AND sModified = 'WI0025-01';
-- DELETE FROM xxxSysMenu WHERE sMenuCDxx = '2500000304' AND sModified = 'WI0025-01';
