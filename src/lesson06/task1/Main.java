package lesson06.task1;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;

public class Main {
    private final JFrame window = new JFrame("Клиент");
    private final JLabel preview = new JLabel("Выберите картинку", JLabel.CENTER);
    private final JButton choose = new JButton("Выбрать файл");
    private final JButton send = new JButton("Отправить");
    private File file;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().showWindow());
    }

    private void showWindow() {
        JPanel buttons = new JPanel();
        buttons.add(choose);
        buttons.add(send);
        send.setEnabled(false);
        choose.addActionListener(e -> chooseFile());
        send.addActionListener(e -> sendFile());

        window.add(preview);
        window.add(buttons, BorderLayout.SOUTH);
        window.setSize(480, 400);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setVisible(true);
    }

    private void chooseFile() {
        JFileChooser dialog = new JFileChooser();
        dialog.setFileFilter(new FileNameExtensionFilter("Картинки", "jpg", "jpeg", "png", "gif", "bmp"));
        if (dialog.showOpenDialog(window) != JFileChooser.APPROVE_OPTION) return;

        File selected = dialog.getSelectedFile();
        try {
            if (selected.length() > 10 * 1024 * 1024) throw new IOException("Файл больше 10 МБ");
            BufferedImage image = ImageIO.read(selected);
            if (image == null) throw new IOException("Выберите изображение");

            double scale = Math.min(440.0 / image.getWidth(), 300.0 / image.getHeight());
            int width = Math.max(1, (int) (image.getWidth() * scale));
            int height = Math.max(1, (int) (image.getHeight() * scale));
            preview.setText("");
            preview.setIcon(new ImageIcon(image.getScaledInstance(width, height, Image.SCALE_SMOOTH)));
            file = selected;
            send.setEnabled(true);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(window, e.getMessage());
        }
    }

    private void sendFile() {
        choose.setEnabled(false);
        send.setEnabled(false);
        new Thread(() -> {
            try {
                String answer = Transfer.send(file);
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(window, answer));
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(window, "Ошибка отправки. Проверьте сервер и файл."));
            } finally {
                SwingUtilities.invokeLater(() -> {
                    choose.setEnabled(true);
                    send.setEnabled(true);
                });
            }
        }).start();
    }
}
