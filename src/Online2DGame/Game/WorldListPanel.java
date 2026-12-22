package Online2DGame.Game;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

//单人游戏的存档列表：点一个进去，或者新建一个，也可以删
public class WorldListPanel extends MenuPanel {

    public WorldListPanel() {
        this(SaveManager.listSaves());
    }

    //saves 由 GameApp 在后台读好再传进来
    public WorldListPanel(List<GameSave> saves) {
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 34, 20, 34));

        JLabel title = title("单人游戏");
        title.setFont(new Font("微软雅黑", Font.BOLD, 28));
        add(title, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        if (saves == null) saves = java.util.Collections.emptyList();
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        if (saves.isEmpty()) {
            JLabel empty = new JLabel("还没有存档，点下面的按钮新建一个世界。");
            empty.setFont(new Font("微软雅黑", Font.PLAIN, 15));
            empty.setForeground(new Color(240, 240, 240));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            list.add(Box.createVerticalStrut(40));
            list.add(empty);
        }

        for (GameSave save : saves) {
            list.add(worldRow(save, fmt));
            list.add(Box.createVerticalStrut(8));
        }

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        JButton create = button("创建新的世界");
        create.addActionListener(e -> createWorld());
        bottom.add(create);
        bottom.add(Box.createVerticalStrut(8));

        JButton back = button("返回");
        back.addActionListener(e -> GameApp.showMainMenu());
        bottom.add(back);

        add(bottom, BorderLayout.SOUTH);
    }

    //一行：世界名字 + 最后游玩时间，右边一个删除按钮
    private JComponent worldRow(GameSave save, SimpleDateFormat fmt) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        String when = save.lastPlayed > 0 ? fmt.format(new Date(save.lastPlayed)) : "刚刚";
        JButton open = button(save.name, "最后游玩 " + when);
        open.addActionListener(e -> GameApp.loadWorld(save.name));
        row.add(open, BorderLayout.CENTER);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setLayout(new BoxLayout(actions, BoxLayout.X_AXIS));

        JButton edit = button("修改");
        edit.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        edit.setPreferredSize(new Dimension(84, 56));
        edit.setMaximumSize(new Dimension(84, 56));
        edit.addActionListener(e -> GameApp.showEditWorld(save));
        actions.add(edit);
        actions.add(Box.createHorizontalStrut(8));

        JButton del = button("删除");
        del.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        del.setPreferredSize(new Dimension(84, 56));
        del.setMaximumSize(new Dimension(84, 56));
        del.addActionListener(e -> deleteWorld(save));
        actions.add(del);

        row.add(actions, BorderLayout.EAST);

        return row;
    }

    private void deleteWorld(GameSave save) {
        boolean yes = StyledDialog.confirm(this, "删除世界",
                "确定要删除存档「" + save.name + "」吗？删了就找不回来了。",
                "删除", "取消");

        if (yes) {
            if (SaveManager.delete(save.name)) {
                GameApp.removeWorldFromCache(save.name);
            }
            GameApp.showWorldList();     // 刷新列表
        }
    }

    private void createWorld() {
        GameApp.showCreateWorld();
    }
}
