
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.nio.file.Files;
import java.nio.file.Path;

public class ClientePDF {

    public static void main(String[] args) {

        try {

            String ip = args.length > 0 ? args[0] : "localhost";

            int puerto = args.length > 1
                    ? Integer.parseInt(args[1])
                    : 1100;

            Registry registro = LocateRegistry.getRegistry(ip, puerto);

            GeneradorPDFRemoto generador =
                    (GeneradorPDFRemoto) registro.lookup("Operacion");

            // Contenido que queremos convertir en PDF
            String contenido = "Hola, este documento fue generado mediante Java RMI.";

            // Solicitar la generación del documento
            byte[] documento = generador.generarPDF(contenido);

            // Crear la carpeta donde guardaremos el PDF
            Path carpeta = Path.of("documentos");
            Files.createDirectories(carpeta);

            // Guardar el documento recibido
            Path archivo = carpeta.resolve("documento-remoto.pdf");
            Files.write(archivo, documento);

            System.out.println("PDF recibido y guardado correctamente.");
            System.out.println("Ubicación: " + archivo.toAbsolutePath());

        } catch (Exception e) {

            System.err.println("Error en el cliente:");
            e.printStackTrace();

        }
    }
}
