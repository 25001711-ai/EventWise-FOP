package ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableModel;

/**
 * Shared look-and-feel for the EventWise console: palette, cards, badges,
 * buttons, page headers and table styling used by every view.
 */
final class UiTheme {

    // Light content palette
    static final Color PAGE_BG = new Color(0xF1, 0xF5, 0xF9);
    static final Color CARD_BG = Color.WHITE;
    static final Color CARD_BORDER = new Color(0xE2, 0xE8, 0xF0);
    static final Color TEXT_DARK = new Color(0x1E, 0x29, 0x3B);
    static final Color TEXT_GRAY = new Color(0x64, 0x74, 0x8B);
    static final Color ACCENT = new Color(0x25, 0x63, 0xEB);
    static final Color ACCENT_SOFT = new Color(0xDB, 0xEA, 0xFE);
    static final Color GREEN = new Color(0x15, 0xA3, 0x4A);
    static final Color GREEN_SOFT = new Color(0xDC, 0xFC, 0xE7);
    static final Color RED = new Color(0xDC, 0x26, 0x26);
    static final Color RED_SOFT = new Color(0xFE, 0xE2, 0xE2);

    // Sidebar palette
    static final Color SIDEBAR_BG = new Color(0x0F, 0x14, 0x22);
    static final Color SIDEBAR_ITEM_ACTIVE = new Color(0x25, 0x63, 0xEB);
    static final Color SIDEBAR_TEXT = new Color(0xE2, 0xE8, 0xF0);
    static final Color SIDEBAR_MUTED = new Color(0x7C, 0x8B, 0xA1);
    static final int SIDEBAR_WIDTH = 250;

    private UiTheme() {
    }

