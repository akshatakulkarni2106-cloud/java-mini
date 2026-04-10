package com.college.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import com.college.dao.UserDAO;

public class RegisterFrame extends JFrame {

    private JTextField nameField, rollField, phoneField, userField;
    private JPasswordField passField;

    // ── Palette ──────────────────────────────────────────────────────────────
    private static final Color BG_DARK    = new Color(8,   12,  28);
    private static final Color CARD_BG    = new Color(16,  22,  50);
    private static final Color ACCENT_A   = new Color(80,  200, 180);   // teal
    private static final Color ACCENT_B   = new Color(100, 140, 255);   // periwinkle
    private static final Color FIELD_BG   = new Color(12,  18,  42);
    private static final Color BORDER_CLR = new Color(50,  80, 140);
    private static final Color TEXT_HEAD  = new Color(230, 245, 255);
    private static final Color TEXT_LABEL = new Color(160, 200, 230);
    private static final Color TEXT_FIELD = new Color(210, 230, 255);

    public RegisterFrame() {
        setTitle("Create Account");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(500, 580);
        setLocationRelativeTo(null);
        setResizable(false);

        AuroraPanel root = new AuroraPanel();
        root.setLayout(new BorderLayout());
        setContentPane(root);

        // ── Header ──────────────────────────────────────────────────────────
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createEmptyBorder(32, 0, 20, 0));

