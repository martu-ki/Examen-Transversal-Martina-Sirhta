# Examen Transversal · Registro de mascotas de un refugio

Guion de **15 minutos para dos personas**. La demostración sigue a Luna desde su registro hasta su eliminación como dato de prueba.

| Minuto | Expone | Tema |
|---|---|---|
| 0:00–1:00 | Persona 1 | Propósito del proyecto |
| 1:00–3:30 | Persona 1 | Por qué es MVC y cómo funciona el modelo |
| 3:30–5:00 | Persona 1 | Interfaz JavaFX |
| 5:00–7:30 | Persona 1 | Demostración de registro y búsqueda |
| 7:30–9:30 | Persona 2 | Controlador, validación y trabajo en segundo plano |
| 9:30–12:00 | Persona 2 | DAO, JDBC y Oracle |
| 12:00–14:00 | Persona 2 | Demostración de edición y eliminación |
| 14:00–15:00 | Persona 2 | Cierre |

## Persona 1 · Qué hace la aplicación y cómo se usa

### 0:00–1:00 · Propósito

**En pantalla.** Título del proyecto y ventana principal.

> Nuestro proyecto es una aplicación de escritorio para administrar el registro de mascotas de un refugio. Permite consultar, buscar, registrar, editar y eliminar perros y gatos. La interfaz está hecha con JavaFX y los datos se guardan en Oracle mediante JDBC. Para explicar cómo funciona, vamos a seguir el registro de una mascota desde el formulario hasta la base de datos.

### 1:00–3:30 · Por qué es MVC y cómo funciona el modelo

| Componente | Archivo o clase | Responsabilidad |
|---|---|---|
| Modelo | `Mascota`, `Perro` y `Gato` | Representa los datos de las mascotas. |
| Vista | `main-view.fxml` | Define la tabla, el buscador, el formulario y los botones. |
| Controlador | `MainController` | Responde a las acciones del usuario, valida el formulario y actualiza la pantalla. |

> Es MVC porque cada parte tiene una responsabilidad distinta. La vista define lo que vemos, el modelo representa los datos y el controlador coordina lo que ocurre cuando usamos la pantalla. Al presionar Guardar, por ejemplo, el controlador lee el formulario, valida los datos y crea un objeto del modelo. Luego pide al DAO que lo guarde en Oracle y recarga la tabla.
>
> En el modelo, Mascota es una clase abstracta que reúne el identificador, el código y el nombre. Perro y Gato heredan esos datos. Cada subclase tiene un peso y devuelve su tipo mediante getTipo(). Así, una misma tabla puede mostrar perros y gatos a partir de una lista de Mascota.
>
> El DAO complementa esta organización. Se encarga de consultar y guardar los datos en Oracle. El controlador puede llamar a operaciones como insertar o actualizar sin escribir SQL en la interfaz.

### 3:30–5:00 · Interfaz JavaFX

**En pantalla.** Señalen la tabla, el buscador y el formulario. Cambien el tipo en el selector.

> Al iniciar, App carga main-view.fxml. Este archivo define la pantalla y enlaza sus controles con MainController. Cuando elegimos Perro o Gato, aparece el campo de peso correspondiente. Al seleccionar una fila, sus datos se cargan en el formulario. La columna Resultado muestra el peso en la versión actual.

### 5:00–7:30 · Demostración de registro y búsqueda

1. Presionen **Nuevo** e ingresen código **P-015**, nombre **Luna**, tipo **Perro** y peso **8,5**. Usen un código disponible en la base de prueba.
2. Presionen **Guardar** y muestren la fila que aparece en la tabla.
3. Busquen **luna** y luego **P-015**. Limpien el buscador al terminar.

> Vamos a registrar a Luna. Ingresamos su código, el nombre, seleccionamos Perro y escribimos un peso con coma decimal. Al guardar, se recarga la lista y aparece el registro. Podemos encontrarlo por código o por nombre. El filtro funciona aunque escribamos el nombre en minúsculas.

**Transición a la Persona 2.**

> Ya vimos cómo se registra y se encuentra a Luna desde la interfaz. Ahora vamos a explicar qué pasa en el código al presionar Guardar y cómo llega esa información a Oracle.

