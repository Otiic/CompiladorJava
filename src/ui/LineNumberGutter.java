package ui;

import javax.swing.*;
import javax.swing.text.Element;
import java.awt.*;

public class LineNumberGutter extends JComponent {

    private static final int MARGIN = 6;
    private final JTextPane textPane;

    public LineNumberGutter(JTextPane textPane) {
        this.textPane = textPane;
        setPreferredSize(new Dimension(48, 0));
        setForeground(new Color(0x75715E));   // comments-like
        setBackground(new Color(0x2D2A2E));   // gutter Monokai
        setOpaque(true);

        textPane.getDocument().addDocumentListener((SimpleDocumentListener) e -> repaint());
        textPane.addCaretListener(e -> repaint());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Rectangle clip = g.getClipBounds();
        g.setColor(getBackground());
        g.fillRect(clip.x, clip.y, clip.width, clip.height);

        g.setColor(getForeground());
        int start = textPane.viewToModel(new Point(0, clip.y));
        int end = textPane.viewToModel(new Point(0, clip.y + clip.height));

        Element root = textPane.getDocument().getDefaultRootElement();
        int startLine = Math.max(0, root.getElementIndex(start));
        int endLine = Math.max(startLine, root.getElementIndex(end));

        for (int line = startLine; line <= endLine; line++) {
            try {
                Rectangle r = textPane.modelToView(root.getElement(line).getStartOffset());
                if (r != null) {
                    String num = Integer.toString(line + 1);
                    int y = r.y + r.height - 4;
                    g.drawString(num, getWidth() - g.getFontMetrics().stringWidth(num) - MARGIN, y);
                }
            } catch (Exception ignored) {}
        }
    }

    @FunctionalInterface
    interface SimpleDocumentListener extends javax.swing.event.DocumentListener {
        void change(javax.swing.event.DocumentEvent e);
        @Override default void insertUpdate(javax.swing.event.DocumentEvent e) { change(e); }
        @Override default void removeUpdate(javax.swing.event.DocumentEvent e) { change(e); }
        @Override default void changedUpdate(javax.swing.event.DocumentEvent e) { change(e); }
    }
}