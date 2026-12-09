package ui;

import arrays.DuplicateEventException;
import arrays.EventManager;
import arrays.EventNotFoundException;
import arrays.InvalidAmountException;
import arrays.InvalidInputException;
import advisor.BudgetAdvisor;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import model.Event;
import model.Transaction;
import storage.FileHandler;

/**
 * Console-style shell for EventWise: dark sidebar with sectioned navigation,
 * persistent top status bar, and one card-based page per feature area.
 */
public class EventWiseUI extends JFrame {

    private final EventManager manager;
    private final FileHandler files;
    private final BudgetAdvisor advisor;

    private final CardLayout viewSwitcher = new CardLayout();
    private final JPanel viewContainer = new JPanel(viewSwitcher);
    private final Map<String, AppView> views = new LinkedHashMap<>();
    private final Map<String, JLabel> navItems = new LinkedHashMap<>();
    private final List<JLabel> navBadges = new ArrayList<>();
    private String activeNavKey;
    private JComponent sidebar;
    private JComponent toggleBar;
    private Timer sidebarTimer;
    private JLabel statusLabel;

    public EventWiseUI() {
        manager = new EventManager();
        files = new FileHandler("events.txt");
        advisor = new BudgetAdvisor();

        setTitle("EventWise - Campus Finance Console");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1280, 860);
        setLocationRelativeTo(null);

        statusLabel = new JLabel();

