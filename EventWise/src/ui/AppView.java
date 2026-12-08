package ui;

import javax.swing.JComponent;

/**
 * A console page. Views build their UI once and refresh their data
 * whenever the shell tells them data has changed.
 */
interface AppView {

    /** Unique key used by the sidebar navigation and CardLayout. */
    String key();

    /** Sidebar display name. */
    String navTitle();

    /** Optional sidebar badge text, or null. */
    default String navBadge() {
        return null;
    }

    /** Optional sidebar badge color (used when navBadge is set). */
    default java.awt.Color navBadgeColor() {
        return UiTheme.ACCENT;
    }

    /** Builds the page UI (called once when the app starts). */
    JComponent build();

    /** Re-reads data from the manager (called after every data change). */
    void refresh();
}
