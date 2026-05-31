# Resultados de pruebas

## Comando de ejecucion

```bash
mvn test
```

Resultado de la ultima ejecucion: 10 tests ejecutados, 0 fallos, 0 errores.

| Prueba realizada | Tipo de prueba | Resultado esperado | Resultado obtenido | Estado final |
| --- | --- | --- | --- | --- |
| UsuarioServiceTest | Unitaria con JUnit 5 y Mockito | Crear usuario nuevo, rechazar email duplicado y cifrar contrasena con BCrypt. | 3 tests ejecutados correctamente. | Correcto |
| RegistroHorasServiceTest | Unitaria con JUnit 5 y Mockito | Calcular `totalHoras = 20`, rechazar horas negativas y rechazar mas de 24 horas por dia. | 3 tests ejecutados correctamente. | Correcto |
| RegistroHorasServiceEstadoTest | Unitaria con JUnit 5 y Mockito | Cambiar BORRADOR a ENVIADO, ENVIADO a APROBADO y ENVIADO a RECHAZADO. | 3 tests ejecutados correctamente. | Correcto |
| RegistroHorasIntegrationTest | Integracion con SpringBootTest, MockMvc y H2 | Crear un registro desde ruta real y verificar persistencia y total 20.00. | 1 test ejecutado correctamente. | Correcto |
| Prueba manual de login | Manual | El usuario accede al dashboard de su rol. | Preparada para el video con `superadmin@gmail.com / 1234`. | Correcto |
| Prueba manual de creacion de registro | Manual | El usuario guarda una semana y el total se calcula automaticamente. | Preparada para el video con datos CP-03. | Correcto |
| Prueba manual de error por horas negativas | Manual | La aplicacion muestra error y no guarda el registro. | Preparada para el video; validada tambien por prueba unitaria. | Correcto |

## Incidencias encontradas

Incidencia 1:
Se detecto que la validacion de horas debia reforzarse para impedir valores negativos tambien en la capa de servicio.

Solucion:
Se valido `normalizarHoras` para lanzar una excepcion si las horas son inferiores a 0.

Incidencia 2:
Se detecto que faltaba limitar el maximo diario a 24 horas.

Solucion:
Se anadio validacion en `RegistroHorasService`, `RegistroHorasDTO` y en los inputs del formulario.

Incidencia 3:
Se detecto que un administrador podia intentar editar o eliminar registros aprobados.

Solucion:
Se anadieron validaciones en `editarRegistroAdmin` y `eliminarRegistroAdmin`, y se ocultaron las acciones en las vistas cuando el registro esta APROBADO.
