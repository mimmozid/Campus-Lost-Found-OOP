package gui;

import java.awt.CardLayout;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.*;

import data.DataStore;

/** The main window. The menu switches between the three forms. */
public class MainFrame extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);

    public MainFrame(DataStore store) {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 620);
        setLocationRelativeTo(null);

        StudentForm students = new StudentForm(store);
        ItemForm items = new ItemForm(store);
        ClaimForm claims = new ClaimForm(store);
        content.add(students, "Students");
        content.add(items, "Items");
        content.add(claims, "Claims");
        add(content);

        JMenu file = new JMenu("File");
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> dispose());
        file.add(exit);

        JMenu forms = new JMenu("Forms");
        forms.add(formItem("Students", students, KeyEvent.VK_1));
        forms.add(formItem("Items", items, KeyEvent.VK_2));
        forms.add(formItem("Claims", claims, KeyEvent.VK_3));

        JMenu help = new JMenu("Help");
        JMenuItem about = new JMenuItem("About");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Campus Lost and Found Management System\nJava Swing version"));
        help.add(about);

        JMenuBar bar = new JMenuBar();
        bar.add(file);
        bar.add(forms);
        bar.add(help);
        setJMenuBar(bar);

        show("Students", students);
    }

    private JMenuItem formItem(String name, BaseForm form, int key) {
        JMenuItem item = new JMenuItem(name);
        item.setAccelerator(KeyStroke.getKeyStroke(key, InputEvent.CTRL_DOWN_MASK));
        item.addActionListener(e -> show(name, form));
        return item;
    }

    private void show(String name, BaseForm form) {
        form.refresh();   // pick up changes made in other forms
        cards.show(content, name);
        setTitle("Campus Lost and Found - " + name);
    }
}
