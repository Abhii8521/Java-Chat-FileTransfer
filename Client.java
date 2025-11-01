import java.io.*;
import java.net.*;

public class Client {
    private static final int PORT = 8010;

    public static void main(String[] args) {
        try (Socket socket = new Socket("localhost", PORT)) {
            System.out.println("Connected to server.");

            DataInputStream dis = new DataInputStream(socket.getInputStream());
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            BufferedReader console = new BufferedReader(new InputStreamReader(System.in));

            while (true) {
                System.out.print("Enter command (CHAT / FILE / EXIT): ");
                String command = console.readLine();
                dos.writeUTF(command.toUpperCase());

                if (command.equalsIgnoreCase("EXIT")) {
                    System.out.println("Disconnecting...");
                    break;
                } 
                else if (command.equalsIgnoreCase("CHAT")) {
                    System.out.print("You: ");
                    String message = console.readLine();
                    dos.writeUTF(message);
                    String reply = dis.readUTF();
                    System.out.println("Server: " + reply);
                } 
                else if (command.equalsIgnoreCase("FILE")) {
                    System.out.print("Enter file path to send: ");
                    String path = console.readLine();
                    File file = new File(path);

                    if (!file.exists()) {
                        System.out.println(" File not found!");
                        continue;
                    }

                    dos.writeUTF(file.getName());
                    dos.writeLong(file.length());

                    try (FileInputStream fis = new FileInputStream(file)) {
                        byte[] buffer = new byte[4096];
                        int bytesRead;
                        while ((bytesRead = fis.read(buffer)) != -1) {
                            dos.write(buffer, 0, bytesRead);
                        }
                    }

                    String response = dis.readUTF();
                    System.out.println("Server: " + response);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
