-- WI-0021 step 03: put each category on its proper industry
-- Request : owner (Michael Cuison, Lead Developer), 2026-12-14, in chat
--           ("can you sync the category to its proper industry?").
-- Purpose : category.sIndstCdx was shifted on 9 rows (e.g. CELLPHONE on
--           01 Motorcycle, MC UNIT on 02 Honda Cars).
-- Basis   : the industry the category's items (Inventory) and menus
--           (xxxSysMenuOthers) use on the test DB, and the category names.
--           GK01001 has no items or industry menus: by its name (Hospitality).
-- Cars    : 0000005 / 0000006 are also used by 05 Nissan and 06 Any, but one row
--           is kept on 02: programs read a category by sCategrCd only.
-- Status  : RUN on the test DB (gcasys_dbf) 2026-12-14: 9 rows. NOT run on production.
--           Before production, run the check below there: its values may differ.
--           Each UPDATE only changes a row still on the old (wrong) industry.
-- Unchanged: 0000007 GENERAL (09); W005001 Accessories (inactive, 09).

-- Check before running:
-- SELECT a.sCategrCd, a.sDescript, a.sIndstCdx, b.sDescript
--   FROM category a LEFT JOIN industry b ON b.sIndstCdx = a.sIndstCdx
--  ORDER BY a.sCategrCd;

START TRANSACTION;
UPDATE category SET sIndstCdx = '00', sModified = 'WI0021', dModified = NOW() WHERE sCategrCd = '0000001' AND sIndstCdx = '01'; -- CELLPHONE: Mobile Phone
UPDATE category SET sIndstCdx = '11', sModified = 'WI0021', dModified = NOW() WHERE sCategrCd = '0000002' AND sIndstCdx = '07'; -- APPLIANCES: Appliances
UPDATE category SET sIndstCdx = '01', sModified = 'WI0021', dModified = NOW() WHERE sCategrCd = '0000003' AND sIndstCdx = '02'; -- MC UNIT: Motorcycle
UPDATE category SET sIndstCdx = '01', sModified = 'WI0021', dModified = NOW() WHERE sCategrCd = '0000004' AND sIndstCdx = '02'; -- MC SPAREPARTS: Motorcycle
UPDATE category SET sIndstCdx = '02', sModified = 'WI0021', dModified = NOW() WHERE sCategrCd = '0000005' AND sIndstCdx = '03'; -- CAR UNIT: Auto Group - Honda Cars
UPDATE category SET sIndstCdx = '02', sModified = 'WI0021', dModified = NOW() WHERE sCategrCd = '0000006' AND sIndstCdx = '03'; -- CAR SPAREPARTS: Auto Group - Honda Cars
UPDATE category SET sIndstCdx = '04', sModified = 'WI0021', dModified = NOW() WHERE sCategrCd = '0000008' AND sIndstCdx = '05'; -- LP - Food: Pedritos Group
UPDATE category SET sIndstCdx = '03', sModified = 'WI0021', dModified = NOW() WHERE sCategrCd = '0000009' AND sIndstCdx = '04'; -- Monarch - Food: Hospitality
UPDATE category SET sIndstCdx = '03', sModified = 'WI0021', dModified = NOW() WHERE sCategrCd = 'GK01001' AND sIndstCdx = '04'; -- Hospitality: Hospitality
-- Expect 9 on the test DB copy this was written from:
SELECT COUNT(*) AS updated FROM category WHERE sModified = 'WI0021';
COMMIT;

-- Backout (puts the old values back):
-- START TRANSACTION;
-- UPDATE category SET sIndstCdx = '01' WHERE sCategrCd = '0000001' AND sModified = 'WI0021';
-- UPDATE category SET sIndstCdx = '07' WHERE sCategrCd = '0000002' AND sModified = 'WI0021';
-- UPDATE category SET sIndstCdx = '02' WHERE sCategrCd IN ('0000003', '0000004') AND sModified = 'WI0021';
-- UPDATE category SET sIndstCdx = '03' WHERE sCategrCd IN ('0000005', '0000006') AND sModified = 'WI0021';
-- UPDATE category SET sIndstCdx = '05' WHERE sCategrCd = '0000008' AND sModified = 'WI0021';
-- UPDATE category SET sIndstCdx = '04' WHERE sCategrCd IN ('0000009', 'GK01001') AND sModified = 'WI0021';
-- COMMIT;