package lab_5;

import javax.swing.*;
import java.awt.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;

public class Main {
    public static void main (String[] args){

        SwingUtilities.invokeLater(() -> {
            JFrame frame = build();
            printTree(frame.getContentPane(), 0);
            frame.setVisible(true);
        });


    }
    private static void printTree(Component c, int depth) {
        for (int i = 0; i < depth; i++) {
            System.out.print("  ");
        }
        System.out.print(c.getClass().getSimpleName());

        if (c instanceof JPanel) {
            JPanel panel = (JPanel) c;

            System.out.print(" [" +
                    panel.getLayout().getClass().getSimpleName() + "]");
        }

        System.out.println();
        if (c instanceof JPanel) {
            JPanel panel = (JPanel) c;

            for (Component child : panel.getComponents()) {
                printTree(child, depth + 1);
            }
        }else if (c instanceof JScrollPane) {
            JScrollPane scroll = (JScrollPane) c;

            printTree(scroll.getViewport().getView(), depth + 1);
        }
    }

    public static JFrame build(){
        JFrame frame= new JFrame("Склад");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//        frame.setSize(600,300);
//        frame.setLocationRelativeTo(null);

        JPanel root =new JPanel(new BorderLayout(8,8));
        root.setBorder(new EmptyBorder(8,8,8,8));
        frame.setContentPane(root);

        root.add(toolbar(),BorderLayout.NORTH);
        root.add(center(),BorderLayout.CENTER);
        root.add(side(),BorderLayout.EAST);
        root.add(status(),BorderLayout.SOUTH);

        frame.pack();
        frame.setMinimumSize(frame.getSize());
        frame.setLocationRelativeTo(null);

        return frame;
    }
    public static JPanel toolbar(){
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JButton("Принять"));
        panel.add(new JButton("Списать"));
        panel.add(new JButton("Обновить"));

        return panel;
    }

    private static JScrollPane center(){
        String[] items = {
                "Logitech — Мышь M330",
                "Samsung — SSD 980 500GB",
                "Logitech — Клавиатура K380",
                "Ugreen — Кабель USB-C 1 м",
                "LG — Монитор 24MP60",
                "Ugreen — Хаб USB 4 порта",
                "Kingston — Флешка DT50 64GB",
                "LG — Монитор 27QN880"
        };
        JList<String> list = new JList<>(items);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(330,190));

        return scroll;
    }

    private static JPanel side(){
        JPanel panel = new JPanel(new BorderLayout(0,8));
        JPanel form =new JPanel(new GridLayout(4,2,6,6));
        form.setBorder(new TitledBorder("Позиция склада"));
        form.add(new JLabel("Категория"));
        form.add(new JTextField(12));
        form.add(new JLabel("Поставщик"));
        form.add(new JTextField(12));
        form.add(new JLabel("Название"));
        form.add(new JTextField(12));
        form.add(new JLabel("Цена"));
        form.add(new JTextField(12));

        panel.add(form, BorderLayout.NORTH);

        JPanel buttons = new JPanel();
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));
        buttons.add(new JButton("Добавить"));
        buttons.add(Box.createVerticalStrut(6));
        buttons.add(new JButton("Изменить"));
        buttons.add(Box.createVerticalStrut(6));
        buttons.add(new JButton("Удалить"));

        panel.add(buttons, BorderLayout.CENTER);

        return panel;
    }

    private static JLabel status(){
        return new JLabel("Готово. Позиций: 8");
    }
}
