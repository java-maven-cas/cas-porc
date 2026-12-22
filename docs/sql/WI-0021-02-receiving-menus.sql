-- WI-0021 step 02: Purchase Receiving menus for the industries that had none
-- Request : owner (Michael Cuison, Lead Developer), 2026-12-14, in chat ("Yes, add them").
-- Purpose : Receiving > New / Confirmation / History (menus 2500000022 / 23 / 24)
--           for Appliances (11 / 0000002), Cars (02, 05, 06 / 0000005),
--           Car spare parts (02, 05, 06 / 0000006), Los Pedritos (04 / 0000008)
--           and Monarch Food (03 / 0000009). Same industry / category pairs as
--           the PO menus; nUserRght 1 as the existing receiving menu rows.
-- Status  : RUN on the test DB (gcasys_dbf) 2026-12-14: 27 rows. NOT run on production;
--           production needs its own approval and goes in the deploy list.
-- Keys    : each sObjectNm is a screen key registered in cas-porc ReceivingScreens.
-- Additive only: inserts new rows; fails on a duplicate key instead of overwriting.

-- Check before running (expect 0):
-- SELECT COUNT(*) FROM xxxSysMenuOthers
--  WHERE sMenuCDxx IN ('2500000022', '2500000023', '2500000024')
--    AND sCategrCd IN ('0000002', '0000005', '0000006', '0000008', '0000009');

INSERT INTO xxxSysMenuOthers
    (sMenuCDxx, sIndstCdx, sCategrCd, sCmdTypex, sCommandx, sFormName, sObjectNm,
     nUserRght, dCreatedx, cRecdStat, sModified, dModified)
VALUES
    ('2500000022', '11', '0000002', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_EntryAppliances.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_EntryAppliancesController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000023', '11', '0000002', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_ConfirmationAppliances.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_ConfirmationAppliancesController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000024', '11', '0000002', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_HistoryAppliances.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_HistoryAppliancesController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000022', '02', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_EntryCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_EntryCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000023', '02', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_ConfirmationCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_ConfirmationCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000024', '02', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_HistoryCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_HistoryCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000022', '05', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_EntryCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_EntryCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000023', '05', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_ConfirmationCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_ConfirmationCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000024', '05', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_HistoryCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_HistoryCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000022', '06', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_EntryCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_EntryCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000023', '06', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_ConfirmationCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_ConfirmationCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000024', '06', '0000005', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_HistoryCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_HistoryCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000022', '02', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_EntrySPCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_EntrySPCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000023', '02', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_ConfirmationSPCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_ConfirmationSPCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000024', '02', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_HistorySPCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_HistorySPCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000022', '05', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_EntrySPCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_EntrySPCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000023', '05', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_ConfirmationSPCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_ConfirmationSPCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000024', '05', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_HistorySPCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_HistorySPCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000022', '06', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_EntrySPCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_EntrySPCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000023', '06', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_ConfirmationSPCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_ConfirmationSPCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000024', '06', '0000006', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_HistorySPCar.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_HistorySPCarController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000022', '04', '0000008', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_EntryLP.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_EntryLPController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000023', '04', '0000008', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_ConfirmationLP.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_ConfirmationLPController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000024', '04', '0000008', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_HistoryLP.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_HistoryLPController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000022', '03', '0000009', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_EntryMonarchFood.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_EntryMonarchFoodController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000023', '03', '0000009', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_ConfirmationMonarchFood.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_ConfirmationMonarchFoodController', 1, CURDATE(), '1', 'WI0021', NOW()),
    ('2500000024', '03', '0000009', 'JAVA', 'OPEN FORM', '/ph/com/guanzongroup/integsys/views/DeliveryAcceptance_HistoryMonarchFood.fxml', 'ph.com.guanzongroup.integsys.views.DeliveryAcceptance_HistoryMonarchFoodController', 1, CURDATE(), '1', 'WI0021', NOW());

-- Check after running (expect 27):
-- SELECT COUNT(*) FROM xxxSysMenuOthers WHERE sModified = 'WI0021';

-- Backout:
-- DELETE FROM xxxSysMenuOthers
--  WHERE sModified = 'WI0021'
--    AND sMenuCDxx IN ('2500000022', '2500000023', '2500000024')
--    AND sCategrCd IN ('0000002', '0000005', '0000006', '0000008', '0000009');