    /** White rounded card container used across all views. */
    static JPanel card() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBackground(CARD_BG);
        card.setLayout(new BorderLayout(0, 10));
        return card;
    }

    /** Small pill badge, e.g. "Live", "AI", "0 Active". */
    static JLabel badge(String text, Color bg, Color fg) {
        JLabel badge = new JLabel(text, JLabel.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.setBackground(bg);
        badge.setForeground(fg);
        badge.setFont(badge.getFont().deriveFont(Font.BOLD, 10f));
        badge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        return badge;
    }

    static JLabel sectionBadge(String text, Color bg, Color fg) {
        return badge(text, bg, fg);
    }

    static JLabel dotPill(String text, Color dot) {
        JLabel pill = new JLabel("● " + text);
        pill.setFont(pill.getFont().deriveFont(Font.PLAIN, 12f));
        pill.setForeground(TEXT_DARK);
        // Replace the bullet with a colored dot via HTML
        pill.setText("<html><span style='color:#" + colorHex(dot) + "'>●</span> " + text + "</html>");
        return pill;
    }

    static String colorHex(Color c) {
        return String.format("%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    /** Page header: kicker, title, subtitle, right-side actions. */
    static JComponent pageHeader(String kicker, String title, String subtitle,
            JComponent[] actions) {
        JPanel header = new JPanel(new BorderLayout(14, 2));
        header.setOpaque(false);

        JLabel kickerLabel = new JLabel(kicker);
        kickerLabel.setFont(kickerLabel.getFont().deriveFont(Font.BOLD, 11f));
        kickerLabel.setForeground(ACCENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 24f));
        titleLabel.setForeground(TEXT_DARK);

        JPanel left = new JPanel(new BorderLayout(2, 2));
        left.setOpaque(false);
        if (kicker != null && !kicker.isEmpty()) {
            left.add(kickerLabel, BorderLayout.NORTH);
        }
        left.add(titleLabel, BorderLayout.CENTER);
        if (subtitle != null && !subtitle.isEmpty()) {
            JLabel subtitleLabel = new JLabel(subtitle);
            subtitleLabel.setFont(subtitleLabel.getFont().deriveFont(Font.PLAIN, 12f));
            subtitleLabel.setForeground(TEXT_GRAY);
            left.add(subtitleLabel, BorderLayout.SOUTH);
        }

        header.add(left, BorderLayout.WEST);
        if (actions != null && actions.length > 0) {
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            right.setOpaque(false);
            for (JComponent action : actions) {
                right.add(action);
            }
            header.add(right, BorderLayout.EAST);
        }
        return header;
    }

    /** Metric card: title, big value, subtext and optional corner badge. */
    static JComponent metricCard(String title, String value, Color valueColor,
            String subtext, JLabel cornerBadge) {
        JPanel card = card();
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 11f));
        titleLabel.setForeground(TEXT_GRAY);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 22f));
        valueLabel.setForeground(valueColor != null ? valueColor : TEXT_DARK);

        JLabel subtextLabel = new JLabel(subtext != null ? subtext : " ");
        subtextLabel.setFont(subtextLabel.getFont().deriveFont(Font.PLAIN, 11f));
        subtextLabel.setForeground(TEXT_GRAY);

        JPanel center = new JPanel(new BorderLayout(0, 4));
        center.setOpaque(false);
        center.add(valueLabel, BorderLayout.NORTH);
        center.add(subtextLabel, BorderLayout.CENTER);

        if (cornerBadge != null) {
            JPanel topRow = new JPanel(new BorderLayout());
            topRow.setOpaque(false);
            topRow.add(titleLabel, BorderLayout.WEST);
            topRow.add(cornerBadge, BorderLayout.EAST);
            card.add(topRow, BorderLayout.NORTH);
        } else {
            card.add(titleLabel, BorderLayout.NORTH);
        }
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    /** Primary blue action button. */
    static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(ACCENT);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 12f));
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return b;
    }

    /** Secondary white bordered button. */
    static JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(Color.WHITE);
        b.setForeground(TEXT_DARK);
        b.setFocusPainted(false);
        b.setFont(b.getFont().deriveFont(Font.PLAIN, 12f));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        return b;
    }

    /** Styled, non-editable table in the console's flat look. */
    static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(PAGE_BG);
        header.setForeground(TEXT_GRAY);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 11f));
        header.setPreferredSize(new Dimension(0, 32));
        return table;
    }

    static JScrollPane scrollFor(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        scroll.getViewport().setBackground(CARD_BG);
        scroll.setOpaque(false);
        return scroll;
    }

    /** Right-aligns table money columns. */
    static void rightAlignColumns(JTable table, int... columns) {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(DefaultTableCellRenderer.RIGHT);
        for (int col : columns) {
            table.getColumnModel().getColumn(col).setCellRenderer(renderer);
        }
    }

    /** Horizontally laid out metric row. */
    static JComponent metricRow(JComponent... cards) {
        JPanel row = new JPanel(new GridLayoutSafe(cards.length, 8));
        row.setOpaque(false);
        for (JComponent card : cards) {
            row.add(card);
        }
        return row;
    }

    /** GridLayout that shrinks politely in a BorderLayout page. */
    static class GridLayoutSafe extends java.awt.GridLayout {

        GridLayoutSafe(int cols, int gap) {
            super(1, cols, gap, gap);
        }
    }

    /** Simple flat horizontal bar chart with two series and a legend. */
    static JComponent barChart(java.util.List<String> labels,
            java.util.List<Double> series1, java.util.List<Double> series2,
            String series1Name, String series2Name) {
        JPanel chart = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                double max = 1;
                for (int i = 0; i < labels.size(); i++) {
                    max = Math.max(max, Math.max(series1.get(i), series2.get(i)));
                }
                int barGroupWidth = 46;
                int barWidth = 16;
                int x = 10;
                for (int i = 0; i < labels.size(); i++) {
                    int h1 = (int) Math.round(series1.get(i) / max * (getHeight() - 40));
                    int h2 = (int) Math.round(series2.get(i) / max * (getHeight() - 40));
                    g2.setColor(ACCENT_SOFT);
                    g2.fillRoundRect(x, getHeight() - 30 - h1, barWidth, Math.max(h1, 2), 6, 6);
                    g2.setColor(ACCENT);
                    g2.fillRoundRect(x + barWidth + 4, getHeight() - 30 - h2, barWidth, Math.max(h2, 2), 6, 6);
                    g2.setColor(TEXT_GRAY);
                    Font small = g2.getFont().deriveFont(10f);
                    g2.setFont(small);
                    String label = labels.get(i);
                    if (label.length() > 9) {
                        label = label.substring(0, 8) + "…";
                    }
                    g2.drawString(label, x, getHeight() - 12);
                    x += barGroupWidth;
                }
                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(Math.max(60, 10 + labels.size() * 46), 180);
            }
        };
        chart.setOpaque(false);

        // Legend above the chart
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        legend.setOpaque(false);
        legend.add(dotPill(series1Name, ACCENT));
        legend.add(dotPill(series2Name, ACCENT.darker()));

        JPanel wrap = new JPanel(new BorderLayout(0, 6));
        wrap.setOpaque(false);
        wrap.add(legend, BorderLayout.NORTH);
        wrap.add(chart, BorderLayout.CENTER);
        return wrap;
    }

    /** A form row helper for dialogs: label left, field right. */
    static void addFormRow(JPanel form, GridBagConstraints gbc, String label,
            JComponent field, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(4, 4, 4, 4);
        form.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        form.add(field, gbc);
    }
}
