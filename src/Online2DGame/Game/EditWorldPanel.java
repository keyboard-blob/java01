package Online2DGame.Game;

import javax.swing.*;
import java.awt.*;

//修改存档：目前只能改世界名字，其它内容以后再加
public class EditWorldPanel extends MenuPanel {

    private final GameSave save;
    private final JTextField nameField;

    public EditWorldPanel(GameSave save) {
        this.save = save;

        setLayout(new GridBagLayout());

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel title = title("修改世界");
        title.setFont(new Font("微软雅黑", Font.BOLD, 32));
        box.add(title);
        box.add(Box.createVerticalStrut(28));

        JLabel label = new JLabel("世界名称");
        label.setFont(new Font("微软雅黑", Font.BOLD, 18));
        label.setForeground(Color.WHITE);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(label);
        box.add(Box.createVerticalStrut(8));

        nameField = new MenuTextField(save.name == null ? "" : save.name);
        nameField.setPreferredSize(new Dimension(420, 44));
        nameField.setMaximumSize(new Dimension(420, 44));
        nameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(nameField);
        box.add(Box.createVerticalStrut(10));

        JLabel hint = new JLabel("目前只能修改世界名字");
        hint.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        hint.setForeground(new Color(225, 225, 225));
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(hint);
        box.add(Box.createVerticalStrut(28));

        JButton saveBtn = button("保存修改");
        saveBtn.addActionListener(e -> renameWorld());
        box.add(saveBtn);
        box.add(Box.createVerticalStrut(10));

        JButton back = button("返回");
        back.addActionListener(e -> GameApp.showWorldList());
        box.add(back);

        add(box);
    }

    private void renameWorld() {
        String raw = nameField.getText() == null ? "" : nameField.getText().trim();

        if (raw.isEmpty()) {
            StyledDialog.message(this, "名字不能为空", "世界总得有个名字。");
            return;
        }

        if (raw.equals(save.name)) {
            GameApp.showWorldList();
            return;
        }

        if (SaveManager.nameTaken(raw, save.name)) {
            StyledDialog.message(this, "名字重复", "已经有叫「" + raw + "」的世界了，换一个名字。");
            return;
        }

        GameApp.renameWorld(save, raw);
    }
}
