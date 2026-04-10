package com.college.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.Random;

public class DashboardFrame extends JFrame {

    private final int userId;

    // ── Palette ───────────────────────────────────────────────────────────
    private static final Color BG_TOP      = new Color(8,  14, 30);
    private static final Color BG_BOT      = new Color(15, 25, 50);
    private static final Color ACCENT      = new Color(82, 175, 255);
    private static final Color ACCENT2     = new Color(120, 80, 255);
    private static final Color ACCENT3     = new Color(255, 90, 140);
    private static final Color GLASS_FILL  = new Color(255, 255, 255, 18);
    private static final Color GLASS_BORD  = new Color(255, 255, 255, 55);
    private static final Color TEXT_HEAD   = new Color(230, 240, 255);
    private static final Color TEXT_MUTED  = new Color(160, 180, 220);

    public DashboardFrame(int userId) {
        this.userId = userId;

        setTitle("AISSMS IOIT · Student Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(false);

        AnimatedPanel root = new AnimatedPanel();
        root.setLayout(new BorderLayout());
        setContentPane(root);

        // ── Top bar ───────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(new EmptyBorder(28, 36, 0, 36));

        JLabel collegeLbl = new JLabel("AISSMS IOIT");
        collegeLbl.setFont(new Font("Serif", Font.BOLD, 13));
        collegeLbl.setForeground(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 180));

        JLabel titleLbl = new JLabel("Student Dashboard");
        titleLbl.setFont(new Font("Serif", Font.BOLD, 28));
        titleLbl.setForeground(TEXT_HEAD);

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.add(collegeLbl);
        titleStack.add(Box.createVerticalStrut(2));
        titleStack.add(titleLbl);

        // User badge
        JPanel badge = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(GLASS_FILL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.setColor(GLASS_BORD);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.setBorder(new EmptyBorder(8, 18, 8, 18));
        JLabel badgeLbl = new JLabel("👤  User #" + userId);
        badgeLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        badgeLbl.setForeground(TEXT_HEAD);
        badge.add(badgeLbl);

        topBar.add(titleStack, BorderLayout.WEST);
        topBar.add(badge,      BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // ── Centre: stat cards + action buttons ───────────────────────────
        JPanel centre = new JPanel(new BorderLayout(0, 24));
        centre.setOpaque(false);
        centre.setBorder(new EmptyBorder(28, 36, 0, 36));

        // Stat cards row
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 16, 0));
        statsRow.setOpaque(false);
        statsRow.add(statCard("📋", "Total",    "—", ACCENT));
        statsRow.add(statCard("⏳", "Pending",  "—", new Color(255, 190, 60)));
        statsRow.add(statCard("✅", "Resolved", "—", new Color(60, 210, 130)));
        centre.add(statsRow, BorderLayout.NORTH);

        // Subtitle
        JLabel sub = new JLabel("Raise issues, track complaints, and stay informed.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(TEXT_MUTED);
        sub.setBorder(new EmptyBorder(4, 0, 4, 0));
        centre.add(sub, BorderLayout.CENTER);

        // Action buttons row
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 16, 0));
        btnRow.setOpaque(false);

        GlowButton addBtn  = new GlowButton("➕   Add Complaint",  ACCENT,  new Color(40, 100, 200));
        GlowButton logoutBtn = new GlowButton("🚪   Logout",         ACCENT3, new Color(160, 30, 70));
        btnRow.add(addBtn);
        btnRow.add(logoutBtn);
        centre.add(btnRow, BorderLayout.SOUTH);

        root.add(centre, BorderLayout.CENTER);

