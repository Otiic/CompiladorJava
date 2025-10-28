package ui;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class FontChooserDialog extends JDialog {
    private final JComboBox<String> family;
    private final JSpinner size;
    private Font chosen;

    public FontChooserDialog(JFrame owner, Font initial) {
        super(owner, "Elegir fuente", true);
        setLayout(new GridBagLayout());
        setMinimumSize(new Dimension(420, 180));
        setLocationRelativeTo(owner);

        java.util.List<String> families = Arrays.asList(GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames());

        family = new JComboBox<>(families.toArray(new String[0]));
        if (initial != null) family.setSelectedItem(initial.getFamily());

        size = new JSpinner(new SpinnerNumberModel(initial != null ? initial.getSize() : 14, 8, 48, 1));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8,8,8,8);
        c.gridx=0; c.gridy=0; c.anchor=GridBagConstraints.LINE_END;
        add(new JLabel("Familia:"), c);
        c.gridx=1; c.gridy=0; c.anchor=GridBagConstraints.LINE_START;
        add(family, c);

        c.gridx=0; c.gridy=1; c.anchor=GridBagConstraints.LINE_END;
        add(new JLabel("Tamaño:"), c);
        c.gridx=1; c.gridy=1; c.anchor=GridBagConstraints.LINE_START;
        add(size, c);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton ok = new JButton("Aceptar");
        ok.addActionListener(e -> {
            chosen = new Font((String) family.getSelectedItem(), Font.PLAIN, (Integer) size.getValue());
            dispose();
        });
        JButton cancel = new JButton("Cancelar");
        cancel.addActionListener(e -> { chosen = null; dispose(); });
        btns.add(ok); btns.add(cancel);

        c.gridx=0; c.gridy=2; c.gridwidth=2; c.anchor=GridBagConstraints.LINE_END;
        add(btns, c);
        pack();
    }

    public Font choose() {
        setVisible(true);
        return chosen;
    }
}
