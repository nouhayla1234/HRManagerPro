import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

// ══════════════════════════════════════════════
//  PAGE 1 — DASHBOARD
// ══════════════════════════════════════════════
class DashboardPage extends JPanel {
    private final MainFrame frame;
    private JPanel kpiRow;
    private BarChart barChart;
    private JPanel topPanel;

    DashboardPage(MainFrame frame) {
        this.frame = frame;
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        JPanel wrap = new JPanel();
        wrap.setBackground(Theme.BG);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setBorder(Theme.gap(26, 28, 26, 28));

        // Header
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false); hdr.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        JPanel hdL = new JPanel(new GridLayout(2, 1, 0, 2)); hdL.setOpaque(false);
        hdL.add(Theme.title("Tableau de bord"));
        hdL.add(Theme.sub("Vue d'ensemble - Mars 2025"));
        hdr.add(hdL, BorderLayout.WEST);
        JPanel hdR = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); hdR.setOpaque(false);
        PBtn addBtn = new PBtn("  +  Ajouter un employe  ", PBtn.PRIMARY);
        addBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!"admin".equals(DataStore.get().currentUserRole)) {
                    JOptionPane.showMessageDialog(frame, "Acces admin requis.", "Acces refuse", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                new EmpFormDialog(frame, null, new Runnable() { public void run() { frame.refreshAll(); } });
            }
        });
        hdR.add(new PBtn("  Ce mois  ", PBtn.GHOST)); hdR.add(addBtn);
        hdr.add(hdR, BorderLayout.EAST);
        wrap.add(hdr); wrap.add(Box.createVerticalStrut(18));

        kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false); kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        wrap.add(kpiRow); wrap.add(Box.createVerticalStrut(18));

        // Bottom: bar chart + top earners
        JPanel bottom = new JPanel(new GridBagLayout());
        bottom.setOpaque(false); bottom.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH; gc.weighty = 1;

        RoundPanel barCard = new RoundPanel(Theme.RADIUS, Theme.WHITE);
        barCard.setLayout(new BorderLayout(0, 10)); barCard.setBorder(Theme.gap(16, 18, 18, 18));
        JPanel barHd = new JPanel(new GridLayout(2, 1, 0, 2)); barHd.setOpaque(false);
        barHd.add(h2("Budget par departement")); barHd.add(Theme.sub("Masse salariale mensuelle (MAD)"));
        barChart = new BarChart(new String[]{}, new double[]{}, new Color[]{});
        barCard.add(barHd, BorderLayout.NORTH); barCard.add(barChart, BorderLayout.CENTER);
        gc.gridx = 0; gc.weightx = 0.65; bottom.add(barCard, gc);
        bottom.add(Box.createHorizontalStrut(14), new GridBagConstraints() {{ gridx=1; weightx=0; }});

        RoundPanel earnCard = new RoundPanel(Theme.RADIUS, Theme.WHITE);
        earnCard.setLayout(new BorderLayout(0, 10)); earnCard.setBorder(Theme.gap(16, 18, 18, 18));
        earnCard.add(h2("Top remunerations"), BorderLayout.NORTH);
        topPanel = new JPanel(); topPanel.setOpaque(false); topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        earnCard.add(topPanel, BorderLayout.CENTER);
        gc.gridx = 2; gc.weightx = 0.35; bottom.add(earnCard, gc);
        wrap.add(bottom);

        JScrollPane sp = new JScrollPane(wrap); sp.setBorder(null);
        sp.getViewport().setBackground(Theme.BG);
        add(sp, BorderLayout.CENTER);
    }

    public void refresh() {
        DataStore ds = DataStore.get();
        double budget = ds.totalBudget(), avg = ds.avgSalary();
        Employee top = ds.topEarner();
        kpiRow.removeAll();
        kpiRow.add(new KpiCard("(u)", "Employes",      String.valueOf(ds.employees.size()),       "+2 ce mois", Theme.BLUE));
        kpiRow.add(new KpiCard("($)", "Budget mensuel", String.format("%.0fK MAD", budget/1000),  "Total salarial",Theme.INDIGO));
        kpiRow.add(new KpiCard("(=)", "Salaire moyen",  String.format("%.1fK MAD", avg/1000),     "Par employe",   Theme.AMBER));
        kpiRow.add(new KpiCard("(*)", "Top salaire",    top != null ? top.prenom : "-",            top != null ? String.format("%.0f MAD", top.salaireMensuel()) : "", Theme.GREEN));
        kpiRow.revalidate(); kpiRow.repaint();

        String[] depts = {"Ingenierie","Marketing","Finance","RH","Ventes"};
        double[] vals  = new double[depts.length];
        for (int i = 0; i < depts.length; i++) vals[i] = ds.budgetForDept(depts[i]);
        Color[] cols = {Theme.BLUE, Theme.INDIGO, Theme.AMBER, Theme.GREEN, Theme.ORANGE};
        barChart.update(depts, vals, cols);

        topPanel.removeAll();
        double maxS = 0;
        for (Employee e : ds.employees) if (e.salaireMensuel() > maxS) maxS = e.salaireMensuel();
        final double ms = maxS == 0 ? 1 : maxS;
        List<Employee> sorted = new ArrayList<Employee>(ds.employees);
        sorted.sort(new Comparator<Employee>() {
            public int compare(Employee a, Employee b) { return Double.compare(b.salaireMensuel(), a.salaireMensuel()); }
        });
        int limit = Math.min(4, sorted.size());
        for (int i = 0; i < limit; i++) {
            final Employee e = sorted.get(i);
            topPanel.add(earnerRow(e, ms));
        }
        topPanel.revalidate(); topPanel.repaint();
    }

    private JPanel earnerRow(Employee e, double maxS) {
        JPanel p = new JPanel(new BorderLayout(0, 4)); p.setOpaque(false);
        p.setBorder(Theme.gap(0, 0, 10, 0)); p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        JPanel top = new JPanel(new BorderLayout()); top.setOpaque(false);
        JLabel name = new JLabel(e.fullName()); name.setFont(Theme.FONT_H3); name.setForeground(Theme.TEXT);
        JLabel sal  = new JLabel(String.format("%.0f MAD", e.salaireMensuel())); sal.setFont(Theme.FONT_MONO); sal.setForeground(Theme.BLUE);
        top.add(name, BorderLayout.WEST); top.add(sal, BorderLayout.EAST);
        final double ratio = e.salaireMensuel() / maxS;
        JPanel track = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BORDER); g2.fillRoundRect(0, 0, getWidth(), 5, 3, 3);
                int fw = (int)(getWidth() * ratio);
                g2.setPaint(new GradientPaint(0,0,Theme.BLUE,fw,0,Theme.INDIGO));
                g2.fillRoundRect(0, 0, fw, 5, 3, 3);
                g2.dispose();
            }
        };
        track.setOpaque(false); track.setPreferredSize(new Dimension(0, 5));
        p.add(top, BorderLayout.NORTH); p.add(track, BorderLayout.CENTER);
        return p;
    }

    private JLabel h2(String t) { JLabel l=new JLabel(t); l.setFont(Theme.FONT_H2); l.setForeground(Theme.TEXT); return l; }
}

