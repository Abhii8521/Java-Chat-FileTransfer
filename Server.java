import java.io.*;
import java.net.*;

public class Server {
    private static final int PORT = 8010;

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server listening on port " + PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected: " + clientSocket.getInetAddress());
                
                // Start chat/file handler thread
                new Thread(() -> handleClient(clientSocket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleClient(Socket socket) {
        try (
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            BufferedReader console = new BufferedReader(new InputStreamReader(System.in))
        ) {
            while (true) {
                String command = dis.readUTF(); // "CHAT" or "FILE"
                
                if (command.equalsIgnoreCase("CHAT")) {
                    String msg = dis.readUTF();
                    System.out.println("Client: " + msg);
                    System.out.print("Server: ");
                    String reply = console.readLine();
                    dos.writeUTF(reply);
                } 
                else if (command.equalsIgnoreCase("FILE")) {
                    String fileName = dis.readUTF();
                    long fileSize = dis.readLong();

                    File file = new File("received_" + fileName);
                    try (FileOutputStream fos = new FileOutputStream(file)) {
                        byte[] buffer = new byte[4096];
                        long remaining = fileSize;
                        while (remaining > 0) {
                            int bytesRead = dis.read(buffer, 0, (int)Math.min(buffer.length, remaining));
                            if (bytesRead == -1) break;
                            fos.write(buffer, 0, bytesRead);
                            remaining -= bytesRead;
                        }
                    }
                    System.out.println(" File received: " + file.getName());
                    dos.writeUTF("File received successfully!");
                }
            }
        } catch (IOException e) {
            System.out.println("Client disconnected.");
        }
    }
}
