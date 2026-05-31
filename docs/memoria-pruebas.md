# Memoria de pruebas y verificacion

## 1. Introduccion

Esta memoria documenta la verificacion de una aplicacion Spring Boot para gestionar horas semanales de usuarios de una empresa. El objetivo es comprobar que la aplicacion funciona correctamente mediante casos de prueba, pruebas unitarias, prueba de integracion y depuracion.

## 2. Descripcion de la aplicacion

La aplicacion Trabajo_Springboot permite:

- Login de usuarios con Spring Security.
- Gestion de usuarios creados por un SuperAdmin o Admin segun permisos.
- Creacion y edicion de registros semanales de horas.
- Detalle diario de horas de lunes a domingo.
- Envio, aprobacion y rechazo de registros.
- Persistencia en base de datos MySQL en ejecucion normal.
- Pruebas con base de datos H2 en memoria.

## 3. Casos de prueba

| ID | Caso de prueba | Que se prueba | Datos de entrada | Pasos | Resultado esperado | Resultado obtenido | Estado: Correcto / Error |
| --- | --- | --- | --- | --- | --- | --- | --- |
| CP-01 | Alta de usuario | El SuperAdmin crea un usuario nuevo. | Juan Perez, juan.perez@empresa.com, password 1234, rol USUARIO, activo true. | Login como SuperAdmin, Usuarios, Crear usuario, Guardar. | El usuario aparece en el listado y queda guardado. | Correcto. | Correcto |
| CP-02 | Login de usuario | Usuario registrado inicia sesion. | Email existente y contrasena correcta. | Abrir login, introducir credenciales, enviar. | Acceso al dashboard del rol. | Correcto. | Correcto |
| CP-03 | Alta de registro semanal | Usuario crea una semana con horas por dia. | 4, 5, 3, 6, 2, 0, 0 horas. | Mis horas, Nuevo registro, rellenar y guardar. | Se guarda `totalHoras = 20`. | Correcto. | Correcto |
| CP-04 | Modificacion de registro | Usuario modifica BORRADOR o RECHAZADO. | Martes pasa de 5 a 6 horas. | Editar registro y guardar. | Total pasa de 20 a 21. | Correcto. | Correcto |
| CP-05 | Borrado de registro | Usuario elimina BORRADOR propio. | ID de registro BORRADOR. | Mis horas, Eliminar. | El registro desaparece. | Correcto. | Correcto |
| CP-06 | Error en datos | No permite horas negativas. | Lunes = -3. | Guardar registro con valor negativo. | Error de validacion y no guarda. | Correcto. | Correcto |
| CP-07 | Aprobacion admin | Admin o SuperAdmin aprueba ENVIADO. | Registro ENVIADO. | Revision, Aprobar. | Estado cambia a APROBADO. | Correcto. | Correcto |

## 4. Pruebas unitarias

Se implementaron tres clases principales de pruebas unitarias:

- `UsuarioServiceTest`: comprueba la creacion de usuario, el bloqueo de email duplicado y el cifrado BCrypt de la contrasena.
- `RegistroHorasServiceTest`: comprueba el calculo de horas semanales y las validaciones de horas negativas y mas de 24 horas en un dia.
- `RegistroHorasServiceEstadoTest`: comprueba cambios de estado entre BORRADOR, ENVIADO, APROBADO y RECHAZADO.

Estas pruebas usan JUnit 5 y Mockito para aislar la logica de negocio.

## 5. Prueba de integracion

Se implemento `RegistroHorasIntegrationTest` con:

- `@SpringBootTest`
- `@AutoConfigureMockMvc`
- `@ActiveProfiles("test")`
- H2 en memoria
- `@WithMockUser`

La prueba crea un usuario de integracion, realiza un `POST /mis-horas`, guarda un registro semanal y verifica en repositorio que el total es 20.00, el estado es BORRADOR y existen 7 detalles diarios.

## 6. Depuracion

El breakpoint recomendado se coloca en `RegistroHorasService.calcularTotalHoras` o en `normalizarHoras`.

Durante la depuracion se inspeccionan:

- Horas de lunes a domingo.
- `totalHoras`.
- `estado`.
- Usuario autenticado.
- Lista `dias`.

Error detectado:
Si se introduce una hora negativa o superior a 24, el registro no debe guardarse.

Solucion aplicada:
Se anadieron validaciones en servicio, DTO y formulario para impedir valores no validos.

## 7. Resultados obtenidos

| Prueba | Tipo | Resultado obtenido | Estado |
| --- | --- | --- | --- |
| UsuarioServiceTest | Unitaria | 3 tests correctos | Correcto |
| RegistroHorasServiceTest | Unitaria | 3 tests correctos | Correcto |
| RegistroHorasServiceEstadoTest | Unitaria | 3 tests correctos | Correcto |
| RegistroHorasIntegrationTest | Integracion | 1 test correcto | Correcto |
| Login | Manual | Preparado para video con usuario inicial | Correcto |
| Creacion de registro | Manual | Preparado para video y validado por integracion | Correcto |
| Horas negativas | Manual/unitaria | Bloqueado por validacion | Correcto |

Comando ejecutado:

```bash
mvn test
```

Resultado:

```text
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## 8. Incidencias encontradas

Incidencia 1:
Se detecto que el sistema debia reforzar la validacion contra horas negativas.

Solucion:
Se anadio validacion en `RegistroHorasService.normalizarHoras` y en `RegistroHorasDTO`.

Incidencia 2:
Se detecto que no estaba documentado ni probado el limite de 24 horas por dia.

Solucion:
Se anadio validacion en servicio, DTO y formulario, y una prueba unitaria.

Incidencia 3:
Se detecto que las acciones administrativas sobre registros aprobados debian restringirse.

Solucion:
Se impidio editar o eliminar registros APROBADOS y se ocultaron botones en las vistas.

## 9. Conclusion

La aplicacion queda verificada mediante pruebas unitarias, una prueba de integracion, casos de prueba documentados y una guia de depuracion. Con ello se demuestra el resultado de aprendizaje RA3:

"Verifica el funcionamiento de programas disenando y realizando pruebas."
