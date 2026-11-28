# SwamperTCG Backend (versión corregida)

API REST con Spring Boot, PostgreSQL/Neon, JWT y HAL/HATEOAS. Requiere Java 21.

## Variables de entorno

Configura las credenciales y secretos directamente en el proveedor de despliegue. No subas un archivo `.env` al repositorio.

- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- `JWT_SECRET` (Base64, compatible con HS256) y opcional `JWT_EXPIRATION` (milisegundos)
- `CORS_ORIGINS`: orígenes separados por coma. Incluye los dominios reales del frontend. Ejemplo:

```text
https://swamper-tcg-v2.vercel.app,https://swamper-tcg-react-v2.vercel.app,http://localhost:5173
```

En Render, tras cambiar variables, usa **Save and deploy** o **Save, rebuild, and deploy**.

## Endpoints principales

- `POST /api/auth/register` y `POST /api/auth/login`: registro e inicio de sesión; entregan JWT.
- `GET /api/productos`, `GET /api/categorias` y `GET /api/imagenes`: catálogo de lectura pública. Para obtener las imágenes de un producto usa `GET /api/imagenes?productoId={id}`; la respuesta se ordena por `orden` e `id`.
- `POST /api/imagenes`, `PUT /api/imagenes/{id}`, `DELETE /api/imagenes/{id}`: administración de referencias de imágenes (URL); no suben archivos.
- `GET/POST/PUT/DELETE /api/direcciones/mias`: direcciones del usuario autenticado. El usuario se determina desde el JWT.
- `POST /api/ventas`: crea una orden pendiente; el usuario se determina desde el JWT y el servidor calcula precios y total.
- `GET /api/ventas/mias` y `GET /api/ventas/mias/{id}`: órdenes propias.
- `PATCH /api/ventas/{id}/estado`: cambio administrativo de estado.

Los métodos de pago, envío, regiones y comunas tienen lectura pública para alimentar el proceso de compra; sus cambios siguen siendo administrativos.

### Crear una orden

```json
{
  "metodoPagoId": 1,
  "metodoEnvioId": 1,
  "direccionId": null,
  "items": [
    { "productoId": 1, "cantidad": 2 }
  ]
}
```

Envía `Authorization: Bearer <TOKEN>`. Si el método de envío requiere dirección, `direccionId` debe pertenecer al usuario autenticado. La orden se crea como `PENDIENTE`; este backend no cobra tarjetas ni integra una pasarela de pago.

Los cambios de estado permitidos son `PENDIENTE → PAGADA/CANCELADA`, `PAGADA → ENVIADA` y `ENVIADA → ENTREGADA`. Solo se devuelve stock al cancelar antes del pago.

## Nota de despliegue

El código fuente no incluye credenciales de base de datos ni el `.env` local. En producción se recomienda gestionar cambios de esquema con migraciones antes de reemplazar `spring.jpa.hibernate.ddl-auto=update`.
