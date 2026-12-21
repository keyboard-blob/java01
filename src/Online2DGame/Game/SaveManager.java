package Online2DGame.Game;

import java.io.File;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

//存档的读写：一个世界一个文件夹，存在 saves/<世界名>/world.dat
public class SaveManager {

    private static final String ROOT = "saves";
    private static final String FILE_NAME = "world.dat";

    //列出现有的所有存档，最近玩过的排最前面
    public static List<GameSave> listSaves() {
        List<GameSave> list = new ArrayList<>();

        File root = new File(ROOT);
        File[] dirs = root.listFiles();

        if (dirs == null) return list;

        for (File dir : dirs) {
            if (!dir.isDirectory()) continue;

            GameSave save = readFile(new File(dir, FILE_NAME));
            if (save != null) list.add(save);
        }

        list.sort((a, b) -> Long.compare(b.lastPlayed, a.lastPlayed));
        return list;
    }

    //按名字读存档，读不出来就返回 null
    public static GameSave read(String name) {
        return readFile(new File(worldDir(name), FILE_NAME));
    }

    //把存档写进对应的文件夹，成功返回 true
    public static boolean write(GameSave data) {
        if (data == null || data.name == null) return false;

        File dir = worldDir(data.name);
        dir.mkdirs();

        File file = new File(dir, FILE_NAME);

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(data);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    //删掉一个世界
    public static boolean delete(String name) {
        File dir = worldDir(name);
        if (!dir.isDirectory()) return false;

        return deleteDir(dir);
    }

    //新建世界时重名就在后面加 (2)(3)...
    public static String uniqueName(String base) {
        String name = base == null ? "" : base.trim();
        if (name.isEmpty()) name = "新的世界";

        if (!worldDir(name).exists()) return name;

        int i = 2;
        while (worldDir(name + " (" + i + ")").exists()) i++;
        return name + " (" + i + ")";
    }

    //这个世界的文件夹
    private static File worldDir(String name) {
        return new File(ROOT, safeName(name == null ? "世界" : name));
    }

    //名字里不能当文件名的字符换成下划线
    private static String safeName(String name) {
        String out = name.trim();

        for (char bad : new char[]{'\\', '/', ':', '*', '?', '"', '<', '>', '|'}) {
            out = out.replace(bad, '_');
        }

        if (out.isEmpty()) out = "世界";
        if (out.length() > 40) out = out.substring(0, 40);
        return out;
    }

    private static GameSave readFile(File file) {
        if (!file.isFile()) return null;

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = in.readObject();
            if (obj instanceof GameSave) return (GameSave) obj;
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean deleteDir(File dir) {
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isDirectory()) deleteDir(f);
                else f.delete();
            }
        }
        return dir.delete();
    }
}
