
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public class Coordinador {

    private static final AtomicLong contadorPDF = new AtomicLong();

    // Representa un servicio remoto identificado.
    static class NodoSeleccionado {
        String destino;
        ServicioRemoto servicio;
        String nombre;
        String error;

        NodoSeleccionado(String destino, ServicioRemoto servicio,
                         String nombre, String error) {
            this.destino = destino;
            this.servicio = servicio;
            this.nombre = nombre;
            this.error = error;
        }
    }

    // Consulta e identifica el servicio remoto.
    static NodoSeleccionado consultar(String destino) {
        try {
            String[] partes = destino.split(":");
            String host = partes[0];
            int puerto = partes.length > 1
                    ? Integer.parseInt(partes[1]) : 1099;

            Registry registro = LocateRegistry.getRegistry(host, puerto);

            ServicioRemoto servicio =
                    (ServicioRemoto) registro.lookup("Operacion");

            String nombre = servicio.nombre();

            if (servicio instanceof OperacionRemota ||
                    servicio instanceof GeneradorPDFRemoto) {

                return new NodoSeleccionado(
                        destino, servicio, nombre, null
                );
            }

            return new NodoSeleccionado(
                    destino, null, nombre,
                    "Tipo de servicio no reconocido"
            );

        } catch (Exception e) {
            return new NodoSeleccionado(
                    destino, null, null, e.getMessage()
            );
        }
    }

    // Ejecuta una operación matemática.
    static String ejecutarMatematica(
            NodoSeleccionado nodo, int a, int b) {

        try {
            OperacionRemota op =
                    (OperacionRemota) nodo.servicio;

            long resultado = op.ejecutar(a, b);

            return nodo.destino + " | " +
                    nodo.nombre + " = " + resultado;

        } catch (Exception e) {
            return nodo.destino + " | ERROR: " + e.getMessage();
        }
    }

    // Genera y guarda localmente el PDF recibido.
    static String ejecutarPDF(
            NodoSeleccionado nodo, String contenido) {

        try {
            GeneradorPDFRemoto pdf =
                    (GeneradorPDFRemoto) nodo.servicio;

            byte[] datos = pdf.generarPDF(contenido);

            if (datos == null || datos.length == 0) {
                return nodo.destino + " | ERROR: PDF vacio";
            }

            Path carpeta = Path.of("documentos");
            Files.createDirectories(carpeta);

            String nombreArchivo = "documento_" +
                    System.currentTimeMillis() + "_" +
                    contadorPDF.incrementAndGet() + ".pdf";

            Path archivo = carpeta.resolve(nombreArchivo);

            Files.write(archivo, datos);

            return nodo.destino +
                    " | PDF recibido y guardado: " +
                    archivo.toAbsolutePath();

        } catch (Exception e) {
            return nodo.destino + " | ERROR: " + e.getMessage();
        }
    }

    public static void main(String[] args) throws Exception {

        if (args.length == 0) {
            System.out.println(
                    "Uso: java Coordinador IP[:puerto] IP[:puerto] ..."
            );
            return;
        }

        // Limites de espera de RMI.
        System.setProperty(
                "sun.rmi.transport.tcp.responseTimeout", "5000"
        );
        System.setProperty(
                "sun.rmi.transport.proxy.connectTimeout", "5000"
        );
        System.setProperty(
                "sun.rmi.transport.tcp.handshakeTimeout", "5000"
        );

        ExecutorService pool = Executors.newFixedThreadPool(
                Math.min(args.length, 16)
        );

        Scanner sc = new Scanner(System.in);

        try {
            while (true) {

                System.out.println("\n=== COORDINADOR ===");

                for (int i = 0; i < args.length; i++) {
                    System.out.println((i + 1) + ". " + args[i]);
                }

                System.out.print("0. Salir | T. Todos\nOpcion: ");

                if (!sc.hasNextLine()) break;

                String opcion = sc.nextLine().trim();

                if (opcion.equals("0")) break;

                try {
                    // Seleccionar destinos.
                    List<String> destinos = new ArrayList<>();

                    if (opcion.equalsIgnoreCase("T")) {
                        destinos.addAll(Arrays.asList(args));
                    } else {
                        int indice = Integer.parseInt(opcion) - 1;

                        if (indice < 0 || indice >= args.length) {
                            throw new IllegalArgumentException();
                        }

                        destinos.add(args[indice]);
                    }

                    // Identificar todos los servicios seleccionados.
                    List<NodoSeleccionado> nodos = new ArrayList<>();

                    for (String destino : destinos) {
                        nodos.add(consultar(destino));
                    }

                    boolean hayMatematicos = nodos.stream().anyMatch(
                            n -> n.servicio instanceof OperacionRemota
                    );

                    boolean hayPDF = nodos.stream().anyMatch(
                            n -> n.servicio instanceof GeneradorPDFRemoto
                    );

                    // Solicitar los datos necesarios.
                    int a = 0;
                    int b = 0;

                    if (hayMatematicos) {
                        System.out.print("A: ");
                        a = Integer.parseInt(sc.nextLine().trim());

                        System.out.print("B: ");
                        b = Integer.parseInt(sc.nextLine().trim());
                    }

                    String contenido = "";

                    if (hayPDF) {
                        System.out.println("Contenido del documento:");
                        contenido = sc.nextLine();
                    }

                    // Preparar tareas concurrentes.
                    List<Callable<String>> tareas = new ArrayList<>();

                    for (NodoSeleccionado nodo : nodos) {

                        if (nodo.error != null) {
                            tareas.add(() ->
                                    nodo.destino + " | ERROR: " + nodo.error
                            );

                        } else if (nodo.servicio instanceof OperacionRemota) {
                            final int valorA = a;
                            final int valorB = b;

                            tareas.add(() ->
                                    ejecutarMatematica(
                                            nodo, valorA, valorB
                                    )
                            );

                        } else if (nodo.servicio instanceof GeneradorPDFRemoto) {
                            final String texto = contenido;

                            tareas.add(() ->
                                    ejecutarPDF(nodo, texto)
                            );
                        }
                    }

                    // Ejecutar todas las tareas simultaneamente.
                    long inicio = System.nanoTime();

                    List<Future<String>> resultados =
                            pool.invokeAll(
                                    tareas, 8, TimeUnit.SECONDS
                            );

                    // Mostrar resultados.
                    for (int i = 0; i < resultados.size(); i++) {

                        Future<String> resultado = resultados.get(i);

                        System.out.println(
                                resultado.isCancelled()
                                        ? destinos.get(i) +
                                        " | Tiempo limite agotado"
                                        : resultado.get()
                        );
                    }

                    System.out.printf(
                            "Tiempo total: %.2f ms%n",
                            (System.nanoTime() - inicio) / 1e6
                    );

                } catch (Exception e) {
                    System.out.println("Entrada invalida");
                }
            }

        } finally {
            pool.shutdownNow();
        }
    }
}
