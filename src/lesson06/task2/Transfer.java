package lesson06.task2;

import javax.imageio.ImageIO;
import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;

public class Transfer {
    static void receive(Socket client, File folder) throws IOException {
        try (client) {
            client.setSoTimeout(15000);
            DataInputStream in = new DataInputStream(client.getInputStream());
            DataOutputStream out = new DataOutputStream(client.getOutputStream());

            String name = in.readUTF();
            long size = in.readLong();
            if (size <= 0 || size > 10 * 1024 * 1024) {
                out.writeUTF("Недопустимый размер файла");
                return;
            }

            byte[] data = new byte[(int) size];
            in.readFully(data);
            if (ImageIO.read(new ByteArrayInputStream(data)) == null) {
                out.writeUTF("Файл не является картинкой");
                return;
            }

            String extension = name.substring(name.lastIndexOf('.') + 1).toLowerCase();
            if (!extension.matches("jpg|jpeg|png|gif|bmp")) extension = "img";
            String newName = System.currentTimeMillis() + "_" + client.getPort() + "." + extension;
            File file = new File(folder, newName);
            Files.write(file.toPath(), data, StandardOpenOption.CREATE_NEW);
            out.writeUTF("Картинка сохранена " + newName);
        }
    }
}
