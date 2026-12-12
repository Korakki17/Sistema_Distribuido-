import java.rmi.RemoteException;

public interface GeneradorPDFRemoto extends ServicioRemoto {

    byte[] generarPDF(String contenido) throws RemoteException;

}
