# Guia de depuracion

## Objetivo

Comprobar paso a paso como se calcula el total de horas semanales cuando un usuario crea o modifica un registro.

## 1. Donde poner el punto de ruptura

Abrir la clase:

`src/main/java/com/example/Trabajo_Springboot/servicio/RegistroHorasService.java`

Poner un breakpoint dentro del metodo `calcularTotalHoras(List<DiaHoras> dias)`, en la linea donde se realiza el `stream()` que suma las horas. Tambien se puede poner otro breakpoint en `normalizarHoras(BigDecimal horas)` para comprobar cada valor diario.

## 2. Como ejecutar la aplicacion en modo Debug

En IntelliJ IDEA:

1. Abrir el proyecto Maven.
2. Abrir la clase `TrabajoSpringbootApplication`.
3. Pulsar el boton Debug.
4. Esperar a que la aplicacion arranque en `http://localhost:8082`.

En Eclipse:

1. Click derecho sobre el proyecto.
2. Seleccionar Debug As.
3. Elegir Spring Boot App o Java Application.
4. Esperar el arranque en `http://localhost:8082`.

## 3. Accion para detenerse en el breakpoint

1. Abrir `http://localhost:8082`.
2. Iniciar sesion con un usuario.
3. Entrar en Mis horas.
4. Crear un registro semanal.
5. Introducir horas por dia.
6. Pulsar Guardar.

La ejecucion se detendra cuando el controlador llame al servicio y el metodo calcule el total semanal.

## 4. Como avanzar paso a paso

- Usar Step Over para pasar de una linea a la siguiente.
- Usar Step Into para entrar en `normalizarHoras`.
- Usar Resume para continuar hasta el siguiente breakpoint o terminar la peticion.

## 5. Variables a inspeccionar

- `dias`
- `diaHoras.diaSemana`
- `diaHoras.horas`
- horas del lunes
- horas del martes
- horas del miercoles
- horas del jueves
- horas del viernes
- horas del sabado
- horas del domingo
- `totalHoras`
- `registro.estado`
- `registro.usuario.email`
- usuario autenticado recibido desde `Authentication`

## 6. Error que se puede detectar

Si se introduce una hora negativa, por ejemplo lunes = -3, el total semanal podria calcularse mal o quedar por debajo de cero.

Tambien se puede detectar que un dia tenga mas de 24 horas, por ejemplo lunes = 25, lo que no es valido en un registro diario.

## 7. Solucion aplicada

La validacion se realiza en `RegistroHorasService.normalizarHoras`:

- No permite horas negativas.
- No permite mas de 24 horas en un dia.
- Normaliza las horas a dos decimales.

Tambien se reforzo el formulario con validaciones en `RegistroHorasDTO` y atributos `min="0"` y `max="24"` en la vista `horas/form.html`.
