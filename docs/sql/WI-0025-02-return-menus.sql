-- WI-0025 step 02: Purchasing > Return menus for the industries that had none
-- Request : owner (Michael Cuison, Lead Developer), 2026-12-23, in chat ("Start slice 5";
--           rules file section 1: PO Return is for all industries and categories).
-- Purpose : Return > New / Confirmation / History (menus 2500000026 / 27 / 28) for the
--           industry / category pairs that have Receiving menus (2500000022) but no
--           Return menus (test DB, read only, 2026-12-23):
--             Car            02, 05, 06 / 0000005   PurchaseOrderReturn_<step>Car
--             Car spareparts 02, 05, 06 / 0000006   PurchaseOrderReturn_<step>SPCar
--             Monarch Food   03 / 0000009           PurchaseOrderReturn_<step>MonarchFood
--             Los Pedritos   04 / 0000008           PurchaseOrderReturn_<step>LP
--             Appliances     11 / 0000002           PurchaseOrderReturn_<step>Appliances
--           nUserRght 1 as the existing return menu rows.
-- Keys    : each sObjectNm is a screen key registered in cas-porc ReceivingScreens
--           (test ReceivingScreensTest.everyReturnMenuObjectOpensAScreen).
-- Status  : RUN on the test DB (gcasys_dbf) 2026-12-23 (owner: "Yes, run it"): before 0,
--           after 27 rows. NOT run on staging or production.
-- Additive only: inserts new rows; fails on a duplicate key instead of overwriting.

-- Check before running (expect 0):
-- SELECT COUNT(*) FROM xxxSysMenuOthers
--  WHERE sMenuCDxx IN ('2500000026', '2500000027', '2500000028')
--    AND sCategrCd IN ('0000002', '0000005', '0000006', '0000008', '0000009');

INSERT INTO xxxSysMenuOthers
    (sMenuCDxx, sIndstCdx, sCategrCd, sCmdTypex, sCommandx, sFormName, sObjectNm,
     nUserRght, dCreatedx, cRecdStat, sModified, dModified)
VALUES
    ('2500000026', '02', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_EntryCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_EntryCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000027', '02', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_ConfirmationCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_ConfirmationCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000028', '02', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_HistoryCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_HistoryCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000026', '05', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_EntryCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_EntryCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000027', '05', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_ConfirmationCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_ConfirmationCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000028', '05', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_HistoryCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_HistoryCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000026', '06', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_EntryCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_EntryCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000027', '06', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_ConfirmationCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_ConfirmationCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000028', '06', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_HistoryCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_HistoryCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000026', '02', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_EntrySPCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_EntrySPCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000027', '02', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_ConfirmationSPCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_ConfirmationSPCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000028', '02', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_HistorySPCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_HistorySPCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000026', '05', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_EntrySPCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_EntrySPCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000027', '05', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_ConfirmationSPCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_ConfirmationSPCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000028', '05', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_HistorySPCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_HistorySPCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000026', '06', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_EntrySPCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_EntrySPCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000027', '06', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_ConfirmationSPCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_ConfirmationSPCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000028', '06', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_HistorySPCar.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_HistorySPCarController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000026', '03', '0000009', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_EntryMonarchFood.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_EntryMonarchFoodController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000027', '03', '0000009', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_ConfirmationMonarchFood.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_ConfirmationMonarchFoodController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000028', '03', '0000009', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_HistoryMonarchFood.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_HistoryMonarchFoodController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000026', '04', '0000008', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_EntryLP.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_EntryLPController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000027', '04', '0000008', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_ConfirmationLP.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_ConfirmationLPController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000028', '04', '0000008', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_HistoryLP.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_HistoryLPController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000026', '11', '0000002', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_EntryAppliances.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_EntryAppliancesController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000027', '11', '0000002', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_ConfirmationAppliances.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_ConfirmationAppliancesController', 1, CURDATE(), '1', 'WI0025-02', NOW()),
    ('2500000028', '11', '0000002', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/PurchaseOrderReturn_HistoryAppliances.fxml', 'ph.com.guanzongroup.integsys.views.PurchaseOrderReturn_HistoryAppliancesController', 1, CURDATE(), '1', 'WI0025-02', NOW());

-- Check after running (expect 27):
-- SELECT COUNT(*) FROM xxxSysMenuOthers WHERE sModified = 'WI0025-02';

-- Backout:
-- DELETE FROM xxxSysMenuOthers WHERE sModified = 'WI0025-02'
--    AND sMenuCDxx IN ('2500000026', '2500000027', '2500000028');