// ══════════════════════════════════════════════
//  PAGE 2 — EMPLOYEES
// ══════════════════════════════════════════════
class EmployeesPage extends JPanel {
    private final MainFrame frame;
    private DefaultTableModel model;
    private JTable table;
    private JTextField search;
    private JComboBox<String> fType, fDept;
    private JLabel footer;

    EmployeesPage(MainFrame frame) {
        this.frame = frame;
        setBackground(Theme.BG);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        JPanel outer = new JPanel(new BorderLayout(0, 14));
        outer.setBackground(Theme.BG); outer.setBorder(Theme.gap(26, 28, 26, 28));

        // Header
        JPanel hdr = new JPanel(new BorderLayout()); hdr.setOpaque(false);
        JPanel hl = new JPanel(new GridLayout(2,1,0,2)); hl.setOpaque(false);
        hl.add(Theme.title("Gestion des Employes")); hl.add(Theme.sub("Liste complete - CRUD"));
        hdr.add(hl, BorderLayout.WEST);
        JPanel hr = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); hr.setOpaque(false);
        PBtn addBtn = new PBtn("  +  Ajouter  ", PBtn.PRIMARY);
        PBtn expBtn = new PBtn("  Export CSV  ", PBtn.GHOST);
        expBtn.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { exportCSV(); } });
        addBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!"admin".equals(DataStore.get().currentUserRole)) {
                    JOptionPane.showMessageDialog(frame,"Acces admin requis.","Acces refuse",JOptionPane.WARNING_MESSAGE); return;
                }
                new EmpFormDialog(frame, null, new Runnable() { public void run() { refresh(); } });
            }
        });
        hr.add(expBtn); hr.add(addBtn);
        hdr.add(hr, BorderLayout.EAST);
        outer.add(hdr, BorderLayout.NORTH);

        // Table card
        RoundPanel card = new RoundPanel(Theme.RADIUS, Theme.WHITE);
        card.setLayout(new BorderLayout());

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        search = Theme.field("Rechercher...");
        search.setPreferredSize(new Dimension(200, 34));
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        });
        fType = Theme.combo(new String[]{"Tous types","Permanent","Contractuel","Manager","Stagiaire"});
        fDept = Theme.combo(new String[]{"Tous dep.","Ingenierie","Marketing","Finance","RH","Ventes"});
        fType.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { filter(); } });
        fDept.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { filter(); } });
        toolbar.add(search); toolbar.add(fType); toolbar.add(fDept);
        card.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] cols = {"Nom complet","Type","Departement","Salaire/mois","Embauche","Email","Actions"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return c == 6; }
        };
        table = new JTable(model);
        styleTable();
        table.getColumn("Type").setCellRenderer(new BadgeRenderer());
        table.getColumn("Actions").setCellRenderer(new ActionsRenderer());
        table.getColumn("Actions").setCellEditor(new ActionsEditor(frame, this));

        JScrollPane sp = new JScrollPane(table); sp.setBorder(null);
        sp.getViewport().setBackground(Theme.WHITE);
        card.add(sp, BorderLayout.CENTER);

        footer = new JLabel();
        footer.setFont(Theme.FONT_MONO); footer.setForeground(Theme.TEXT3);
        footer.setBorder(Theme.gap(6, 16, 6, 0));
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(Theme.SURFACE);
        footerPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        footerPanel.add(footer, BorderLayout.CENTER);
        card.add(footerPanel, BorderLayout.SOUTH);

        outer.add(card, BorderLayout.CENTER);
        add(outer, BorderLayout.CENTER);
    }

    private void styleTable() {
        table.setRowHeight(42);
        table.setFont(Theme.FONT_BODY); table.setForeground(Theme.TEXT);
        table.setBackground(Theme.WHITE); table.setGridColor(Theme.BORDER);
        table.setSelectionBackground(Theme.BLUE_LIGHT); table.setSelectionForeground(Theme.TEXT);
        table.setShowVerticalLines(false); table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setFont(Theme.FONT_LABEL);
        table.getTableHeader().setBackground(Theme.SURFACE);
        table.getTableHeader().setForeground(Theme.TEXT3);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));
        int[] widths = {160, 110, 110, 120, 100, 170, 120};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }

    public void refresh() { filter(); }

    void filter() {
        String q  = search != null ? search.getText().toLowerCase() : "";
        String ft = fType  != null ? (String)fType.getSelectedItem() : "";
        String fd = fDept  != null ? (String)fDept.getSelectedItem() : "";
        model.setRowCount(0);
        double total = 0;
        for (Employee e : DataStore.get().employees) {
            if (!e.fullName().toLowerCase().contains(q) && !e.dept.toLowerCase().contains(q)) continue;
            if (!ft.startsWith("Tous") && !e.typeLabel().equals(ft)) continue;
            if (!fd.startsWith("Tous") && !e.dept.equals(fd)) continue;
            model.addRow(new Object[]{e.fullName(), e.typeLabel(), e.dept,
                String.format("%.0f MAD", e.salaireMensuel()), e.date, e.email, e.id});
            total += e.salaireMensuel();
        }
        if (footer != null)
            footer.setText(model.getRowCount() + " employe(s)  |  Budget filtre : " + String.format("%.0f MAD", total));
    }

    private void exportCSV() {
        StringBuilder sb = new StringBuilder("Prenom;Nom;Type;Departement;Salaire;Email;Date\n");
        for (Employee e : DataStore.get().employees)
            sb.append(e.prenom).append(";").append(e.nom).append(";")
              .append(e.typeLabel()).append(";").append(e.dept).append(";")
              .append(String.format("%.0f", e.salaireMensuel())).append(";")
              .append(e.email).append(";").append(e.date).append("\n");
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("employes.csv"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (java.io.FileWriter fw = new java.io.FileWriter(fc.getSelectedFile())) {
                fw.write(sb.toString());
                frame.toast("Export reussi", "Fichier CSV enregistre.", Theme.GREEN);
            } catch (Exception ex) {
                frame.toast("Erreur", "Export echoue.", Theme.RED);
            }
        }
    }

    // Badge renderer
    static class BadgeRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 8));
            p.setBackground(sel ? Theme.BLUE_LIGHT : Theme.WHITE);
            p.add(Badge.forType(v != null ? v.toString() : ""));
            return p;
        }
    }

    // Actions renderer
    static class ActionsRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int r,int c) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
            p.setBackground(sel ? Theme.BLUE_LIGHT : Theme.WHITE);
            PBtn edit = new PBtn("  Edit  ", PBtn.SOFT);    edit.setPreferredSize(new Dimension(70, 28)); edit.setFont(Theme.FONT_SMALL);
            PBtn del  = new PBtn(" Suppr ", PBtn.DANGER);   del.setPreferredSize(new Dimension(64, 28));  del.setFont(Theme.FONT_SMALL);
            p.add(edit); p.add(del);
            return p;
        }
    }

    // Actions editor
    static class ActionsEditor extends DefaultCellEditor {
        private final MainFrame frame;
        private final EmployeesPage page;
        private JPanel comp;
        private int empId;

        ActionsEditor(MainFrame frame, EmployeesPage page) {
            super(new JCheckBox());
            this.frame = frame; this.page = page;
            setClickCountToStart(1);
        }

        public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int r, int c) {
            empId = (int) v;
            comp = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
            comp.setBackground(Theme.BLUE_LIGHT);
            PBtn edit = new PBtn("  Edit  ", PBtn.SOFT);   edit.setPreferredSize(new Dimension(70, 28)); edit.setFont(Theme.FONT_SMALL);
            PBtn del  = new PBtn(" Suppr ", PBtn.DANGER);  del.setPreferredSize(new Dimension(64, 28));  del.setFont(Theme.FONT_SMALL);
            edit.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    stopCellEditing();
                    final int eid = empId;
                    Employee emp = null;
                    for (Employee x : DataStore.get().employees) if (x.id == eid) { emp = x; break; }
                    if (emp != null) new EmpFormDialog(frame, emp, new Runnable() { public void run() { page.refresh(); } });
                }
            });
            del.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    stopCellEditing();
                    if (!"admin".equals(DataStore.get().currentUserRole)) {
                        frame.toast("Acces refuse", "Admin requis.", Theme.RED); return;
                    }
                    final int eid = empId;
                    Employee emp = null;
                    for (Employee x : DataStore.get().employees) if (x.id == eid) { emp = x; break; }
                    if (emp == null) return;
                    int res = JOptionPane.showConfirmDialog(frame, "Supprimer " + emp.fullName() + " ?", "Confirmer", JOptionPane.YES_NO_OPTION);
                    if (res == JOptionPane.YES_OPTION) {
                        DataStore.get().employees.remove(emp);
                        DataStore.get().addLog(LogEntry.Action.SUPPRESSION, emp.fullName(), "Employe supprime", String.format("%.0f MAD", emp.salaireMensuel()), "-");
                        DataStore.get().addAlert(AlertEntry.Kind.DANGER, "Employe supprime", emp.fullName() + " a ete retire.");
                        frame.toast("Supprime", emp.fullName() + " retire.", Theme.AMBER);
                        frame.refreshAll();
                    }
                }
            });
            comp.add(edit); comp.add(del);
            return comp;
        }

        public Object getCellEditorValue() { return empId; }
    }
}

