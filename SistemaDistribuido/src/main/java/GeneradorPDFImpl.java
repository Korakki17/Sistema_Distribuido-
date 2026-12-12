import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

public class GeneradorPDFImpl extends UnicastRemoteObject
        implements GeneradorPDFRemoto {

    public GeneradorPDFImpl(int puerto) throws RemoteException {
        super(puerto);
    }

    @Override
    public String nombre() throws RemoteException {
        return "PDF";
    }


    @Override
    public byte[] generarPDF(String contenido) throws RemoteException {

        try (
                PDDocument documento = new PDDocument();
                ByteArrayOutputStream salida = new ByteArrayOutputStream()
        ) {

            PDPage pagina = new PDPage();
            documento.addPage(pagina);

            PDType1Font fuente = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            try (PDPageContentStream flujo =
                         new PDPageContentStream(documento, pagina)) {

                flujo.beginText();
                flujo.setFont(fuente, 12);
                flujo.newLineAtOffset(50, 750);
                flujo.showText(contenido);
                flujo.endText();
            }

            documento.save(salida);

            return salida.toByteArray();

        } catch (IOException e) {
            throw new RemoteException("Error al generar el PDF", e);
        }
    }
}
