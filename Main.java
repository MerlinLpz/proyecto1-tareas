import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

public class Main {

    private static final Scanner sc = new Scanner(System.in);
     private static final GestorTareas gestor = new GestorTareas();

    public static void main(String[] args) {

        boolean continuar = true;

        while (continuar) {
            mostrarMenu();
            String opcion = sc.nextLine().trim();
             
            switch (opcion) {
                case "1" -> crearTarea();
                case "2" -> mostrarLista("TODAS LAS TAREAS", gestor.listarTodas());
                case "3" -> mostrarLista("PENDIENTES", gestor.listarPendientes());
                case "4" -> mostrarLista("COMPLETADAS", gestor.listarCompletadas());
                case "5" -> mostrarLista("POR URGENCIA", gestor.listarPorUrgencia());
                case "6" -> completarTarea();
                case "7" -> editarTarea();
                case "8" -> eliminarTarea();
                case "0" -> {
                    System.out.println("\n ¡Hasta luego, Mier!");
                    continuar = false;
                }
                default -> System.out.println("\n⚠️  Opción no válida: " + opcion);
            }
        }
        sc.close();
    }
    
    private static void mostrarMenu() {
        System.out.println("\n╔══════════════════════════════╗");
        System.out.println("║        GESTOR DE TAREAS     ║");
        System.out.println("╚══════════════════════════════╝");
        System.out.println(" 1. Crear tarea");
        System.out.println(" 2. Listar todas");
        System.out.println(" 3. Listar pendientes");
        System.out.println(" 4. Listar completadas");
        System.out.println(" 5. Listar por urgencia");
        System.out.println(" 6. Completar una tarea");
        System.out.println(" 7. Editar una tarea");
        System.out.println(" 8. Eliminar una tarea");
        System.out.println(" 0. Salir");
        System.out.print("\nElige una opción: ");
   }

   private static void crearTarea() {
       System.out.println("\n--- NUEVA TAREA ---");
       
       System.out.print("Título: ");
       String titulo = sc.nextLine();

       System.out.print("Descripción (opcional): ");
       String descripcion = sc.nextLine();

       System.out.print("Prioridad (BAJA / MEDIA / ALTA): ");
       String textoPrioridad = sc.nextLine().trim().toUpperCase();

       System.out.print("Fecha de entrega AAAA-MM-DD (Enter = sin fecha): "); 
       String textoFechaEntrega = sc.nextLine().trim();

       try {
           Prioridad prioridad = Prioridad.valueOf(textoPrioridad);

           LocalDate fechaEntrega = null;
           if (!textoFechaEntrega.isBlank()) {
               fechaEntrega = LocalDate.parse(textoFechaEntrega);
           }

           Tarea nueva = new Tarea(titulo, descripcion, prioridad, fechaEntrega);
           gestor.agregar(nueva);
           System.out.println("\n✅ Tarea creada: " + nueva);

      } catch(IllegalArgumentException e) {
          System.out.println("\n❌ Prioridad no válida. Escribe BAJA, MEDIA o ALTA.");
      } catch (DateTimeParseException e) {
          System.out.println("\n❌ Fecha no válida. Usa el formato AAAA-MM-DD");
      }
      }

      private static void mostrarLista(String titulo, List<Tarea> lista) {
          System.out.println("\n--- " + titulo + "(" + lista.size() + ")---");
          
          if (lista.isEmpty()) {
              System.out.println(" (No hay tareas que mostrar) ");
              return;
          }

          for (Tarea t : lista) {
              System.out.println(" " + t);
          }
    } 

    private static void completarTarea() {
        System.out.println("\n--- COMPLETAR TAREA ---");
    
        List<Tarea> pendientes = gestor.listarPendientes();
        if (pendientes.isEmpty()) {
            System.out.println(" (No hay teras pendientes)");
            return;
        }
 
        for (Tarea t : pendientes) {
            System.out.println(" " + t);
        }

        Integer id = pedirId();
        if (id == null) {
            return;
        }
        
        gestor.buscarPorId(id).ifPresentOrElse(
        tarea -> {
            if (tarea.completar()) {
                System.out.println("\n✅ Completada : " + tarea);
            } else {
                System.out.println("\n⚠️ La tarea # " + tarea.getId() + " ya estaba completada");
            }
        }, () -> System.out.println("\n ❌ No existe ninguna tarea con el id" + id));
    }

