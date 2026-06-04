package nghia0106.Service;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.stereotype.Service;

import java.io.File;
@Service
public class OcrService {

    public String readTextFromImage(String imagePath) {
        System.setProperty("jna.library.path", "/opt/homebrew/lib");

        ITesseract tesseract = new Tesseract();
        tesseract.setDatapath("/opt/homebrew/share/tessdata");
        tesseract.setLanguage("vie");

        try {
            File file = new File(imagePath);
            if (!file.exists()) {
                throw new RuntimeException("File not found: " + imagePath);
            }
            return tesseract.doOCR(file);
        } catch (Exception e) {
            throw new RuntimeException("OCR failed", e);
        }
    }
}