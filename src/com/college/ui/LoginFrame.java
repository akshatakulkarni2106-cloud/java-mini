package com.college.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import com.college.dao.UserDAO;

public class LoginFrame extends JFrame {

    private JTextField    userField;
    private JPasswordField passField;
    private JButton       loginBtn;
    private JButton       registerBtn;

    public LoginFrame() {
        setTitle("College Complaint System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(500, 420);
        setLocationRelativeTo(null);
        setResizable(false);

        // Animated wallpaper IS the content pane
        AnimatedBackground bg = new AnimatedBackground();
        setContentPane(bg);
        bg.setLayout(new GridBagLayout());

        // ── Glass card ────────────────────────────────────────────────────
        GlassPanel card = new GlassPanel();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(340, 300));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel title = new JLabel("College Complaint System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        c.insets = new Insets(20, 14, 2, 14);
        card.add(title, c);

        JLabel subtitle = new JLabel("Sign in to continue", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(200, 210, 255, 150));
        c.gridy = 1; c.insets = new Insets(0, 14, 18, 14);
        card.add(subtitle, c);

        // Username row
        c.gridwidth = 1; c.weightx = 0.35; c.insets = new Insets(7, 14, 7, 6);
        JLabel userLabel = makeLabel("Username");
        c.gridx = 0; c.gridy = 2;
        card.add(userLabel, c);

        userField = (JTextField) makeField(new JTextField());
        c.gridx = 1; c.weightx = 0.65; c.insets = new Insets(7, 0, 7, 14);
        card.add(userField, c);

        // Password row
        JLabel passLabel = makeLabel("Password");
        c.gridx = 0; c.gridy = 3; c.weightx = 0.35; c.insets = new Insets(7, 14, 7, 6);
        card.add(passLabel, c);

        passField = (JPasswordField) makeField(new JPasswordField());
        c.gridx = 1; c.weightx = 0.65; c.insets = new Insets(7, 0, 7, 14);
        card.add(passField, c);

        // Buttons
        loginBtn    = makeButton("Login",    new Color(99, 102, 241));
        registerBtn = makeButton("Register", new Color(55,  65, 105));
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnRow.setOpaque(false);
        btnRow.add(loginBtn);
        btnRow.add(registerBtn);
        c.gridx = 0; c.gridy = 4; c.gridwidth = 2;
        c.insets = new Insets(18, 14, 22, 14);
        card.add(btnRow, c);

        bg.add(card, new GridBagConstraints());

        // ── Actions ────────────────────────────────────────────────────────
        loginBtn.addActionListener(e -> handleLogin());
        registerBtn.addActionListener(e -> { new RegisterFrame(); dispose(); });

        bg.start();
        setVisible(true);
    }

    // ── UI helpers ─────────────────────────────────────────────────────────

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(200, 215, 255));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    @SuppressWarnings("unchecked")
    private <T extends JComponent> T makeField(T field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBackground(new Color(255, 255, 255, 28));
        field.setForeground(Color.WHITE);
        if (field instanceof JTextComponent textField) {
            textField.setCaretColor(Color.WHITE);
        }
        field.setOpaque(true);
        field.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(new Color(140, 150, 255, 130), 8),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
        field.setPreferredSize(new Dimension(160, 34));
        return field;
    }

