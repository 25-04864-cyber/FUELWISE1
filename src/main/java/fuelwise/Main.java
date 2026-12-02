package fuelwise;

import java.util.Locale;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Launches the FuelWise Swing desktop app. */
public class Main {
    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to the default look and feel.
            }
            UIManager.put("Panel.background", UiTheme.BG);
            UIManager.put("OptionPane.background", UiTheme.BG);
            UIManager.put("OptionPane.foreground", UiTheme.TEXT);
            UIManager.put("OptionPane.messageForeground", UiTheme.TEXT);
            UIManager.put("Label.foreground", UiTheme.TEXT);
            UIManager.put("TextField.background", UiTheme.PANEL);
            UIManager.put("TextField.foreground", UiTheme.TEXT);
            UIManager.put("TextField.caretForeground", UiTheme.TEXT);
            UIManager.put("ComboBox.background", UiTheme.PANEL);
            UIManager.put("ComboBox.foreground", UiTheme.TEXT);
            UIManager.put("Button.background", UiTheme.PANEL);
            UIManager.put("Button.foreground", UiTheme.TEXT);
            UIManager.put("CheckBox.background", UiTheme.BG);
            UIManager.put("CheckBox.foreground", UiTheme.MUTED);
            UIManager.put("ToolTip.background", UiTheme.CARD);
            UIManager.put("ToolTip.foreground", UiTheme.TEXT);
            UIManager.put("ScrollBar.width", 8);

            SignUpScreen signUp = new SignUpScreen();
            signUp.setVisible(true);
            UiTheme.fadeIn(signUp);
        });
    }
}
