-- Район большого города, в котором прошла середина пробежки. Номер из cities/districts.tsv, он же номер в OpenStreetMap.
-- Пусто у городов без границ районов и у пробежек, загруженных раньше: координат мы не храним, вычислить район не из чего
ALTER TABLE imported_runs ADD COLUMN district_id INTEGER;
