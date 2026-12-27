package lesson06.task2;

import javax.swing.*;
import java.io.*;
import java.net.*;

public class Main {
    private final JFrame window = new JFrame("Сервер");
    private final JList<String> list = new JList<>();
    private final File folder = new File("images");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().showWindow());
    }

    private void showWindow() {
        if (!folder.isDirectory() && !folder.mkdirs()) {
            JOptionPane.showMessageDialog(window, "Не удалось создать папку images");
            return;
        }
        updateList();
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && list.getSelectedValue() != null) {
                String name = list.getSelectedValue();
                list.clearSelection();
                openImage(name);
            }
        });
        window.add(new JScrollPane(list));
        window.setBounds(500, 100, 430, 350);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setVisible(true);
        new Thread(this::startServer).start();
    }

    private void updateList() {
        String[] names = folder.list((dir, name) -> new File(dir, name).isFile());
        if (names != null) list.setListData(names);
    }

    private void openImage(String name) {
        File file = new File(folder, name);
        ImageIcon image = new ImageIcon(file.getPath());
        JFrame view = new JFrame(name);
        view.add(new JScrollPane(new JLabel(image)));
        view.setSize(700, 500);
        view.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        view.setVisible(true);
    }

    private void startServer() {
        try (ServerSocket server = new ServerSocket(5050, 20, InetAddress.getByName("127.0.0.1"))) {
            while (true) {
                Socket client = server.accept();
                new Thread(() -> {
                    try {
                        Transfer.receive(client, folder);
                        SwingUtilities.invokeLater(this::updateList);
                    } catch (IOException e) {
                        System.out.println("Ошибка приёма файла: " + e.getMessage());
                    }
                }).start();
            }
        } catch (IOException e) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(window, "Не удалось запустить сервер"));
        }
    }
}
