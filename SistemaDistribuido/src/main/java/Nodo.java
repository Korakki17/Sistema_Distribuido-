import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class Nodo extends UnicastRemoteObject implements OperacionRemota {
    private final String tipo;

    public Nodo(String tipo, int puerto) throws RemoteException {
        super(puerto);
        this.tipo = tipo;
    }

    public String nombre() { return tipo; }

    public long ejecutar(int a, int b) throws RemoteException {
        System.out.println("Peticion recibida: " + tipo + " A=" + a + " B=" + b);
        switch (tipo) {
            case "SUMA": return (long) a + b;
            case "RESTA": return (long) a - b;
            case "MULTIPLICACION": return (long) a * b;
            case "FACTORIAL":
                if (a < 0 || a > 20) throw new RemoteException("A debe estar entre 0 y 20");
                long f = 1;
                for (int i = 2; i <= a; i++) f *= i;
                return f;
            default: throw new RemoteException("Operacion no soportada: " + tipo);
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.out.println("Uso: java Nodo IP OPERACION [puertoRegistro]");
            System.out.println("OPERACION: SUMA | RESTA | MULTIPLICACION | FACTORIAL");
            return;
        }
        String ip = args[0];
        String tipo = args[1].toUpperCase();
        int puerto = args.length > 2 ? Integer.parseInt(args[2]) : 1099;
        if (!java.util.List.of("SUMA", "RESTA", "MULTIPLICACION", "FACTORIAL").contains(tipo)) {
            System.out.println("Operacion invalida: " + tipo);
            return;
        }
        System.setProperty("java.rmi.server.hostname", ip);
        Registry registro = LocateRegistry.createRegistry(puerto);
        Nodo nodo = new Nodo(tipo, puerto + 1);
        registro.rebind("Operacion", nodo);
        System.out.println("Nodo " + tipo + " publicado en " + ip + ":" + puerto
                + " (objeto en puerto " + (puerto + 1) + "). Ctrl+C para detener.");
    }
}
