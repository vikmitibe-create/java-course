package lesson06.task1;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;

public class Transfer {
    static String send(File file) throws IOException {
        try (Socket socket = new Socket("127.0.0.1", 5050)) {
            socket.setSoTimeout(30000);
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            out.writeUTF(file.getName());
            out.writeLong(file.length());
            Files.copy(file.toPath(), out);
            out.flush();

            DataInputStream in = new DataInputStream(socket.getInputStream());
            return in.readUTF();
        }
    }
}