// ══════════════════════════════════════════════
//  EMPLOYEE FORM DIALOG
// ══════════════════════════════════════════════
class EmpFormDialog extends JDialog {
    private final MainFrame frame;
    private final Employee editing;
    private final Runnable onSave;
    private JTextField fPrenom, fNom, fEmail, fDate, fSal, fBonus, fTaux, fH, fPrime;
    private JComboBox<String> fType, fDept;
    private JPanel dynPanel;

    EmpFormDialog(MainFrame frame, Employee editing, Runnable onSave) {
        super(frame, editing == null ? "Nouvel employe" : "Modifier employe", true);
        this.frame = frame; this.editing = editing; this.onSave = onSave;
        build();
        if (editing != null) fill();
        pack();
        setLocationRelativeTo(frame);
        setVisible(true);
    }

    private void build() {
        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(Theme.BG); bg.setBorder(Theme.gap(22, 26, 22, 26));

        // Title
        JPanel th = new JPanel(new BorderLayout(0, 4)); th.setOpaque(false); th.setBorder(Theme.gap(0,0,18,0));
        th.add(Theme.title(editing == null ? "Nouvel employe" : "Modifier employe"), BorderLayout.NORTH);
        th.add(Theme.sub(editing == null ? "Remplir les informations ci-dessous" : "Modifier les informations de l'employe"), BorderLayout.SOUTH);
        bg.add(th, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout()); form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL; gc.insets = new Insets(4, 0, 8, 8);

        fPrenom = Theme.field("Prenom");    fPrenom.setPreferredSize(new Dimension(195, 36));
        fNom    = Theme.field("Nom");       fNom.setPreferredSize(new Dimension(195, 36));
        fEmail  = Theme.field("email@...");  fEmail.setPreferredSize(new Dimension(195, 36));
        fDate   = Theme.field("YYYY-MM-DD"); fDate.setPreferredSize(new Dimension(195, 36));
        fSal    = Theme.field("12000");      fSal.setPreferredSize(new Dimension(195, 36));
        fBonus  = Theme.field("2000");       fBonus.setPreferredSize(new Dimension(195, 36));
        fTaux   = Theme.field("80");         fTaux.setPreferredSize(new Dimension(195, 36));
        fH      = Theme.field("160");        fH.setPreferredSize(new Dimension(195, 36));
        fPrime  = Theme.field("500");        fPrime.setPreferredSize(new Dimension(420, 36));
        fType   = Theme.combo(new String[]{"Permanent","Contractuel","Manager","Stagiaire"});
        fDept   = Theme.combo(new String[]{"Ingenierie","Marketing","Finance","RH","Ventes"});

        addRow(form, gc, 0, "Prenom *", fPrenom, "Nom *", fNom);
        addRow(form, gc, 1, "Type",     fType,   "Departement", fDept);
        addRow(form, gc, 2, "Date embauche", fDate, "Email", fEmail);

        dynPanel = new JPanel(new GridBagLayout()); dynPanel.setOpaque(false);
        GridBagConstraints dc = new GridBagConstraints();
        dc.gridx = 0; dc.gridy = 3; dc.gridwidth = 4; dc.fill = GridBagConstraints.HORIZONTAL;
        form.add(dynPanel, dc);

        fType.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { updateDyn(form); } });
        updateDyn(form);
        bg.add(form, BorderLayout.CENTER);

        // Footer
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        foot.setOpaque(false); foot.setBorder(Theme.gap(14, 0, 0, 0));
        PBtn cancel = new PBtn("  Annuler  ", PBtn.GHOST);
        PBtn save   = new PBtn("  Enregistrer  ", PBtn.PRIMARY);
        cancel.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { dispose(); } });
        save.addActionListener(new ActionListener()   { public void actionPerformed(ActionEvent e) { doSave(); } });
        foot.add(cancel); foot.add(save);
        bg.add(foot, BorderLayout.SOUTH);
        setContentPane(bg);
    }

    private void addRow(JPanel p, GridBagConstraints gc, int row, String l1, JComponent c1, String l2, JComponent c2) {
        gc.gridy = row; gc.gridwidth = 1;
        gc.gridx = 0; gc.weightx = 0; p.add(lbl(l1), gc);
        gc.gridx = 1; gc.weightx = 1; p.add(c1, gc);
        gc.gridx = 2; gc.weightx = 0; p.add(lbl(l2), gc);
        gc.gridx = 3; gc.weightx = 1; p.add(c2, gc);
    }

    private JLabel lbl(String t) {
        JLabel l = new JLabel(t); l.setFont(Theme.FONT_LABEL); l.setForeground(Theme.TEXT2);
        l.setBorder(Theme.gap(0, 6, 0, 6)); return l;
    }

    private void updateDyn(JPanel form) {
        dynPanel.removeAll();
        String type = (String) fType.getSelectedItem();
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL; gc.insets = new Insets(4, 0, 8, 8); gc.gridy = 0;
        if ("Contractuel".equals(type)) {
            gc.gridx=0;gc.weightx=0; dynPanel.add(lbl("Taux horaire (MAD/h)"), gc);
            gc.gridx=1;gc.weightx=1; dynPanel.add(fTaux, gc);
            gc.gridx=2;gc.weightx=0; dynPanel.add(lbl("Heures / mois"), gc);
            gc.gridx=3;gc.weightx=1; dynPanel.add(fH, gc);
        } else {
            gc.gridx=0;gc.weightx=0; dynPanel.add(lbl("Salaire de base"), gc);
            gc.gridx=1;gc.weightx=1; dynPanel.add(fSal, gc);
            gc.gridx=2;gc.weightx=0; dynPanel.add(lbl("Bonus mensuel"), gc);
            gc.gridx=3;gc.weightx=1; dynPanel.add(fBonus, gc);
            if ("Manager".equals(type)) {
                gc.gridy=1; gc.gridx=0; gc.weightx=0; dynPanel.add(lbl("Prime / supervisee"), gc);
                gc.gridx=1; gc.weightx=1; gc.gridwidth=3; dynPanel.add(fPrime, gc);
            }
        }
        dynPanel.revalidate(); dynPanel.repaint(); pack();
    }

    private void fill() {
        fPrenom.setText(editing.prenom); fNom.setText(editing.nom);
        fEmail.setText(editing.email);   fDate.setText(editing.date);
        fType.setSelectedItem(editing.typeLabel()); fDept.setSelectedItem(editing.dept);
        fSal.setText(String.valueOf((int)editing.salaire));
        fBonus.setText(String.valueOf((int)editing.bonus));
        fTaux.setText(String.valueOf((int)editing.taux));
        fH.setText(String.valueOf((int)editing.heures));
        fPrime.setText(String.valueOf((int)editing.prime));
    }

    private double pd(JTextField f) { try { return Double.parseDouble(f.getText().trim()); } catch (Exception e) { return 0; } }

    private void doSave() {
        String prenom = fPrenom.getText().trim(), nom = fNom.getText().trim();
        if (prenom.isEmpty() || nom.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Prenom et Nom requis.", "Validation", JOptionPane.WARNING_MESSAGE); return;
        }
        double sal = pd(fSal);
        if (sal < 0) { JOptionPane.showMessageDialog(this, "Salaire negatif interdit.", "Validation", JOptionPane.WARNING_MESSAGE); return; }
        String typeStr = (String) fType.getSelectedItem();
        Employee.Type type;
        if ("Contractuel".equals(typeStr))    type = Employee.Type.CONTRACTUEL;
        else if ("Manager".equals(typeStr))   type = Employee.Type.MANAGER;
        else if ("Stagiaire".equals(typeStr)) type = Employee.Type.STAGIAIRE;
        else                                  type = Employee.Type.PERMANENT;
        String dept = (String)fDept.getSelectedItem();
        double bonus=pd(fBonus), taux=pd(fTaux), h=pd(fH), prime=pd(fPrime);
        double totalSal = type==Employee.Type.CONTRACTUEL ? taux*h : sal+bonus;
        if (totalSal > DataStore.SALARY_THRESHOLD)
            DataStore.get().addAlert(AlertEntry.Kind.WARN, "Salaire eleve", prenom+" "+nom+" depasse le seuil.");

        if (editing != null) {
            double oldSal = editing.salaireMensuel();
            editing.prenom=prenom; editing.nom=nom; editing.type=type; editing.dept=dept;
            editing.salaire=sal; editing.bonus=bonus; editing.taux=taux; editing.heures=h; editing.prime=prime;
            editing.email=fEmail.getText(); editing.date=fDate.getText();
            DataStore.get().addLog(LogEntry.Action.MODIFICATION, prenom+" "+nom, "Employe modifie", String.format("%.0f MAD",oldSal), String.format("%.0f MAD",editing.salaireMensuel()));
            frame.toast("Modifie", prenom+" "+nom+" mis a jour.", Theme.BLUE);
        } else {
            Employee emp = new Employee(DataStore.get().nextId(), prenom, nom, type, dept, sal, bonus, taux, h, prime, fDate.getText(), fEmail.getText());
            DataStore.get().employees.add(emp);
            DataStore.get().addLog(LogEntry.Action.AJOUT, prenom+" "+nom, "Nouvel employe", "-", typeStr+" - "+dept);
            DataStore.get().addAlert(AlertEntry.Kind.SUCCESS, "Nouvel employe", prenom+" "+nom+" rejoint "+dept+".");
            frame.toast("Ajoute", prenom+" "+nom+" cree.", Theme.GREEN);
        }
        dispose();
        if (onSave != null) onSave.run();
        frame.refreshAll();
    }
}

