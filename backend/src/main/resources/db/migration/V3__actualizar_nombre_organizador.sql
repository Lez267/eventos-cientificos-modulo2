-- Actualiza el nombre del usuario organizador principal si ya fue creado previamente
UPDATE usuarios
SET nombre = 'Alejandro',
    apellidos = 'Lezama Aguilar'
WHERE LOWER(correo) = 'organizador@eventos-cientificos.org';
