package com.college.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;
import java.util.Random;
import com.college.db.DBConnection;

public class DashboardFrame extends JFrame {

    private final int userId;

    // ── Palette (matches AdminFrame + ComplaintForm) ──────────────────────
    private static final Color BG_TOP     = new Color(8,  12, 22);
    private static final Color BG_BOT     = new Color(14, 20, 38);
    private static final Color ACCENT     = new Color(94, 234, 212);   // teal
    private static final Color ACCENT2    = new Color(139, 92, 246);   // purple
    private static final Color ACCENT3    = new Color(248, 113, 113);  // red
    private static final Color WARN_COL   = new Color(251, 191,  36);  // yellow
    private static final Color SUCCESS    = new Color( 52, 211, 153);  // green
    private static final Color INFO       = new Color( 96, 165, 250);  // blue
    private static final Color GLASS_FILL = new Color(255, 255, 255, 14);
    private static final Color GLASS_BORD = new Color(255, 255, 255, 40);
    private static final Color TEXT_HEAD  = new Color(226, 232, 240);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    // live stat labels
    private JLabel totalVal, pendingVal, resolvedVal;

    public DashboardFrame(int userId) {
        this.userId = userId;

        setTitle("AISSMS IOIT · Student Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(720, 540);
        setLocationRelativeTo(null);
        setResizable(false);

        AnimatedPanel root = new AnimatedPanel();
        root.setLayout(new BorderLayout());
        setContentPane(root);

        root.add(buildTopBar(),  BorderLayout.NORTH);
        root.add(buildCenter(),  BorderLayout.CENTER);
        root.add(buildFooter(),  BorderLayout.SOUTH);

        loadStats();
        setVisible(true);
    }

    // ══════════════════════════════ TOP BAR ════════════════════════════════
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(28, 36, 0, 36));

