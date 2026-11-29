-- Users no longer register equipment: remove the table and its audit history
DROP TABLE IF EXISTS brewing_equipment_aud;
DROP TABLE IF EXISTS brewing_equipment;
