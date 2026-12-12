
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServidorPDF {

    public static void main(String[] args) {

        try {

            if (args.length < 1) {
                System.out.println("Uso: java ServidorPDF IP [puertoRegistro]");
                return;
            }

            // Obtener la IP y el puerto
            String ip = args[0];

            int puerto = args.length > 1
                    ? Integer.parseInt(args[1])
                    : 1100;

            // Configurar la IP anunciada por RMI
            System.setProperty("java.rmi.server.hostname", ip);

            // Crear el registro RMI
            Registry registro = LocateRegistry.createRegistry(puerto);

            // Crear el objeto remoto en el siguiente puerto
            GeneradorPDFImpl generador =
                    new GeneradorPDFImpl(puerto + 1);

            // Publicar el servicio
            registro.rebind("Operacion", generador);

            System.out.println("Nodo PDF iniciado correctamente.");
            System.out.println("IP: " + ip);
            System.out.println("Puerto Registry: " + puerto);
            System.out.println("Puerto objeto remoto: " + (puerto + 1));
            System.out.println("Servicio publicado como: Operacion");

        } catch (Exception e) {

            System.err.println("Error al iniciar el servidor PDF:");
            e.printStackTrace();

        }
    }
}