        // left: college + title
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel collegeLbl = new JLabel("AISSMS IOIT");
        collegeLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        collegeLbl.setForeground(new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 180));

        JLabel titleLbl = new JLabel("Student Dashboard");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLbl.setForeground(TEXT_HEAD);

        left.add(collegeLbl);
        left.add(Box.createVerticalStrut(3));
        left.add(titleLbl);

        // right: user badge
        JPanel badge = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // gradient border
                GradientPaint gp = new GradientPaint(0,0,ACCENT,getWidth(),getHeight(),ACCENT2);
                g2.setPaint(gp);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),getHeight(),getHeight());
                g2.setColor(new Color(10,13,22));
                g2.fillRoundRect(1,1,getWidth()-2,getHeight()-2,getHeight()-2,getHeight()-2);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.setBorder(new EmptyBorder(8, 20, 8, 20));
        JLabel badgeLbl = new JLabel("👤  User #" + userId);
        badgeLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        badgeLbl.setForeground(ACCENT);
        badge.add(badgeLbl);

        bar.add(left,  BorderLayout.WEST);
        bar.add(badge, BorderLayout.EAST);

        // accent divider
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        JPanel divider = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                LinearGradientPaint lp = new LinearGradientPaint(
                    0,0,getWidth(),0,
                    new float[]{0f,0.3f,0.7f,1f},
                    new Color[]{new Color(0,0,0,0),ACCENT,ACCENT2,new Color(0,0,0,0)});
                g2.setPaint(lp);
                g2.fillRect(0,0,getWidth(),1);
                g2.dispose();
            }
        };
        divider.setOpaque(false);
        divider.setPreferredSize(new Dimension(0,1));
        wrap.add(bar,     BorderLayout.CENTER);
        wrap.add(divider, BorderLayout.SOUTH);
        wrap.setBorder(new EmptyBorder(0,0,0,0));
        return wrap;
    }

    // ══════════════════════════════ CENTER ═════════════════════════════════
    private JPanel buildCenter() {
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(new EmptyBorder(28, 36, 16, 36));

        // ── stat cards row ──
        JPanel statsRow = new JPanel(new GridLayout(1, 3, 14, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        statsRow.setAlignmentX(LEFT_ALIGNMENT);

        JPanel totalCard   = statCard("Total",    "0", INFO);
        JPanel pendingCard = statCard("Pending",  "0", WARN_COL);
        JPanel resolvedCard= statCard("Resolved", "0", SUCCESS);

        statsRow.add(totalCard);
        statsRow.add(pendingCard);
        statsRow.add(resolvedCard);
        center.add(statsRow);
        center.add(Box.createVerticalStrut(22));

        // ── welcome message ──
        JPanel msgPanel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(GLASS_FILL);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);
                g2.setColor(GLASS_BORD);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                g2.dispose();
            }
        };
        msgPanel.setOpaque(false);
        msgPanel.setBorder(new EmptyBorder(16, 20, 16, 20));
        msgPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        msgPanel.setAlignmentX(LEFT_ALIGNMENT);

        JLabel msgIcon = new JLabel("📣");
        msgIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        JPanel msgText = new JPanel();
        msgText.setOpaque(false);
        msgText.setLayout(new BoxLayout(msgText, BoxLayout.Y_AXIS));
        JLabel msgTitle = new JLabel("Have an issue? Let us know.");
        msgTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        msgTitle.setForeground(TEXT_HEAD);
        JLabel msgSub = new JLabel("Raise issues, track complaints, and stay informed.");
        msgSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        msgSub.setForeground(TEXT_MUTED);
        msgText.add(msgTitle);
        msgText.add(Box.createVerticalStrut(3));
        msgText.add(msgSub);

        msgPanel.add(msgIcon, BorderLayout.WEST);
        msgPanel.add(Box.createHorizontalStrut(14), BorderLayout.CENTER);
        msgPanel.add(msgText, BorderLayout.EAST);

        // fix layout so text expands
        JPanel msgWrap = new JPanel(new BorderLayout(14,0));
        msgWrap.setOpaque(false);
        msgWrap.setBorder(new EmptyBorder(0,0,0,0));
        msgWrap.add(msgIcon,  BorderLayout.WEST);
        msgWrap.add(msgText,  BorderLayout.CENTER);
        msgPanel.removeAll();
        msgPanel.setLayout(new BorderLayout());
        msgPanel.add(msgWrap, BorderLayout.CENTER);

        center.add(msgPanel);
        center.add(Box.createVerticalStrut(22));

        // ── action buttons ──
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 14, 0));
        btnRow.setOpaque(false);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        btnRow.setAlignmentX(LEFT_ALIGNMENT);

        GlowButton addBtn    = new GlowButton("➕   Add Complaint", ACCENT,  ACCENT2);
        GlowButton logoutBtn = new GlowButton("🚪   Logout",         ACCENT3, new Color(180, 40, 80));

        addBtn.addActionListener(e -> { dispose(); new ComplaintForm(userId); });
        logoutBtn.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) { dispose(); new LoginFrame(); }
        });

        btnRow.add(addBtn);
        btnRow.add(logoutBtn);
        center.add(btnRow);

        return center;
    }

    // ══════════════════════════════ FOOTER ═════════════════════════════════
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(8, 36, 18, 36));

        JPanel sep = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0,0,new Color(255,255,255,0),
                    getWidth()/2f,0,new Color(255,255,255,30)));
                g2.fillRect(0,0,getWidth(),1);
                g2.dispose();
            }
        };
        sep.setOpaque(false);
        sep.setPreferredSize(new Dimension(0,1));

        JLabel lbl = new JLabel("v2.0  ·  AISSMS IOIT  ·  College Complaint Management System",
            SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lbl.setForeground(new Color(255,255,255,45));
        lbl.setBorder(new EmptyBorder(8,0,0,0));

        footer.add(sep, BorderLayout.NORTH);
        footer.add(lbl, BorderLayout.CENTER);
        return footer;
    }

    // ══════════════════════════════ STAT CARD ══════════════════════════════
    private JPanel statCard(String label, String initVal, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0,8)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // fill
                g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),12));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
                // top accent bar
                GradientPaint gp = new GradientPaint(0,0,accent,getWidth(),0,
                    new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),0));
                g2.setPaint(gp);
                g2.fillRoundRect(0,0,getWidth(),3,3,3);
                // border
                g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),50));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,16,16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(16,20,16,20));

        JLabel labelLbl = new JLabel(label.toUpperCase());
        labelLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        labelLbl.setForeground(TEXT_MUTED);

        JLabel valLbl = new JLabel(initVal);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valLbl.setForeground(accent);

        // bottom progress-style accent line
        JPanel line = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),60));
                g2.fillRoundRect(0,0,getWidth()/2,getHeight(),2,2);
                g2.dispose();
            }
        };
        line.setOpaque(false);
        line.setPreferredSize(new Dimension(0,3));

        card.add(labelLbl, BorderLayout.NORTH);
        card.add(valLbl,   BorderLayout.CENTER);
        card.add(line,     BorderLayout.SOUTH);

        // save references
        if ("Total".equals(label))    totalVal    = valLbl;
        if ("Pending".equals(label))  pendingVal  = valLbl;
        if ("Resolved".equals(label)) resolvedVal = valLbl;

        return card;
    }

    // ══════════════════════════════ LOAD STATS ═════════════════════════════
    private void loadStats() {
        try {
            Connection con = DBConnection.getConnection();
            if (con == null) return;

            PreparedStatement ps = con.prepareStatement(
                "SELECT " +
                "COUNT(*) AS total, " +
                "SUM(CASE WHEN status='Pending'  THEN 1 ELSE 0 END) AS pending, " +
                "SUM(CASE WHEN status='Resolved' THEN 1 ELSE 0 END) AS resolved " +
                "FROM complaints WHERE user_id=?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int total    = rs.getInt("total");
                int pending  = rs.getInt("pending");
                int resolved = rs.getInt("resolved");

                SwingUtilities.invokeLater(() -> {
                    if (totalVal    != null) totalVal.setText(String.valueOf(total));
                    if (pendingVal  != null) pendingVal.setText(String.valueOf(pending));
                    if (resolvedVal != null) resolvedVal.setText(String.valueOf(resolved));
                });
            }
            rs.close(); ps.close(); con.close();
        } catch (Exception e) {
            System.out.println("Stats load error: " + e.getMessage());
        }
    }

    // ══════════════════════════════ ANIMATED BG ════════════════════════════
    static class AnimatedPanel extends JPanel {
        private static final int N_ORBS  = 5;
        private static final int N_STARS = 70;

        private final float[] sx, sy, sa;
        private final float[] ox, oy, or_, oph, osp;
        private final int[]   oc;
        private float t = 0;
        private final Random rnd = new Random();

        private static final int[][] PAL = {
            {94,234,212},{139,92,246},{248,113,113},{52,211,153},{251,191,36}
        };

        AnimatedPanel() {
            setOpaque(true);
            sx  = new float[N_STARS]; sy = new float[N_STARS]; sa = new float[N_STARS];
            ox  = new float[N_ORBS];  oy = new float[N_ORBS];
            or_ = new float[N_ORBS];  oph= new float[N_ORBS]; osp= new float[N_ORBS];
            oc  = new int[N_ORBS];

            for (int i=0;i<N_STARS;i++) {
                sx[i]=rnd.nextFloat()*720;
                sy[i]=rnd.nextFloat()*540;
                sa[i]=.15f+rnd.nextFloat()*.7f;
            }
            for (int i=0;i<N_ORBS;i++) {
                ox[i] =rnd.nextFloat()*720;
                oy[i] =rnd.nextFloat()*540;
                or_[i]=100+rnd.nextFloat()*150;
                oph[i]=rnd.nextFloat()*(float)Math.PI*2;
                osp[i]=.002f+rnd.nextFloat()*.003f;
                oc[i] =i%PAL.length;
            }
            new javax.swing.Timer(16, e -> { t+=.007f; repaint(); }).start();
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int W=getWidth(), H=getHeight();
            Graphics2D g2=(Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // bg gradient
            g2.setPaint(new GradientPaint(0,0,BG_TOP,W,H,BG_BOT));
            g2.fillRect(0,0,W,H);

            // orbs
            for (int i=0;i<N_ORBS;i++) {
                oph[i]+=osp[i];
                ox[i]+=(float)(Math.sin(oph[i])*.35);
                oy[i]+=(float)(Math.cos(oph[i]*.7)*.25);
                if (ox[i]<-or_[i]) ox[i]=W+or_[i];
                if (ox[i]>W+or_[i]) ox[i]=-or_[i];
                if (oy[i]<-or_[i]) oy[i]=H+or_[i];
                if (oy[i]>H+or_[i]) oy[i]=-or_[i];
                int[] c=PAL[oc[i]];
                g2.setPaint(new RadialGradientPaint(
                    new Point2D.Float(ox[i],oy[i]),or_[i],
                    new float[]{0f,.5f,1f},
                    new Color[]{
                        new Color(c[0],c[1],c[2],35),
                        new Color(c[0],c[1],c[2],12),
                        new Color(c[0],c[1],c[2], 0)
                    }
                ));
                g2.fillRect(0,0,W,H);
            }

            // stars
            for (int i=0;i<N_STARS;i++) {
                float twinkle=.3f+.7f*(float)(Math.sin(t*2.2+i)*.5+.5);
                g2.setColor(new Color(1f,1f,1f,sa[i]*twinkle));
                g2.fillOval((int)sx[i],(int)sy[i],2,2);
            }

            // subtle grid
            g2.setStroke(new BasicStroke(.4f));
            g2.setColor(new Color(255,255,255,6));
            for (int x=0;x<W;x+=60) g2.drawLine(x,0,x,H);
            for (int y=0;y<H;y+=60) g2.drawLine(0,y,W,y);
        }
    }

    // ══════════════════════════════ GLOW BUTTON ════════════════════════════
    static class GlowButton extends JButton {
        private final Color c1, c2;
        private float hover = 0f;
        private javax.swing.Timer glowTimer;

        GlowButton(String text, Color c1, Color c2) {
            super(text);
            this.c1=c1; this.c2=c2;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(new Color(10,13,22));
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(16,24,16,24));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { animTo(1f); }
                @Override public void mouseExited(MouseEvent e)  { animTo(0f); }
            });
        }

        private void animTo(float target) {
            if (glowTimer!=null) glowTimer.stop();
            glowTimer=new javax.swing.Timer(14, e -> {
                hover+=(target-hover)*0.14f;
                if (Math.abs(hover-target)<0.01f) { hover=target; ((javax.swing.Timer)e.getSource()).stop(); }
                repaint();
            });
            glowTimer.start();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(), h=getHeight();

            // glow
            if (hover>0.05f) {
                g2.setColor(new Color(c1.getRed(),c1.getGreen(),c1.getBlue(),(int)(50*hover)));
                g2.fillRoundRect(-5,-5,w+10,h+10,20,20);
            }

            // gradient fill
            Color ca = blend(c1, c1.brighter(), hover);
            Color cb = blend(c2, c2.brighter(), hover);
            g2.setPaint(new GradientPaint(0,0,ca,w,h,cb));
            g2.fillRoundRect(0,0,w,h-3,13,13);

            // shimmer
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,0.18f));
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(1,1,w-2,h/2,12,12);

            g2.dispose();
            super.paintComponent(g);
        }

        private static Color blend(Color a, Color b, float t) {
            return new Color(
                Math.min(255,(int)(a.getRed()  +(b.getRed()  -a.getRed()  )*t)),
                Math.min(255,(int)(a.getGreen()+(b.getGreen()-a.getGreen())*t)),
                Math.min(255,(int)(a.getBlue() +(b.getBlue() -a.getBlue() )*t))
            );
        }
    }
}
