# Práctica 10: Paginación de Datos con Spring Boot

**Autor:** [Tu Nombre Aquí]
**Materia:** Programación y Plataformas Web

## Descripción
Implementación de paginación (`Page` y `Slice`), ordenamiento y filtros avanzados en una API REST usando Spring Data JPA. El objetivo es optimizar la transferencia de datos y mejorar la experiencia de usuario mediante consultas eficientes a PostgreSQL.

---

## 9. Resultados y Evidencias

### 9.1. Datos para revisión
Para cumplir con el requerimiento de volumen de datos, se implementó un `DataSeeder` que genera automáticamente:
- **1000 Productos** con precios y fechas variadas.
- **5 Usuarios** de prueba.
- Múltiples categorías asignadas aleatoriamente.

### 9.2. Evidencias de Funcionamiento

#### 1. Page Response (Paginación Completa)
Se verifica que la respuesta incluye metadatos totales (`totalElements`, `totalPages`), ideal para tablas de administración.
- **Endpoint:** `GET /api/products?page=0&size=5`

![Evidencia Page](./capturas/page.jpeg) 

#### 2. Slice Response (Paginación Ligera)
Se verifica que la respuesta **NO** incluye el conteo total, solo la bandera `hasNext`. Esto optimiza el rendimiento para scroll infinito.
- **Endpoint:** `GET /api/products/slice?page=0&size=5`

![Evidencia Slice](./capturas/slice.jpeg)

#### 3. Filtros + Paginación
Se comprueba la capacidad de filtrar por nombre (`Laptop`) y paginar los resultados simultáneamente.
- **Endpoint:** `GET /api/products/search?name=Laptop&page=0&size=3`

![Evidencia Search](./capturas/search.jpeg)

#### 4. Ordenamiento
Se verifica el ordenamiento descendente por precio. El primer ítem muestra el precio más alto.
- **Endpoint:** `GET /api/products?sort=price,desc&page=0&size=5`

![Evidencia Sort](./capturas/sort.jpeg)

![Evidencia Sort](./capturas/sort2.jpeg)

### 9.3. Evidencias de Performance

Comparativa de tiempos de respuesta. Se observa que `Slice` tiende a ser más rápido o igual que `Page` al evitar la consulta `COUNT(*)`.

![Evidencia Performance](./capturas/performance.jpeg)

![Evidencia Performance](./capturas/performance2.jpeg)


---

## Conclusiones
1. **Optimización:** El uso de `Slice` reduce la carga en la base de datos al evitar el conteo total de registros.
2. **Flexibilidad:** La API soporta combinaciones complejas de filtros, ordenamiento y paginación en una sola consulta JPQL dinámica.
3. **Experiencia de Usuario:** La paginación permite manejar grandes volúmenes de datos (1000+) sin bloquear el cliente ni saturar la red.



# Práctica 11: Autenticación y Autorización con Spring Security y JWT 🔐

## 👨‍💻 Información del Estudiante
* **Nombre:** [Ariel Calle]
* **Materia:** Programación y Plataformas Web
* **Fecha:** 23 de Enero, 2026

---

## 📝 Descripción
En esta práctica se implementó la seguridad completa de la API utilizando **Spring Security 6** y **JSON Web Tokens (JWT)**. El sistema ahora es *Stateless* y protege los endpoints basándose en roles.

### ✅ Características Implementadas
1.  **Autenticación JWT:** Generación de tokens seguros al hacer login.
2.  **Manejo de Roles:**
    * `ROLE_ADMIN`: Acceso total.
    * `ROLE_USER`: Acceso limitado.
3.  **Protección de Endpoints:**
    * `/auth/**`: Público (Login/Registro).
    * `/products/**`: Privado (Requiere Token).
4.  **Passwords Seguros:** Encriptación con **BCrypt**.
5.  **Manejo de Errores:** Respuestas 401 (Unauthorized) personalizadas en JSON.

---

## 🚀 Guía de Pruebas (Credenciales)

El sistema cuenta con un **DataInitializer** que carga usuarios por defecto:

| Rol | Email | Password |
| :--- | :--- | :--- |
| **ADMIN** 👑 | `admin@correo.com` | `admin123` |
| **USER** 👤 | `user@correo.com` | `user123` |

---

## 📸 Evidencias de Funcionamiento

### 1. Login Exitoso (Obtención del Token)
> Se verifica que el endpoint `/auth/login` devuelve el token JWT y los roles del usuario.

![Captura de Login](capturas/1_login.jpeg) 

### 2. Registro de Nuevo Usuario
> Se verifica la creación de un usuario nuevo en `/auth/register` recibiendo su token automáticamente.

![Captura de Registro](capturas/2_registro.jpeg) 

### 3. Acceso Permitido (Con Token)
> Listado de productos exitoso enviando el Header `Authorization: Bearer ...`.

![Captura Productos OK](capturas/3_productos_token.jpeg)

### 4. Seguridad: Acceso Denegado (Sin Token)
> El sistema rechaza el acceso devolviendo un JSON personalizado con error 401.

![Captura Error 401](capturas/4_error_401.jpeg)

---
---


