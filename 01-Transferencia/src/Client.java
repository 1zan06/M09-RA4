import java.io.File;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Scanner;

public class Client {

    public static final String DIR_ARRIBADA = "C:\\tmp\\";

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public void connectar() throws Exception {
        System.out.println("Connectant a -> " + Servidor.HOST + ":" + Servidor.PORT);

        socket = new Socket(Servidor.HOST, Servidor.PORT);

        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();

        in = new ObjectInputStream(socket.getInputStream());

        System.out.println("Connexio acceptada: " + Servidor.HOST + "/" + socket.getInetAddress());
    }

    public void rebreFitxers() throws Exception {
        Scanner scanner = new Scanner(System.in);
        String nomFitxer = "";

        while (!nomFitxer.equalsIgnoreCase("sortir")) {
            System.out.print("Nom del fitxer a rebre ('sortir' per sortir): ");
            nomFitxer = scanner.nextLine();

            out.writeObject(nomFitxer);
            out.flush();

            if (!nomFitxer.equalsIgnoreCase("sortir")) {
                byte[] contingut = (byte[]) in.readObject();

                if (contingut != null) {
                    File origen = new File(nomFitxer);
                    String nomFinal = DIR_ARRIBADA + origen.getName();

                    FileOutputStream fos = new FileOutputStream(nomFinal);
                    fos.write(contingut);
                    fos.close();

                    System.out.println("Nom del fitxer a guardar: " + nomFinal);
                    System.out.println("Fitxer rebut i guardat com: " + nomFinal);
                } else {
                    System.out.println("Error llegint el fitxer del client: null");
                }
            }
        }

        System.out.println("Sortint...");
        scanner.close();
    }

    public void tancarConnexio() throws Exception {
        if (in != null) in.close();
        if (out != null) out.close();
        if (socket != null) socket.close();

        System.out.println("Connexio tancada.");
    }

    public static void main(String[] args) {
        Client client = new Client();

        try {
            client.connectar();
            client.rebreFitxers();
            client.tancarConnexio();
        } catch (Exception e) {
            System.out.println("Error en client: " + e.getMessage());
        }
    }
}