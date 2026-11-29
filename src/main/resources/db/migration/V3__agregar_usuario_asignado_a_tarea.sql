ALTER TABLE tarea ADD COLUMN usuario_asignado_id BIGINT;
ALTER TABLE tarea ADD CONSTRAINT fk_tarea_usuario_asignado FOREIGN KEY (usuario_asignado_id) REFERENCES usuario(id);