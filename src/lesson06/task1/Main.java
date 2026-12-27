package lesson06.task1;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::client);
    }

    static JFrame window(String title, int x) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setBounds(x, 90, 490, 430);
        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        frame.setContentPane(panel);
        return frame;
    }

    // Долгая операция выполняется в фоне, обновление окна — в потоке Swing.
    static <T> void background(Callable<T> work, Consumer<T> success, JLabel status) {
        new Thread(() -> {
            try {
                T result = work.call();
                SwingUtilities.invokeLater(() -> success.accept(result));
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> status.setText("Ошибка — " + e.getMessage()));
            }
        }).start();
    }

    static ImageIcon preview(byte[] bytes) throws IOException {
        var image = Transfer.decode(bytes);
        double k = Math.min(1, Math.min(425.0 / image.getWidth(), 265.0 / image.getHeight()));
        return new ImageIcon(image.getScaledInstance(Math.max(1, (int)(image.getWidth() * k)),
                Math.max(1, (int)(image.getHeight() * k)), Image.SCALE_SMOOTH));
    }

    static void client() {
        JFrame frame = window("Клиент • Отправка изображений", 540);
        JLabel status = new JLabel("Выберите изображение");
        JLabel picture = new JLabel("Предпросмотр", SwingConstants.CENTER);
        JButton choose = new JButton("Выбрать файл");
        JButton send = new JButton("Отправить");
        send.setEnabled(false);
        JPanel buttons = new JPanel();
        buttons.add(choose);
        buttons.add(send);
        frame.add(buttons, BorderLayout.NORTH);
        frame.add(picture);
        frame.add(status, BorderLayout.SOUTH);
        JFileChooser dialog = new JFileChooser();
        dialog.setFileFilter(new FileNameExtensionFilter("Изображения", "jpg", "jpeg", "png", "gif", "bmp"));
        choose.addActionListener(event -> {
            if (dialog.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION) return;
            File file = dialog.getSelectedFile();
            send.setEnabled(false);
            picture.setIcon(null);
            picture.setText("");
            status.setText("Загрузка…");
            for (var listener : send.getActionListeners()) send.removeActionListener(listener);
            background(() -> {
                byte[] data = Transfer.load(file.toPath());
                ImageIcon icon = preview(data);
                return new Selection(data, icon);
            }, selection -> {
                if (!file.equals(dialog.getSelectedFile())) return;
                picture.setIcon(selection.icon());
                status.setText(file.getName() + " • " + selection.data().length + " байт");
                send.setEnabled(true);
                send.addActionListener(e -> {
                    status.setText("Отправка…");
                    background(() -> Transfer.send(file.getName(), selection.data()), status::setText, status);
                });
            }, status);
        });
        frame.setVisible(true);
    }
}