// ══════════════════════════════════════════════
//  PAGE 3 — STATS
// ══════════════════════════════════════════════
class StatsPage extends JPanel {
    private JPanel kpiRow;
    private DonutChart donut;
    private BarChart   typeBar;
    private LineChart  lineChart;

    StatsPage() { setBackground(Theme.BG); setLayout(new BorderLayout()); build(); }

    private void build() {
        JPanel wrap = new JPanel(); wrap.setBackground(Theme.BG);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setBorder(Theme.gap(26, 28, 26, 28));

        JPanel hd = new JPanel(new GridLayout(2,1,0,2)); hd.setOpaque(false); hd.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        hd.add(Theme.title("Statistiques")); hd.add(Theme.sub("Analyse et visualisation des donnees RH"));
        wrap.add(hd); wrap.add(Box.createVerticalStrut(18));

        kpiRow = new JPanel(new GridLayout(1,4,14,0)); kpiRow.setOpaque(false); kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,120));
        wrap.add(kpiRow); wrap.add(Box.createVerticalStrut(18));

        JPanel row2 = new JPanel(new GridLayout(1,2,16,0)); row2.setOpaque(false); row2.setMaximumSize(new Dimension(Integer.MAX_VALUE,250));
        RoundPanel dc = new RoundPanel(Theme.RADIUS, Theme.WHITE); dc.setLayout(new BorderLayout(0,10)); dc.setBorder(Theme.gap(16,18,18,18));
        dc.add(mkHd("Repartition par type","Effectifs par categorie"), BorderLayout.NORTH);
        donut = new DonutChart(new String[]{}, new double[]{}, new Color[]{Theme.BLUE,Theme.AMBER,Theme.INDIGO,Theme.GREEN});
        JPanel donutWrap = new JPanel(new FlowLayout(FlowLayout.CENTER)); donutWrap.setOpaque(false); donutWrap.add(donut);
        dc.add(donutWrap, BorderLayout.CENTER); row2.add(dc);

        RoundPanel tc = new RoundPanel(Theme.RADIUS, Theme.WHITE); tc.setLayout(new BorderLayout(0,10)); tc.setBorder(Theme.gap(16,18,18,18));
        tc.add(mkHd("Salaire moyen par type","Comparaison des remunerations"), BorderLayout.NORTH);
        typeBar = new BarChart(new String[]{}, new double[]{}, new Color[]{});
        tc.add(typeBar, BorderLayout.CENTER); row2.add(tc);
        wrap.add(row2); wrap.add(Box.createVerticalStrut(16));

        RoundPanel lc = new RoundPanel(Theme.RADIUS, Theme.WHITE); lc.setLayout(new BorderLayout(0,10)); lc.setBorder(Theme.gap(16,18,18,18)); lc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
        lc.add(mkHd("Evolution budget mensuel","6 derniers mois"), BorderLayout.NORTH);
        lineChart = new LineChart(new String[]{"Oct","Nov","Dec","Jan","Fev","Mar"}, new double[6], Theme.BLUE);
        lc.add(lineChart, BorderLayout.CENTER);
        wrap.add(lc);

        JScrollPane sp = new JScrollPane(wrap); sp.setBorder(null); sp.getViewport().setBackground(Theme.BG);
        add(sp, BorderLayout.CENTER);
    }

    public void refresh() {
        DataStore ds = DataStore.get();
        double budget = ds.totalBudget();
        Employee top = ds.topEarner();
        kpiRow.removeAll();
        kpiRow.add(new KpiCard("(u)","Total effectif",  String.valueOf(ds.employees.size()),     "Employes actifs", Theme.BLUE));
        kpiRow.add(new KpiCard("($)","Budget total",    String.format("%.0f K", budget/1000),    "MAD / mois",      Theme.INDIGO));
        kpiRow.add(new KpiCard("(=)","Salaire moyen",   String.format("%.1f K", ds.avgSalary()/1000), "Par employe",  Theme.AMBER));
        kpiRow.add(new KpiCard("(*)","Top salaire",     top != null ? top.fullName() : "-",      top!=null?String.format("%.0f MAD",top.salaireMensuel()):"-", Theme.GREEN));
        kpiRow.revalidate(); kpiRow.repaint();

        Employee.Type[] types = {Employee.Type.PERMANENT, Employee.Type.CONTRACTUEL, Employee.Type.MANAGER, Employee.Type.STAGIAIRE};
        String[] labels = {"Permanent","Contractuel","Manager","Stagiaire"};
        double[] counts = new double[4], avgs = new double[4];
        for (int i = 0; i < 4; i++) { counts[i]=ds.countByType(types[i]); avgs[i]=ds.avgByType(types[i]); }
        Color[] cols = {Theme.BLUE, Theme.AMBER, Theme.INDIGO, Theme.GREEN};
        donut.update(labels, counts);
        typeBar.update(labels, avgs, cols);
        double base = budget;
        lineChart.update(new double[]{base*.82, base*.85, base*.88, base*.91, base*.95, base});
    }

    private JPanel mkHd(String t, String s) {
        JPanel p = new JPanel(new GridLayout(2,1,0,2)); p.setOpaque(false);
        JLabel l = new JLabel(t); l.setFont(Theme.FONT_H2); l.setForeground(Theme.TEXT);
        p.add(l); p.add(Theme.sub(s)); return p;
    }
}

