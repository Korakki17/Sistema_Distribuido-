import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ServicioRemoto extends Remote {

    String nombre() throws RemoteException;

}
