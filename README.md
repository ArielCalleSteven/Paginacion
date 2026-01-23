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