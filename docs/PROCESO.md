# Proceso de desarrollo de SISE Pro (Scrum ajustado)

Versión 2.0 del proceso, del 12/12/2026. Es el resultado del ajuste de la actividad GA11-220501098-AA3, a partir de las lecciones aprendidas (`LECCIONES.md`) y de la evaluación del comportamiento en producción.

## 1. Roles

| Rol Scrum | Responsable | Responsabilidad en SISE Pro |
|---|---|---|
| Product Owner | Daniela Paez | Prioriza el backlog según severidad y valor. |
| Equipo de desarrollo | Daniela Paez | Construye, prueba y despliega cada incremento. |
| Scrum Master | Daniela Paez (con apoyo del instructor) | Cuida que se cumpla el proceso y la Definición de Hecho. |
| Interesado | Instructor(a) del programa | Revisa los incrementos y las evidencias. |
| Revisor par (nuevo) | Compañero(a) de la ficha | Aplica la lista I-03 a cada incremento (lección LA-13). |

## 2. Eventos

- **Sprint:** 1 semana.
- **Planificación:** el backlog se ordena primero por severidad (crítica, alta, media y baja) y después por valor.
- **Diaria:** una entrada en la bitácora por cada sesión de trabajo (LA-12).
- **Revisión:** demostración del incremento **desplegado en la nube**, no en local (LA-05).
- **Retrospectiva:** actualizar `LECCIONES.md` y revisar qué no midieron los instrumentos (LA-07).

## 3. Secuencia de procesos: antes y después

**Antes (versión 1.2.0):**

```
Requisitos -> Codificación -> Pruebas locales -> Despliegue -> Revisión de calidad -> Documentación
```

**Ahora (desde la versión 1.3.0):**

```
1. Planificación + estimación PSP (incluye la fase de despliegue)        [LA-11]
2. Análisis de riesgos de seguridad (OWASP Top 10) del incremento        [LA-07]
3. Prueba que reproduce el defecto o el requisito, escrita ANTES de corregir  [LA-08]
4. Codificación según el estándar I-02
5. Revisión de código con la lista I-03 (revisor par)                    [LA-13]
6. Compilación con pruebas automáticas (Docker en Render)                [LA-01]
7. Despliegue siguiendo la lista de chequeo de despliegue                [LA-09]
8. Pruebas en producción: funcionales, seguridad, carga y disponibilidad [LA-05]
9. Evaluación con I-05 / I-08 y registro de defectos con plazo           [LA-06]
10. Documentación, bitácora y retrospectiva                              [LA-12]
```

Cambios principales en la secuencia:
- La revisión de seguridad (2) y la prueba que reproduce el defecto (3) pasan **antes** de la codificación.
- Las pruebas en producción (8) son una fase obligatoria **después** del despliegue y **antes** de dar el incremento por terminado.
- La documentación y la bitácora se llevan durante todo el sprint, no solo al final.

## 4. Definición de Hecho (DoD)

Un elemento del backlog está **hecho** solo si cumple todo esto:

- [ ] Tiene una prueba automática que falla sin el cambio y pasa con él.
- [ ] Revisado con la lista I-03 (versión 2), sin hallazgos críticos ni altos.
- [ ] La compilación en Render pasó con el 100 % de las pruebas.
- [ ] Desplegado y probado en producción (`/health`, el flujo afectado y su caso negativo).
- [ ] No quedan credenciales en el código ni en el historial del commit.
- [ ] Bitácora y `LECCIONES.md` actualizadas.

## 5. Lista I-03 de revisión de código (versión 2)

Se conservan los 12 criterios de la versión 1 y se agregan:

| N.º | Criterio nuevo | Origen |
|---|---|---|
| 13 | Todo servicio que expone o modifica datos personales exige autenticación. | D11, LA-07 |
| 14 | El inicio de sesión limita los intentos fallidos. | D17 |
| 15 | Los errores de base de datos (clave duplicada, restricción) se traducen a 4xx, nunca a 500. | D15 |
| 16 | Los secretos (BD, JWT) solo están en variables de entorno y no aparecen en los logs. | LA-03 |
| 17 | Hay una prueba que reproduce cada defecto corregido. | LA-08 |

## 6. Matriz I-05 (versión 2): métricas nuevas

| Métrica | Umbral |
|---|---|
| Servicios con datos personales que exigen autenticación | 100 % |
| Límite de intentos fallidos de inicio de sesión | Sí |
| Operaciones concurrentes sin error 500 | 100 % |
| Primera respuesta tras inactividad | ≤ 60 s |
| p95 con 20 peticiones simultáneas | ≤ 3.000 ms |

## 7. Lista de chequeo de despliegue (nueva)

- [ ] Plan gratuito confirmado y límite de gasto en USD 0 (LA-09).
- [ ] API y base de datos en la misma región (D18).
- [ ] Variables privadas configuradas: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS`.
- [ ] Health check en `/health`.
- [ ] Datos de prueba ficticios, con su plan de limpieza (LA-04).
- [ ] Ningún valor secreto (contraseñas, `JWT_SECRET`) se muestra en capturas, chats ni mensajes; si se expone, se cambia de inmediato (D20).
- [ ] Prueba de humo después del despliegue: `/health`, login, lista con token y lista sin token (debe dar 401).

## 8. Backlog del sprint 2 (priorizado)

| Prioridad | Elemento | Severidad |
|---|---|---|
| 1 | D17: límite de intentos de inicio de sesión | Alta |
| 2 | D12: arranque en frío (aviso y reintento en la app) | Alta |
| 3 | D15: alta concurrente responde 409 | Media |
| 4 | D18: API y base de datos en la misma región | Media |
| 5 | D19: rendimiento con 20 usuarios (paginación) | Media |
| 6 | Integración continua con GitHub Actions | Mejora |
| 7 | App bajo Git y archivo de copias duplicadas (LA-10) | Mejora |
| 8 | D13, D14, D16: credencial en el historial, documentación e inyección por constructor | Media y baja |

**Hecho en el sprint 1 (AA3):** D11, autenticación con JWT (backend 1.3.0 y app 1.3.0).
