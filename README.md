# Trabajo_Springboot

## Descripcion

Trabajo_Springboot es una aplicacion Spring Boot para la gestion de horas semanales de usuarios en una empresa.

Permite:

- Login con Spring Security.
- Alta y gestion de usuarios por SuperAdmin o Admin.
- Creacion de registros semanales de horas.
- Detalle de horas por dia.
- Envio, aprobacion y rechazo de registros.
- Validacion de datos de horas y fechas.
- Persistencia en MySQL.
- Pruebas automaticas con JUnit 5, Mockito, MockMvc y H2.

## Tecnologias usadas

- Java 17
- Spring Boot 3.3.5
- Spring Web MVC
- Spring Data JPA
- Spring Security
- Thymeleaf
- Bootstrap y Bootstrap Icons
- MySQL
- H2 para pruebas
- JUnit 5
- Mockito
- MockMvc
- Maven

## Configuracion de base de datos MySQL

Crear la base de datos:

```sql
CREATE DATABASE Trabajo_Springboot CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Configuracion principal en `src/main/resources/application.properties`:

```properties
spring.application.name=Trabajo_Springboot
server.port=8082

spring.datasource.url=jdbc:mysql://localhost:3306/Trabajo_Springboot?serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

Si tu MySQL usa otra contrasena, cambia `spring.datasource.username` y `spring.datasource.password`.

## Usuario inicial

El `DataLoader` crea estos usuarios si no existen:

| Email | Password | Rol | Observacion |
| --- | --- | --- | --- |
| superadmin@gmail.com | 1234 | SUPERADMIN | Usuario principal de administracion |
| usuario@gmail.com | 1234 | USUARIO | Usuario de prueba, debe cambiar password |

## Como ejecutar la aplicacion

Instalar y compilar:

```bash
mvn clean install
```

Arrancar:

```bash
mvn spring-boot:run
```

Abrir:

```text
http://localhost:8082
```

## Como ejecutar las pruebas

```bash
mvn test
```

Las pruebas usan el perfil `test` y una base H2 en memoria configurada en:

`src/test/resources/application-test.properties`

La ultima ejecucion realizada obtuvo:

```text
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Pruebas implementadas

| Clase | Tipo | Que comprueba |
| --- | --- | --- |
| `UsuarioServiceTest` | Unitaria | Alta de usuario, email duplicado y cifrado BCrypt. |
| `RegistroHorasServiceTest` | Unitaria | Calculo total de horas, horas negativas y limite de 24 horas por dia. |
| `RegistroHorasServiceEstadoTest` | Unitaria | Cambio de estado BORRADOR a ENVIADO, ENVIADO a APROBADO y ENVIADO a RECHAZADO. |
| `RegistroHorasIntegrationTest` | Integracion | Peticion real `POST /mis-horas` con MockMvc, servicio, repositorio y H2. |

## Validaciones importantes

- No permitir emails duplicados.
- Cifrar contrasenas con BCrypt.
- No permitir horas negativas.
- No permitir mas de 24 horas en un dia.
- No permitir total semanal negativo.
- No permitir que un usuario modifique registros de otro usuario.
- No permitir editar registros aprobados.
- No permitir eliminar registros aprobados.
- No permitir que un ADMIN modifique o elimine al SUPERADMIN.
- Validar que `fechaFinSemana` no sea anterior a `fechaInicioSemana`.
- Aprobar o rechazar solo registros en estado ENVIADO.

## Estructura del proyecto

```text
src/main/java/com/example/Trabajo_Springboot
|-- TrabajoSpringbootApplication.java
|-- config
|   |-- DataLoader.java
|   |-- PasswordChangeFilter.java
|   `-- SecurityConfig.java
|-- controlador
|   |-- AuthController.java
|   |-- DashboardController.java
|   |-- RegistroHorasController.java
|   `-- UsuarioController.java
|-- dominio
|   |-- DiaHoras.java
|   |-- DiaSemana.java
|   |-- EstadoRegistro.java
|   |-- RegistroHoras.java
|   |-- Rol.java
|   `-- Usuario.java
|-- dto
|   |-- RegistroHorasDTO.java
|   `-- UsuarioDTO.java
|-- repositorio
|   |-- DiaHorasRepository.java
|   |-- RegistroHorasRepository.java
|   `-- UsuarioRepository.java
`-- servicio
    |-- CustomUserDetailsService.java
    |-- DiaHorasService.java
    |-- RegistroHorasService.java
    `-- UsuarioService.java

src/test/java/com/example/Trabajo_Springboot
|-- RegistroHorasIntegrationTest.java
`-- servicio
    |-- RegistroHorasServiceEstadoTest.java
    |-- RegistroHorasServiceTest.java
    `-- UsuarioServiceTest.java

docs
|-- casos-prueba.md
|-- guia-depuracion.md
|-- guia-video-demo.md
|-- memoria-pruebas.md
`-- resultados-pruebas.md
```

## Guia rapida para probar manualmente

1. Arrancar MySQL y crear la base de datos `Trabajo_Springboot`.
2. Ejecutar `mvn spring-boot:run`.
3. Abrir `http://localhost:8082`.
4. Iniciar sesion con `superadmin@gmail.com / 1234`.
5. Entrar en Usuarios y crear un usuario nuevo.
6. Cerrar sesion e iniciar como usuario.
7. Entrar en Mis horas y crear un registro semanal.
8. Introducir 4, 5, 3, 6, 2, 0 y 0 horas.
9. Guardar y comprobar que el total es 20.
10. Enviar el registro.
11. Iniciar como SuperAdmin y entrar en Revision.
12. Aprobar o rechazar el registro enviado.
13. Probar una hora negativa o superior a 24 para comprobar la validacion.

## Documentacion de entrega

- `docs/casos-prueba.md`: casos de prueba funcionales.
- `docs/guia-depuracion.md`: guia para usar el depurador.
- `docs/resultados-pruebas.md`: resultados de pruebas automaticas y manuales.
- `docs/memoria-pruebas.md`: memoria preparada para convertir a PDF.
- `docs/guia-video-demo.md`: guion para grabar el video de 5 a 10 minutos.
