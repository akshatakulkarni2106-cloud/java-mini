package com.college.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import com.college.dao.ComplaintDAO;

public class ComplaintForm extends JFrame {

    private final int userId;
    private JTextArea complaintArea;
    private JComboBox<String> categoryBox;

    // ── Palette ──────────────────────────────────────────────────────────────
    private static final Color BG_DEEP    = new Color(10,  12,  24);
    private static final Color BG_CARD    = new Color(18,  22,  45);
    private static final Color ACCENT     = new Color(99, 179, 255);
    private static final Color ACCENT2    = new Color(138, 118, 255);
    private static final Color TEXT_HEAD  = new Color(236, 243, 255);
    private static final Color TEXT_BODY  = new Color(170, 190, 230);
    private static final Color BORDER_CLR = new Color(55,  75, 120);
    private static final Color FIELD_BG   = new Color(14,  18,  38);

    public ComplaintForm(int userId) {
        this.userId = userId;

        setTitle("Register Complaint");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(560, 540);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(false);

        // ── Root with custom paint ───────────────────────────────────────────
        MeshPanel root = new MeshPanel();
        root.setLayout(new BorderLayout());
        setContentPane(root);

        // ── Top bar ─────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(28, 36, 0, 36));
        root.add(topBar, BorderLayout.NORTH);

        // Icon badge
        JLabel iconBadge = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, ACCENT, getWidth(), getHeight(), ACCENT2);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, 44, 44, 14, 14);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 20));
                FontMetrics fm = g2.getFontMetrics();
                String sym = "✉";
                g2.drawString(sym, (44 - fm.stringWidth(sym)) / 2, (44 + fm.getAscent() - fm.getDescent()) / 2 - 1);
                g2.dispose();
            }
        };
        iconBadge.setPreferredSize(new Dimension(44, 44));
        topBar.add(iconBadge);

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));

        JLabel heading = new JLabel("Submit a Complaint");
        heading.setFont(new Font("Georgia", Font.BOLD, 22));
        heading.setForeground(TEXT_HEAD);

        JLabel sub = new JLabel("We'll review and respond within 48 hours.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(120, 150, 200));

        titleStack.add(heading);
        titleStack.add(Box.createVerticalStrut(3));
        titleStack.add(sub);
        topBar.add(titleStack);

        // ── Divider ─────────────────────────────────────────────────────────
        JPanel divider = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                LinearGradientPaint gp = new LinearGradientPaint(
                    new Point2D.Float(0, 0),
                    new Point2D.Float(getWidth(), 0),
                    new float[] {0f, 0.5f, 1f},
                    new Color[] {new Color(0,0,0,0), BORDER_CLR, new Color(0,0,0,0)}
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), 1);
                g2.dispose();
            }
        };
        divider.setOpaque(false);
        divider.setPreferredSize(new Dimension(0, 20));

        // ── Form panel ──────────────────────────────────────────────────────
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 36, 36, 36));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // ── Details label ──
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 8, 0);
        formPanel.add(makeFieldLabel("Complaint Details"), gbc);

        // ── Text area ──
        complaintArea = new JTextArea(8, 30);
        complaintArea.setLineWrap(true);
        complaintArea.setWrapStyleWord(true);
        complaintArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        complaintArea.setBackground(FIELD_BG);
        complaintArea.setForeground(TEXT_BODY);
        complaintArea.setCaretColor(ACCENT);
        complaintArea.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        complaintArea.setSelectionColor(new Color(99, 179, 255, 60));

        JScrollPane scroll = new JScrollPane(complaintArea);
        scroll.setBorder(new RoundedBorder(BORDER_CLR, 10, 1));
        scroll.setBackground(FIELD_BG);
        scroll.getViewport().setBackground(FIELD_BG);
        styleScrollBar(scroll.getVerticalScrollBar());

        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 18, 0);
        formPanel.add(scroll, gbc);

        // ── Category label ──
        gbc.gridy = 2; gbc.gridwidth = 1; gbc.insets = new Insets(0, 0, 8, 10);
        formPanel.add(makeFieldLabel("Category"), gbc);
        gbc.gridx = 1; gbc.insets = new Insets(0, 0, 8, 0);
        formPanel.add(new JLabel(), gbc); // spacer

        // ── Category combo ──
        categoryBox = new JComboBox<>(new String[]{"Academic", "Hostel", "Technical", "Other"});
        categoryBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        categoryBox.setBackground(FIELD_BG);
        categoryBox.setForeground(TEXT_BODY);
        categoryBox.setBorder(new RoundedBorder(BORDER_CLR, 10, 1));
        styleCombo(categoryBox);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 26, 0);
        formPanel.add(categoryBox, gbc);

        // ── Submit button ──
        GradientButton submitBtn = new GradientButton("Submit Complaint");
        submitBtn.setPreferredSize(new Dimension(0, 48));
        gbc.gridy = 4; gbc.insets = new Insets(0, 0, 0, 0);
        formPanel.add(submitBtn, gbc);

        submitBtn.addActionListener(e -> handleSubmit());

        // ── Assemble ────────────────────────────────────────────────────────
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(divider);
        center.add(formPanel);
        root.add(center, BorderLayout.CENTER);

        setVisible(true);
    }

    // ── Helper: field label ──────────────────────────────────────────────────
    private JLabel makeFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(new Color(190, 210, 255));
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return lbl;
    }

    // ── Style vertical scrollbar ─────────────────────────────────────────────
    private void styleScrollBar(JScrollBar bar) {
        bar.setBackground(FIELD_BG);
        bar.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(60, 90, 160);
                trackColor = FIELD_BG;
            }
            @Override protected JButton createDecreaseButton(int o) { return zeroBtn(); }
            @Override protected JButton createIncreaseButton(int o) { return zeroBtn(); }
            private JButton zeroBtn() {
                JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b;
            }
        });
    }

    // ── Style combo box ──────────────────────────────────────────────────────
    private void styleCombo(JComboBox<String> box) {
        box.setUI(new BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                JButton b = new JButton("▾");
                b.setBackground(FIELD_BG);
                b.setForeground(ACCENT);
                b.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
                b.setFocusPainted(false);
                b.setContentAreaFilled(false);
                b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                return b;
            }
        });

        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setBackground(isSelected ? new Color(30, 45, 90) : FIELD_BG);
                lbl.setForeground(isSelected ? ACCENT : TEXT_BODY);
                lbl.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                return lbl;
            }
        });

        // Style the popup
        Object popupObj = box.getUI().getAccessibleChild(box, 0);
        if (popupObj instanceof JPopupMenu) {
            ((JPopupMenu) popupObj).setBorder(new RoundedBorder(BORDER_CLR, 10, 1));
        }
    }

    // ── Submit logic ─────────────────────────────────────────────────────────
    private void handleSubmit() {
        String complaint = complaintArea.getText().trim();
        String category  = (String) categoryBox.getSelectedItem();

        if (complaint.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please describe your complaint before submitting.",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean status = ComplaintDAO.addComplaint(userId, complaint, category);
        if (status) {
            JOptionPane.showMessageDialog(this,
                "Complaint submitted successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            new DashboardFrame(userId);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                "Unable to submit complaint. Please try again.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    // Inner classes
    // ═════════════════════════════════════════════════════════════════════════

    /** Background panel with gradient mesh + noise texture */
    static class MeshPanel extends JPanel {
        private final BufferedImage noise;
        MeshPanel() {
            noise = makeNoise(600, 600);
        }
        private static BufferedImage makeNoise(int w, int h) {
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            java.util.Random rng = new java.util.Random(42);
            for (int y = 0; y < h; y++)
                for (int x = 0; x < w; x++) {
                    int v = rng.nextInt(40);
                    img.setRGB(x, y, new Color(v, v, v+10, 18).getRGB());
                }
            return img;
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            // base
            g2.setColor(BG_DEEP);
            g2.fillRect(0, 0, w, h);

            // radial glows
            paintGlow(g2, w/2, -40,  300, new Color(99, 179, 255, 28));
            paintGlow(g2, w-60, h-60, 220, new Color(138, 118, 255, 22));
            paintGlow(g2, 40,   h/2,  180, new Color(60, 140, 255, 18));

            // card background
            g2.setColor(BG_CARD);
            g2.fillRoundRect(24, 24, w-48, h-48, 20, 20);

            // subtle card border
            g2.setColor(BORDER_CLR);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(24, 24, w-48, h-48, 20, 20);

            // noise overlay
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.18f));
            g2.drawImage(noise, 0, 0, w, h, null);

            g2.dispose();
        }
        private void paintGlow(Graphics2D g2, int cx, int cy, int r, Color c) {
            RadialGradientPaint rg = new RadialGradientPaint(
                new Point2D.Float(cx, cy), r,
                new float[]{0f, 1f},
                new Color[]{c, new Color(c.getRed(), c.getGreen(), c.getBlue(), 0)}
            );
            g2.setPaint(rg);
            g2.fillOval(cx-r, cy-r, r*2, r*2);
        }
    }

    /** Gradient pill button with hover animation */
    static class GradientButton extends JButton {
        private float hover = 0f;
        private Timer hoverTimer;

        GradientButton(String text) {
            super(text);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFont(new Font("Segoe UI", Font.BOLD, 15));
            setForeground(Color.WHITE);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            hoverTimer = new Timer(16, null);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) {
                    hoverTimer.stop();
                    hoverTimer = new Timer(16, ev -> {
                        hover = Math.min(1f, hover + 0.08f);
                        repaint();
                        if (hover >= 1f) ((Timer) ev.getSource()).stop();
                    });
                    hoverTimer.start();
                }
                @Override public void mouseExited(MouseEvent e) {
                    hoverTimer.stop();
                    hoverTimer = new Timer(16, ev -> {
                        hover = Math.max(0f, hover - 0.08f);
                        repaint();
                        if (hover <= 0f) ((Timer) ev.getSource()).stop();
                    });
                    hoverTimer.start();
                }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            // shadow
            g2.setColor(new Color(0,0,0, (int)(60 + 40*hover)));
            g2.fillRoundRect(3, 6, w-6, h-4, 14, 14);

            // gradient fill
            Color c1 = blend(new Color(70, 150, 255), new Color(110, 195, 255), hover);
            Color c2 = blend(new Color(110, 90, 255),  new Color(150, 130, 255), hover);
            GradientPaint gp = new GradientPaint(0, 0, c1, w, h, c2);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, w, h-4, 14, 14);

            // shimmer
            if (hover > 0.01f) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f * hover));
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, w, h/2, 14, 14);
            }

            g2.dispose();
            super.paintComponent(g);
        }

        private static Color blend(Color a, Color b, float t) {
            return new Color(
                (int)(a.getRed()   + (b.getRed()   - a.getRed())   * t),
                (int)(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int)(a.getBlue()  + (b.getBlue()  - a.getBlue())  * t)
            );
        }
    }

    /** Rounded border with adjustable radius and thickness */
    static class RoundedBorder implements Border {
        private final Color color;
        private final int radius, thickness;
        RoundedBorder(Color color, int radius, int thickness) {
            this.color = color; this.radius = radius; this.thickness = thickness;
        }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x, y, w-1, h-1, radius, radius);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(radius/2, radius/2, radius/2, radius/2); }
        @Override public boolean isBorderOpaque() { return false; }
    }
}
