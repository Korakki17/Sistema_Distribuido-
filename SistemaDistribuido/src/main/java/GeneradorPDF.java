import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class GeneradorPDF {

    public static void generar(String contenido)
            throws IOException {

        // Crear la carpeta de destino
        Path carpeta = Path.of("documentos");
        Files.createDirectories(carpeta);

        // Crear el documento PDF
        try (PDDocument documento = new PDDocument()) {

            PDPage pagina = new PDPage();
            documento.addPage(pagina);

            // Configurar el contenido de la página
            try (PDPageContentStream flujo =
                         new PDPageContentStream(documento, pagina)) {

                flujo.beginText();

                flujo.setFont(
                        new PDType1Font(
                                Standard14Fonts.FontName.HELVETICA
                        ),
                        14
                );

                flujo.newLineAtOffset(50, 750);
                flujo.showText(contenido);

                flujo.endText();
            }

            // Guardar el documento
            documento.save(
                    carpeta.resolve("primer-documento.pdf").toFile()
            );
        }

        System.out.println("PDF generado correctamente.");
    }

    public static void main(String[] args) {

        try {
            generar("Hola, este es mi primer documento PDF.");

        } catch (IOException e) {
            System.out.println("Error al generar el PDF:");
            e.printStackTrace();
        }
    }
}
