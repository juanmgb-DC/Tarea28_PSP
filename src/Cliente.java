import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Cliente {
    public static void main(String[] args) {
        String host = "localhost";
        int puerto = 6666;

        try (Socket socket = new Socket(host, puerto);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             Scanner teclado = new Scanner(System.in)) {

            System.out.println("Conectado al servidor. Adivina el numero del 1 al 100 (escribe ADIOS para salir): ");

            while (true) {
                System.out.print("->  ");
                String orden = teclado.nextLine();
                out.println(orden);

                String respuesta = in.readLine();
                if (respuesta == null) {
                    System.out.println("El servidor ha cerrado la conexion");
                    break;
                }

                System.out.println(respuesta);

                if (orden.trim().equalsIgnoreCase("ADIOS")) {
                    break;
                }
            }
        } catch (ConnectException e) {
            System.err.println("No hay nadie escuchando en " + host + ":" + puerto);
        } catch (IOException e) {
            System.err.println("Error de comunicacion: " + e.getMessage());
        }
    }
}