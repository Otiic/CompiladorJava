package ui;

import javax.swing.*;
import java.awt.*;

public class Utils {
    public static void setModernLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info: UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    // colores oscuros básicos
                    UIManager.put("control", new Color(0x2B2B2B));
                    UIManager.put("text", new Color(0xEAEAEA));
                    UIManager.put("nimbusBase", new Color(0x303030));
                    UIManager.put("nimbusBlueGrey", new Color(0x3C3F41));
                    UIManager.put("textForeground", new Color(0xEAEAEA));
                    break;
                }
            }
        } catch (Exception ignored) {}
    }

    public static Font defaultMonoFont(int size) {
        // intenta Consolas / JetBrains Mono / Fira Code / Monospaced
        String[] prefs = {"Consolas", "JetBrains Mono", "Fira Code", "Cascadia Mono", "Menlo", "Monospaced"};
        for (String f : prefs) {
            Font font = new Font(f, Font.PLAIN, size);
            if (font.getFamily().equals(f) || "Monospaced".equals(f)) return font;
        }
        return new Font(Font.MONOSPACED, Font.PLAIN, size);
    }
}
