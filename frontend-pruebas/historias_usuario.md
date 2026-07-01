# Historias de usuario - Módulo Aprendiz (AA3-EV02)

Úsalas tal cual en el documento Word, o ajústalas a tu gusto. Debajo de cada una va el pantallazo de la prueba.

---

**HU01 - Registrar aprendiz**
Como administrador del sistema,
quiero registrar un nuevo aprendiz con su ID, nombre, apellido y correo electrónico,
para que quede almacenado en la base de datos.

Criterios de aceptación:
- El sistema debe rechazar el registro si falta el ID, nombre, apellido o email.
- El sistema debe rechazar el registro si el ID ya existe (no permite duplicados).
- El sistema debe rechazar correos con formato inválido (ej: "correo-sin-arroba").
- Si todos los datos son válidos, el aprendiz se guarda y se retorna con código 201.

---

**HU02 - Consultar aprendices**
Como administrador del sistema,
quiero ver el listado completo de aprendices registrados,
para verificar la información almacenada.

Criterios de aceptación:
- El sistema debe devolver todos los aprendices en formato JSON.
- Si no hay aprendices, debe devolver una lista vacía (no un error).

---

**HU03 - Modificar aprendiz**
Como administrador del sistema,
quiero actualizar los datos de un aprendiz existente,
para mantener la información correcta y actualizada.

Criterios de aceptación:
- Si el ID no existe, el sistema debe responder con error 404.
- El sistema debe validar nombre, apellido y email igual que en el registro.
- Si los datos son válidos y el aprendiz existe, se actualiza y se retorna código 200.

---

**HU04 - Eliminar aprendiz**
Como administrador del sistema,
quiero eliminar un aprendiz por su ID,
para retirar registros que ya no son necesarios.

Criterios de aceptación:
- Si el ID no existe, el sistema debe responder con error 404.
- Si el ID existe, se elimina el registro y se retorna código 204 (sin contenido).

---

## Casos de prueba de validación a documentar (con pantallazo)

| # | Caso | Dato de prueba | Resultado esperado |
|---|------|-----------------|---------------------|
| 1 | Crear con todos los datos correctos | id=1, nombre=Daniela, apellido=Páez, email=daniela@correo.com | 201 - creado |
| 2 | Crear sin nombre | nombre vacío | 400 - "El nombre es obligatorio" |
| 3 | Crear con email inválido | email="danielacorreo.com" | 400 - "El correo electronico no tiene un formato valido" |
| 4 | Crear con ID ya existente | id=1 (repetido) | 409 - conflicto |
| 5 | Crear con nombre muy largo | nombre de 60+ caracteres | 400 - error de longitud |
| 6 | Listar aprendices | - | 200 - lista en JSON |
| 7 | Modificar aprendiz existente | id=1, nuevo nombre | 200 - actualizado |
| 8 | Modificar aprendiz inexistente | id=999 | 404 - no encontrado |
| 9 | Eliminar aprendiz existente | id=1 | 204 - eliminado |
| 10 | Eliminar aprendiz inexistente | id=999 | 404 - no encontrado |
