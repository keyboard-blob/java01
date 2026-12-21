package Online2DGame.Game;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

//菜单里的小对话框，不用系统自带的 JOptionPane，和泥土界面保持一个风格
public final class StyledDialog {

    private StyledDialog() {
    }

    public static void message(Component parent, String title, String message) {
        show(parent, title, message, "确定", null);
    }

    public static boolean confirm(Component parent, String title, String message, String okText, String cancelText) {
        return show(parent, title, message, okText, cancelText);
    }

    private static boolean show(Component parent, String title, String message,
            String okText, String cancelText) {
        final boolean[] confirmed = new boolean[]{false};

        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog;

        if (owner instanceof Dialog) {
            dialog = new JDialog((Dialog) owner, title, true);
        } else if (owner instanceof Frame) {
            dialog = new JDialog((Frame) owner, title, true);
        } else {
            dialog = new JDialog((Frame) null, title, true);
        }

        dialog.setUndecorated(true);
        dialog.setResizable(false);

        Body body = new Body(title, message, okText, cancelText,
                () -> {
                    confirmed[0] = true;
                    dialog.dispose();
                },
                dialog::dispose);

        dialog.setContentPane(body);
        dialog.setSize(new Dimension(560, 270));
        dialog.setLocationRelativeTo(parent);

        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.setVisible(true);
        return confirmed[0];
    }

    private static String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\n", "<br>");
    }

    private static class Body extends MenuPanel {
        Body(String titleText, String message, String okText, String cancelText,
                Runnable onOk, Runnable onCancel) {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.BLACK, 3),
                    BorderFactory.createEmptyBorder(20, 26, 20, 26)));

            JLabel title = title(titleText);
            title.setFont(new Font("微软雅黑", Font.BOLD, 26));
            title.setAlignmentX(Component.CENTER_ALIGNMENT);
            add(title);
            add(Box.createVerticalStrut(18));

            JLabel msg = new JLabel("<html><div style='text-align:center;width:460px;'>"
                    + escapeHtml(message) + "</div></html>", SwingConstants.CENTER);
            msg.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            msg.setForeground(Color.WHITE);
            msg.setAlignmentX(Component.CENTER_ALIGNMENT);
            msg.setPreferredSize(new Dimension(470, 80));
            msg.setMaximumSize(new Dimension(470, 80));
            add(msg);
            add(Box.createVerticalStrut(18));

            JPanel buttons = new JPanel();
            buttons.setOpaque(false);
            buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));
            buttons.setAlignmentX(Component.CENTER_ALIGNMENT);

            JButton ok = button(okText);
            ok.setPreferredSize(new Dimension(cancelText == null ? 220 : 180, 44));
            ok.setMaximumSize(new Dimension(cancelText == null ? 220 : 180, 44));
            ok.addActionListener(e -> onOk.run());
            buttons.add(ok);

            if (cancelText != null) {
                buttons.add(Box.createHorizontalStrut(12));
                JButton cancel = button(cancelText);
                cancel.setPreferredSize(new Dimension(180, 44));
                cancel.setMaximumSize(new Dimension(180, 44));
                cancel.addActionListener(e -> onCancel.run());
                buttons.add(cancel);
            }

            add(buttons);
        }
    }
}
