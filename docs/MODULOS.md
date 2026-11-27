# Microservicios de CASA O NADA y responsable de cada uno

El brief del proyecto sello pide **dos microservicios por integrante**, y de esos dos, **al menos uno transaccional**: una cabecera con detalle y una regla de negocio de verdad. La seguridad (Keycloak) es obligatoria y cuenta como **no transaccional**.

Somos tres integrantes, así que el sistema tiene seis piezas:

| Integrante | Transaccional | No transaccional |
|---|---|---|
| **Jannys** | `casa-reserva-ms` — Reserva + DetalleReserva | `casa-propiedad-ms` — catálogo |
| **Alanguia** | `casa-pago-ms` — pago (Mercado Pago, pendiente) | `casa-cliente-ms` — perfil y DNI/RUC |
| **Olger** | `casa-visita-ms` — Visita + DetalleVisita | Keycloak — seguridad y roles |

El recorrido del negocio usa las seis piezas en orden:

> El cliente ve el **catálogo** → agenda una **visita** → **reserva** la propiedad que le gustó → la **paga** → todo protegido por **Keycloak** y con su **perfil** de cliente.

La estructura de carpetas sigue la del proyecto del docente (`pagatu`):

- Backend: `config/`, `controller/`, `dto/`, `entity/`, `exception/`, `filter/`, `mapper/`, `repository/`, `service/`.
- Frontend: la portada va en `core/inicio/`; cada módulo va en `features/<módulo>/`, con `-list`, `-form`, `-service` y `.model`, y el HTML en su propio archivo.

## Roles

| Rol | Usuario demo | Qué puede hacer |
|---|---|---|
| CLIENTE | cliente1, cliente2 | Buscar propiedades, agendar visitas, reservar y pagar, ver su perfil |
| VENDEDOR | vendedor1 | Publicar propiedades, editar o eliminar solo las suyas y ver su agenda de visitas |
| ADMIN | admin | Gestionar todas las propiedades y los tipos, ver todos los pagos |

Contraseña de demostración: `Casa2026!`.

---

## Jannys · Reservas y catálogo

| Capa | Archivos |
|---|---|
| Microservicios | `services/casa-reserva-ms` (transaccional), `services/casa-propiedad-ms` |
| Pantallas | `core/inicio` (portada), `features/propiedad/*` (detalle, mis propiedades, formulario, tipos), `features/reservas/reserva-crear`, `mis-pedidos` |
| Infraestructura | `infra/casa-gateway`, `infra/casa-config`, `infra/casa-eureka` |

Debe saber explicar:

- **Reserva (transaccional):** la cabecera `Reserva` y su `ReservaDetalle`; la reserva consulta y descuenta el cupo de propiedad por Feign; si no hay cupo responde 409 y no guarda nada; Circuit Breaker si propiedad no responde.
- Outbox y Kafka: la reserva y su evento se guardan juntos y luego se envían a Kafka; los estados PENDIENTE_PAGO → PAGADA o CANCELADA (SAGA con compensación).
- **Propiedad:** CRUD con DTO, mapper y Flyway; cada propiedad guarda su vendedor (`V5`) y un vendedor recibe 404 si intenta editar una ajena.
- Gateway (reglas por rol), Config Server (dev y prod) y Eureka (dos instancias de propiedad y balanceo).

Sesiones: S01, S02, S03, S04 y S06.

---

## Alanguia · Pagos y clientes

| Capa | Archivos |
|---|---|
| Microservicios | `services/casa-pago-ms` (transaccional), `services/casa-cliente-ms` |
| Pantallas | `features/reservas/pago-list`, `features/clientes/perfil`, `features/panel` |
| Servicios externos | Mercado Pago (sandbox) y RENIEC/SUNAT (apis.net.pe) |

Debe saber explicar:

