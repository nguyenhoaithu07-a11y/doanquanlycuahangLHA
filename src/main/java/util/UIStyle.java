package util;

import java.awt.*;
import java.text.DecimalFormat;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Lớp tiện ích chuẩn hóa giao diện Swing (màu sắc, nút bấm, JTable, định dạng tiền)
 */
public class UIStyle {

    public static final Color PRIMARY_COLOR = new Color(30, 58, 95);     // Xanh navy đậm
    public static final Color ACCENT_COLOR = new Color(13, 148, 136);    // Xanh ngọc
    public static final Color BG_LIGHT = new Color(245, 247, 250);
    public static final DecimalFormat MONEY_FORMAT = new DecimalFormat("#,###");

    public static JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        return btn;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(204, 232, 244));
        table.setSelectionForeground(Color.BLACK);
        table.setGridColor(new Color(225, 230, 235));
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 34));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(PRIMARY_COLOR);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(52, 84, 128)),
                        new EmptyBorder(0, 8, 0, 8)
                ));
                lbl.setOpaque(true);
                return lbl;
            }
        };

        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
        header.setDefaultRenderer(headerRenderer);
    }

    public static String formatMoney(double amount) {
        return MONEY_FORMAT.format(amount) + " đ";
    }
}