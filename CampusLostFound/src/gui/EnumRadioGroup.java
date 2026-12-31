package gui;

import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/** One radio button for every constant of an enum. */
public class EnumRadioGroup<E extends Enum<E>> extends JPanel {
    private final E[] values;
    private final List<JRadioButton> buttons = new ArrayList<>();

    public EnumRadioGroup(E[] values) {
        super(new FlowLayout(FlowLayout.LEFT, 2, 0));
        this.values = values;
        ButtonGroup group = new ButtonGroup();   // only one can be selected
        for (E value : values) {
            JRadioButton button = new JRadioButton(value.toString());
            group.add(button);
            buttons.add(button);
            add(button);
        }
        buttons.get(0).setSelected(true);
    }

    public E getValue() {
        for (int i = 0; i < values.length; i++) {
            if (buttons.get(i).isSelected()) return values[i];
        }
        return values[0];
    }

    public void setValue(E value) {
        buttons.get(value.ordinal()).setSelected(true);
    }
}
