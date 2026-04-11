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
    private JTextArea       complaintArea;
    private JComboBox<String> categoryBox;

    // ── Palette ──────────────────────────────────────────────────────────────
    private static final Color BG_DEEP    = new Color(10,  13,  20);
    private static final Color BG_CARD    = new Color(16,  20,  32);
    private static final Color ACCENT     = new Color(94, 234, 212);
    private static final Color ACCENT2    = new Color(139, 92, 246);
    private static final Color TEXT_HEAD  = new Color(226, 232, 240);
    private static final Color TEXT_BODY  = new Color(148, 163, 184);
    private static final Color BORDER_CLR = new Color(30,  41,  59);
    private static final Color FIELD_BG   = new Color(13,  17,  26);

    // categories — must match AdminFrame
    private static final String[] CATEGORIES = {
        "Academics", "Hostel", "Canteen", "Transport", "Library", "Other"
    };

    // category icons (emoji)
    private static final String[] CAT_ICONS = {"📚", "🏠", "🍽", "🚌", "📖", "📋"};

    public ComplaintForm(int userId) {
        this.userId = userId;
        setTitle("Register Complaint");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(520, 580);
        setLocationRelativeTo(null);
        setResizable(false);

        MeshPanel root = new MeshPanel();
        root.setLayout(new BorderLayout());
        setContentPane(root);

        root.add(buildHeader(),  BorderLayout.NORTH);
        root.add(buildForm(),    BorderLayout.CENTER);
        root.add(buildFooter(),  BorderLayout.SOUTH);

        setVisible(true);
    }

    // ══════════════════════════════ HEADER ═════════════════════════════════
    private JPanel buildHeader() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(28, 32, 16, 32));

        JPanel iconRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        iconRow.setOpaque(false);

        // icon badge
        JLabel iconBadge = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, ACCENT, 44, 44, ACCENT2);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, 46, 46, 14, 14);
                g2.setColor(new Color(10,13,20));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
                g2.drawString("✉", 10, 32);
                g2.dispose();
            }
        };
        iconBadge.setPreferredSize(new Dimension(46, 46));

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Submit a Complaint");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heading.setForeground(TEXT_HEAD);

        JLabel sub = new JLabel("We'll review and respond within 48 hours.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(100, 116, 139));

        textCol.add(heading);
        textCol.add(Box.createVerticalStrut(3));
        textCol.add(sub);

        iconRow.add(iconBadge);
        iconRow.add(textCol);
        bar.add(iconRow, BorderLayout.CENTER);

        // thin gradient divider
        JPanel divider = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                LinearGradientPaint gp = new LinearGradientPaint(
                    0, 0, getWidth(), 0,
                    new float[]{0f, 0.3f, 0.7f, 1f},
                    new Color[]{new Color(0,0,0,0), ACCENT, ACCENT2, new Color(0,0,0,0)}
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), 1);
                g2.dispose();
            }
        };
        divider.setOpaque(false);
        divider.setPreferredSize(new Dimension(0, 1));

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(bar,     BorderLayout.CENTER);
        wrap.add(divider, BorderLayout.SOUTH);
        return wrap;
    }

    // ══════════════════════════════ FORM ═══════════════════════════════════
    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(20, 32, 10, 32));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // ── Complaint label ──
        gbc.gridx=0; gbc.gridy=0; gbc.gridwidth=2; gbc.insets=new Insets(0,0,7,0);
        form.add(fieldLabel("Complaint Details"), gbc);

        // ── Textarea with char counter ──
        complaintArea = new JTextArea(8, 30);
        complaintArea.setLineWrap(true);
        complaintArea.setWrapStyleWord(true);
        complaintArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        complaintArea.setBackground(FIELD_BG);
        complaintArea.setForeground(TEXT_BODY);
        complaintArea.setCaretColor(ACCENT);
        complaintArea.setBorder(new EmptyBorder(12, 14, 12, 14));
        complaintArea.setSelectionColor(new Color(94, 234, 212, 50));

        // placeholder behavior
        String taPlaceholder = "Describe your complaint in detail...";
        complaintArea.setText(taPlaceholder);
        complaintArea.setForeground(new Color(70, 85, 110));
        complaintArea.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (complaintArea.getText().equals(taPlaceholder)) {
                    complaintArea.setText("");
                    complaintArea.setForeground(TEXT_BODY);
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (complaintArea.getText().isEmpty()) {
                    complaintArea.setText(taPlaceholder);
                    complaintArea.setForeground(new Color(70,85,110));
                }
            }
        });

        JScrollPane scroll = new JScrollPane(complaintArea);
        scroll.setBorder(new RoundedBorder(BORDER_CLR, 10, 1));
        scroll.setBackground(FIELD_BG);
        scroll.getViewport().setBackground(FIELD_BG);
        styleScrollBar(scroll.getVerticalScrollBar());

        gbc.gridy=1; gbc.insets=new Insets(0,0,4,0);
        form.add(scroll, gbc);

        // char counter
        JLabel charCount = new JLabel("0 / 500");
        charCount.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        charCount.setForeground(new Color(70,85,110));
        charCount.setHorizontalAlignment(SwingConstants.RIGHT);
        complaintArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            void update() {
                String t = complaintArea.getText();
                if (t.equals(taPlaceholder)) { charCount.setText("0 / 500"); return; }
                int len = t.length();
                charCount.setText(len + " / 500");
                charCount.setForeground(len > 450 ? new Color(248,113,113) : new Color(70,85,110));
            }
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e)  { update(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e)  { update(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
        });

        gbc.gridy=2; gbc.insets=new Insets(0,0,18,0);
        form.add(charCount, gbc);

        // ── Category label ──
        gbc.gridy=3; gbc.insets=new Insets(0,0,7,0);
        form.add(fieldLabel("Category"), gbc);

        // ── Category selector (custom pill buttons) ──
        JPanel catPanel = new JPanel(new GridLayout(2, 3, 8, 8));
        catPanel.setOpaque(false);

        ButtonGroup catGroup = new ButtonGroup();
        JToggleButton[] catBtns = new JToggleButton[CATEGORIES.length];
        for (int i = 0; i < CATEGORIES.length; i++) {
            final String cat = CATEGORIES[i];
            final String icon = CAT_ICONS[i];
            JToggleButton tb = new JToggleButton(icon + "  " + cat) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (isSelected()) {
                        GradientPaint gp = new GradientPaint(0,0,ACCENT,getWidth(),getHeight(),ACCENT2);
                        g2.setPaint(gp);
                        g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                        setForeground(new Color(10,13,20));
                    } else {
                        g2.setColor(FIELD_BG);
                        g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                        g2.setColor(BORDER_CLR);
                        g2.setStroke(new BasicStroke(1f));
                        g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                        if (getModel().isRollover()) {
                            g2.setColor(new Color(ACCENT.getRed(),ACCENT.getGreen(),ACCENT.getBlue(),20));
                            g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                        }
                        setForeground(TEXT_BODY);
                    }
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            tb.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            tb.setForeground(TEXT_BODY);
            tb.setContentAreaFilled(false);
            tb.setBorderPainted(false);
            tb.setFocusPainted(false);
            tb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            tb.setPreferredSize(new Dimension(0, 42));
            catGroup.add(tb);
            catBtns[i] = tb;
            catPanel.add(tb);
        }
        catBtns[0].setSelected(true); // default: Academics

        // hidden combo to still work with existing logic
        categoryBox = new JComboBox<>(CATEGORIES);
        categoryBox.setVisible(false);
        for (int i=0; i<CATEGORIES.length; i++) {
            final int fi = i;
            catBtns[i].addActionListener(e -> categoryBox.setSelectedIndex(fi));
        }

        gbc.gridy=4; gbc.insets=new Insets(0,0,24,0);
        form.add(catPanel, gbc);

        // hidden combo
        gbc.gridy=5; gbc.insets=new Insets(0,0,0,0);
        form.add(categoryBox, gbc);

        // ── Submit button ──
        GradientButton submitBtn = new GradientButton("Submit Complaint  →");
        submitBtn.setPreferredSize(new Dimension(0, 50));
        gbc.gridy=6; gbc.insets=new Insets(0,0,0,0);
        form.add(submitBtn, gbc);

        submitBtn.addActionListener(e -> handleSubmit(taPlaceholder));

        return form;
    }

    // ══════════════════════════════ FOOTER ═════════════════════════════════
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
        footer.setOpaque(false);
        JLabel note = new JLabel("Your complaint is handled confidentially.");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        note.setForeground(new Color(55,70,90));
        footer.add(note);
        return footer;
    }

    // ══════════════════════════════ SUBMIT ═════════════════════════════════
    private void handleSubmit(String placeholder) {
        String complaint = complaintArea.getText().trim();
        String category  = (String) categoryBox.getSelectedItem();

        if (complaint.isEmpty() || complaint.equals(placeholder)) {
            shake(this);
            JOptionPane.showMessageDialog(this,
                "Please describe your complaint before submitting.",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (complaint.length() < 10) {
            JOptionPane.showMessageDialog(this,
                "Complaint is too short. Please provide more detail.",
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean ok = ComplaintDAO.addComplaint(userId, complaint, category);
        if (ok) {
            JOptionPane.showMessageDialog(this,
                "Complaint submitted successfully!\nYou'll hear back within 48 hours.",
                "Success ✓", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new DashboardFrame(userId);
        } else {
            JOptionPane.showMessageDialog(this,
                "Unable to submit. Please try again.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // shake animation for validation error
    private void shake(Window w) {
        final int[] offsets = {10, -10, 8, -8, 5, -5, 2, -2, 0};
        Point origin = w.getLocation();
        Timer t = new Timer(30, null);
        final int[] i = {0};
        t.addActionListener(e -> {
            if (i[0] < offsets.length) {
                w.setLocation(origin.x + offsets[i[0]++], origin.y);
            } else {
                w.setLocation(origin);
                ((Timer) e.getSource()).stop();
            }
        });
        t.start();
    }

    // ══════════════════════════════ HELPERS ════════════════════════════════
    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(148, 163, 184));
        return lbl;
    }

    private void styleScrollBar(JScrollBar bar) {
        bar.setBackground(FIELD_BG);
        bar.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(30,41,59);
                trackColor = FIELD_BG;
            }
            @Override protected JButton createDecreaseButton(int o) { return zero(); }
            @Override protected JButton createIncreaseButton(int o) { return zero(); }
            private JButton zero() { JButton b=new JButton(); b.setPreferredSize(new Dimension(0,0)); return b; }
        });
    }

    // ══════════════════════════════ INNER CLASSES ══════════════════════════

    static class MeshPanel extends JPanel {
        private static final Color BG_DEEP  = new Color(10,13,20);
        private static final Color BG_CARD  = new Color(16,20,32);
        private static final Color ACCENT   = new Color(94,234,212);
        private static final Color ACCENT2  = new Color(139,92,246);
        private static final Color BORDER   = new Color(30,41,59);
        private final BufferedImage noise;

        MeshPanel() { noise = makeNoise(600, 600); }

        private static BufferedImage makeNoise(int w, int h) {
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            java.util.Random rng = new java.util.Random(99);
            for (int y=0; y<h; y++)
                for (int x=0; x<w; x++) {
                    int v = rng.nextInt(30);
                    img.setRGB(x, y, new Color(v, v, v+8, 14).getRGB());
                }
            return img;
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();

            g2.setColor(BG_DEEP);
            g2.fillRect(0,0,w,h);

            // glows
            paintGlow(g2, w/2, -30,  280, new Color(94,234,212,22));
            paintGlow(g2, w-40, h-40, 200, new Color(139,92,246,18));
            paintGlow(g2, 30,  h/2,  160, new Color(60,130,250,14));

            // card
            g2.setColor(BG_CARD);
            g2.fillRoundRect(20,20,w-40,h-40,18,18);

            // card border with accent top
            GradientPaint borderGp = new GradientPaint(0,20,ACCENT,w,20,ACCENT2);
            g2.setPaint(borderGp);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(22, 20, w-22, 20);

            g2.setColor(BORDER);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(20,20,w-40,h-40,18,18);

            // noise
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f));
            g2.drawImage(noise,0,0,w,h,null);
            g2.dispose();
        }

        private void paintGlow(Graphics2D g2, int cx, int cy, int r, Color c) {
            RadialGradientPaint rg = new RadialGradientPaint(
                new Point2D.Float(cx,cy), r, new float[]{0f,1f},
                new Color[]{c, new Color(c.getRed(),c.getGreen(),c.getBlue(),0)});
            g2.setPaint(rg);
            g2.fillOval(cx-r,cy-r,r*2,r*2);
        }
    }

    static class GradientButton extends JButton {
        private float hover = 0f;
        private Timer hoverTimer;
        private static final Color C1 = new Color(94,234,212);
        private static final Color C2 = new Color(139,92,246);

        GradientButton(String text) {
            super(text);
            setOpaque(false); setContentAreaFilled(false);
            setBorderPainted(false); setFocusPainted(false);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(new Color(10,13,20));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { animTo(1f); }
                @Override public void mouseExited(MouseEvent e)  { animTo(0f); }
            });
        }

        private void animTo(float target) {
            if (hoverTimer != null) hoverTimer.stop();
            hoverTimer = new Timer(16, e -> {
                hover += (target - hover) * 0.15f;
                if (Math.abs(hover - target) < 0.01f) { hover = target; ((Timer)e.getSource()).stop(); }
                repaint();
            });
            hoverTimer.start();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(), h=getHeight();

            // shadow
            g2.setColor(new Color(0,0,0, (int)(50+30*hover)));
            g2.fillRoundRect(2,5,w-4,h-3,12,12);

            // gradient
            Color ca = blend(C1, C1.brighter(), hover);
            Color cb = blend(C2, C2.brighter(), hover);
            g2.setPaint(new GradientPaint(0,0,ca,w,h,cb));
            g2.fillRoundRect(0,0,w,h-3,12,12);

            // shimmer
            if (hover > 0.05f) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.15f*hover));
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0,0,w,h/2,12,12);
            }
            g2.dispose();
            super.paintComponent(g);
        }

        private static Color blend(Color a, Color b, float t) {
            return new Color(
                Math.min(255,(int)(a.getRed()   + (b.getRed()   - a.getRed())   * t)),
                Math.min(255,(int)(a.getGreen() + (b.getGreen() - a.getGreen()) * t)),
                Math.min(255,(int)(a.getBlue()  + (b.getBlue()  - a.getBlue())  * t))
            );
        }
    }

    static class RoundedBorder implements Border {
        private final Color color; private final int radius, thickness;
        RoundedBorder(Color color, int radius, int thickness) {
            this.color=color; this.radius=radius; this.thickness=thickness;
        }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color); g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x,y,w-1,h-1,radius,radius);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(radius/2,radius/2,radius/2,radius/2); }
        @Override public boolean isBorderOpaque() { return false; }
    }
}