// ══════════════════════════════════════════════
//  PAGE 4 — SIMULATION
// ══════════════════════════════════════════════
class SimPage extends JPanel {
    private final MainFrame frame;
    private final List<SimAction> actions = new ArrayList<SimAction>();
    private JPanel listPanel;
    private JLabel lblCurrent, lblProjected, lblDelta;
    private JTextField simEmp, simAmt;
    private JComboBox<String> simType;

    static class SimAction {
        String type, emp;
        double amount;
        SimAction(String type, String emp, double amount) { this.type=type; this.emp=emp; this.amount=amount; }
    }

    SimPage(MainFrame frame) { this.frame=frame; setBackground(Theme.BG); setLayout(new BorderLayout()); build(); }

    private void build() {
        JPanel wrap = new JPanel(new BorderLayout(0,0)); wrap.setBackground(Theme.BG); wrap.setBorder(Theme.gap(26,28,26,28));

        JPanel hdr = new JPanel(new BorderLayout()); hdr.setOpaque(false); hdr.setBorder(Theme.gap(0,0,18,0));
        JPanel hl = new JPanel(new GridLayout(2,1,0,2)); hl.setOpaque(false);
        hl.add(Theme.title("Simulation & Projection")); hl.add(Theme.sub("Impact budgetaire en temps reel"));
        hdr.add(hl, BorderLayout.WEST);
        JPanel hr = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0)); hr.setOpaque(false);
        PBtn apply = new PBtn("  Appliquer  ", PBtn.SUCCESS);
        PBtn reset = new PBtn("  Reinitialiser  ", PBtn.DANGER);
        apply.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { applySimulation(); } });
        reset.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { actions.clear(); refresh(); } });
        hr.add(reset); hr.add(apply);
        hdr.add(hr, BorderLayout.EAST);
        wrap.add(hdr, BorderLayout.NORTH);

        JPanel cols = new JPanel(new GridLayout(1,2,16,0)); cols.setOpaque(false);

        // Left column
        JPanel left = new JPanel(); left.setOpaque(false); left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        RoundPanel formCard = new RoundPanel(Theme.RADIUS, Theme.WHITE); formCard.setLayout(new GridBagLayout()); formCard.setBorder(Theme.gap(18,18,18,18));
        GridBagConstraints gc = new GridBagConstraints(); gc.fill=GridBagConstraints.HORIZONTAL; gc.insets=new Insets(4,4,8,4);
        simType = Theme.combo(new String[]{"Embauche","Augmentation","Depart"});
        simEmp  = Theme.field("Nom de l'employe"); simEmp.setPreferredSize(new Dimension(160,36));
        simAmt  = Theme.field("Montant (MAD)");    simAmt.setPreferredSize(new Dimension(160,36));
        gc.gridy=0; gc.gridx=0; gc.weightx=0; formCard.add(lbl("Type d'action"), gc);
        gc.gridx=1; gc.weightx=1; formCard.add(simType, gc);
        gc.gridx=2; gc.weightx=0; formCard.add(lbl("Employe / Nom"), gc);
        gc.gridx=3; gc.weightx=1; formCard.add(simEmp, gc);
        gc.gridy=1; gc.gridx=0; gc.weightx=0; formCard.add(lbl("Impact (MAD)"), gc);
        gc.gridx=1; gc.weightx=1; formCard.add(simAmt, gc);
        gc.gridx=2; gc.gridwidth=2; gc.weightx=1;
        PBtn addBtn = new PBtn("  +  Ajouter  ", PBtn.PRIMARY);
        addBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String emp = simEmp.getText().trim();
                double amt; try { amt = Double.parseDouble(simAmt.getText().trim()); } catch(Exception ex) { amt=0; }
                if (emp.isEmpty() || amt == 0) { JOptionPane.showMessageDialog(frame,"Remplissez tous les champs.","Validation",JOptionPane.WARNING_MESSAGE); return; }
                actions.add(new SimAction((String)simType.getSelectedItem(), emp, amt));
                simEmp.setText(""); simAmt.setText(""); refresh();
            }
        });
        formCard.add(addBtn, gc);
        left.add(formCard); left.add(Box.createVerticalStrut(14));
        RoundPanel listCard = new RoundPanel(Theme.RADIUS, Theme.WHITE); listCard.setLayout(new BorderLayout()); listCard.setBorder(Theme.gap(16,16,16,16));
        JLabel ltitle = new JLabel("Actions en cours"); ltitle.setFont(Theme.FONT_H2); ltitle.setForeground(Theme.TEXT); ltitle.setBorder(Theme.gap(0,0,10,0));
        listCard.add(ltitle, BorderLayout.NORTH);
        listPanel = new JPanel(); listPanel.setOpaque(false); listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listCard.add(listPanel, BorderLayout.CENTER);
        left.add(listCard);

        // Right column
        JPanel right = new JPanel(); right.setOpaque(false); right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        RoundPanel impCard = new RoundPanel(Theme.RADIUS, Theme.WHITE); impCard.setLayout(new GridBagLayout()); impCard.setBorder(Theme.gap(20,20,20,20));
        GridBagConstraints g2 = new GridBagConstraints(); g2.fill=GridBagConstraints.HORIZONTAL; g2.insets=new Insets(8,4,8,4);
        g2.gridy=0; g2.gridx=0; impCard.add(lbl("Budget actuel"), g2);
        lblCurrent = new JLabel("0 MAD"); lblCurrent.setFont(new Font("Segoe UI",Font.BOLD,22)); lblCurrent.setForeground(Theme.BLUE);
        g2.gridx=1; impCard.add(lblCurrent, g2);
        g2.gridy=1; g2.gridx=0; impCard.add(lbl("Budget simule"), g2);
        lblProjected = new JLabel("0 MAD"); lblProjected.setFont(new Font("Segoe UI",Font.BOLD,22)); lblProjected.setForeground(Theme.AMBER);
        g2.gridx=1; impCard.add(lblProjected, g2);
        g2.gridy=2; g2.gridx=0; impCard.add(lbl("Variation nette"), g2);
        lblDelta = new JLabel("+0 MAD"); lblDelta.setFont(new Font("Segoe UI",Font.BOLD,18)); lblDelta.setForeground(Theme.TEXT);
        g2.gridx=1; impCard.add(lblDelta, g2);
        right.add(impCard);

        cols.add(left); cols.add(right);
        wrap.add(cols, BorderLayout.CENTER);
        JScrollPane sp = new JScrollPane(wrap); sp.setBorder(null); sp.getViewport().setBackground(Theme.BG);
        add(sp, BorderLayout.CENTER);
    }

    public void refresh() {
        double cur = DataStore.get().totalBudget();
        double delta = 0;
        for (SimAction a : actions) delta += "Depart".equals(a.type) ? -a.amount : a.amount;
        lblCurrent.setText(String.format("%.0f MAD", cur));
        lblProjected.setText(String.format("%.0f MAD", cur + delta));
        lblDelta.setText((delta >= 0 ? "+" : "") + String.format("%.0f MAD", delta));
        lblDelta.setForeground(delta >= 0 ? Theme.RED : Theme.GREEN);
        listPanel.removeAll();
        if (actions.isEmpty()) {
            JLabel empty = new JLabel("  Aucune action simulee"); empty.setFont(Theme.FONT_BODY); empty.setForeground(Theme.TEXT3); listPanel.add(empty);
        }
        for (int i = 0; i < actions.size(); i++) {
            final int idx = i;
            SimAction a = actions.get(i);
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6)); row.setOpaque(false);
            row.setBorder(new RoundBorder(Theme.BORDER, 8, 1)); row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            JLabel typL = new JLabel("[" + a.type + "]");  typL.setFont(Theme.FONT_H3); typL.setForeground(Theme.TEXT);
            JLabel empL = new JLabel(a.emp);               empL.setFont(Theme.FONT_BODY); empL.setForeground(Theme.TEXT2);
            JLabel amtL = new JLabel(("Depart".equals(a.type)?"-":"+")+String.format("%.0f MAD", a.amount));
            amtL.setFont(Theme.FONT_MONO); amtL.setForeground("Depart".equals(a.type)?Theme.GREEN:Theme.RED);
            PBtn del = new PBtn(" X ", PBtn.DANGER); del.setPreferredSize(new Dimension(32,26));
            del.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { actions.remove(idx); refresh(); } });
            row.add(typL); row.add(empL); row.add(amtL); row.add(del);
            listPanel.add(row); listPanel.add(Box.createVerticalStrut(6));
        }
        listPanel.revalidate(); listPanel.repaint();
    }

    private void applySimulation() {
        DataStore.get().addLog(LogEntry.Action.SIMULATION, "Systeme", actions.size()+" action(s) appliquees", "-", "-");
        actions.clear(); frame.toast("Simulation appliquee","Changements enregistres.", Theme.GREEN); refresh();
    }

    private JLabel lbl(String t) { JLabel l=new JLabel(t); l.setFont(Theme.FONT_LABEL); l.setForeground(Theme.TEXT2); l.setBorder(Theme.gap(0,4,0,8)); return l; }
}

