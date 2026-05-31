# Guia para video demo

Duracion recomendada: entre 5 y 10 minutos.

## 0:00 - 0:45 Presentacion del proyecto

Mostrar el nombre del proyecto: Trabajo_Springboot.

Texto sugerido:

"En este video voy a mostrar la verificacion y pruebas de una aplicacion Spring Boot para la gestion de horas semanales en una empresa. La app permite crear usuarios, registrar horas, consultar datos y aprobar o rechazar registros."

Comentar:

- Objetivo de la aplicacion.
- Problema que resuelve.
- Tecnologias usadas: Spring Boot, Spring MVC, Spring Data JPA, Spring Security, Thymeleaf, MySQL, H2, JUnit 5, Mockito y Maven.

## 0:45 - 2:00 Mostrar la aplicacion funcionando

1. Abrir `http://localhost:8082`.
2. Iniciar sesion con:
   - email: `superadmin@gmail.com`
   - password: `1234`
3. Mostrar el dashboard.
4. Entrar en Usuarios.
5. Mostrar el listado de usuarios.
6. Crear un usuario nuevo con:
   - nombre: Juan
   - apellidos: Perez
   - email: `juan.perez@empresa.com`
   - password: `1234`
   - rol: USUARIO
   - activo: true

## 2:00 - 3:30 Mostrar registro de horas

1. Entrar como usuario.
2. Abrir Mis horas.
3. Crear registro semanal.
4. Introducir:
   - lunes: 4
   - martes: 5
   - miercoles: 3
   - jueves: 6
   - viernes: 2
   - sabado: 0
   - domingo: 0
5. Guardar.
6. Mostrar que aparece en el listado.
7. Mostrar que el total calculado es 20.

## 3:30 - 4:30 Mostrar gestion de registros

1. Entrar como SuperAdmin.
2. Ir a Revision.
3. Ver registros enviados.
4. Aprobar o rechazar un registro.
5. Explicar que los registros aprobados no se pueden editar ni eliminar.

## 4:30 - 6:00 Mostrar pruebas automaticas

Abrir terminal y ejecutar:

```bash
mvn test
```

Explicar:

- `UsuarioServiceTest`: creacion de usuario, email duplicado y BCrypt.
- `RegistroHorasServiceTest`: calculo de horas y validaciones.
- `RegistroHorasServiceEstadoTest`: cambios de estado.
- `RegistroHorasIntegrationTest`: ruta real con MockMvc, servicio, repositorio y H2.

Mostrar que el resultado es:

```text
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
```

## 6:00 - 7:30 Mostrar depurador

1. Abrir `RegistroHorasService`.
2. Poner breakpoint en `calcularTotalHoras` o `normalizarHoras`.
3. Ejecutar la aplicacion en modo Debug.
4. Crear o modificar un registro.
5. Mostrar que el programa se detiene.
6. Inspeccionar:
   - horas de cada dia
   - `totalHoras`
   - `estado`
   - usuario autenticado
7. Avanzar paso a paso con Step Over y Step Into.

## 7:30 - 8:30 Explicar error detectado

Texto sugerido:

"Durante las pruebas se detecto que podian introducirse horas negativas o mas de 24 horas en un dia. Para solucionarlo se anadio una validacion que impide guardar registros con valores inferiores a cero o superiores a 24."

## 8:30 - 9:30 Mostrar README y memoria

1. Abrir `README.md`.
2. Abrir `docs/memoria-pruebas.md`.
3. Mostrar `docs/casos-prueba.md`.
4. Mostrar `docs/resultados-pruebas.md`.

## 9:30 - 10:00 Conclusion

Texto sugerido:

"Con estas pruebas se comprueba que la aplicacion funciona correctamente, que la logica de negocio esta verificada y que se cumple el resultado de aprendizaje RA3: Verifica el funcionamiento de programas disenando y realizando pruebas."
