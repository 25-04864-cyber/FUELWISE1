package fuelwise;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RadialGradientPaint;
import java.awt.geom.Point2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Sign-up / log-in screen shown before the main FuelWise dashboard. */
public class SignUpScreen extends JFrame {
    private final JTextField nameField;
    private final JTextField emailField;
    private final PasswordField passwordField;
    private final PasswordField confirmField;

    private final JPanel nameBlock;
    private final JPanel confirmBlock;
    private final JLabel heading;
    private final JLabel subtitle;
    private final JLabel error;
    private final JLabel toggleLabel;
    private final JLabel demoHint;
    private final JLabel demoHintAdmin;
    private final JLabel roleHint;
    private final JButton primaryButton;
    private final JButton toggleButton;
    private final UiTheme.RoundedPanel card;

    private boolean signup = true;

    public SignUpScreen() {
        super("FuelWise - Create account");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 720);
        setMinimumSize(new Dimension(1040, 700));
        setResizable(false);
        setLocationRelativeTo(null);

        nameField = UiTheme.input("Juan Dela Cruz");
        emailField = UiTheme.input("you@example.com");
        passwordField = createPasswordField("Create a password");
        confirmField = createPasswordField("Repeat your password");
        styleAuthField(nameField);
        styleAuthField(emailField);

        heading = UiTheme.label("Create your account", 22, UiTheme.TEXT, true);
        subtitle = UiTheme.wrap(
                "Join FuelWise to compare prices, log trips and cut your CO2.", 330, 11,
                UiTheme.MUTED, false);
        error = UiTheme.label(" ", 10, UiTheme.RED, true);
        error.setPreferredSize(new Dimension(0, 16));
        toggleLabel = UiTheme.muted("Already have an account?");
        demoHint = UiTheme.label("Demo guest: demo@fuelwise.ph  /  fuelwise123", 9,
                UiTheme.alpha(UiTheme.MUTED, 190), false);
        demoHint.setAlignmentX(LEFT_ALIGNMENT);
        demoHintAdmin = UiTheme.label("Demo admin: admin@fuelwise.ph  /  fuelwise123", 9,
                UiTheme.alpha(UiTheme.PRIMARY, 220), true);
        demoHintAdmin.setAlignmentX(LEFT_ALIGNMENT);
        roleHint = UiTheme.label("", 9, UiTheme.MUTED, true);
        roleHint.setAlignmentX(LEFT_ALIGNMENT);

        primaryButton = UiTheme.primary("Create account", "arrowUpRight");
        primaryButton.setPreferredSize(new Dimension(0, 42));
        primaryButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        primaryButton.addActionListener(event -> submit());

        toggleButton = UiTheme.link("Log in", null, UiTheme.PRIMARY);
        toggleButton.setFont(UiTheme.font(11, true));
        toggleButton.addActionListener(event -> setSignup(!signup));

        nameBlock = fieldBlock("FULL NAME", nameField);
        confirmBlock = fieldBlock("CONFIRM PASSWORD", confirmField);

        card = buildCard();
        setContentPane(buildLayout());
        getRootPane().setDefaultButton(primaryButton);
        setSignup(true);