// ══════════════════════════════════════════════
//  PAGE 5 — LOGS
// ══════════════════════════════════════════════
class LogsPage extends JPanel {
    private JPanel listPanel;
    private JComboBox<String> filter;

    LogsPage() { setBackground(Theme.BG); setLayout(new BorderLayout()); build(); }

    private void build() {
        JPanel wrap = new JPanel(new BorderLayout(0,14)); wrap.setBackground(Theme.BG); wrap.setBorder(Theme.gap(26,28,26,28));
        JPanel hdr = new JPanel(new BorderLayout()); hdr.setOpaque(false);
        JPanel hl = new JPanel(new GridLayout(2,1,0,2)); hl.setOpaque(false);
        hl.add(Theme.title("Historique & Logs")); hl.add(Theme.sub("Tracabilite complete de toutes les actions"));
        hdr.add(hl, BorderLayout.WEST);
        filter = Theme.combo(new String[]{"Toutes actions","Ajout","Modification","Suppression","Simulation"});
        filter.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { refresh(); } });
        JPanel hr = new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0)); hr.setOpaque(false); hr.add(filter);
        hdr.add(hr, BorderLayout.EAST);
        wrap.add(hdr, BorderLayout.NORTH);
        RoundPanel card = new RoundPanel(Theme.RADIUS, Theme.WHITE); card.setLayout(new BorderLayout());
        listPanel = new JPanel(); listPanel.setOpaque(false); listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        JScrollPane sp = new JScrollPane(listPanel); sp.setBorder(null); sp.getViewport().setBackground(Theme.WHITE);
        card.add(sp, BorderLayout.CENTER);
        wrap.add(card, BorderLayout.CENTER);
        JScrollPane outer = new JScrollPane(wrap); outer.setBorder(null); outer.getViewport().setBackground(Theme.BG);
        add(outer, BorderLayout.CENTER);
    }

    public void refresh() {
        listPanel.removeAll();
        String f = filter != null ? (String)filter.getSelectedItem() : "Toutes actions";
        boolean any = false;
        for (LogEntry l : DataStore.get().logs) {
            String al;
            if (l.action==LogEntry.Action.AJOUT) al="Ajout";
            else if (l.action==LogEntry.Action.MODIFICATION) al="Modification";
            else if (l.action==LogEntry.Action.SUPPRESSION)  al="Suppression";
            else al="Simulation";
            if (!f.startsWith("Toutes") && !al.equals(f)) continue;
            any = true; listPanel.add(logRow(l));
        }
        if (!any) { JLabel e=new JLabel("  Aucun log disponible"); e.setFont(Theme.FONT_BODY); e.setForeground(Theme.TEXT3); e.setBorder(Theme.gap(20,20,20,20)); listPanel.add(e); }
        listPanel.revalidate(); listPanel.repaint();
    }

    private JPanel logRow(LogEntry l) {
        Color icoColor;
        if (l.action==LogEntry.Action.AJOUT) icoColor=Theme.GREEN;
        else if (l.action==LogEntry.Action.MODIFICATION) icoColor=Theme.BLUE;
        else if (l.action==LogEntry.Action.SUPPRESSION)  icoColor=Theme.RED;
        else icoColor=Theme.AMBER;
        String icoStr;
        if (l.action==LogEntry.Action.AJOUT) icoStr="+";
        else if (l.action==LogEntry.Action.MODIFICATION) icoStr="~";
        else if (l.action==LogEntry.Action.SUPPRESSION)  icoStr="-";
        else icoStr="#";

        JPanel row = new JPanel(new BorderLayout(12, 0)); row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER), Theme.gap(12,16,12,16)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        final Color ic = icoColor;
        JPanel icoWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8)) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(ic.getRed(),ic.getGreen(),ic.getBlue(),30));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                g2.dispose(); super.paintComponent(g);
            }
        };
        icoWrap.setOpaque(false); icoWrap.setPreferredSize(new Dimension(34,34));
        JLabel icoL = new JLabel(icoStr); icoL.setFont(new Font("Segoe UI",Font.BOLD,14)); icoL.setForeground(icoColor);
        icoWrap.add(icoL);

        JPanel content = new JPanel(new GridLayout(3,1,0,2)); content.setOpaque(false);
        JLabel emp = new JLabel(l.empName); emp.setFont(Theme.FONT_H3); emp.setForeground(Theme.TEXT);
        JLabel det = new JLabel(l.detail);  det.setFont(Theme.FONT_BODY); det.setForeground(Theme.TEXT2);
        JPanel chg = new JPanel(new FlowLayout(FlowLayout.LEFT,5,0)); chg.setOpaque(false);
        JLabel old = new JLabel(l.before);  old.setFont(Theme.FONT_MONO); old.setForeground(Theme.RED);
        JLabel arr = new JLabel("->");       arr.setFont(Theme.FONT_SMALL); arr.setForeground(Theme.TEXT3);
        JLabel nw  = new JLabel(l.after);   nw.setFont(Theme.FONT_MONO);  nw.setForeground(Theme.GREEN);
        chg.add(old); chg.add(arr); chg.add(nw);
        content.add(emp); content.add(det); content.add(chg);

        JLabel date = new JLabel(l.date); date.setFont(Theme.FONT_MONO); date.setForeground(Theme.TEXT3);
        row.add(icoWrap, BorderLayout.WEST); row.add(content, BorderLayout.CENTER); row.add(date, BorderLayout.EAST);
        return row;
    }
}

