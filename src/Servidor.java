import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Random;

public class Servidor {
    public static void main(String[] args) {
        int puerto = 6666;
        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("Servidor escuchando en el puerto " + puerto);
            while (true) {
                Socket cliente = servidor.accept();
                new Thread(new ManejadorCliente(cliente)).start();
            }
        } catch (IOException e) {
            System.out.println("Error en el servidor: " + e.getMessage());
        }
    }
}

class ManejadorCliente implements Runnable {
    private final Socket socket;

    public ManejadorCliente(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        int numeroSecreto = new Random().nextInt(100) + 1;
        int intentos = 0;

        try (Socket s = socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {

            String linea;
            while ((linea = in.readLine()) != null) {
                String mensaje = linea.trim();

                if (mensaje.equalsIgnoreCase("ADIOS")) {
                    out.println("OK Hasta luego");
                    break;
                }

                try {
                    int numero = Integer.parseInt(mensaje);
                    intentos++;

                    if (numero < numeroSecreto) {
                        out.println("MAYOR");
                    } else if (numero > numeroSecreto) {
                        out.println("MENOR");
                    } else {
                        out.println("ACIERTO en " + intentos + " intentos");
                        numeroSecreto = new Random().nextInt(100) + 1;
                        intentos = 0;
                    }
                } catch (NumberFormatException e) {
                    out.println("ERR Comando no válido");
                }
            }
        } catch (IOException e) {
            System.out.println("Cliente " + socket.getInetAddress() + " desconectado abruptamente.");
        }
    }
}