    private static Integer pedirId() {
        System.out.println("\nId de la tarea: ");
        String entrada = sc.nextLine().trim();

        try {
              return Integer.parseInt(entrada);
        } catch (NumberFormatException e) {
            System.out.println("\n❌ '" + entrada + "' no es un número válido");
            return null;
        }
    }

    private static void editarTarea() {
         System.out.println("\n--- EDITAR TAREA ---");
      
         List<Tarea> todas = gestor.listarTodas();
         if (todas.isEmpty()) {
             System.out.println(" (No hay tareas que editar)");
             return;
         }

         for (Tarea t : todas) {
             System.out.println(" " + t);
         }
    
         Integer id = pedirId();
         if (id == null) {
             return;
         }
        
         Optional<Tarea> encontrada = gestor.buscarPorId(id);
         if (encontrada.isEmpty()) {
             System.out.println("\n❌ No existe ninguna tarea con el id " + id);
             return;
         }

         Tarea tarea = encontrada.get();
         System.out.println("\nEditando: " + tarea);
         System.out.println("(pulsa Enter para dejar un campo sin cambios)\n");

         try {
              System.out.print("Título [" + tarea.getTitulo() + "]: ");
              String nuevoTitulo = sc.nextLine().trim();
              if (!nuevoTitulo.isBlank()) {
                  tarea.setTitulo(nuevoTitulo);
              }
 
              System.out.print("Descripción [" + tarea.getDescripcion() + "]: ");
              String nuevaDescripcion = sc.nextLine().trim();
              if (!nuevaDescripcion.isBlank()) {
                  tarea.setDescripcion(nuevaDescripcion);
              }

              System.out.print("Prioridad [" + tarea.getPrioridad() + "]: ");
              String textoPrioridad = sc.nextLine().trim().toUpperCase();
              if (!textoPrioridad.isBlank()) {
                  try {
                       tarea.setPrioridad(Prioridad.valueOf(textoPrioridad));
                  } catch (IllegalArgumentException e) {
                      System.out.println("\n❌ Prioridad no válida. Escribe BAJA, MEDIA o ALTA.");
                      return;
                  }
              }

              String fechaActual = (tarea.getFechaEntrega() != null) 
                     ? tarea.getFechaEntrega().toString() 
                     : "sin fecha";
              System.out.print("Fecha entrega AAAA-MM-DD [" + fechaActual + "]: ");
              String textoFecha = sc.nextLine().trim();
              if (!textoFecha.isBlank()) {
                  tarea.setFechaEntrega(LocalDate.parse(textoFecha));
              }

              System.out.println("\n✅ Tarea actualizada: " + tarea);
          } catch (IllegalArgumentException e) {
              System.out.println("\n❌ Error: " + e.getMessage());
          } catch (DateTimeParseException e) {
              System.out.println("\n❌ Fecha no válida. Usa el formato AAAA-MM-DD");
          }
    }
    
    private static void eliminarTarea() {
    System.out.println("\n--- ELIMINAR TAREA ---");

    List<Tarea> todas = gestor.listarTodas();
    if (todas.isEmpty()) {
        System.out.println("   (no hay tareas que eliminar)");
        return;
    }
    for (Tarea t : todas) {
        System.out.println("   " + t);
    }

    Integer id = pedirId();
    if (id == null) {
        return;
    }

    Optional<Tarea> encontrada = gestor.buscarPorId(id);
    if (encontrada.isEmpty()) {
        System.out.println("\n❌ No existe ninguna tarea con el id " + id);
        return;
    }

    System.out.println("\nVas a eliminar: " + encontrada.get());
    System.out.print("¿Seguro? (s/n): ");
    String respuesta = sc.nextLine().trim().toLowerCase();

    if (!respuesta.equals("s")) {
        System.out.println("\n↩️  Cancelado, no se eliminó nada");
        return;
    }

    if (gestor.eliminar(id)) {
        System.out.println("\n🗑️  Tarea eliminada");
    } else {
        System.out.println("\n❌ No se pudo eliminar");
    }
}
  
}      