// ══════════════════════════════════════════════
//  PAGE 6 — USERS
// ══════════════════════════════════════════════
class UsersPage extends JPanel {
    private final MainFrame frame;
    UsersPage(MainFrame frame) { this.frame=frame; setBackground(Theme.BG); setLayout(new BorderLayout()); build(); }

    private void build() {
        JPanel wrap = new JPanel(new BorderLayout(0,16)); wrap.setBackground(Theme.BG); wrap.setBorder(Theme.gap(26,28,26,28));
        JPanel hdr = new JPanel(new BorderLayout()); hdr.setOpaque(false); hdr.setBorder(Theme.gap(0,0,18,0));
        JPanel hl = new JPanel(new GridLayout(2,1,0,2)); hl.setOpaque(false);
        hl.add(Theme.title("Gestion des Acces")); hl.add(Theme.sub("Comptes utilisateurs et permissions"));
        hdr.add(hl, BorderLayout.WEST);
        PBtn logout = new PBtn("  Deconnexion  ", PBtn.DANGER);
        logout.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) {
            JFrame f = (JFrame)SwingUtilities.getWindowAncestor(UsersPage.this); f.dispose(); new LoginFrame();
        }});
        hdr.add(logout, BorderLayout.EAST);
        wrap.add(hdr, BorderLayout.NORTH);

        JPanel cols = new JPanel(new GridLayout(1,2,16,0)); cols.setOpaque(false);
        boolean isAdmin = "admin".equals(DataStore.get().currentUserRole);

        // Session card
        RoundPanel sess = new RoundPanel(Theme.RADIUS, Theme.WHITE); sess.setLayout(new BoxLayout(sess, BoxLayout.Y_AXIS)); sess.setBorder(Theme.gap(18,18,18,18));
        JLabel sessTitle = new JLabel("Session active"); sessTitle.setFont(Theme.FONT_H2); sessTitle.setForeground(Theme.TEXT); sessTitle.setBorder(Theme.gap(0,0,12,0)); sess.add(sessTitle);
        JPanel profRow = new JPanel(new FlowLayout(FlowLayout.LEFT,12,8)); profRow.setOpaque(false); profRow.setBorder(new RoundBorder(Theme.BORDER,10,1));
        JPanel av = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp=new GradientPaint(0,0,Theme.BLUE,getWidth(),getHeight(),Theme.INDIGO); g2.setPaint(gp); g2.fillOval(0,0,44,44);
                g2.setColor(Color.WHITE); g2.setFont(new Font("Segoe UI",Font.BOLD,18));
                String ini=DataStore.get().currentUserName.substring(0,1).toUpperCase();
                FontMetrics fm=g2.getFontMetrics(); g2.drawString(ini,22-fm.stringWidth(ini)/2,30); g2.dispose();
            }
        };
        av.setOpaque(false); av.setPreferredSize(new Dimension(44,44));
        JPanel uInfo = new JPanel(new GridLayout(2,1,0,2)); uInfo.setOpaque(false);
        JLabel uName = new JLabel(DataStore.get().currentUserName); uName.setFont(new Font("Segoe UI",Font.BOLD,15)); uName.setForeground(Theme.TEXT);
        JLabel uRole = new JLabel(isAdmin ? "Administrateur" : "Utilisateur"); uRole.setFont(Theme.FONT_MONO); uRole.setForeground(Theme.BLUE);
        uInfo.add(uName); uInfo.add(uRole);
        profRow.add(av); profRow.add(uInfo);
        sess.add(profRow); sess.add(Box.createVerticalStrut(14));
        JLabel permTitle = Theme.h3("Permissions"); permTitle.setBorder(Theme.gap(0,0,8,0)); sess.add(permTitle);
        sess.add(toggleRow("Ajouter des employes", isAdmin));
        sess.add(toggleRow("Modifier des employes", isAdmin));
        sess.add(toggleRow("Supprimer des employes", isAdmin));
        sess.add(toggleRow("Voir les statistiques", true));
        cols.add(sess);

        // Users list card
        RoundPanel usersCard = new RoundPanel(Theme.RADIUS, Theme.WHITE); usersCard.setLayout(new BoxLayout(usersCard, BoxLayout.Y_AXIS)); usersCard.setBorder(Theme.gap(18,18,18,18));
        JLabel ut = new JLabel("Comptes enregistres"); ut.setFont(Theme.FONT_H2); ut.setForeground(Theme.TEXT); ut.setBorder(Theme.gap(0,0,12,0)); usersCard.add(ut);
        usersCard.add(userRow("A","Admin","admin",true));
        usersCard.add(Box.createVerticalStrut(8));
        usersCard.add(userRow("R","Responsable RH","user",true));
        usersCard.add(Box.createVerticalStrut(8));
        usersCard.add(userRow("D","Directeur Fin.","user",false));
        cols.add(usersCard);

        wrap.add(cols, BorderLayout.CENTER);
        JScrollPane sp = new JScrollPane(wrap); sp.setBorder(null); sp.getViewport().setBackground(Theme.BG); add(sp);
    }

    private JPanel toggleRow(String label, boolean on) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT,10,4)); p.setOpaque(false); p.setMaximumSize(new Dimension(Integer.MAX_VALUE,32));
        final boolean isOn = on;
        JPanel tog = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isOn?Theme.BLUE:Theme.BORDER2); g2.fillRoundRect(0,2,40,20,20,20);
                g2.setColor(Color.WHITE); g2.fillOval(isOn?22:2,4,16,16); g2.dispose();
            }
        };
        tog.setOpaque(false); tog.setPreferredSize(new Dimension(40,24));
        JLabel lbl = new JLabel(label); lbl.setFont(Theme.FONT_BODY); lbl.setForeground(Theme.TEXT);
        p.add(tog); p.add(lbl); return p;
    }

    private JPanel userRow(String ini, String name, String role, boolean active) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT,10,8)); p.setOpaque(false);
        p.setBorder(new RoundBorder(Theme.BORDER,8,1)); p.setMaximumSize(new Dimension(Integer.MAX_VALUE,52));
        final String ri=ini; final String rr=role;
        JPanel av = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor("admin".equals(rr)?Theme.BLUE:Theme.TEXT3); g2.fillOval(0,0,28,28);
                g2.setColor(Color.WHITE); g2.setFont(new Font("Segoe UI",Font.BOLD,13));
                FontMetrics fm=g2.getFontMetrics(); g2.drawString(ri,14-fm.stringWidth(ri)/2,20); g2.dispose();
            }
        };
        av.setOpaque(false); av.setPreferredSize(new Dimension(28,28));
        JLabel nm = new JLabel(name); nm.setFont(Theme.FONT_H3); nm.setForeground(Theme.TEXT);
        JLabel rl = new JLabel(role.toUpperCase()); rl.setFont(Theme.FONT_MONO); rl.setForeground(Theme.BLUE);
        final boolean act=active;
        JPanel dot = new JPanel() { protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g2.setColor(act?Theme.GREEN:Theme.TEXT3);g2.fillOval(0,3,10,10);g2.dispose();}};
        dot.setOpaque(false); dot.setPreferredSize(new Dimension(10,16));
        p.add(av); p.add(nm); p.add(rl); p.add(dot); return p;
    }

    public void refresh() {}
}