        // ── Bottom bar ────────────────────────────────────────────────────
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(18, 36, 22, 36));

        JSeparator sep = new JSeparator() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(255,255,255,0),
                        getWidth()/2f, 0, new Color(255,255,255,40)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        sep.setPreferredSize(new Dimension(0, 1));

        JLabel footer = new JLabel("v2.0  ·  AISSMS IOIT  ·  College Complaint Management System",
                SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footer.setForeground(new Color(255,255,255,60));
        footer.setBorder(new EmptyBorder(8, 0, 0, 0));

        bottom.add(sep,    BorderLayout.NORTH);
        bottom.add(footer, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        // ── Actions ───────────────────────────────────────────────────────
        addBtn.addActionListener(e -> {
            new ComplaintForm(userId);
            dispose();
        });
        logoutBtn.addActionListener(e -> {
            new LoginFrame();
            dispose();
        });

        setVisible(true);
    }

    // ── Stat card ─────────────────────────────────────────────────────────
    private JPanel statCard(String icon, String label, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // glass fill
                g2.setColor(GLASS_FILL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);

                // top accent line
                g2.setPaint(new GradientPaint(0, 0, accent,
                        getWidth(), 0, new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0)));
                g2.fillRoundRect(0, 0, getWidth(), 3, 3, 3);

                // border
                g2.setColor(GLASS_BORD);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel iconLbl = new JLabel(icon + "  " + label);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        iconLbl.setForeground(TEXT_MUTED);

        JLabel valLbl = new JLabel(value, SwingConstants.LEFT);
        valLbl.setFont(new Font("Serif", Font.BOLD, 34));
        valLbl.setForeground(accent);

        card.add(iconLbl, BorderLayout.NORTH);
        card.add(valLbl,  BorderLayout.CENTER);
        return card;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  Animated starfield background
    // ═══════════════════════════════════════════════════════════════════════
    static class AnimatedPanel extends JPanel {
        private static final int N_ORBS   = 6;
        private static final int N_STARS  = 80;
        private final float[] sx, sy, sa;        // stars
        private final float[] ox, oy, or_, oph, osp; // orbs
        private final int[]   oc;
        private float t = 0;
        private final Random rnd = new Random();
        private static final int[][] PAL = {
            {82,175,255},{120,80,255},{255,90,140},{60,210,130},{255,190,60}
        };

        AnimatedPanel() {
            setOpaque(true);
            sx  = new float[N_STARS]; sy = new float[N_STARS]; sa = new float[N_STARS];
            ox  = new float[N_ORBS];  oy = new float[N_ORBS];
            or_ = new float[N_ORBS];  oph = new float[N_ORBS]; osp = new float[N_ORBS];
            oc  = new int[N_ORBS];
            for (int i = 0; i < N_STARS; i++) {
                sx[i] = rnd.nextFloat() * 700;
                sy[i] = rnd.nextFloat() * 500;
                sa[i] = .2f + rnd.nextFloat() * .8f;
            }
            for (int i = 0; i < N_ORBS; i++) {
                ox[i]  = rnd.nextFloat() * 700;
                oy[i]  = rnd.nextFloat() * 500;
                or_[i] = 120 + rnd.nextFloat() * 160;
                oph[i] = rnd.nextFloat() * (float)Math.PI * 2;
                osp[i] = .003f + rnd.nextFloat() * .004f;
                oc[i]  = i % PAL.length;
            }
            new Timer(16, e -> { t += .008f; repaint(); }).start();
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int W = getWidth(), H = getHeight();
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // background gradient
            g2.setPaint(new GradientPaint(0,0,BG_TOP,W,H,BG_BOT));
            g2.fillRect(0, 0, W, H);

            // orbs
            for (int i = 0; i < N_ORBS; i++) {
                oph[i] += osp[i];
                ox[i]  += (float)(Math.sin(oph[i]) * .4);
                oy[i]  += (float)(Math.cos(oph[i]*.7) * .3);
                if (ox[i] < -or_[i]) ox[i] = W + or_[i];
                if (ox[i] > W+or_[i]) ox[i] = -or_[i];
                if (oy[i] < -or_[i]) oy[i] = H + or_[i];
                if (oy[i] > H+or_[i]) oy[i] = -or_[i];
                int[] c = PAL[oc[i]];
                g2.setPaint(new RadialGradientPaint(
                    new Point2D.Float(ox[i], oy[i]), or_[i],
                    new float[]{0f, .5f, 1f},
                    new Color[]{
                        new Color(c[0],c[1],c[2], 40),
                        new Color(c[0],c[1],c[2], 15),
                        new Color(c[0],c[1],c[2],  0)
                    }
                ));
                g2.fillRect(0, 0, W, H);
            }

            // stars
            for (int i = 0; i < N_STARS; i++) {
                float twinkle = .4f + .6f * (float)(Math.sin(t * 2 + i) * .5 + .5);
                g2.setColor(new Color(1f, 1f, 1f, sa[i] * twinkle));
                g2.fillOval((int)sx[i], (int)sy[i], 2, 2);
            }

            // subtle grid lines
            g2.setStroke(new BasicStroke(.5f));
            g2.setColor(new Color(255,255,255,8));
            for (int x = 0; x < W; x += 60) g2.drawLine(x, 0, x, H);
            for (int y = 0; y < H; y += 60) g2.drawLine(0, y, W, y);
        }
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  Glow button
    // ═══════════════════════════════════════════════════════════════════════
    static class GlowButton extends JButton {
        private final Color c1, c2;
        private boolean hovered = false;
        private float glowAlpha = 0f;
        private Timer glowTimer;

        GlowButton(String text, Color c1, Color c2) {
            super(text);
            this.c1 = c1; this.c2 = c2;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 15));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(16, 24, 16, 24));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    animateGlow(true);
                }
                @Override public void mouseExited(MouseEvent e) {
                    hovered = false;
                    animateGlow(false);
                }
            });
        }

        private void animateGlow(boolean in) {
            if (glowTimer != null) glowTimer.stop();
            glowTimer = new Timer(12, e -> {
                glowAlpha += in ? .08f : -.08f;
                if (glowAlpha >= 1f) { glowAlpha = 1f; ((Timer)e.getSource()).stop(); }
                if (glowAlpha <= 0f) { glowAlpha = 0f; ((Timer)e.getSource()).stop(); }
                repaint();
            });
            glowTimer.start();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // glow shadow
            if (glowAlpha > 0) {
                g2.setColor(new Color(c1.getRed(), c1.getGreen(), c1.getBlue(),
                        (int)(60 * glowAlpha)));
                g2.fillRoundRect(-6, -6, getWidth()+12, getHeight()+12, 22, 22);
            }

            // fill
            g2.setPaint(new GradientPaint(0, 0,
                    hovered ? c1.brighter() : c1,
                    getWidth(), getHeight(), c2));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);

            // inner highlight
            g2.setPaint(new GradientPaint(0, 0, new Color(255,255,255,40),
                    0, getHeight()/2f, new Color(255,255,255,0)));
            g2.fillRoundRect(1, 1, getWidth()-2, getHeight()/2, 13, 13);

            // border
            g2.setColor(new Color(255,255,255,60));
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 14, 14);

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
