package com.college.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.io.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.swing.Timer;
import com.college.db.DBConnection;
import com.college.util.GenuineChecker;

public class AdminFrame extends JFrame {

    // ── Palette ──────────────────────────────────────────────────────────────
    private static final Color BG_DARK      = new Color(10,  13,  20);
    private static final Color BG_CARD      = new Color(16,  20,  32);
    private static final Color BG_ROW_ALT   = new Color(20,  25,  38);
    private static final Color ACCENT       = new Color(94, 234, 212);
    private static final Color ACCENT_DIM   = new Color(20,  60,  55);
    private static final Color ACCENT2      = new Color(139, 92, 246);
    private static final Color SUCCESS      = new Color(52, 211, 153);
    private static final Color DANGER       = new Color(248, 113, 113);
    private static final Color WARNING      = new Color(251, 191,  36);
    private static final Color INFO         = new Color(96, 165, 250);
    private static final Color TEXT_PRIMARY = new Color(226, 232, 240);
    private static final Color TEXT_MUTED   = new Color(100, 116, 139);
    private static final Color BORDER_COLOR = new Color(30,  41,  59);

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD,  18);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD,  12);
    private static final Font FONT_BODY  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_MONO  = new Font("Consolas", Font.PLAIN, 12);
    private static final Font FONT_BADGE = new Font("Segoe UI", Font.BOLD,  11);

    private static final String SEARCH_PLACEHOLDER = "Search complaints...";

    // ── Dept head routing map ────────────────────────────────────────────────
    private static final Map<String, String[]> DEPT_HEADS = new HashMap<>() {{
        put("Hostel",    new String[]{"Dr. Ramesh Patil",  "hostelhead@college.edu",   "9823001111"});
        put("Canteen",   new String[]{"Mrs. Sunita Rao",   "canteenhead@college.edu",  "9823002222"});
        put("Academics", new String[]{"Dr. Priya Sharma",  "academics@college.edu",    "9823003333"});
        put("Transport", new String[]{"Mr. Vikram Desai",  "transport@college.edu",    "9823004444"});
        put("Library",   new String[]{"Mrs. Kavita Joshi", "library@college.edu",      "9823005555"});
        put("Other",     new String[]{"Principal Office",  "principal@college.edu",    "9823006666"});
    }};

    // ── State ────────────────────────────────────────────────────────────────
    private JTable              table;
    private DefaultTableModel   model;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField          searchField;
    private JLabel              statusBar;
    private JLabel              countLabel;
    private JLabel              clockLabel;
    private JComboBox<String>   categoryFilter;
    private String              activeFilter = "";
    private Timer               clockTimer;

    // stat labels
    private JLabel totalVal, pendingVal, resolvedVal, genuineVal;

    public AdminFrame() {
        setTitle("Admin Dashboard — Grievance System");
        setSize(1200, 700);
        setMinimumSize(new Dimension(960, 540));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_DARK);

        add(buildHeader(),    BorderLayout.NORTH);
        add(buildLeft(),      BorderLayout.WEST);
        add(buildCenter(),    BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        loadComplaints("", "");
        startClock();
        setupGlobalKeys();
        setVisible(true);
    }

    // ══════════════════════════════ HEADER ═════════════════════════════════
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(BG_CARD);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // accent top line
                GradientPaint gp = new GradientPaint(0, 0, ACCENT, getWidth(), 0, ACCENT2);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), 2);
                g2.setColor(BORDER_COLOR);
                g2.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(12, 20, 12, 20));

        // left: logo area
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        // logo circle
        JLabel logo = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0,0,ACCENT,32,32,ACCENT2);
                g2.setPaint(gp);
                g2.fillRoundRect(0,0,34,34,10,10);
                g2.setColor(new Color(10,13,20));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                g2.drawString("A", 10, 24);
                g2.dispose();
            }
        };
        logo.setPreferredSize(new Dimension(34, 34));

        JLabel title = new JLabel("Admin Panel");
        title.setFont(FONT_TITLE);
        title.setForeground(TEXT_PRIMARY);

        JLabel sep = new JLabel("  ·  Grievance System");
        sep.setFont(FONT_BODY);
        sep.setForeground(TEXT_MUTED);

        left.add(logo);
        left.add(title);
        left.add(sep);

        // right: clock + logout
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        clockLabel = new JLabel();
        clockLabel.setFont(FONT_MONO);
        clockLabel.setForeground(TEXT_MUTED);

        JButton logoutBtn = makeBtn("⏻  Logout", DANGER);
        logoutBtn.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this,
                "Log out of Admin panel?", "Logout", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) {
                if (clockTimer != null) clockTimer.stop();
                dispose();
                new LoginFrame();
            }
        });

        right.add(clockLabel);
        right.add(logoutBtn);

        header.add(left,  BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    // ══════════════════════════════ LEFT SIDEBAR ════════════════════════════
    private JPanel buildLeft() {
        JPanel side = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(BG_CARD);
                g.fillRect(0,0,getWidth(),getHeight());
                g.setColor(BORDER_COLOR);
                g.drawLine(getWidth()-1,0,getWidth()-1,getHeight());
            }
        };
        side.setOpaque(false);
        side.setPreferredSize(new Dimension(200, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(new EmptyBorder(20, 14, 20, 14));

        // ── stat cards ──
        side.add(makeStatCard("Total",    "0", INFO,    true));
        side.add(Box.createVerticalStrut(10));
        side.add(makeStatCard("Pending",  "0", WARNING, false));
        side.add(Box.createVerticalStrut(10));
        side.add(makeStatCard("Resolved", "0", SUCCESS, false));
        side.add(Box.createVerticalStrut(10));
        side.add(makeStatCard("Genuine",  "0", ACCENT,  false));
        side.add(Box.createVerticalStrut(24));

        // ── nav label ──
        JLabel navLabel = new JLabel("QUICK FILTERS");
        navLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        navLabel.setForeground(TEXT_MUTED);
        navLabel.setAlignmentX(LEFT_ALIGNMENT);
        side.add(navLabel);
        side.add(Box.createVerticalStrut(8));

        // filter buttons
        String[] filters = {"All Complaints", "Pending", "Resolved"};
        String[] fvals   = {"", "Pending", "Resolved"};
        Color[]  fcols   = {INFO, WARNING, SUCCESS};
        for (int i = 0; i < filters.length; i++) {
            final String fv = fvals[i];
            final Color fc  = fcols[i];
            JButton fb = makeSideBtn(filters[i], fc);
            fb.addActionListener(e -> { activeFilter = fv; loadComplaints(fv, getCat()); });
            side.add(fb);
            side.add(Box.createVerticalStrut(4));
        }

        side.add(Box.createVerticalStrut(16));
        JLabel catLabel = new JLabel("CATEGORIES");
        catLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        catLabel.setForeground(TEXT_MUTED);
        catLabel.setAlignmentX(LEFT_ALIGNMENT);
        side.add(catLabel);
        side.add(Box.createVerticalStrut(8));

        String[] cats = {"Hostel","Canteen","Academics","Transport","Library","Other"};
        for (String cat : cats) {
            JButton cb = makeSideBtn("  " + cat, ACCENT2);
            cb.addActionListener(e -> {
                activeFilter = "";
                // set combo
                for (int i=0;i<categoryFilter.getItemCount();i++)
                    if (categoryFilter.getItemAt(i).equals(cat)) { categoryFilter.setSelectedIndex(i); break; }
                loadComplaints("", cat);
            });
            side.add(cb);
            side.add(Box.createVerticalStrut(3));
        }

        side.add(Box.createVerticalGlue());
        return side;
    }

    private JPanel makeStatCard(String label, String val, Color accent, boolean isTotal) {
        JPanel card = new JPanel(new BorderLayout(0, 4)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 15));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 60));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(10, 12, 10, 12));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(TEXT_MUTED);

        JLabel valLbl = new JLabel(val);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valLbl.setForeground(accent);

        card.add(lbl,    BorderLayout.NORTH);
        card.add(valLbl, BorderLayout.CENTER);

        // store references
        if (label.equals("Total"))    totalVal    = valLbl;
        if (label.equals("Pending"))  pendingVal  = valLbl;
        if (label.equals("Resolved")) resolvedVal = valLbl;
        if (label.equals("Genuine"))  genuineVal  = valLbl;

        return card;
    }

    private JButton makeSideBtn(String text, Color accent) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 25));
                    g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                    g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 80));
                    g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,8,8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_SMALL);
        btn.setForeground(TEXT_MUTED);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(6, 8, 6, 8));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setForeground(accent); }
            @Override public void mouseExited(MouseEvent e)  { btn.setForeground(TEXT_MUTED); }
        });
        return btn;
    }

    // ══════════════════════════════ CENTER ═════════════════════════════════
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0,0));
        center.setBackground(BG_DARK);
        center.add(buildToolbar(), BorderLayout.NORTH);
        center.add(buildTable(),   BorderLayout.CENTER);
        center.add(buildActions(), BorderLayout.SOUTH);
        return center;
    }

    // ══════════════════════════════ TOOLBAR ════════════════════════════════
    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(13,17,26));
                g.fillRect(0,0,getWidth(),getHeight());
                g.setColor(BORDER_COLOR);
                g.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);
            }
        };
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(10, 16, 10, 16));

        // left: count + category filter
        JPanel leftP = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftP.setOpaque(false);

        countLabel = new JLabel("0 complaints");
        countLabel.setFont(FONT_SMALL);
        countLabel.setForeground(TEXT_MUTED);

        categoryFilter = new JComboBox<>(new String[]{
            "All Categories","Academics","Hostel","Canteen","Transport","Library","Other"});
        styleCombo(categoryFilter);
        categoryFilter.addActionListener(e -> loadComplaints(activeFilter, getCat()));

        leftP.add(countLabel);
        leftP.add(Box.createHorizontalStrut(6));
        leftP.add(categoryFilter);

        // right: search
        JPanel rightP = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightP.setOpaque(false);

        searchField = new JTextField(20);
        styleTextField(searchField, SEARCH_PLACEHOLDER);

        JButton searchBtn = makeBtn("Search", ACCENT);
        searchBtn.addActionListener(e -> loadComplaints(activeFilter, getCat()));
        searchField.addActionListener(e -> loadComplaints(activeFilter, getCat()));

        JButton exportBtn = makeBtn("Export CSV", new Color(30, 41, 59));
        exportBtn.addActionListener(e -> exportCSV());

        rightP.add(exportBtn);
        rightP.add(searchField);
        rightP.add(searchBtn);

        bar.add(leftP,  BorderLayout.WEST);
        bar.add(rightP, BorderLayout.EAST);
        return bar;
    }

    // ══════════════════════════════ TABLE ══════════════════════════════════
    private JScrollPane buildTable() {
        String[] cols = {"ID","User","Complaint","Category","Status","AI Check","Date"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c)        { return String.class; }
        };

        table = new JTable(model);
        table.setBackground(BG_DARK);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(FONT_BODY);
        table.setRowHeight(42);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0,0));
        table.setSelectionBackground(ACCENT_DIM);
        table.setSelectionForeground(Color.WHITE);
        table.setFocusable(true);

        int[] widths = {45, 65, 360, 100, 95, 90, 110};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JTableHeader h = table.getTableHeader();
        h.setBackground(new Color(13,17,26));
        h.setForeground(TEXT_MUTED);
        h.setFont(FONT_BADGE);
        h.setBorder(BorderFactory.createMatteBorder(0,0,1,0,BORDER_COLOR));
        h.setReorderingAllowed(false);
        h.setResizingAllowed(true);
        ((DefaultTableCellRenderer) h.getDefaultRenderer())
            .setHorizontalAlignment(SwingConstants.LEFT);

        // sorter
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        table.setDefaultRenderer(Object.class, new StripedBadgeRenderer());

        // double-click detail
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() != -1)
                    showDetailDialog(table.convertRowIndexToModel(table.getSelectedRow()));
            }
        });

        // keyboard shortcuts
        table.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                int row = table.getSelectedRow();
                if (row == -1) return;
                int modelRow = table.convertRowIndexToModel(row);
                if (e.getKeyCode() == KeyEvent.VK_DELETE)
                    deleteComplaint();
                else if (e.getKeyCode() == KeyEvent.VK_ENTER)
                    showDetailDialog(modelRow);
                else if (e.getKeyCode() == KeyEvent.VK_F && e.isControlDown())
                    searchField.requestFocus();
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setBackground(BG_DARK);
        scroll.getViewport().setBackground(BG_DARK);
        styleScrollBar(scroll.getVerticalScrollBar());
        styleScrollBar(scroll.getHorizontalScrollBar());
        return scroll;
    }

    // ══════════════════════════════ ACTIONS ════════════════════════════════
    private JPanel buildActions() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10)) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(13,17,26));
                g.fillRect(0,0,getWidth(),getHeight());
                g.setColor(BORDER_COLOR);
                g.drawLine(0,0,getWidth(),0);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(4, 16, 4, 16));

        JLabel hint = new JLabel("Enter=Detail  Del=Delete  Ctrl+F=Search");
        hint.setFont(FONT_SMALL);
        hint.setForeground(new Color(55,65,81));
        panel.add(hint);
        panel.add(Box.createHorizontalStrut(16));

        JButton refreshBtn = makeBtn("↻  Refresh",       new Color(30,41,59));
        JButton forwardBtn = makeBtn("→  Forward to Head",INFO);
        JButton resolveBtn = makeBtn("✓  Resolve",       SUCCESS);
        JButton detailBtn  = makeBtn("⊙  Detail",        ACCENT);
        JButton deleteBtn  = makeBtn("✕  Delete",        DANGER);

        refreshBtn.addActionListener(e -> loadComplaints(activeFilter, getCat()));
        forwardBtn.addActionListener(e -> forwardToHead());
        resolveBtn.addActionListener(e -> markResolved());
        detailBtn .addActionListener(e -> {
            if (table.getSelectedRow() != -1)
                showDetailDialog(table.convertRowIndexToModel(table.getSelectedRow()));
            else toast("Select a complaint first.");
        });
        deleteBtn.addActionListener(e -> deleteComplaint());

        panel.add(refreshBtn);
        panel.add(forwardBtn);
        panel.add(detailBtn);
        panel.add(resolveBtn);
        panel.add(deleteBtn);
        return panel;
    }

    // ══════════════════════════════ STATUS BAR ═════════════════════════════
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(8, 10, 16));
        bar.setBorder(new EmptyBorder(4, 20, 4, 20));

        statusBar = new JLabel("Ready.");
        statusBar.setFont(FONT_SMALL);
        statusBar.setForeground(TEXT_MUTED);

        JLabel ver = new JLabel("Grievance System v2.0  ·  Admin Panel  ·  AISSMS IOIT");
        ver.setFont(FONT_SMALL);
        ver.setForeground(new Color(40,50,65));

        bar.add(statusBar, BorderLayout.WEST);
        bar.add(ver,       BorderLayout.EAST);
        return bar;
    }

    // ══════════════════════════════ GLOBAL KEYS ════════════════════════════
    private void setupGlobalKeys() {
        KeyStroke ctrlF = KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ctrlF, "focusSearch");
        getRootPane().getActionMap().put("focusSearch", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { searchField.requestFocus(); }
        });
    }

    // ══════════════════════════════ DATA ══════════════════════════════════
    private void loadComplaints(String statusFilter, String categoryFilter) {
        model.setRowCount(0);
        String raw     = (searchField != null) ? searchField.getText().trim() : "";
        String keyword = raw.equals(SEARCH_PLACEHOLDER) ? "" : raw;

        try {
            Connection con = DBConnection.getConnection();
            if (con == null) { setStatus("Cannot connect to database.", true); return; }

            StringBuilder q = new StringBuilder("SELECT * FROM complaints WHERE 1=1");
            if ("Pending".equals(statusFilter) || "Resolved".equals(statusFilter))
                q.append(" AND status=?");
            if (!categoryFilter.isEmpty() && !"All Categories".equals(categoryFilter))
                q.append(" AND category=?");
            if (!keyword.isEmpty())
                q.append(" AND (complaint LIKE ? OR CAST(id AS CHAR) LIKE ?)");
            q.append(" ORDER BY id DESC");

            PreparedStatement ps = con.prepareStatement(q.toString());
            int idx = 1;
            if ("Pending".equals(statusFilter) || "Resolved".equals(statusFilter))
                ps.setString(idx++, statusFilter);
            if (!categoryFilter.isEmpty() && !"All Categories".equals(categoryFilter))
                ps.setString(idx++, categoryFilter);
            if (!keyword.isEmpty()) {
                ps.setString(idx++, "%" + keyword + "%");
                ps.setString(idx,   "%" + keyword + "%");
            }

            ResultSet rs = ps.executeQuery();
            int total=0, pending=0, resolved=0, genuine=0;

            while (rs.next()) {
                String complaint = rs.getString("complaint");
                if (complaint == null) complaint = "";
                boolean isGenuine = GenuineChecker.isGenuine(complaint);
                if (isGenuine) genuine++;

                String submitted = "-";
                try {
                    String ca = rs.getString("created_at");
                    if (ca != null && ca.length() >= 10) submitted = ca.substring(0, 10);
                } catch (Exception ignored) {}

                String status = rs.getString("status") != null ? rs.getString("status") : "-";
                if ("Pending".equals(status))  pending++;
                if ("Resolved".equals(status)) resolved++;
                total++;

                model.addRow(new Object[]{
                    String.valueOf(rs.getInt("id")),
                    String.valueOf(rs.getInt("user_id")),
                    complaint,
                    rs.getString("category") != null ? rs.getString("category") : "-",
                    status,
                    isGenuine ? "Genuine" : "Fake",
                    submitted
                });
            }
            rs.close(); ps.close(); con.close();

            // update stat cards
            if (totalVal    != null) totalVal.setText(String.valueOf(total));
            if (pendingVal  != null) pendingVal.setText(String.valueOf(pending));
            if (resolvedVal != null) resolvedVal.setText(String.valueOf(resolved));
            if (genuineVal  != null) genuineVal.setText(String.valueOf(genuine));

            countLabel.setText(total + " complaint" + (total != 1 ? "s" : ""));
            setStatus("Loaded " + total + " record" + (total != 1 ? "s" : "") + ".", false);

        } catch (Exception e) {
            setStatus("DB Error: " + e.getMessage(), true);
            JOptionPane.showMessageDialog(this, "Database error:\n" + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void markResolved() {
        int row = table.getSelectedRow();
        if (row == -1) { toast("Select a complaint first."); return; }
        int modelRow = table.convertRowIndexToModel(row);
        if ("Resolved".equals(model.getValueAt(modelRow, 4))) { toast("Already Resolved."); return; }
        int id = Integer.parseInt((String) model.getValueAt(modelRow, 0));
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("UPDATE complaints SET status='Resolved' WHERE id=?");
            ps.setInt(1, id); ps.executeUpdate(); ps.close(); con.close();
            loadComplaints(activeFilter, getCat());
            setStatus("Complaint #" + id + " marked as Resolved.", false);
        } catch (Exception e) { setStatus("Error: " + e.getMessage(), true); }
    }

    private void deleteComplaint() {
        int row = table.getSelectedRow();
        if (row == -1) { toast("Select a complaint first."); return; }
        int modelRow = table.convertRowIndexToModel(row);
        int id = Integer.parseInt((String) model.getValueAt(modelRow, 0));
        int confirm = JOptionPane.showConfirmDialog(this,
            "Permanently delete complaint #" + id + "?", "Confirm Delete",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("DELETE FROM complaints WHERE id=?");
            ps.setInt(1, id); ps.executeUpdate(); ps.close(); con.close();
            loadComplaints(activeFilter, getCat());
            setStatus("Complaint #" + id + " deleted.", true);
        } catch (Exception e) { setStatus("Error: " + e.getMessage(), true); }
    }

    private void forwardToHead() {
        int row = table.getSelectedRow();
        if (row == -1) { toast("Select a complaint first."); return; }
        int modelRow = table.convertRowIndexToModel(row);

        String category  = (String) model.getValueAt(modelRow, 3);
        String complaint = (String) model.getValueAt(modelRow, 2);
        String id        = (String) model.getValueAt(modelRow, 0);
        String userId    = (String) model.getValueAt(modelRow, 1);

        String[] head = DEPT_HEADS.getOrDefault(category, DEPT_HEADS.get("Other"));

        // build a styled dialog
        JDialog dlg = new JDialog(this, "Forward Complaint #" + id, true);
        dlg.setSize(480, 360);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(BG_CARD);
        dlg.setLayout(new BorderLayout());

        // header
        JPanel dh = new JPanel(new BorderLayout());
        dh.setBackground(BG_DARK);
        dh.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel dTitle = new JLabel("Forward to Department Head");
        dTitle.setFont(FONT_TITLE);
        dTitle.setForeground(INFO);
        dh.add(dTitle, BorderLayout.CENTER);
        dlg.add(dh, BorderLayout.NORTH);

        // body
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG_CARD);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));

        // category badge
        JPanel catRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        catRow.setOpaque(false);
        JLabel catBadge = new JLabel("  " + category + "  ");
        catBadge.setFont(FONT_BADGE);
        catBadge.setForeground(ACCENT2);
        catBadge.setOpaque(true);
        catBadge.setBackground(new Color(ACCENT2.getRed(), ACCENT2.getGreen(), ACCENT2.getBlue(), 30));
        catBadge.setBorder(BorderFactory.createLineBorder(ACCENT2, 1, true));
        catRow.add(catBadge);
        catRow.setAlignmentX(LEFT_ALIGNMENT);
        body.add(catRow);
        body.add(Box.createVerticalStrut(16));

        body.add(fwdRow("Head Name",  head[0]));
        body.add(Box.createVerticalStrut(8));
        body.add(fwdRow("Email",      head[1]));
        body.add(Box.createVerticalStrut(8));
        body.add(fwdRow("Phone",      head[2]));
        body.add(Box.createVerticalStrut(16));

        // complaint preview
        JLabel prev = new JLabel("Complaint Preview:");
        prev.setFont(FONT_LABEL);
        prev.setForeground(TEXT_MUTED);
        prev.setAlignmentX(LEFT_ALIGNMENT);
        body.add(prev);
        body.add(Box.createVerticalStrut(6));

        JTextArea ta = new JTextArea(complaint.length() > 200 ? complaint.substring(0, 200) + "..." : complaint);
        ta.setFont(FONT_SMALL);
        ta.setForeground(TEXT_PRIMARY);
        ta.setBackground(BG_DARK);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setEditable(false);
        ta.setBorder(new EmptyBorder(8, 10, 8, 10));
        ta.setAlignmentX(LEFT_ALIGNMENT);
        JScrollPane tsp = new JScrollPane(ta);
        tsp.setPreferredSize(new Dimension(400, 60));
        tsp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        tsp.setAlignmentX(LEFT_ALIGNMENT);
        tsp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        body.add(tsp);

        dlg.add(body, BorderLayout.CENTER);

        // footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(BG_DARK);

        // copy email button
        JButton copyBtn = makeBtn("Copy Email", ACCENT);
        copyBtn.addActionListener(e -> {
            java.awt.Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new java.awt.datatransfer.StringSelection(
                    "To: " + head[1] + "\nSubject: Complaint #" + id +
                    " [" + category + "] from User #" + userId +
                    "\n\n" + complaint), null);
            copyBtn.setText("Copied!");
            Timer t = new Timer(1500, ev -> copyBtn.setText("Copy Email"));
            t.setRepeats(false); t.start();
        });

        JButton closeBtn = makeBtn("Close", new Color(30,41,59));
        closeBtn.addActionListener(e -> dlg.dispose());

        footer.add(copyBtn);
        footer.add(closeBtn);
        dlg.add(footer, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private JPanel fwdRow(String key, String value) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        p.setAlignmentX(LEFT_ALIGNMENT);
        JLabel k = new JLabel(key + ":");
        k.setFont(FONT_LABEL);
        k.setForeground(TEXT_MUTED);
        k.setPreferredSize(new Dimension(90, 20));
        JLabel v = new JLabel(value);
        v.setFont(FONT_BODY);
        v.setForeground(TEXT_PRIMARY);
        p.add(k, BorderLayout.WEST);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    private void showDetailDialog(int modelRow) {
        String id        = (String) model.getValueAt(modelRow, 0);
        String userId    = (String) model.getValueAt(modelRow, 1);
        String complaint = (String) model.getValueAt(modelRow, 2);
        String category  = (String) model.getValueAt(modelRow, 3);
        String status    = (String) model.getValueAt(modelRow, 4);
        String aiResult  = (String) model.getValueAt(modelRow, 5);
        String submitted = (String) model.getValueAt(modelRow, 6);

        GenuineChecker.ValidationResult vr = GenuineChecker.validate(complaint);

        JDialog dlg = new JDialog(this, "Complaint #" + id, true);
        dlg.setSize(580, 520);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(BG_CARD);
        dlg.setLayout(new BorderLayout());

        // header
        JPanel dh = new JPanel(new BorderLayout());
        dh.setBackground(BG_DARK);
        dh.setBorder(new EmptyBorder(16, 20, 16, 20));
        JLabel dTitle = new JLabel("Complaint #" + id + "  ·  " + category);
        dTitle.setFont(FONT_TITLE);
        dTitle.setForeground(TEXT_PRIMARY);
        dh.add(dTitle, BorderLayout.CENTER);
        dlg.add(dh, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG_CARD);
        body.setBorder(new EmptyBorder(16, 20, 16, 20));

        body.add(detailRow("User ID",   userId));
        body.add(Box.createVerticalStrut(6));
        body.add(detailRow("Category",  category));
        body.add(Box.createVerticalStrut(6));
        body.add(detailRow("Status",    status));
        body.add(Box.createVerticalStrut(6));
        body.add(detailRow("Submitted", submitted));
        body.add(Box.createVerticalStrut(6));
        body.add(detailRow("AI Result", aiResult));
        body.add(Box.createVerticalStrut(14));

        JLabel cLabel = new JLabel("Complaint Text:");
        cLabel.setFont(FONT_LABEL);
        cLabel.setForeground(TEXT_MUTED);
        cLabel.setAlignmentX(LEFT_ALIGNMENT);
        body.add(cLabel);
        body.add(Box.createVerticalStrut(6));

        JTextArea ta = new JTextArea(complaint);
        ta.setFont(FONT_BODY);
        ta.setForeground(TEXT_PRIMARY);
        ta.setBackground(BG_DARK);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setEditable(false);
        ta.setBorder(new EmptyBorder(8,10,8,10));
        JScrollPane tsp = new JScrollPane(ta);
        tsp.setPreferredSize(new Dimension(500, 90));
        tsp.setAlignmentX(LEFT_ALIGNMENT);
        tsp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        body.add(tsp);
        body.add(Box.createVerticalStrut(12));

        JLabel vLabel = new JLabel("Validation:");
        vLabel.setFont(FONT_LABEL);
        vLabel.setForeground(TEXT_MUTED);
        vLabel.setAlignmentX(LEFT_ALIGNMENT);
        body.add(vLabel);
        body.add(Box.createVerticalStrut(4));

        JTextArea va = new JTextArea(vr.toString());
        va.setFont(FONT_MONO);
        va.setForeground(new Color(110, 231, 183));
        va.setBackground(new Color(6, 10, 6));
        va.setEditable(false);
        va.setBorder(new EmptyBorder(8,10,8,10));
        JScrollPane vsp = new JScrollPane(va);
        vsp.setPreferredSize(new Dimension(500, 80));
        vsp.setAlignmentX(LEFT_ALIGNMENT);
        body.add(vsp);

        dlg.add(new JScrollPane(body) {{
            setBorder(null);
            getViewport().setBackground(BG_CARD);
        }}, BorderLayout.CENTER);

        JPanel df = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        df.setBackground(BG_DARK);
        JButton fwdBtn   = makeBtn("Forward to Head", INFO);
        JButton closeBtn = makeBtn("Close", new Color(30,41,59));
        fwdBtn.addActionListener(e -> { dlg.dispose(); forwardToHead(); });
        closeBtn.addActionListener(e -> dlg.dispose());
        df.add(fwdBtn); df.add(closeBtn);
        dlg.add(df, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ══════════════════════════════ EXPORT CSV (FIXED) ══════════════════════
    private void exportCSV() {
        if (model.getRowCount() == 0) { toast("No data to export."); return; }

        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("complaints_export.csv"));
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files", "csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = fc.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv"))
            file = new File(file.getAbsolutePath() + ".csv");

        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new java.io.FileOutputStream(file), java.nio.charset.StandardCharsets.UTF_8))) {

            // BOM for Excel UTF-8 compatibility
            pw.print('\uFEFF');

            // header row
            StringBuilder header = new StringBuilder();
            for (int i = 0; i < model.getColumnCount(); i++) {
                header.append("\"").append(model.getColumnName(i)).append("\"");
                if (i < model.getColumnCount() - 1) header.append(",");
            }
            pw.println(header);

            // data rows — use model row count (not table, which may be filtered)
            for (int r = 0; r < model.getRowCount(); r++) {
                StringBuilder row = new StringBuilder();
                for (int c = 0; c < model.getColumnCount(); c++) {
                    Object val = model.getValueAt(r, c);
                    String cell = (val == null ? "" : val.toString())
                        .replace("\"", "\"\"");   // escape quotes
                    row.append("\"").append(cell).append("\"");
                    if (c < model.getColumnCount() - 1) row.append(",");
                }
                pw.println(row);
            }

            setStatus("Exported " + model.getRowCount() + " rows → " + file.getName(), false);
            int open = JOptionPane.showConfirmDialog(this,
                "Exported successfully!\nOpen the file now?",
                "Export Done", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
            if (open == JOptionPane.YES_OPTION && Desktop.isDesktopSupported())
                Desktop.getDesktop().open(file);

        } catch (Exception ex) {
            setStatus("Export failed: " + ex.getMessage(), true);
            JOptionPane.showMessageDialog(this,
                "Export failed:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ══════════════════════════════ HELPERS ════════════════════════════════
    private String getCat() {
        if (categoryFilter == null) return "";
        String sel = (String) categoryFilter.getSelectedItem();
        return (sel == null || sel.equals("All Categories")) ? "" : sel;
    }
    private void setStatus(String msg, boolean warn) {
        statusBar.setText(msg);
        statusBar.setForeground(warn ? WARNING : TEXT_MUTED);
    }
    private void toast(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Notice", JOptionPane.INFORMATION_MESSAGE);
    }
    private void startClock() {
        clockTimer = new Timer(1000, e ->
            clockLabel.setText(new SimpleDateFormat("EEE  HH:mm:ss").format(new Date())));
        clockTimer.start();
        clockLabel.setText(new SimpleDateFormat("EEE  HH:mm:ss").format(new Date()));
    }
    private JPanel detailRow(String key, String value) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setBackground(BG_CARD);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        JLabel k = new JLabel(key + ":");
        k.setFont(FONT_LABEL);
        k.setForeground(TEXT_MUTED);
        k.setPreferredSize(new Dimension(90, 20));
        JLabel v = new JLabel(value != null ? value : "-");
        v.setFont(FONT_BODY);
        v.setForeground(TEXT_PRIMARY);
        p.add(k, BorderLayout.WEST);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    // ══════════════════════════════ STYLE HELPERS ══════════════════════════
    private JButton makeBtn(String text, Color accent) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getModel().isPressed()  ? accent.darker()
                           : getModel().isRollover() ? accent.brighter()
                           : accent;
                g2.setColor(base);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BADGE);
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        btn.setOpaque(false);
        return btn;
    }

    private void styleTextField(JTextField tf, String placeholder) {
        tf.setBackground(new Color(13,17,26));
        tf.setForeground(TEXT_MUTED);
        tf.setCaretColor(ACCENT);
        tf.setFont(FONT_BODY);
        tf.setText(placeholder);
        tf.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(5, 10, 5, 10)));
        tf.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (tf.getText().equals(placeholder)) { tf.setText(""); tf.setForeground(TEXT_PRIMARY); }
            }
            @Override public void focusLost(FocusEvent e) {
                if (tf.getText().isEmpty()) { tf.setText(placeholder); tf.setForeground(TEXT_MUTED); }
            }
        });
    }

    private void styleCombo(JComboBox<String> cb) {
        cb.setBackground(new Color(13,17,26));
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(FONT_SMALL);
        cb.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        ((JLabel) cb.getRenderer()).setBackground(new Color(13,17,26));
    }

    private void styleScrollBar(JScrollBar sb) {
        sb.setBackground(BG_DARK);
        sb.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(30,41,59);
                trackColor = BG_DARK;
            }
            @Override protected JButton createDecreaseButton(int o) { return invisible(); }
            @Override protected JButton createIncreaseButton(int o) { return invisible(); }
            private JButton invisible() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0,0));
                return b;
            }
        });
    }

    // ══════════════════════════════ RENDERERS ══════════════════════════════
    private class StripedBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val,
                boolean sel, boolean foc, int row, int col) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, row, col);
            lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
            lbl.setFont(FONT_BODY);
            if (!sel) {
                lbl.setBackground(row % 2 == 0 ? BG_DARK : BG_ROW_ALT);
                lbl.setForeground(TEXT_PRIMARY);
            } else {
                lbl.setBackground(ACCENT_DIM);
                lbl.setForeground(Color.WHITE);
            }
            String text = val == null ? "" : val.toString();
            if (col == 4) return new BadgeLabel(text, "Resolved".equals(text) ? SUCCESS : WARNING, lbl.getBackground());
            if (col == 5) return new BadgeLabel(text, "Genuine".equals(text)  ? SUCCESS : DANGER,  lbl.getBackground());
            return lbl;
        }
    }

    private static class BadgeLabel extends JPanel {
        BadgeLabel(String text, Color accent, Color rowBg) {
            setLayout(new GridBagLayout());
            setBackground(rowBg);
            JLabel lbl = new JLabel(text) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 28));
                    g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20);
                    g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 120));
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,20,20);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setForeground(accent);
            lbl.setOpaque(false);
            lbl.setBorder(new EmptyBorder(3,10,3,10));
            add(lbl);
        }
    }
}
