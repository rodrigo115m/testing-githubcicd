## ✅ Requisitos oficiales abordados – Evaluación Java

### Funcionales
- [x] Exponer un endpoint **POST** `/api/users/register` que reciba un JSON con usuario y teléfonos
- [x] Validar formato de correo (`aaaaaaa@dominio.cl`)
- [x] Validar formato de contraseña (una mayúscula, minúsculas, y dos números)
- [x] Retornar campos:
    - `id` (UUID)
    - `created`, `modified`, `lastLogin`
    - `token` (JWT)
    - `isActive`
- [x] Responder error `"El correo ya está registrado"` si ya existe
- [x] Mensajes de error en formato JSON: `{ "mensaje": "error..." }`
- [x] CRUD de usuario con endpoints:
    - **GET** `/api/users/{id}`
    - **PUT** `/api/users/{id}`
    - **PATCH** `/api/users/{id}`
    - **DELETE** `/api/users/{id}` (soft delete → `isActive = false`)
- [x] Autenticación con **JWT**:
    - Solo el usuario dueño del `UUID` puede acceder a sus propios endpoints si presenta su **Bearer Token** válido.

---

### Técnicos
- [x] Proyecto con **Spring Boot**
- [x] Java 8+ (implementado con Java 17)
- [x] Base de datos en memoria **H2**
- [x] Persistencia con **Hibernate / JPA**
- [x] Build con **Gradle**
- [x] Servidor embebido **Tomcat**
- [x] Repositorio público (GitHub)
- [x] Diagrama de solución incluido
- [x] Pruebas unitarias y de integración básicas

---

### Requisitos deseables
- [x] Autenticación con **JWT** (implementado en todos los endpoints protegidos)
- [x] Documentación con **Swagger UI** (`/swagger-ui/index.html`)  
