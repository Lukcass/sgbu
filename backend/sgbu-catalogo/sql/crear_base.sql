-- Ejecutar como administrador, conectado a postgres, una sola vez.
-- En psql, usar \password sgbu_app para asignar una contraseña segura.
CREATE ROLE sgbu_app LOGIN;
CREATE DATABASE sgbu OWNER sgbu_app;