- **Pago (transaccional):** escucha `reserva.creada` en Kafka, cobra la reserva y responde con `pago.validado` o `pago.fallido`; un solo pago por reserva (idempotencia).
- La integración con Mercado Pago (pendiente: necesita el Access Token de prueba de la cuenta de Mercado Pago Developers). Mientras no esté el token, el pago es simulado: `TARJETA_RECHAZADA` sirve para probar el rechazo.
- La compensación: si el pago falla, reserva cancela y devuelve el cupo a propiedad (SAGA).
- **Cliente:** el perfil siempre se busca por el `sub` del JWT, así nadie lee el perfil de otro; la consulta de DNI/RUC responde 503 si no hay token del proveedor (no se inventan datos).
- El panel: qué cifras ve cada rol y de qué servicio sale cada una.

Sesiones: S08 y S09.

---

## Olger · Visitas y seguridad

| Capa | Archivos |
|---|---|
| Microservicio | `services/casa-visita-ms` (transaccional) |
| Seguridad | Keycloak (`keycloak/realm-casa.json`), `core/auth` (login PKCE), `core/guards` |
| Pantallas | `features/visitas/visita-crear`, `mis-visitas`, `visita-agenda` |
| Infraestructura | Kafka (`kafka/`) y observabilidad (`obs/`: Prometheus, Loki, Grafana) |

Debe saber explicar:

- **Visita (transaccional):** la cabecera `Visita` (el día) y su `DetalleVisita` (cada propiedad con su hora). Las reglas están en `VisitaServiceImpl`:
  1. Se agenda con al menos un día de anticipación.
  2. Entre 1 y 3 propiedades, sin repetir.
  3. Horario de 09:00 a 17:00, en punto o y media.
  4. Al menos una hora entre una propiedad y la siguiente.
  5. Cada propiedad debe existir y estar disponible (se consulta a propiedad por Feign, con Circuit Breaker).
  6. Una sola visita programada por cliente y por día.
  7. Solo el dueño ve o cancela su visita, y solo hasta el día anterior.
- La agenda del vendedor: cada detalle guarda el vendedor de la propiedad, así el vendedor ve quién visitará sus propiedades.
- **Keycloak:** los tres roles, el login con Authorization Code + PKCE, cómo cada microservicio valida el JWT y cómo el menú cambia según el rol.
- Cómo se sigue una petición en Loki con el `X-Trace-ID`.

Sesiones: S07, S07b, S10, S11 y S13.

---

## Cómo encaja cada microservicio

Cada microservicio tiene una sola responsabilidad y su propia base de datos (`casa_propiedad_db`, `casa_reserva_db`, `casa_pago_db`, `casa_cliente_db`, `casa_visita_db`). Ninguno lee la base de otro: se comunican por la red, y todos validan el JWT de Keycloak.

| Microservicio | Responsabilidad | Se comunica con |
|---|---|---|
| propiedad | Catálogo y disponibilidad | Reserva y visita lo consultan por Feign |
| visita | Agenda de visitas | Consulta a propiedad (Feign) |
| reserva | Reservas y su estado | Llama a propiedad (Feign); conversa con pago por Kafka |
| pago | Cobro de la reserva | Recibe y envía eventos (Kafka) |
| cliente | Perfil del comprador | Independiente; lo usa el frontend |
| auth | JWT propio de la sesión S07 | Ya no se usa: Keycloak lo reemplazó. Solo arranca con el perfil `s07` |

Herencia del proyecto del docente: la reserva conserva una lista de `detalles` con `cantidad` (en `pagatu` una orden tenía varios productos). En CASA O NADA cada reserva tiene una sola propiedad y `cantidad` siempre es 1; propiedad rechaza cualquier otro valor.

## Pruebas que todos deben poder ejecutar

```powershell
docker compose -f compose.json up -d
python scripts/verificar.py
```

`verificar.py` recorre el sistema con los cuatro usuarios y comprueba roles, dueños, visitas, pagos aprobados y rechazados, concurrencia y trazas en Loki. Cada microservicio tiene además sus pruebas unitarias (`mvn test`).

Cada integrante registra en Git solo los cambios que realmente hace, con su propio usuario.
