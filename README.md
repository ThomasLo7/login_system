# Sistema de login y registro — Spring Boot 3.5 + Spring Security 6 + Thymeleaf

## Nombre del estudiante: Thomas Becerra Lozano

## Estructura del proyecto

```
login-system/
├── pom.xml
└── src/main/
    ├── java/com/example/login/
    │   ├── LoginSystemApplication.java
    │   ├── config/
    │   │   ├── SecurityConfig.java        # SecurityFilterChain + BCrypt
    │   │   └── DataInitializer.java       # roles + admin de prueba
    │   ├── controller/
    │   │   ├── AuthController.java        # /login y /registro
    │   │   └── HomeController.java        # / y /home (protegidas)
    │   ├── dto/
    │   │   └── RegistroDto.java           # formulario + validaciones
    │   ├── model/
    │   │   ├── Rol.java
    │   │   └── Usuario.java
    │   ├── repository/
    │   │   ├── RolRepository.java
    │   │   └── UsuarioRepository.java
    │   └── service/
    │       └── UsuarioService.java        # UserDetailsService + registro
    └── resources/
        ├── application.properties         # H2 en memoria (por defecto)
        ├── application-mysql.properties   # perfil MySQL
        ├── static/css/styles.css
        └── templates/
            ├── login.html
            ├── registro.html
            └── home.html
```

## Requisitos

- JDK 17 o superior
- Maven 3.9+

## Ejecutar (H2, sin instalar nada más)

```bash
mvn spring-boot:run
```

Abre <http://localhost:8080>. Sin sesión te redirige a `/login`.

Usuario administrador de prueba (lo crea `DataInitializer`):

| Correo           | Contraseña |
|------------------|------------|
| `admin@demo.com` | `Admin1234` |