        emailField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent event) {
                updateRoleHint();
            }

            public void removeUpdate(DocumentEvent event) {
                updateRoleHint();
            }

            public void changedUpdate(DocumentEvent event) {
                updateRoleHint();
            }
        });
        updateRoleHint();

        getRootPane().setBorder(BorderFactory.createEmptyBorder());
    }

    private JPanel buildLayout() {
        JPanel root = new AuthBackground(new GridBagLayout());

        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = 0;
        left.weightx = 0.55;
        left.weighty = 1;
        left.fill = GridBagConstraints.BOTH;
        left.insets = new Insets(24, 22, 24, 10);
        root.add(buildBrandColumn(), left);

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        GridBagConstraints cardSlot = new GridBagConstraints();
        cardSlot.gridx = 0;
        cardSlot.gridy = 0;
        cardSlot.anchor = GridBagConstraints.CENTER;
        right.add(card, cardSlot);

        GridBagConstraints rightSlot = new GridBagConstraints();
        rightSlot.gridx = 1;
        rightSlot.gridy = 0;
        rightSlot.weightx = 0.45;
        rightSlot.weighty = 1;
        rightSlot.fill = GridBagConstraints.BOTH;
        rightSlot.insets = new Insets(24, 10, 24, 26);
        root.add(right, rightSlot);
        return root;
    }

    private JPanel buildBrandColumn() {
        JPanel column = new JPanel(new GridBagLayout());
        column.setOpaque(false);

        JPanel content = UiTheme.vstack();
        content.setOpaque(false);

        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        logoRow.setOpaque(false);
        UiTheme.RoundedPanel logo = new UiTheme.RoundedPanel(UiTheme.PRIMARY, null, 13);
        logo.setLayout(new BorderLayout());
        logo.setPreferredSize(new Dimension(48, 48));
        logo.setMinimumSize(new Dimension(48, 48));
        logo.setMaximumSize(new Dimension(48, 48));
        JLabel mark = new JLabel(UiTheme.newIcon("fuel", 24, UiTheme.TEXT));
        mark.setHorizontalAlignment(JLabel.CENTER);
        logo.add(mark, BorderLayout.CENTER);
        logoRow.add(logo);

        JPanel wordmark = UiTheme.vstack();
        wordmark.add(UiTheme.label("FuelWise", 22, UiTheme.TEXT, true));
        UiTheme.gap(wordmark, 2);
        wordmark.add(UiTheme.label("BATANGAS CITY", 9, UiTheme.MUTED, true));
        logoRow.add(wordmark);
        content.add(logoRow);
        UiTheme.gap(content, 44);

        content.add(UiTheme.label("Fuel smarter.", 40, UiTheme.TEXT, true));
        content.add(UiTheme.label("Drive farther.", 40, UiTheme.PRIMARY, true));
        UiTheme.gap(content, 16);
        content.add(UiTheme.wrap(
                "Compare prices from 14 local stations, estimate refuel savings "
                        + "and watch your CO2 drop.",
                420, 13, UiTheme.MUTED, false));
        UiTheme.gap(content, 32);

        content.add(feature("map", "Live station map",
                "14 stations with brand markers, radius search and price bubbles."));
        UiTheme.gap(content, 16);
        content.add(feature("calculator", "Smart refuel estimator",
                "Know if driving farther for a cheaper litre is actually worth it."));
        UiTheme.gap(content, 16);
        content.add(feature("leaf", "Trip and CO2 tracking",
                "Log routes, measure km/L and see the trees needed to offset your drives."));
        UiTheme.gap(content, 36);
        content.add(UiTheme.label("Your account stays on this device for the demo.",
                9, UiTheme.alpha(UiTheme.MUTED, 160), false));

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(0, 8, 0, 8);
        column.add(content, constraints);
        return column;
    }

    private JPanel feature(String icon, String title, String text) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(460, 54));
        row.add(UiTheme.iconSquare(icon, UiTheme.TEXT,
                UiTheme.alpha(UiTheme.PANEL, 200), 36), BorderLayout.WEST);

        JPanel copy = UiTheme.vstack();
        copy.add(UiTheme.label(title, 12, UiTheme.TEXT, true));
        UiTheme.gap(copy, 2);
        copy.add(UiTheme.wrap(text, 350, 10, UiTheme.MUTED, false));
        row.add(copy, BorderLayout.CENTER);
        return UiTheme.fullWidth(row);
    }

    private UiTheme.RoundedPanel buildCard() {
        UiTheme.RoundedPanel panel = new UiTheme.RoundedPanel(
                UiTheme.CARD, UiTheme.alpha(Color.WHITE, 22), 18);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(26, 28, 24, 28));

        panel.add(heading);
        UiTheme.gap(panel, 6);
        panel.add(UiTheme.fullWidth(subtitle));
        UiTheme.gap(panel, 18);

        panel.add(nameBlock);
        UiTheme.gap(panel, 12);
        panel.add(fieldBlock("EMAIL ADDRESS", emailField));
        UiTheme.gap(panel, 4);
        panel.add(UiTheme.fullWidth(roleHint));
        UiTheme.gap(panel, 10);
        panel.add(fieldBlock("PASSWORD", passwordField));
        UiTheme.gap(panel, 12);
        panel.add(confirmBlock);
        UiTheme.gap(panel, 4);

        error.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(error);
        UiTheme.gap(panel, 8);
        panel.add(UiTheme.fullWidth(primaryButton));
        UiTheme.gap(panel, 16);
        panel.add(UiTheme.hline());
        UiTheme.gap(panel, 12);

        JPanel toggleRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        toggleRow.setOpaque(false);
        toggleRow.add(toggleLabel);
        toggleRow.add(toggleButton);
        panel.add(UiTheme.fullWidth(toggleRow));
        UiTheme.gap(panel, 8);
        panel.add(UiTheme.fullWidth(demoHint));
        UiTheme.gap(panel, 4);
        panel.add(UiTheme.fullWidth(demoHintAdmin));
        UiTheme.gap(panel, 10);

        JLabel terms = UiTheme.wrap(
                "By creating an account you agree to use FuelWise responsibly.",
                300, 9, UiTheme.alpha(UiTheme.MUTED, 170), false);
        terms.setHorizontalAlignment(JLabel.CENTER);
        panel.add(UiTheme.fullWidth(terms));
        return panel;
    }

    private JPanel fieldBlock(String label, JComponent field) {
        JPanel block = UiTheme.vstack();
        JLabel caption = UiTheme.label(label, 9, UiTheme.MUTED, true);
        caption.setAlignmentX(LEFT_ALIGNMENT);
        field.setAlignmentX(LEFT_ALIGNMENT);
        block.add(caption);
        UiTheme.gap(block, 5);
        block.add(field);
        return UiTheme.fullWidth(block);
    }

    private void setSignup(boolean value) {
        signup = value;
        nameBlock.setVisible(value);
        confirmBlock.setVisible(value);
        heading.setText(value ? "Create your account" : "Welcome back");
        subtitle.setText(value
                ? "Join FuelWise to compare prices, log trips and cut your CO2."
                : "Log in to open your fuel dashboard and saved settings.");
        primaryButton.setText(value ? "Create account" : "Log in");
        toggleButton.setText(value ? "Log in" : "Create account");
        toggleLabel.setText(value ? "Already have an account?" : "New to FuelWise?");
        // The placeholder follows the mode instead of always asking to create one.
        passwordField.setPlaceholder(value ? "Create a password" : "Enter password");
        error.setForeground(UiTheme.RED);
        error.setText(" ");
        passwordField.setText("");
        confirmField.setText("");
        card.setPreferredSize(new Dimension(392, value ? 630 : 520));
        card.revalidate();
        card.repaint();
        revalidate();
    }

    private void submit() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim().toLowerCase(Locale.ROOT);
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());
        try {
            if (signup && name.length() < 2) {
                throw new IllegalArgumentException("Please enter your full name.");
            }
            if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                throw new IllegalArgumentException("Enter a valid email address.");
            }
            if (password.length() < 8) {
                throw new IllegalArgumentException("Password must be at least 8 characters.");
            }
            if (signup && !password.equals(confirm)) {
                throw new IllegalArgumentException("Passwords do not match.");
            }

            AccountStore.Account account = signup
                    ? AccountStore.signUp(name, email, password)
                    : AccountStore.login(email, password);
            error.setForeground(UiTheme.GREEN);
            error.setText(signup
                    ? "Account created - opening your dashboard..."
                    : "Welcome back, " + account.getName() + "!");
            primaryButton.setEnabled(false);

            Timer timer = new Timer(420, event -> {
                dispose();
                new FuelWiseFrame(account.isAdmin()).setVisible(true);
            });
            timer.setRepeats(false);
            timer.start();
        } catch (IllegalArgumentException exception) {
            error.setForeground(UiTheme.RED);
            error.setText(exception.getMessage());
            if (exception.getMessage().toLowerCase(Locale.ROOT).contains("email")) {
                emailField.requestFocusInWindow();
            } else if (exception.getMessage().toLowerCase(Locale.ROOT).contains("password")) {
                passwordField.requestFocusInWindow();
            } else {
                nameField.requestFocusInWindow();
            }
        }
    }

    private PasswordField createPasswordField(String placeholder) {
        PasswordField field = new PasswordField(placeholder);
        styleAuthField(field);
        return field;
    }

    /** Shows which identifier the typed email maps to, guest or admin. */
    private void updateRoleHint() {
        boolean admin = AccountStore.isAdminEmail(emailField.getText());
        roleHint.setText(admin
                ? "ADMIN identifier - unlocks the audit log and reports"
                : "GUEST identifier - compare prices and log trips");
        roleHint.setForeground(admin ? UiTheme.PRIMARY : UiTheme.MUTED);
    }

    private void styleAuthField(JTextField field) {
        field.setBackground(UiTheme.PANEL);
        field.setForeground(UiTheme.TEXT);
        field.setCaretColor(UiTheme.TEXT);
        field.setFont(UiTheme.font(12, false));
        field.setSelectionColor(UiTheme.alpha(UiTheme.PRIMARY, 120));
        field.setSelectedTextColor(UiTheme.TEXT);
        field.setBorder(fieldBorder(UiTheme.PANEL));
        field.setPreferredSize(new Dimension(280, 40));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                field.setBorder(fieldBorder(UiTheme.PRIMARY));
            }

            @Override
            public void focusLost(FocusEvent event) {
                field.setBorder(fieldBorder(UiTheme.PANEL));
            }
        });
    }

    private Border fieldBorder(Color color) {
        return BorderFactory.createCompoundBorder(
                new LineBorder(color, 1, true), new EmptyBorder(8, 11, 8, 11));
    }

    /** Dark gradient with soft colour glows behind the sign-up card. */
    private static class AuthBackground extends JPanel {
        AuthBackground(LayoutManager layout) {
            super(layout);
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setPaint(new GradientPaint(0, 0, new Color(0x0D1526),
                    getWidth(), getHeight(), new Color(0x1A1A2E)));
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setPaint(new RadialGradientPaint(
                    new Point2D.Float(getWidth() * 0.22f, getHeight() * 0.18f),
                    Math.max(380, getWidth() * 0.55f),
                    new float[]{0f, 1f},
                    new Color[]{UiTheme.alpha(UiTheme.PRIMARY, 52),
                            UiTheme.alpha(UiTheme.PRIMARY, 0)}));
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setPaint(new RadialGradientPaint(
                    new Point2D.Float(getWidth() * 0.92f, getHeight() * 0.88f),
                    Math.max(360, getWidth() * 0.5f),
                    new float[]{0f, 1f},
                    new Color[]{UiTheme.alpha(UiTheme.BLUE, 40),
                            UiTheme.alpha(UiTheme.BLUE, 0)}));
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setColor(UiTheme.alpha(UiTheme.PANEL, 90));
            g.setStroke(new BasicStroke(1f));
            for (int x = -getHeight(); x < getWidth(); x += 64) {
                g.drawLine(x, 0, x + getHeight(), getHeight());
            }
            g.dispose();
        }
    }

    /** Password field with a painted placeholder. */
    private static class PasswordField extends JPasswordField {
        private String placeholder;

        PasswordField(String placeholder) {
            this.placeholder = placeholder;
        }

        void setPlaceholder(String value) {
            this.placeholder = value;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getPassword().length == 0 && !isFocusOwner() && !placeholder.isEmpty()) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.setColor(UiTheme.MUTED);
                g.setFont(getFont());
                Insets insets = getInsets();
                int y = (getHeight() + g.getFontMetrics().getAscent()
                        - g.getFontMetrics().getDescent()) / 2;
                g.drawString(placeholder, insets.left, y);
                g.dispose();
            }
        }
    }
}
