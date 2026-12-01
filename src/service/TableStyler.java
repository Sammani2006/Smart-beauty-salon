package service;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

/**
 * Aligns custom header label panels and JTable columns cleanly inside JScrollPanes
 * across all salon interfaces without altering NetBeans .form layouts.
 */
public final class TableStyler {

    private static final Color HEADER_DIVIDER = new Color(236, 178, 204);
    private static final Color ROW_GRID_COLOR = new Color(243, 232, 237);
    private static final Color TEXT_DARK = new Color(30, 30, 30);

    private TableStyler() {
    }

    /**
     * Applies weighted proportional widths, consistent alignment, crisp dividers,
     * and dynamic column-to-header width synchronization.
     *
     * @param headerPanel pink header strip containing column JLabels
     * @param scrollPane JScrollPane wrapping the JTable
     * @param table JTable displaying records
     * @param headerLabels JLabel column headings matching table columns in order
     * @param columnWeights proportional width weights for each column
     */
    public static void configureTable(JPanel headerPanel, JScrollPane scrollPane,
            JTable table, JLabel[] headerLabels, double[] columnWeights) {
        if (headerLabels.length == 0 || headerLabels.length != columnWeights.length) {
            throw new IllegalArgumentException("Header labels and weights count must match");
        }

        // Remove Swing's default table header so only the styled pink header panel displays
        table.setTableHeader(null);
        scrollPane.setColumnHeaderView(null);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        table.setFillsViewportHeight(true);
        table.setRowHeight(34);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(ROW_GRID_COLOR);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);

        // Apply weighted GridBagLayout on headerPanel so header proportions stay balanced
        // and each heading reserves enough minimum width to prevent clipping/overlap
        headerPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        for (int i = 0; i < headerLabels.length; i++) {
            JLabel lbl = headerLabels[i];
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            FontMetrics fm = lbl.getFontMetrics(lbl.getFont());
            int minW = Math.max(48, fm.stringWidth(lbl.getText()) + 16);
            lbl.setMinimumSize(new Dimension(minW, 34));
            lbl.setPreferredSize(new Dimension(Math.max(minW, (int) Math.round(columnWeights[i] * 740)), 34));

            int rightBorder = (i == headerLabels.length - 1) ? 0 : 1;
            lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, rightBorder, HEADER_DIVIDER),
                    BorderFactory.createEmptyBorder(0, 4, 0, 4)));

            gbc.gridx = i;
            gbc.weightx = columnWeights[i];
            headerPanel.add(lbl, gbc);
        }
        headerPanel.revalidate();
        headerPanel.repaint();

        // Install centered, padded cell renderer with tooltips for long text
        DefaultTableCellRenderer cellRenderer = new PaddedCenteredRenderer();
        table.setDefaultRenderer(Object.class, cellRenderer);
        table.setDefaultRenderer(String.class, cellRenderer);

        Runnable syncWidths = () -> syncColumnsToHeaders(scrollPane, table, headerLabels);

        ComponentAdapter resizeListener = new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                syncWidths.run();
            }
        };
        headerPanel.addComponentListener(resizeListener);
        scrollPane.getViewport().addComponentListener(resizeListener);

        table.getModel().addTableModelListener((TableModelEvent e) ->
                SwingUtilities.invokeLater(syncWidths));

        SwingUtilities.invokeLater(syncWidths);
    }

    /**
     * Synchronizes every JTable column width directly to its header label width.
     */
    public static void syncColumnsToHeaders(JScrollPane scrollPane, JTable table, JLabel[] headerLabels) {
        TableColumnModel colModel = table.getColumnModel();
        if (colModel.getColumnCount() != headerLabels.length) {
            return;
        }
        int viewportW = scrollPane.getViewport().getWidth();
        if (viewportW <= 0) {
            viewportW = headerLabels.length * 80;
        }

        int usedWidth = 0;
        int lastIdx = headerLabels.length - 1;
        for (int i = 0; i < lastIdx; i++) {
            int headerW = headerLabels[i].getWidth();
            if (headerW <= 0) {
                headerW = headerLabels[i].getPreferredSize().width;
            }
            TableColumn col = colModel.getColumn(i);
            col.setMinWidth(headerW);
            col.setMaxWidth(headerW);
            col.setPreferredWidth(headerW);
            col.setWidth(headerW);
            usedWidth += headerW;
        }

        int remaining = Math.max(48, viewportW - usedWidth);
        TableColumn lastCol = colModel.getColumn(lastIdx);
        lastCol.setMinWidth(48);
        lastCol.setMaxWidth(Integer.MAX_VALUE);
        lastCol.setPreferredWidth(remaining);
        lastCol.setWidth(remaining);

        table.doLayout();
        table.revalidate();
        table.repaint();
    }

    private static final class PaddedCenteredRenderer extends DefaultTableCellRenderer {
        private static final Border CELL_PAD = BorderFactory.createEmptyBorder(0, 8, 0, 8);

        PaddedCenteredRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(CELL_PAD);
            setForeground(TEXT_DARK);
            String text = value != null ? value.toString() : "";
            setToolTipText(text.isEmpty() ? null : text);
            return this;
        }
    }
}