# Práctica 12: Protección de Endpoints con Roles (@PreAuthorize) 🛡️

## 👨‍💻 Información del Estudiante
* **Nombre:** [Ariel Calle]
* **Materia:** Programación y Plataformas Web
* **Fecha:** 26 de Enero, 2026

---

## 📝 Descripción
En esta práctica se implementó la **Autorización basada en Roles** para proteger endpoints sensibles. Se configuró Spring Security para habilitar la seguridad a nivel de métodos y se diferenciaron los accesos entre Administradores y Usuarios.

### ✅ Características Implementadas
1.  **Seguridad por Métodos:** Activación de `@EnableMethodSecurity`.
2.  **Protección Granular:** Uso de `@PreAuthorize("hasRole('ADMIN')")` en el endpoint de listado completo.
3.  **Diferenciación de Rutas:**
    * `GET /api/products` 🔒: Solo para **ADMIN** (Lista completa sin paginar).
    * `GET /api/products/paginated` 🔓: Para **Cualquier Usuario Autenticado** (Lista paginada).
4.  **Manejo de Excepciones de Seguridad:** Implementación de `GlobalExceptionHandler` para capturar `AuthorizationDeniedException` y devolver un **403 Forbidden** limpio en JSON (en lugar de un error 500).

---

## 🚀 Guía de Pruebas (Credenciales)

| Rol | Email | Password | Permisos |
| :--- | :--- | :--- | :--- |
| **ADMIN** 👑 | `admin@correo.com` | `admin123` | Acceso Total (`/api/products`) |
| **USER** 👤 | `nuevo@test.com` | `123456` | Acceso Limitado (`/api/products/paginated`) |

---

## 📸 Evidencias de Funcionamiento

### 1. Seguridad Activa: Acceso Denegado (403 Forbidden)
> Se verifica que un **Usuario Normal** (ROLE_USER) **NO puede acceder** al endpoint administrativo `/api/products`. El sistema devuelve un error 403 controlado.

![Acceso Denegado 403](capturas/denegado.jpeg)

### 2. Acceso Administrativo Permitido
> Se verifica que el **ADMIN** (ROLE_ADMIN) **SÍ tiene acceso** al listado completo en `/api/products`.

![Acceso Admin OK](capturas/admin.jpeg)

### 3. Acceso a Endpoint Público (Paginado)
> Se verifica que el **Usuario Normal** puede acceder correctamente al endpoint `/api/products/paginated` diseñado para uso general.

![Acceso Publico OK](capturas/public.jpeg) 

---
---



# Práctica 13: Validación de Ownership (Propiedad de Recursos) 🔒

## 👨‍💻 Información del Estudiante
* **Nombre:** Ariel Calle
* **Materia:** Programación y Plataformas Web
* **Fecha:** 26 de Enero, 2026

---

## 📝 Descripción
En esta práctica se implementó la seguridad a nivel de **Propiedad (Ownership)**. Ahora el sistema valida no solo que el usuario esté autenticado o tenga un rol, sino que sea el **verdadero dueño** del recurso antes de permitirle modificarlo o eliminarlo.

### ✅ Reglas de Negocio Implementadas
1.  **Protección de Datos:** Un usuario (ROLE_USER) solo puede editar/eliminar los productos que él mismo creó.
2.  **Bloqueo de Terceros:** Si un usuario intenta modificar un producto ajeno, el sistema lo detecta y lanza una excepción de seguridad.
3.  **Superusuario (Admin):** Los usuarios con rol **ADMIN** o **MODERATOR** tienen permiso global para gestionar cualquier recurso, independientemente de quién sea el dueño.
4.  **Manejo de Errores:** Se retorna un código de estado **403 Forbidden** con un mensaje claro (`"No puedes modificar productos ajenos"`) cuando falla la validación.

---

## 🚀 Guía de Pruebas (Escenario "El Envidioso")

Para validar la seguridad, se plantearon 3 actores:

| Actor | Rol | Acción | Resultado Esperado |
| :--- | :--- | :--- | :--- |
| **Juan Dueño** | USER | Crea un producto | ✅ 201 Created |
| **Pedro Envidioso** | USER | Intenta borrar el producto de Juan | 🛑 **403 Forbidden** |
| **El Jefe** | ADMIN | Borra el producto de Juan | ✅ 200 OK / 204 No Content |

---

## 📸 Evidencias de Funcionamiento

### 1. Creación del Recurso (Dueño Original)
> El usuario "Juan Dueño" crea un producto legítimamente. El sistema le asigna la propiedad.

![Creacion Producto](capturas/creacion.jpeg)

### 2. Prueba de Seguridad: Intento de Acceso Ilegal
> El usuario "Pedro Envidioso" intenta eliminar el producto ID 1001 que pertenece a Juan.
> **Resultado:** El sistema bloquea la acción y devuelve **403 Forbidden**.

![Acceso Denegado 403](capturas/fallido.jpeg)

### 3. Acceso Administrativo (Override)
> El usuario Administrador interviene y elimina el producto. Al tener privilegios elevados, el sistema omite la validación de propiedad.

![Admin Delete OK](capturas/eliminado.jpeg)

---
---