// ══════════════════════════════════════════════
//  PAGE 7 — ALERTS
// ══════════════════════════════════════════════
class AlertsPage extends JPanel {
    private final MainFrame frame;
    private JPanel listPanel;

    AlertsPage(MainFrame frame) { this.frame=frame; setBackground(Theme.BG); setLayout(new BorderLayout()); build(); }

    private void build() {
        JPanel wrap = new JPanel(new BorderLayout(0,14)); wrap.setBackground(Theme.BG); wrap.setBorder(Theme.gap(26,28,26,28));
        JPanel hdr = new JPanel(new BorderLayout()); hdr.setOpaque(false); hdr.setBorder(Theme.gap(0,0,18,0));
        JPanel hl = new JPanel(new GridLayout(2,1,0,2)); hl.setOpaque(false);
        hl.add(Theme.title("Alertes & Notifications")); hl.add(Theme.sub("Messages importants du systeme"));
        hdr.add(hl, BorderLayout.WEST);
        PBtn clear = new PBtn("  Tout effacer  ", PBtn.GHOST);
        clear.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) {
            DataStore.get().alerts.clear(); frame.updateBadge(); refresh(); frame.toast("Alertes effacees","Toutes les alertes ont ete supprimees.", Theme.GREEN);
        }});
        hdr.add(clear, BorderLayout.EAST);
        wrap.add(hdr, BorderLayout.NORTH);
        RoundPanel card = new RoundPanel(Theme.RADIUS, Theme.WHITE); card.setLayout(new BorderLayout());
        listPanel = new JPanel(); listPanel.setOpaque(false); listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS)); listPanel.setBorder(Theme.gap(10,14,10,14));
        JScrollPane sp = new JScrollPane(listPanel); sp.setBorder(null); sp.getViewport().setBackground(Theme.WHITE);
        card.add(sp, BorderLayout.CENTER);
        wrap.add(card, BorderLayout.CENTER);
        JScrollPane outer = new JScrollPane(wrap); outer.setBorder(null); outer.getViewport().setBackground(Theme.BG);
        add(outer, BorderLayout.CENTER);
    }

    public void refresh() {
        listPanel.removeAll();
        if (DataStore.get().alerts.isEmpty()) {
            JLabel e = new JLabel("  Aucune alerte active"); e.setFont(Theme.FONT_BODY); e.setForeground(Theme.TEXT3); e.setBorder(Theme.gap(24,0,0,0)); listPanel.add(e);
        }
        for (AlertEntry a : DataStore.get().alerts) { listPanel.add(alertCard(a)); listPanel.add(Box.createVerticalStrut(8)); }
        listPanel.revalidate(); listPanel.repaint();
    }

    private JPanel alertCard(AlertEntry a) {
        Color accent, bg;
        if (a.kind==AlertEntry.Kind.INFO)    { accent=Theme.BLUE;   bg=Theme.BLUE_LIGHT;   }
        else if (a.kind==AlertEntry.Kind.SUCCESS) { accent=Theme.GREEN;  bg=Theme.GREEN_LIGHT;  }
        else if (a.kind==AlertEntry.Kind.DANGER)  { accent=Theme.RED;    bg=Theme.RED_LIGHT;    }
        else                                      { accent=Theme.AMBER;  bg=Theme.AMBER_LIGHT;  }
        String ico;
        if (a.kind==AlertEntry.Kind.INFO)    ico="[i]";
        else if (a.kind==AlertEntry.Kind.SUCCESS) ico="[v]";
        else if (a.kind==AlertEntry.Kind.DANGER)  ico="[!]";
        else ico="[?]";

        JPanel card = new JPanel(new BorderLayout(10,0)); card.setOpaque(false); card.setMaximumSize(new Dimension(Integer.MAX_VALUE,78));
        card.setBorder(BorderFactory.createCompoundBorder(new RoundBorder(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),80),10,1), Theme.gap(12,14,12,14)));
        final Color ac=accent, bgg=bg;
        JPanel left = new JPanel(new FlowLayout(FlowLayout.CENTER,0,8)) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgg); g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8); g2.dispose(); super.paintComponent(g);
            }
        };
        left.setOpaque(false); left.setPreferredSize(new Dimension(38,38));
        JLabel icoL = new JLabel(ico); icoL.setFont(new Font("Segoe UI",Font.BOLD,12)); icoL.setForeground(accent); left.add(icoL);
        JPanel txt = new JPanel(new GridLayout(3,1,0,2)); txt.setOpaque(false);
        JLabel title = new JLabel(a.title); title.setFont(Theme.FONT_H3); title.setForeground(Theme.TEXT);
        JLabel desc  = new JLabel(a.desc);  desc.setFont(Theme.FONT_BODY); desc.setForeground(Theme.TEXT2);
        JLabel time  = new JLabel(a.time);  time.setFont(Theme.FONT_MONO); time.setForeground(Theme.TEXT3);
        txt.add(title); txt.add(desc); txt.add(time);
        card.add(left, BorderLayout.WEST); card.add(txt, BorderLayout.CENTER);
        return card;
    }
}
