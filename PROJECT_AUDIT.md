# Plantilla de auditoría — ferreclick-backend

> Estructura preparada para auditorías futuras del plan aprobado en [`PROJECT_PLAN.md`](PROJECT_PLAN.md).
> Estado de ejecución: [`PROJECT_PROGRESS.md`](PROJECT_PROGRESS.md). Decisiones: [`PROJECT_DECISIONS.md`](PROJECT_DECISIONS.md).

## 1. Propósito y alcance

Este documento no registra resultados de auditoría todavía. Define los criterios con los que se verificará que cada fase se ejecutó sin cambiar el alcance aprobado.

**Estado actual de la auditoría:** No ejecutada. Fecha de preparación: 2026-11-28.

**Regla general:** ninguna tarea puede marcarse como verificada sin evidencia reproducible. No se asume que un commit, un archivo nuevo o una prueba local no documentada constituye evidencia suficiente.

## 2. Criterios generales de verificación

| ID | Criterio | Evidencia esperada | Resultado |
|---|---|---|---|
| C1 | `./mvnw -B -ntp clean verify` pasa desde checkout limpio, sin MySQL externo, Cloudinary ni secretos | Salida del comando en el registro de auditoría | Pendiente |
| C2 | Migraciones y seed permiten una instalación nueva: esquema completo, roles y permisos esenciales | Salida de Flyway + consulta a tablas `role`, `permission`, `role_permission` + registro de usuario de prueba | Pendiente |
| C3 | Perfil `prod` arranca con variables documentadas; no depende de `cloudinary.folder` implícito | Salida de arranque con `--spring.profiles.active=prod` y `.env.example` | Pendiente |
| C4 | Seguridad y contratos: JWT, `@PreAuthorize`, errores JSON y formatos de respuesta no cambiados sin decisión | Tests de seguridad + diff revisado contra D6 + salida de OpenAPI | Pendiente |
| C5 | Docker y Compose son reproducibles en Linux, macOS y Windows | `docker build`, `docker compose config` y `docker compose up --build` desde volúmenes limpios | Pendiente |
| C6 | CI verde en PR y `main`, sin secretos, sin deploy ni publicación | Ejecución del workflow + revisión del YAML | Pendiente |
| C7 | Documentación vigente: README, `AGENTS.md` y configuración coinciden con el código | Revisión cruzada + checklist de PR | Pendiente |
| C8 | Alcance conservado: sin inventario, órdenes, pasarela, frontend ni Kubernetes | Revisión de diff y decisión A-03 | Pendiente |
| C9 | Estado del seguimiento actualizado: [`PROJECT_PROGRESS.md`](PROJECT_PROGRESS.md) refleja la fase y los IDs reales | Revisión del archivo contra el catálogo T-01..T-17 | Pendiente |

## 3. Matriz de verificación por fase

| Fase | Tareas | Evidencia mínima esperada | Resultado | Incumplimientos |
|---:|---|---|---|---|
| 0. Fundamentos | T-01, T-02, T-03 | README inicial; `./mvnw clean test` sin entorno externo; tests de caracterización en verde | Pendiente | — |
| 1. Base reproducible | T-04, T-05, T-06 | `V1`, `V2`, arranque con BD vacía; tests de repositorio y analítica | Pendiente | — |
| 2. Correcciones | T-07, T-08, T-09, T-10, T-11, T-12 | Arranque `prod`; 401 JSON del filtro; comportamiento de logout según D9; métricas según D4/D5; carrito según D1/D2/D8; imágenes sin huérfanos | Pendiente | — |
| 3. API | T-13 | OpenAPI accesible y público según A-19; CORS parametrizado con default solo en `dev`/`test` y orígenes obligatorios sin `*` en `prod` según A-18; contratos v1 sin cambios no autorizados por A-17 | Pendiente | — |
| 4. Portabilidad | T-14, T-15 | Imagen construida; Compose con healthcheck, volumen y seed; rutas de métricas según D7 | Pendiente | — |
| 5. CI | T-16 | Workflow en PR y `main`; sin secretos; `docker build` sin push | Pendiente | — |
| 6. Cierre | T-17 | README final reproducible por persona nueva; checklist de PR aplicado | Pendiente | — |

Los objetivos, dependencias y criterios de aceptación de cada ID están en `PROJECT_PLAN.md`, sección 7. No se duplican aquí.

## 4. Espacios reservados para resultados

### 4.1 Resultados por tarea

| ID | Resultado | Fecha | Evidencia | Observaciones |
|---|---|---|---|---|
| T-01 | Pendiente | — | — | — |
| T-02 | Pendiente | — | — | — |
| T-03 | Pendiente | — | — | — |
| T-04 | Pendiente | — | — | — |
| T-05 | Pendiente | — | — | — |
| T-06 | Pendiente | — | — | — |
| T-07 | Pendiente | — | — | — |
| T-08 | Pendiente | — | — | — |
| T-09 | Pendiente | — | — | — |
| T-10 | Pendiente | — | — | — |
| T-11 | Pendiente | — | — | — |
| T-12 | Pendiente | — | — | — |
| T-13 | Pendiente | — | — | — |
| T-14 | Pendiente | — | — | — |
| T-15 | Pendiente | — | — | — |
| T-16 | Pendiente | — | — | — |
| T-17 | Pendiente | — | — | — |

Valores permitidos para `Resultado`: `Pendiente`, `Conforme`, `No conforme`, `No aplica justificado`.

### 4.2 Evidencias

| ID de evidencia | Tarea / criterio | Tipo | Ubicación o comando | Fecha | Observaciones |
|---|---|---|---|---|---|
| — | — | — | — | — | Sin evidencias registradas |

Tipos sugeridos: salida de terminal, captura, commit/PR, archivo generado, consulta SQL, log de CI.

### 4.3 Incumplimientos

| ID | Tarea / criterio | Descripción | Severidad | Acción correctiva | Estado |
|---|---|---|---|---|---|
| — | — | — | — | — | Sin incumplimientos registrados |

La severidad debe usar P0/P1/P2/P3 según `PROJECT_PLAN.md`, sección 6.

## 5. Plantilla de registro de auditoría

Copiar esta plantilla para cada auditoría futura:

```markdown
### Auditoría AUD-XXX

- Fecha:
- Auditor:
- Fase / tareas auditadas:
- Criterios aplicados (C1..C9):
- Comandos ejecutados:
- Resultado global: Conforme / No conforme / Parcial
- Evidencias (IDs):
- Incumplimientos (IDs):
- Decisiones pendientes que afectaron la auditoría (D1..D9):
- Acciones correctivas:
- Próxima auditoría:
```

## 6. Registro histórico de auditorías

| ID | Fecha | Auditor | Alcance | Resultado | Evidencias | Incumplimientos |
|---|---|---|---|---|---|---|
| — | — | — | — | — | — | Sin auditorías ejecutadas |

## 7. Notas de uso

- `Conforme` requiere evidencia verificable; `Pendiente` es el estado inicial de todo.
- Si una decisión pendiente impide verificar una tarea, registrar el ID de decisión y mantener el criterio como `Pendiente`, no como `No aplica`.
- No modificar el estado de `PROJECT_PROGRESS.md` desde este archivo: la auditoría informa, el seguimiento refleja ejecución.
- Cualquier cambio de alcance debe aprobarse antes de registrarse en este documento.
