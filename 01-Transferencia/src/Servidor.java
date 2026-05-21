import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {

    public static final int PORT = 9999;
    public static final String HOST = "localhost";

    private ServerSocket serverSocket;

    public Socket connectar() throws Exception {
        serverSocket = new ServerSocket(PORT);

        System.out.println("Acceptant connexions en -> " + HOST + ":" + PORT);
        System.out.println("Esperant connexio...");

        Socket socket = serverSocket.accept();

        System.out.println("Connexio acceptada: " + socket.getInetAddress());

        return socket;
    }

    public void tancarConnexio(Socket socket) throws Exception {
        if (socket != null) {
            System.out.println("Tancant connexio amb el client: " + socket.getInetAddress());
            socket.close();
        }

        if (serverSocket != null) {
            serverSocket.close();
        }
    }

    public void enviarFitxers(Socket socket) throws Exception {
        ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();

        ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

        boolean sortir = false;

        while (!sortir) {
            System.out.println("Esperant el nom del fitxer del client...");
            String nomFitxer = (String) in.readObject();

            System.out.println("Nomfitxer rebut: " + nomFitxer);

            if (nomFitxer == null || nomFitxer.equalsIgnoreCase("sortir")) {
                System.out.println("Nom del fitxer buit o null. Sortint...");
                sortir = true;
            } else {
                Fitxer fitxer = new Fitxer(nomFitxer);
                byte[] contingut = fitxer.getContingut();

                if (contingut != null) {
                    System.out.println("Contingut del fitxer a enviar: " + contingut.length + " bytes");
                }

                out.writeObject(contingut);
                out.flush();

                System.out.println("Fitxer enviat al client: " + nomFitxer);
            }
        }

        in.close();
        out.close();
    }

    public static void main(String[] args) {
        Servidor servidor = new Servidor();
        Socket socket = null;

        try {
            socket = servidor.connectar();
            servidor.enviarFitxers(socket);
            servidor.tancarConnexio(socket);
        } catch (Exception e) {
            System.out.println("Error en servidor: " + e.getMessage());
        }
    }
}