        registerViews();
        buildInterface();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveToFile();
                dispose();
                System.exit(0);
            }
        });

        loadFromFile();
        refreshAll();
        switchView("dashboard");
    }

    private void registerViews() {
        DashboardView dashboard = new DashboardView(this);
        EventManagementView eventMgmt = new EventManagementView(this);
        IncomeView income = new IncomeView(this);
        ExpenseView expense = new ExpenseView(this);
        ReportsView reports = new ReportsView(this);
        AdvisorView advisorView = new AdvisorView(this);
        SettingsView settings = new SettingsView(this);

        views.put(dashboard.key(), dashboard);
        views.put(eventMgmt.key(), eventMgmt);
        views.put(income.key(), income);
        views.put(expense.key(), expense);
        views.put(reports.key(), reports);
        views.put(advisorView.key(), advisorView);
        views.put(settings.key(), settings);
    }

    // ---------- shell accessors for views ----------

    EventManager manager() {
        return manager;
    }

    BudgetAdvisor advisor() {
        return advisor;
    }

    /** Persists data, then asks every view to reload. */
    void refreshAll() {
        for (AppView view : views.values()) {
            view.refresh();
        }
        updateStatusPill();
    }

    void saveAndRefresh() {
        saveToFile();
        refreshAll();
    }

    // ---------- layout ----------

    private void buildInterface() {
        JPanel content = new JPanel(new BorderLayout(0, 0));
        content.setBackground(UiTheme.PAGE_BG);

        sidebar = buildSidebar();
        content.add(sidebar, BorderLayout.WEST);

        // Small bar that only shows the ☰ control while the sidebar is hidden
        toggleBar = buildSidebarToggleBar();
        toggleBar.setVisible(false);
        content.add(toggleBar, BorderLayout.NORTH);

        content.add(buildViewArea(), BorderLayout.CENTER);
        setContentPane(content);
    }

    private JComponent buildSidebar() {
        JPanel sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(UiTheme.SIDEBAR_BG);
        sidebarPanel.setPreferredSize(new Dimension(UiTheme.SIDEBAR_WIDTH, 0));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(18, 0, 18, 0));

        // Brand + collapse control
        JPanel brandRow = new JPanel(new BorderLayout(0, 2));
        brandRow.setBackground(UiTheme.SIDEBAR_BG);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 10));
        brandRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JLabel brand = new JLabel("⬡  EventWise");
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 17f));
        brand.setForeground(UiTheme.SIDEBAR_TEXT);
        brand.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        brand.setToolTipText("Hide the menu");
        brand.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                animateSidebar(false);
            }
        });

        JLabel tagline = new JLabel("CAMPUS FINANCE • MYR");
        tagline.setFont(tagline.getFont().deriveFont(Font.BOLD, 9f));
        tagline.setForeground(UiTheme.SIDEBAR_MUTED);

        JPanel brandText = new JPanel(new BorderLayout(0, 2));
        brandText.setOpaque(false);
        brandText.add(brand, BorderLayout.NORTH);
        brandText.add(tagline, BorderLayout.SOUTH);
        brandRow.add(brandText, BorderLayout.WEST);
        sidebarPanel.add(brandRow);

        // Term / organization info blocks
        addInfoBlock(sidebarPanel, "ACTIVE TERM", "Spring 2025 Semester");
        addInfoBlock(sidebarPanel, "ORGANIZATION", "Student Event Finance Committee");

        addNavGap(sidebarPanel);
        for (AppView view : views.values()) {
            addNavItem(sidebarPanel, view);
        }

        sidebarPanel.add(Box.createVerticalGlue());

        // User profile block
        JPanel profile = new JPanel(new BorderLayout(10, 0));
        profile.setBackground(UiTheme.SIDEBAR_BG);
        profile.setAlignmentX(Component.LEFT_ALIGNMENT);
        profile.setBorder(BorderFactory.createEmptyBorder(12, 16, 0, 16));
        profile.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JLabel avatar = new JLabel("S", JLabel.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UiTheme.ACCENT);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setPreferredSize(new Dimension(32, 32));
        avatar.setForeground(Color.WHITE);
        avatar.setFont(avatar.getFont().deriveFont(Font.BOLD, 13f));

        JPanel nameBlock = new JPanel(new BorderLayout(0, 1));
        nameBlock.setOpaque(false);
        JLabel nameLabel = new JLabel("Sarah Chen");
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 12f));
        nameLabel.setForeground(UiTheme.SIDEBAR_TEXT);
        JLabel roleLabel = new JLabel("Treasurer • MYR (RM)");
        roleLabel.setFont(roleLabel.getFont().deriveFont(Font.PLAIN, 10f));
        roleLabel.setForeground(UiTheme.SIDEBAR_MUTED);
        nameBlock.add(nameLabel, BorderLayout.NORTH);
        nameBlock.add(roleLabel, BorderLayout.SOUTH);

        profile.add(avatar, BorderLayout.WEST);
        profile.add(nameBlock, BorderLayout.CENTER);
        sidebarPanel.add(profile);

        return sidebarPanel;
    }

    private void addInfoBlock(JPanel sidebarPanel, String label, String value) {
        JPanel block = new JPanel(new BorderLayout(0, 2));
        block.setBackground(UiTheme.SIDEBAR_BG);
        block.setAlignmentX(Component.LEFT_ALIGNMENT);
        block.setBorder(BorderFactory.createEmptyBorder(8, 16, 0, 16));
        block.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel labelLabel = new JLabel(label);
        labelLabel.setFont(labelLabel.getFont().deriveFont(Font.BOLD, 9f));
        labelLabel.setForeground(UiTheme.SIDEBAR_MUTED);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.PLAIN, 12f));
        valueLabel.setForeground(UiTheme.SIDEBAR_TEXT);

        block.add(labelLabel, BorderLayout.NORTH);
        block.add(valueLabel, BorderLayout.CENTER);
        sidebarPanel.add(block);
    }

    private void addNavGap(JPanel sidebarPanel) {
        JPanel gap = new JPanel();
        gap.setOpaque(false);
        gap.setPreferredSize(new Dimension(1, 14));
        gap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 14));
        sidebarPanel.add(gap);
    }

    // Flat nav item: hover pill + active highlight with badge support
    private void addNavItem(JPanel sidebarPanel, AppView view) {
        class NavLabel extends JLabel {

            private boolean hovered;
            private final String key;

            NavLabel(String text, String key) {
                super(text);
                this.key = key;
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active = key.equals(activeNavKey);
                if (active) {
                    g2.setColor(UiTheme.SIDEBAR_ITEM_ACTIVE);
                    g2.fillRoundRect(6, 2, getWidth() - 12, getHeight() - 4, 10, 10);
                } else if (hovered) {
                    g2.setColor(new Color(0x1C, 0x25, 0x36));
                    g2.fillRoundRect(6, 2, getWidth() - 12, getHeight() - 4, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }

            void setHovered(boolean hovered) {
                this.hovered = hovered;
                repaint();
            }
        }

        String text = "  " + view.navTitle();
        NavLabel item = new NavLabel(text, view.key());
        item.setFont(item.getFont().deriveFont(Font.PLAIN, 13f));
        item.setForeground(UiTheme.SIDEBAR_TEXT);
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        item.setOpaque(false);

        if (view.navBadge() != null) {
            JPanel row = new JPanel(new BorderLayout(4, 0));
            row.setOpaque(false);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            row.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
            JLabel badge = UiTheme.badge(view.navBadge(),
                    view.navBadgeColor(), Color.WHITE);
            row.add(item, BorderLayout.WEST);
            row.add(Box.createHorizontalGlue(), BorderLayout.CENTER);
            row.add(badge, BorderLayout.EAST);
            row.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    switchView(view.key());
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    item.setHovered(true);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    item.setHovered(false);
                }
            });
            item.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    switchView(view.key());
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    item.setHovered(true);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    item.setHovered(false);
                }
            });
            navItems.put(view.key(), item);
            sidebarPanel.add(row);
        } else {
            item.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    switchView(view.key());
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    item.setHovered(true);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    item.setHovered(false);
                }
            });
            navItems.put(view.key(), item);
            sidebarPanel.add(item);
        }
    }

    private JComponent buildSidebarToggleBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.setOpaque(false);

        JButton toggle = new JButton("☰  Menu");
        toggle.setFont(toggle.getFont().deriveFont(Font.BOLD, 12f));
        toggle.setForeground(UiTheme.TEXT_GRAY);
        toggle.setBackground(Color.WHITE);
        toggle.setFocusPainted(false);
        toggle.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggle.setToolTipText("Show the menu");
        toggle.addActionListener(e -> animateSidebar(true));

        bar.add(toggle);
        return bar;
    }

    // Collapses/expands the sidebar with a short slide animation
    private void animateSidebar(boolean show) {
        if (sidebarTimer != null && sidebarTimer.isRunning()) {
            return;
        }

        final int fullWidth = UiTheme.SIDEBAR_WIDTH;
        final int startWidth = show ? 0 : sidebar.getWidth();
        final int endWidth = show ? fullWidth : 0;
        final long startTime = System.currentTimeMillis();
        final int duration = 180;

        sidebar.setVisible(true);

        sidebarTimer = new Timer(10, e -> {
            long elapsed = System.currentTimeMillis() - startTime;
            double progress = Math.min(1.0, elapsed / (double) duration);
            double eased = 1 - Math.pow(1 - progress, 3);
            int width = (int) Math.round(startWidth + (endWidth - startWidth) * eased);
            sidebar.setPreferredSize(new Dimension(width, sidebar.getHeight()));
            sidebar.revalidate();
            if (progress >= 1.0) {
                sidebarTimer.stop();
                if (!show) {
                    sidebar.setVisible(false);
                    sidebar.setPreferredSize(new Dimension(fullWidth, 0));
                    toggleBar.setVisible(true);
                }
                getContentPane().revalidate();
                getContentPane().repaint();
            }
        });
        sidebarTimer.start();

        if (show) {
            toggleBar.setVisible(false);
            sidebar.setPreferredSize(new Dimension(fullWidth, 0));
        }
    }

    private JComponent buildViewArea() {
        JPanel area = new JPanel(new BorderLayout(0, 0));
        area.setBackground(UiTheme.PAGE_BG);

        area.add(buildTopBar(), BorderLayout.NORTH);

        viewContainer.setBackground(UiTheme.PAGE_BG);
        viewContainer.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        for (AppView view : views.values()) {
            viewContainer.add(view.build(), view.key());
        }
        area.add(viewContainer, BorderLayout.CENTER);
        return area;
    }

    private JComponent buildTopBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.CARD_BORDER),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)));

        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.PLAIN, 12f));
        statusLabel.setForeground(UiTheme.GREEN);
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xBB, 0xF7, 0xD0), 1, true),
                BorderFactory.createEmptyBorder(3, 10, 3, 10)));
        statusLabel.setOpaque(true);
        statusLabel.setBackground(new Color(0xF0, 0xFD, 0xF4));

        JTextField searchField = new JTextField(22);
        searchField.setToolTipText("Search events across the ledger");
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));

        JComboBox<String> yearBox = new JComboBox<>(new String[]{"AY 2024-2025"});
        yearBox.setFont(yearBox.getFont().deriveFont(Font.PLAIN, 12f));

        JButton bell = UiTheme.secondaryButton("🔔");
        bell.setToolTipText("No new notifications");

        JButton newTxnBtn = UiTheme.primaryButton("+ New Transaction");
        newTxnBtn.addActionListener(e -> showAddTransactionDialog());

        JLabel avatar = new JLabel("S", JLabel.CENTER);
        avatar.setPreferredSize(new Dimension(30, 30));
        avatar.setForeground(Color.WHITE);
        avatar.setFont(avatar.getFont().deriveFont(Font.BOLD, 12f));

        bar.add(statusLabel);
        bar.add(searchField);
        bar.add(yearBox);
        bar.add(Box.createHorizontalStrut(4));
        bar.add(bell);
        bar.add(Box.createHorizontalStrut(4));
        bar.add(newTxnBtn);
        bar.add(avatar);
        return bar;
    }

    private void updateStatusPill() {
        double budget = 0;
        for (Event e : manager.getAllEvents()) {
            budget += e.getAllocatedBudget();
        }
        statusLabel.setText("● Ready  (RM" + String.format("%.2f", budget) + " allocated)");
    }

    private void switchView(String key) {
        viewSwitcher.show(viewContainer, key);
        activeNavKey = key;
        for (JLabel item : navItems.values()) {
            item.repaint();
        }
        AppView view = views.get(key);
        if (view != null) {
            view.refresh();
        }
    }

    // ---------- data <-> file ----------

    private void loadFromFile() {
        try {
            Event[] loaded = new Event[100];
            int count = files.loadEvents(loaded, 0);
            for (int i = 0; i < count; i++) {
                manager.addExistingEvent(loaded[i]);
            }
        } catch (Exception e) {
            showError("Could not load events.txt: " + e.getMessage());
        }
    }

    void saveToFile() {
        try {
            Event[] all = manager.getAllEvents();
            files.saveEvents(all, all.length);
        } catch (Exception e) {
            showError("Save failed: " + e.getMessage());
        }
    }

    // ---------- shared helpers ----------

    void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "EventWise", JOptionPane.ERROR_MESSAGE);
    }

    double totalBudget() {
        double total = 0;
        for (Event e : manager.getAllEvents()) {
            total += e.getAllocatedBudget();
        }
        return total;
    }

    // ---------- dialogs ----------

    void showAddEventDialog() {
        JTextField nameField = new JTextField(20);
        JTextField budgetField = new JTextField(20);
        JTextField dateField = new JTextField(20);

        String[] labels = {"Event Name:", "Allocated Budget (RM):", "Event Date (dd/MM/yyyy):"};
        JComponent[] fields = {nameField, budgetField, dateField};

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        for (int i = 0; i < labels.length; i++) {
            UiTheme.addFormRow(form, gbc, labels[i], fields[i], i);
        }

        int option = JOptionPane.showConfirmDialog(this, form, "Add New Event",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            double budget = Double.parseDouble(budgetField.getText().trim());
            manager.addEvent(nameField.getText(), budget, dateField.getText().trim());
            refreshAll();
        } catch (InvalidInputException | InvalidAmountException
                | DuplicateEventException e) {
            showError(e.getMessage());
        } catch (NumberFormatException e) {
            showError("Budget must be a number, e.g. 2000");
        }
    }

    void showAddTransactionDialog() {
        Event[] all = manager.getAllEvents();
        if (all.length == 0) {
            showError("Create an event first, then record transactions against it.");
            return;
        }

        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Income", "Expense"});
        JComboBox<String> categoryBox = new JComboBox<>(new String[]{
            "Sponsorship", "Ticket sales", "Food", "Decoration", "Venue", "Transport"});
        categoryBox.setEditable(true);
        JTextField amountField = new JTextField(20);
        JTextField descriptionField = new JTextField(20);
        JTextField dateField = new JTextField(20);

        JComboBox<String> eventBox = new JComboBox<>();
        for (Event e : all) {
            eventBox.addItem(e.getEventId() + " - " + e.getEventName());
        }

        JComponent[] ordered = {typeBox, eventBox, categoryBox, amountField, descriptionField, dateField};
        String[] labels = {"Type:", "Event:", "Category:", "Amount (RM):",
            "Description:", "Date (dd/MM/yyyy):"};

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        for (int i = 0; i < labels.length; i++) {
            UiTheme.addFormRow(form, gbc, labels[i], ordered[i], i);
        }

        int option = JOptionPane.showConfirmDialog(this, form, "New Transaction",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String pick = (String) eventBox.getSelectedItem();
        Event target;
        try {
            target = manager.findEvent(pick.substring(0, pick.indexOf(" - ")));
        } catch (EventNotFoundException e) {
            showError(e.getMessage());
            return;
        }

        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            String category = (String) categoryBox.getSelectedItem();
            String description = descriptionField.getText().trim();
            String date = dateField.getText().trim();

            if ("Income".equals(typeBox.getSelectedItem())) {
                target.addIncome(category, amount, description, date);
            } else {
                target.addExpense(category, amount, description, date);
            }
            refreshAll();
        } catch (InvalidInputException | InvalidAmountException e) {
            showError(e.getMessage());
        } catch (NumberFormatException e) {
            showError("Amount must be a number, e.g. 500");
        }
    }

    public static void main(String[] args) {
        // Cross-platform L&F: keeps the custom colors of buttons and cards
        // visible (the native macOS Aqua look ignores background colors)
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new EventWiseUI().setVisible(true));
    }
}
