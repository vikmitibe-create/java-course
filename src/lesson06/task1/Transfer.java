package lesson06.task1;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.awt.image.BufferedImage;
import javax.imageio.*;
import javax.imageio.stream.ImageInputStream;

public class Transfer {
    static final int PORT = 5050;
    static final InetAddress HOST = InetAddress.getLoopbackAddress();
    static final int LIMIT = 10 * 1024 * 1024;

    // Проверяем формат по содержимому до декодирования большой картинки.
    static BufferedImage decode(byte[] data) throws IOException {
        try (ImageInputStream stream = ImageIO.createImageInputStream(new ByteArrayInputStream(data))) {
            var readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) throw new IOException("Файл не является изображением");
            ImageReader reader = readers.next();
            try {
                reader.setInput(stream);
                if ((long) reader.getWidth(0) * reader.getHeight(0) > 16000000)
                    throw new IOException("Допустимо до 16 миллионов пикселей");
                return reader.read(0);
            } finally {
                reader.dispose();
            }
        }
    }

    static byte[] load(Path path) throws IOException {
        try (InputStream input = Files.newInputStream(path)) {
            byte[] data = input.readNBytes(LIMIT + 1);
            if (data.length > LIMIT) throw new IOException("Допустимо до 10 МиБ");
            return data;
        }
    }

    static String send(String name, byte[] data) throws IOException {
        try (Socket socket = new Socket(HOST, PORT)) {
            socket.setSoTimeout(30000);
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            out.writeUTF(name);
            out.writeLong(data.length);
            out.write(data);
            out.flush();
            return new DataInputStream(socket.getInputStream()).readUTF();
        }
    }
}
