
import java.rmi.RemoteException;

public interface OperacionRemota extends ServicioRemoto {

    long ejecutar(int a, int b) throws RemoteException;

}
