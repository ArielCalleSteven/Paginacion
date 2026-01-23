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