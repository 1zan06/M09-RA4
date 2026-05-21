import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.Serializable;

public class Fitxer implements Serializable {

    private String nom;
    private byte[] contingut;

    public Fitxer(String nom) {
        this.nom = nom;
    }

    public String getNom() {
        return nom;
    }

    public byte[] getContingut() throws IOException {
        File file = new File(nom);

        if (!file.exists() || !file.isFile()) {
            contingut = null;
            return null;
        }

        contingut = new byte[(int) file.length()];

        FileInputStream fis = new FileInputStream(file);
        fis.read(contingut);
        fis.close();

        return contingut;
    }
}