## Persona 2 · Qué ocurre en el código y en Oracle

### 7:30–9:30 · Controlador y validación

**En pantalla.** Muestren el método `guardar()` de `MainController`.

> MainController lee el código, el nombre, el tipo y el peso. Comprueba que estén completos y que el peso sea un número mayor que cero. El formulario admite coma o punto decimal. Con esos datos, el controlador construye un objeto Perro o Gato.
>
> Si estamos registrando una mascota nueva, llama a insertar. Si hay una fila seleccionada, conserva su identificador y llama a actualizar.
>
> Las operaciones con Oracle se ejecutan en una tarea de JavaFX en segundo plano. Durante la consulta se deshabilitan temporalmente los controles de edición y se muestra el progreso. Al terminar, el controlador actualiza la pantalla o informa el error.

### 9:30–12:00 · DAO, JDBC y Oracle

**En pantalla.** Muestren la interfaz `MascotaDao` y la llamada a `ConexionBD.getConnection()`.

~~~text
Guardar → Validar formulario → Crear Perro o Gato
        → DAO ejecuta INSERT → Oracle genera el identificador
        → DAO consulta los registros → Actualizar la tabla
~~~

> MascotaDao define cuatro operaciones: obtener todos los registros, insertar, actualizar y eliminar. MascotaDaoImpl las implementa con SQL y obtiene las conexiones mediante ConexionBD.getConnection(). Esa clase centraliza la configuración y lee ORACLE_JDBC_URL, ORACLE_USER y ORACLE_PASSWORD desde el entorno.
>
> En Oracle intervienen dos tablas. Mascota almacena los datos de cada animal y una referencia a tipo_mascota, donde se identifican los tipos Perro y Gato. Para guardar a Luna, el DAO busca el identificador del tipo Perro y lo utiliza en el INSERT. El esquema de Oracle debe generar el identificador de la mascota. Al recargar, el DAO consulta ambas tablas y reconstruye los objetos Perro y Gato a partir de las filas.
>
> El DAO usa PreparedStatement para pasar valores como parámetros. Usa try-with-resources para cerrar la conexión y los demás recursos JDBC al terminar cada operación.

### 12:00–14:00 · Demostración de edición y eliminación

1. Seleccionen a **Luna** y muestren cómo se completa el formulario.
2. Cambien el peso a **9,2**. Presionen **Guardar** y muestren el valor actualizado.
3. Seleccionen a Luna nuevamente y presionen **Eliminar**. Muestren la confirmación y eliminen el registro de prueba que acaban de crear.

> Al seleccionar a Luna, el controlador conserva su identificador. El UPDATE usa ese identificador para modificar la fila correcta aunque cambiemos otros datos del formulario. Al eliminar, la aplicación pide confirmación antes de que el DAO ejecute el DELETE. Después, la lista se refresca.

### 14:00–15:00 · Cierre

> Con Luna mostramos el recorrido completo de un registro. JavaFX presenta los controles y los resultados, MainController valida y coordina las acciones, y el DAO ejecuta las consultas en Oracle mediante ConexionBD. La separación de responsabilidades permite, por ejemplo, cambiar el diseño de la pantalla sin reescribir las consultas SQL.

## Preparación de la demostración

- Ensayen ambos bloques de **7 minutos y 30 segundos**, incluida la transición.
- Verifiquen el arranque de JavaFX y la conexión a Oracle en el equipo de la exposición. Confirmen que el esquema de prueba incluya las tablas `mascota` y `tipo_mascota`, los tipos Perro y Gato y la generación del identificador.
- Reserven un código disponible y usen el registro de prueba para editar y eliminar.
- Tengan capturas o un video corto de un ensayo si la conexión no está disponible durante la presentación.

## Si preguntan «¿Por qué es MVC?»

> Porque separamos los datos, la interfaz y las acciones del usuario. Mascota, Perro y Gato forman el modelo. main-view.fxml define la vista y MainController coordina las acciones. Al guardar, el controlador valida los datos, crea el objeto del modelo, llama al DAO para persistirlo en Oracle y actualiza la tabla.
