# Lecciones aprendidas – Verificación de SISE Pro

Registro de las lecciones aprendidas en la verificación del software SISE Pro durante la guía de aprendizaje 11 del SENA (diciembre de 2026). El análisis completo está en la evidencia GA11-220501098-AA2-EV02.

**Fuentes:** bitácora del proyecto (registros B-01 a B-15), defectos D01 a D19 y evaluación del comportamiento en producción (AA2-EV01).

## Lo que funcionó y se debe repetir

| Código | Lección | Acción |
|---|---|---|
| LA-01 | Las pruebas automáticas son una condición para publicar, no una tarea opcional. | Mantener `mvn package` con pruebas en el `Dockerfile` y agregar las pruebas de la app a la compilación. |
| LA-02 | Definir cómo se va a juzgar antes de medir hace objetiva la evaluación. | Usar la misma ponderación de la AA2-EV01 en la siguiente versión. |
| LA-03 | Los secretos van en variables de entorno desde el primer día; si alguno llega a Git, se cambia de inmediato. | Cambiar la contraseña local de MySQL que quedó en el historial (D13). |
| LA-04 | Los datos de prueba se planean junto con su limpieza; si no se pueden borrar, se usa otro ambiente. | Crear un ambiente de pruebas separado de producción. |

## Lo que se debe mejorar

| Código | Lección | Acción |
|---|---|---|
| LA-05 | Un software verificado en local no está verificado: hay que probarlo en el ambiente donde se usa. | Agregar una fase de pruebas en producción (seguridad, carga y disponibilidad) antes de cada entrega. |
| LA-06 | Un riesgo documentado sin fecha de corrección es un riesgo aceptado sin querer. | Registrar todo defecto crítico en I-06 con un plazo máximo de 24 horas. |
| LA-07 | Los instrumentos también se verifican: después de cada ciclo hay que preguntar qué no estaban midiendo. | Agregar a I-03 e I-05 la autenticación y el límite de intentos (OWASP Top 10). |
| LA-08 | Lo que se deduce leyendo el código es una hipótesis hasta que una prueba lo confirma. | Registrar cada defecto con una prueba que lo reproduzca. |
| LA-09 | La región, el plan y los límites de la infraestructura se deciden juntos y por escrito antes de desplegar. | Crear una lista de chequeo de despliegue: región común, plan gratuito, gasto máximo 0 y variables privadas. |
| LA-10 | Cada proyecto tiene una sola copia de trabajo, con Git y fuera de carpetas sincronizadas. | Poner la app bajo Git y archivar las copias de Descargas. |
| LA-11 | Las estimaciones se hacen con datos propios del PSP e incluyen todas las fases, también el despliegue. | Agregar «despliegue» como fase del registro de tiempos. |
| LA-12 | La bitácora se escribe mientras se trabaja, no después. | Hacer al menos una entrada por cada sesión de trabajo. |
| LA-13 | La autoevaluación se compensa con criterios fijados antes, pruebas repetibles y revisión de otra persona; lo que propone una IA se verifica con pruebas. | Pedir a un compañero que aplique la lista I-03 a la siguiente versión. |

## Defectos abiertos más importantes

- **D11 (crítico):** los servicios `/aprendiz` no exigen autenticación. Mientras no se corrija, usar solo datos ficticios.
- **D17 (alto):** no hay límite de intentos de inicio de sesión.
- **D12 (alto):** con el plan gratuito, el arranque en frío tarda unos 138 s.
- **D15 (medio):** dos altas simultáneas del mismo aprendiz responden error 500 en lugar de 409.

*Última actualización: 12/12/2026 – Daniela Paez.*
