# Gestor de Tareas

Aplicación de consola en Java 21 para gestionar tareas: crearlas,
listarlas, filtrarlas, editarlas, marcarlas como completadas y
eliminarlas.

Proyecto de aprendizaje construido desde cero, sin frameworks ni
librerías externas — solo Java y su librería estándar.

## Cómo ejecutarlo

Necesitas tener instalado un JDK 21 o superior.

```bash
git clone https://github.com/MerlinLpz/proyecto1-tareas.git
cd proyecto1-tareas
javac *.java
java Main
```

## Funcionalidades

- Crear tareas con título, descripción, prioridad y fecha de entrega
- Listar todas, solo pendientes o solo completadas
- Listar ordenadas por urgencia
- Marcar como completada / pendiente
- Editar cualquier campo editable
- Eliminar con confirmación previa

## Estructura

| Clase | Responsabilidad |
|---|---|
| `Prioridad` | Enum con los niveles BAJA, MEDIA y ALTA |
| `Tarea` | Modelo de una tarea, con sus reglas de validación |
| `GestorTareas` | Colección de tareas: CRUD, filtros y ordenación |
| `Main` | Menú interactivo de consola |

## Decisiones de diseño

**Objeto siempre válido.** Una `Tarea` no puede existir en un estado
inválido: el constructor valida y lanza `IllegalArgumentException` si
los datos no cumplen las reglas.

**Campos inmutables donde corresponde.** El `id` y la `fechaCreacion`
son `final`: si cambiaran, dejaría de ser la misma tarea. El compilador
impide incluso escribir un setter para ellos.

**Operaciones con nombre de negocio.** No existe `setCompletada()`,
existe `completar()`, que devuelve un `boolean` indicando si hubo
cambio real. Quien llama decide qué hacer con esa información.

**Copia defensiva.** `listarTodas()` devuelve una copia de la lista
interna, para que nadie pueda vaciarla desde fuera saltándose los
métodos del gestor.

**Optional en lugar de null.** `buscarPorId()` devuelve
`Optional<Tarea>`: la firma avisa de que puede no encontrar nada, y
el compilador obliga a manejar ese caso.

**Separación de responsabilidades.** `Main` no contiene lógica de
negocio: solo lee del teclado y muestra resultados.

## Conceptos de Java aplicados

Encapsulamiento · `enum` · `static final` · excepciones propias ·
`try/catch` · colecciones y genéricos · `Optional` · Streams y lambdas ·
`Comparator` · `record` · `LocalDate`

## Próximos pasos

- Migrar a Maven con estructura `src/main/java`
- Añadir tests con JUnit 5
- Persistencia en base de datos
- Convertirlo en API REST con Spring Boot