    private JButton makeButton(String text, Color base) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isPressed() ? base.darker()
                         : getModel().isRollover() ? base.brighter() : base;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(120, 36));
        return b;
    }

    private void handleLogin() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword()).trim();
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in both fields.", "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int userId = UserDAO.getUserId(username, password);
        if (userId != -1) {
            JOptionPane.showMessageDialog(this, "Login successful!", "Welcome", JOptionPane.INFORMATION_MESSAGE);
            new DashboardFrame(userId);
            dispose();
        } else {
            String error = UserDAO.getLastError();
            if (error == null || error.isEmpty()) {
                error = "Invalid username or password.";
            }
            JOptionPane.showMessageDialog(this, error, "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  ANIMATED BACKGROUND  –  live wallpaper rendered via Swing Timer
    // ══════════════════════════════════════════════════════════════════════════
    static class AnimatedBackground extends JPanel {

        // ── Gradient morphing ──────────────────────────────────────────────
        private static final Color[] PALETTE = {
            new Color(10,  8,  55),
            new Color(22, 12,  85),
            new Color(38,  8,  98),
            new Color( 8, 25,  75),
        };
        private int   ci    = 0;
        private float blend = 0f;
        private float gradShift = 0f;

        // ── Particle lists ─────────────────────────────────────────────────
        private final List<Star>   stars   = new ArrayList<>();
        private final List<Orb>    orbs    = new ArrayList<>();
        private final List<Streak> streaks = new ArrayList<>();

        private final Timer timer;

        AnimatedBackground() {
            setOpaque(true);
            Random rnd = new Random();
            for (int i = 0; i < 90;  i++) stars.add(new Star(rnd));
            for (int i = 0; i < 12;  i++) orbs.add(new Orb(rnd));
            for (int i = 0; i < 6;   i++) streaks.add(new Streak(rnd));

            timer = new Timer(16, e -> {        // ~60 fps
                gradShift += 0.004f;
                blend     += 0.003f;
                if (blend >= 1f) { blend = 0f; ci = (ci + 1) % PALETTE.length; }
                stars.forEach(s -> s.tick());
                orbs.forEach(o -> o.tick(getWidth(), getHeight()));
                streaks.forEach(s -> s.tick(getWidth(), getHeight()));
                repaint();
            });
        }

        void start() { timer.start(); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int w = getWidth(), h = getHeight();
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // 1. Morphing deep-space gradient
            Color top = lerpColor(PALETTE[ci], PALETTE[(ci+1) % PALETTE.length], blend);
            Color bot = lerpColor(PALETTE[(ci+2) % PALETTE.length], PALETTE[(ci+3) % PALETTE.length], blend);
            double cx = w * 0.5 + w * 0.3 * Math.sin(gradShift);
            GradientPaint gp = new GradientPaint((float)cx, 0, top, (float)(w - cx), h, bot);
            g2.setPaint(gp);
            g2.fillRect(0, 0, w, h);

            // 2. Glowing orbs
            for (Orb o : orbs) o.draw(g2);

            // 3. Meteor streaks
            for (Streak s : streaks) s.draw(g2);

            // 4. Stars
            for (Star s : stars) s.draw(g2, w, h);

            // 5. Bottom vignette
            GradientPaint vig = new GradientPaint(0, h * 0.6f, new Color(0,0,0,0), 0, h, new Color(0, 0, 20, 130));
            g2.setPaint(vig);
            g2.fillRect(0, 0, w, h);
        }

        private static Color lerpColor(Color a, Color b, float t) {
            float u = 1 - t;
            return new Color(
                clamp((int)(a.getRed()   * u + b.getRed()   * t)),
                clamp((int)(a.getGreen() * u + b.getGreen() * t)),
                clamp((int)(a.getBlue()  * u + b.getBlue()  * t))
            );
        }
        private static int clamp(int v) { return Math.max(0, Math.min(255, v)); }

        // ── Star ──────────────────────────────────────────────────────────
        static class Star {
            float nx, ny;        // normalized 0-1
            float phase, speed, size;
            Star(Random rnd) {
                nx    = rnd.nextFloat();
                ny    = rnd.nextFloat();
                phase = rnd.nextFloat() * 6.28f;
                speed = 0.01f + rnd.nextFloat() * 0.02f;
                size  = 0.7f + rnd.nextFloat() * 1.6f;
            }
            void tick() { phase += speed; }
            void draw(Graphics2D g2, int w, int h) {
                float a = (float)((Math.sin(phase) + 1) / 2.0) * 0.9f;
                g2.setColor(new Color(1f, 1f, 1f, a));
                int px = (int)(nx * w), py = (int)(ny * h);
                g2.fillOval(px, py, (int)size, (int)size);
            }
        }

        // ── Glowing orb ───────────────────────────────────────────────────
        static class Orb {
            float x, y, vx, vy, r, alpha, pulse;
            Color col;
            static final Color[] COLS = {
                new Color(99, 102, 241),
                new Color(139, 92, 246),
                new Color(59, 130, 246),
                new Color(168, 85, 247),
                new Color(14, 165, 233),
            };
            Orb(Random rnd) {
                r     = 35 + rnd.nextFloat() * 75;
                x     = rnd.nextFloat() * 600;
                y     = rnd.nextFloat() * 500;
                vx    = (rnd.nextFloat() - 0.5f) * 0.35f;
                vy    = (rnd.nextFloat() - 0.5f) * 0.35f;
                alpha = 0.07f + rnd.nextFloat() * 0.13f;
                pulse = rnd.nextFloat() * 6.28f;
                col   = COLS[rnd.nextInt(COLS.length)];
            }
            void tick(int w, int h) {
                x += vx; y += vy; pulse += 0.018f;
                if (x < -r*2) x = w + r;  if (x > w + r) x = -r;
                if (y < -r*2) y = h + r;  if (y > h + r) y = -r;
            }
            void draw(Graphics2D g2) {
                float pr = r + (float)(Math.sin(pulse) * r * 0.09);
                RadialGradientPaint rg = new RadialGradientPaint(
                    x, y, pr,
                    new float[]{0f, 1f},
                    new Color[]{
                        new Color(col.getRed(), col.getGreen(), col.getBlue(), (int)(alpha * 255)),
                        new Color(col.getRed(), col.getGreen(), col.getBlue(), 0)
                    }
                );
                g2.setPaint(rg);
                g2.fillOval((int)(x - pr), (int)(y - pr), (int)(pr*2), (int)(pr*2));
            }
        }

        // ── Meteor streak ─────────────────────────────────────────────────
        static class Streak {
            float x, y, len, speed, angle, alpha, life, maxLife;
            Streak(Random rnd) { reset(rnd, true); }

            void reset(Random rnd, boolean initial) {
                x       = rnd.nextFloat() * 600;
                y       = initial ? rnd.nextFloat() * 500 : -20;
                len     = 40 + rnd.nextFloat() * 80;
                speed   = 1.5f + rnd.nextFloat() * 2.5f;
                angle   = (float)(Math.PI / 4 + (rnd.nextFloat() - 0.5) * 0.4);
                alpha   = 0.4f + rnd.nextFloat() * 0.4f;
                maxLife = 60 + rnd.nextFloat() * 80;
                life    = initial ? rnd.nextFloat() * maxLife : 0;
            }

            private Random myRnd = new Random();
            void tick(int w, int h) {
                x += (float)(Math.cos(angle) * speed);
                y += (float)(Math.sin(angle) * speed);
                life++;
                if (life > maxLife || x > w + len || y > h + len) reset(myRnd, false);
            }
            void draw(Graphics2D g2) {
                float progress = life / maxLife;
                float a = alpha * (float)(Math.sin(progress * Math.PI));
                float ex = x - (float)(Math.cos(angle) * len);
                float ey = y - (float)(Math.sin(angle) * len);
                GradientPaint gp = new GradientPaint(
                    x, y,  new Color(1f, 1f, 1f, a),
                    ex, ey, new Color(1f, 1f, 1f, 0f)
                );
                g2.setPaint(gp);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawLine((int)x, (int)y, (int)ex, (int)ey);
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  GLASS CARD
    // ══════════════════════════════════════════════════════════════════════════
    static class GlassPanel extends JPanel {
        GlassPanel() { setOpaque(false); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            // Frosted glass body
            g2.setColor(new Color(255, 255, 255, 20));
            g2.fillRoundRect(0, 0, w, h, 24, 24);

            // Top highlight shimmer
            g2.setColor(new Color(255, 255, 255, 16));
            g2.fillRoundRect(8, 8, w - 16, 36, 14, 14);

            // Border glow
            GradientPaint border = new GradientPaint(
                0, 0, new Color(180, 190, 255, 200),
                w, h, new Color(100,  80, 255,  60)
            );
            g2.setPaint(border);
            g2.setStroke(new BasicStroke(1.3f));
            g2.drawRoundRect(1, 1, w - 2, h - 2, 24, 24);

            g2.dispose();
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  ROUNDED BORDER  –  for text fields
    // ══════════════════════════════════════════════════════════════════════════
    static class RoundBorder extends AbstractBorder {
        private final Color color;
        private final int   radius;
        RoundBorder(Color color, int radius) { this.color = color; this.radius = radius; }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(4, 8, 4, 8); }
        @Override public Insets getBorderInsets(Component c, Insets i) { i.set(4, 8, 4, 8); return i; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginFrame::new);
    }
}