        // Teal accent line above title
        JPanel accentLine = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                LinearGradientPaint gp = new LinearGradientPaint(
                    new Point2D.Float(0, 0),
                    new Point2D.Float(getWidth(), 0),
                    new float[] {0f, 0.5f, 1f},
                    new Color[] {new Color(0,0,0,0), ACCENT_A, new Color(0,0,0,0)}
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), 2);
                g2.dispose();
            }
        };
        accentLine.setOpaque(false);
        accentLine.setPreferredSize(new Dimension(120, 4));
        accentLine.setMaximumSize(new Dimension(120, 4));
        accentLine.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(accentLine);
        header.add(Box.createVerticalStrut(14));

        JLabel heading = new JLabel("Create Account");
        heading.setFont(new Font("Palatino Linotype", Font.BOLD, 26));
        heading.setForeground(TEXT_HEAD);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Fill in your details to get started");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(new Color(110, 150, 200));
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(heading);
        header.add(Box.createVerticalStrut(6));
        header.add(sub);
        root.add(header, BorderLayout.NORTH);

        // ── Form ─────────────────────────────────────────────────────────────
        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 100, 170), 1, true),
            BorderFactory.createEmptyBorder(20, 24, 24, 24)
        ));
        root.add(card, BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        nameField  = createField();
        rollField  = createField();
        phoneField = createField();
        userField  = createField();
        passField  = new JPasswordField();
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passField.setBackground(FIELD_BG);
        passField.setForeground(TEXT_FIELD);
        passField.setCaretColor(ACCENT_A);
        passField.setBorder(new CompoundBorder(
            new RoundBorder(BORDER_CLR, 10, 1),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        formPanel.add(makeLabel("Full Name"));
        formPanel.add(nameField);
        formPanel.add(makeLabel("Roll Number"));
        formPanel.add(rollField);
        formPanel.add(makeLabel("Phone Number"));
        formPanel.add(phoneField);
        formPanel.add(makeLabel("Username"));
        formPanel.add(userField);
        formPanel.add(makeLabel("Password"));
        formPanel.add(passField);

        card.add(formPanel, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 12, 0));
        btnRow.setOpaque(false);
        btnRow.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));

        TealButton registerBtn = new TealButton("Register", true);
        GhostButton backBtn    = new GhostButton("← Back");
        btnRow.add(registerBtn);
        btnRow.add(backBtn);
        card.add(btnRow, BorderLayout.SOUTH);

        registerBtn.addActionListener(e -> handleRegister());
        backBtn.addActionListener(e -> { new LoginFrame(); dispose(); });

        // ── Footer ───────────────────────────────────────────────────────────
        JLabel footer = new JLabel("© College Complaint System", SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setForeground(new Color(160, 180, 220));
        footer.setBorder(BorderFactory.createEmptyBorder(10, 0, 14, 0));
        root.add(footer, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JTextField createField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(FIELD_BG);
        field.setForeground(TEXT_FIELD);
        field.setCaretColor(ACCENT_A);
        field.setBorder(new CompoundBorder(
            new RoundBorder(BORDER_CLR, 10, 1),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        return field;
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(TEXT_LABEL);
        return lbl;
    }

    // ── Register logic ───────────────────────────────────────────────────────
    private void handleRegister() {
        String name     = nameField.getText().trim();
        String roll     = rollField.getText().trim();
        String phone    = phoneField.getText().trim();
        String username = userField.getText().trim();
        String password = new String(passField.getPassword()).trim();

        if (name.isEmpty() || roll.isEmpty() || phone.isEmpty()
                || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please fill in all fields.", "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean status = UserDAO.register(name, roll, phone, username, password);
        if (status) {
            JOptionPane.showMessageDialog(this,
                "Account created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            new LoginFrame();
            dispose();
        } else {
            String error = UserDAO.getLastError();
            if (error == null || error.isEmpty()) {
                error = "Unable to complete registration. Please try again.";
            }
            JOptionPane.showMessageDialog(this,
                error, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    // Inner classes
    // ═════════════════════════════════════════════════════════════════════════

    /** Background with aurora glow blobs + noise */
    static class AuroraPanel extends JPanel {
        private final BufferedImage noise;
        AuroraPanel() { noise = buildNoise(520, 600); }

        private static BufferedImage buildNoise(int w, int h) {
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            java.util.Random r = new java.util.Random(7);
            for (int y = 0; y < h; y++)
                for (int x = 0; x < w; x++) {
                    int v = r.nextInt(35);
                    img.setRGB(x, y, new Color(v, v+4, v+12, 16).getRGB());
                }
            return img;
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            g2.setColor(BG_DARK);
            g2.fillRect(0, 0, w, h);

            // Aurora blobs
            glow(g2, w/2,   -30,  260, new Color(80, 200, 180, 30));
            glow(g2, w-50, h/3,   200, new Color(100,140, 255, 25));
            glow(g2, 40,   h-80,  180, new Color(60, 120, 220, 20));

            // Card
            g2.setColor(CARD_BG);
            g2.fillRoundRect(20, 20, w-40, h-40, 22, 22);

            // Card border
            g2.setColor(new Color(50, 75, 130));
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(20, 20, w-40, h-40, 22, 22);

            // Noise
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.15f));
            g2.drawImage(noise, 0, 0, w, h, null);
            g2.dispose();
        }

        private void glow(Graphics2D g2, int cx, int cy, int r, Color c) {
            RadialGradientPaint rg = new RadialGradientPaint(
                new Point2D.Float(cx, cy), r, new float[]{0f, 1f},
                new Color[]{c, new Color(c.getRed(), c.getGreen(), c.getBlue(), 0)});
            g2.setPaint(rg);
            g2.fillOval(cx-r, cy-r, r*2, r*2);
        }
    }

    /** Primary filled teal button */
    static class TealButton extends JButton {
        private float hover = 0f;
        private Timer t;
        TealButton(String text, boolean primary) {
            super(text);
            setOpaque(false); setContentAreaFilled(false);
            setBorderPainted(false); setFocusPainted(false);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(Color.WHITE);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { animateTo(1f); }
                @Override public void mouseExited(MouseEvent e)  { animateTo(0f); }
            });
        }
        private void animateTo(float target) {
            if (t != null) t.stop();
            t = new Timer(14, ev -> {
                hover += (target - hover) * 0.15f;
                if (Math.abs(target - hover) < 0.01f) { hover = target; ((Timer)ev.getSource()).stop(); }
                repaint();
            });
            t.start();
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            // shadow
            g2.setColor(new Color(0,0,0, (int)(50 + 30*hover)));
            g2.fillRoundRect(2, 5, w-4, h-3, 12, 12);
            // fill
            Color c1 = lerp(new Color(60,180,160), new Color(80,210,190), hover);
            Color c2 = lerp(new Color(70,140,230), new Color(90,160,255), hover);
            g2.setPaint(new GradientPaint(0, 0, c1, w, h, c2));
            g2.fillRoundRect(0, 0, w, h-4, 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
        private Color lerp(Color a, Color b, float t) {
            return new Color(
                (int)(a.getRed()+(b.getRed()-a.getRed())*t),
                (int)(a.getGreen()+(b.getGreen()-a.getGreen())*t),
                (int)(a.getBlue()+(b.getBlue()-a.getBlue())*t));
        }
    }

    /** Ghost outline button */
    static class GhostButton extends JButton {
        private float hover = 0f;
        private Timer t;
        GhostButton(String text) {
            super(text);
            setOpaque(false); setContentAreaFilled(false);
            setBorderPainted(false); setFocusPainted(false);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setForeground(new Color(160, 200, 230));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { animateTo(1f); }
                @Override public void mouseExited(MouseEvent e)  { animateTo(0f); }
            });
        }
        private void animateTo(float target) {
            if (t != null) t.stop();
            t = new Timer(14, ev -> {
                hover += (target - hover) * 0.15f;
                if (Math.abs(target - hover) < 0.01f) { hover = target; ((Timer)ev.getSource()).stop(); }
                repaint();
            });
            t.start();
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            // hover fill
            g2.setColor(new Color(50, 80, 140, (int)(60*hover)));
            g2.fillRoundRect(0, 0, w, h-4, 12, 12);
            // border
            g2.setColor(new Color(70, 110, 180));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, w-1, h-5, 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Rounded border utility */
    static class RoundBorder implements Border {
        private final Color c; private final int r, t;
        RoundBorder(Color c, int r, int t) { this.c=c; this.r=r; this.t=t; }
        @Override public void paintBorder(Component comp, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c); g2.setStroke(new BasicStroke(t));
            g2.drawRoundRect(x, y, w-1, h-1, r, r);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(r/2,r/2,r/2,r/2); }
        @Override public boolean isBorderOpaque() { return false; }
    }
}
