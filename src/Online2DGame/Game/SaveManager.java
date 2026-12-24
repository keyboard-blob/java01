package Online2DGame.Game;

import java.io.File;
import java.io.FilterInputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

//存档的读写：一个世界一个文件夹，存在 saves/<世界名>/world.dat
public class SaveManager {

    private static final String ROOT = "saves";
    private static final String FILE_NAME = "world.dat";
    //世界列表只需要名字和时间，单独存一个小文件，别每次都把整个世界反序列化
    private static final String META_NAME = "meta.dat";

    //列出现有的所有存档，最近玩过的排最前面
    public static List<GameSave> listSaves() {
        return listSaves(null);
    }

    //progress 是逐个读存档文件的合计进度
    public static List<GameSave> listSaves(BiConsumer<Integer, String> progress) {
        List<GameSave> list = new ArrayList<>();
        List<File> files = new ArrayList<>();
        List<File> metas = new ArrayList<>();

        File root = new File(ROOT);
        File[] dirs = root.listFiles();

        if (dirs != null) {
            for (File dir : dirs) {
                if (!dir.isDirectory()) continue;

                File file = new File(dir, FILE_NAME);
                if (!file.isFile()) continue;

                files.add(file);

                File meta = new File(dir, META_NAME);
                if (meta.isFile() && meta.lastModified() >= file.lastModified()) {
                    metas.add(meta);
                } else {
                    metas.add(null);
                }
            }
        }

        long total = 0;
        for (int i = 0; i < files.size(); i++) {
            File file = files.get(i);
            File meta = metas.get(i);
            total += meta != null ? Math.max(1, meta.length()) : Math.max(1, file.length());
        }
        final long totalBytes = total;

        long done = 0;
        for (int i = 0; i < files.size(); i++) {
            File file = files.get(i);
            File meta = metas.get(i);
            final long base = done;
            final long length = meta != null ? Math.max(1, meta.length()) : Math.max(1, file.length());

            GameSave save = meta == null ? null : readFile(meta);

            if (save == null) {
                //旧存档没有 meta.dat，或者 meta.dat 坏/旧：读一次完整存档，再补出 meta.dat
                save = readFile(file, progress == null ? null : (p, m) -> {
                    double part = length * p / 92.0;
                    int overall = (int) Math.min(95, (base + part) * 95 / Math.max(1, totalBytes));
                    progress.accept(overall, "正在读取存档列表...");
                });

                if (save != null) writeMeta(save, file.getParentFile());
            }

            if (save != null) list.add(save);
            done += length;

            if (progress != null && meta != null) {
                int overall = (int) Math.min(95, done * 95 / Math.max(1, totalBytes));
                progress.accept(overall, "正在读取存档列表...");
            }
        }

        if (progress != null) progress.accept(100, "世界列表读取完成");

        list.sort((a, b) -> Long.compare(b.lastPlayed, a.lastPlayed));
        return list;
    }

    //按名字读存档，读不出来就返回 null
    public static GameSave read(String name) {
        return read(name, null);
    }

    //progress 是读取进度回调，按已读字节算
    public static GameSave read(String name, BiConsumer<Integer, String> progress) {
        return readFile(new File(worldDir(name), FILE_NAME), progress);
    }

    //把存档写进对应的文件夹，成功返回 true
    public static boolean write(GameSave data) {
        return write(data, null);
    }

    //progress 是写盘进度回调，按大致估算的存档大小算
    //同一个存档可能被自动保存和退出保存同时排队，写盘这里串行化
    public static synchronized boolean write(GameSave data, BiConsumer<Integer, String> progress) {
        if (data == null || data.name == null) return false;

        File dir = worldDir(data.name);
        dir.mkdirs();

        File file = new File(dir, FILE_NAME);
        long estimate = estimateSize(data);

        try (CountingOutputStream cout = new CountingOutputStream(
                new FileOutputStream(file), estimate, progress);
             ObjectOutputStream out = new ObjectOutputStream(cout)) {
            out.writeObject(data);
            out.flush();
        } catch (Exception e) {
            return false;
        }

        writeMeta(data, dir);
        return true;
    }

    //只写世界名和时间的小文件，给列表用
    private static void writeMeta(GameSave data, File dir) {
        if (data == null || dir == null) return;

        GameSave meta = new GameSave();
        meta.name = data.name;
        meta.created = data.created;
        meta.lastPlayed = data.lastPlayed;

        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(new File(dir, META_NAME)))) {
            out.writeObject(meta);
        } catch (Exception e) {
            //meta 写不出来不影响世界本身，下次列表再读完整的
        }
    }

    //删掉一个世界
    public static boolean delete(String name) {
        File dir = worldDir(name);
        if (!dir.isDirectory()) return false;

        return deleteDir(dir);
    }

    //这个名字是不是已经被某个存档占了
    public static boolean nameTaken(String name) {
        return worldDir(name).exists();
    }

    //除了某个旧名字以外，新名字有没有被占
    public static boolean nameTaken(String name, String exceptName) {
        File dir = worldDir(name);
        if (!dir.exists()) return false;

        if (exceptName != null
                && dir.getAbsoluteFile().equals(worldDir(exceptName).getAbsoluteFile())) {
            return false;
        }
        return true;
    }

    //修改世界名字：把存档写到新名字的文件夹，成功后删掉旧的
    public static boolean rename(GameSave data, String newName) {
        return rename(data, newName, null);
    }

    public static boolean rename(GameSave data, String newName, BiConsumer<Integer, String> progress) {
        if (data == null || data.name == null || newName == null) return false;

        String trimmed = newName.trim();
        if (trimmed.isEmpty()) return false;

        File oldDir = worldDir(data.name);
        File newDir = worldDir(trimmed);

        if (newDir.getAbsoluteFile().equals(oldDir.getAbsoluteFile())) return false;
        if (newDir.exists()) return false;

        String oldName = data.name;

        //列表里缓存的是轻量存档，改名前要把完整世界从磁盘读出来，不然会把整个世界写空
        GameSave source = data;
        if (source.map == null) {
            source = read(oldName);
            if (source == null) return false;
        }

        source.name = trimmed;

        boolean ok = write(source, progress);
        if (!ok) {
            if (source == data) source.name = oldName;
            return false;
        }

        deleteDir(oldDir);
        data.name = trimmed;
        data.created = source.created;
        data.lastPlayed = source.lastPlayed;
        return true;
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
        return readFile(file, null);
    }

    private static GameSave readFile(File file, BiConsumer<Integer, String> progress) {
        if (!file.isFile()) return null;

        long total = file.length();

        try (CountingInputStream cin = new CountingInputStream(
                new FileInputStream(file), total, progress);
             ObjectInputStream in = new ObjectInputStream(cin)) {
            Object obj = in.readObject();
            if (obj instanceof GameSave) return (GameSave) obj;
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    //每列 5 层方块+5 层水位，序列化时每格大约占到 60 字节，粗估一下够进度条用
    private static long estimateSize(GameSave data) {
        long cells = 0;
        if (data != null && data.map != null) {
            cells = (long) data.map.getMapWidth() * data.map.getMapHeight();
        }
        return Math.max(1024L, cells * 60L + 2L * 1024 * 1024);
    }

    //读的时候数已经读了多少字节
    private static final class CountingInputStream extends FilterInputStream {
        private final long total;
        private final BiConsumer<Integer, String> progress;
        private long read = 0;
        private int lastPercent = -1;

        CountingInputStream(java.io.InputStream in, long total, BiConsumer<Integer, String> progress) {
            super(in);
            this.total = total;
            this.progress = progress;
        }

        @Override
        public int read() throws IOException {
            int b = super.read();
            if (b >= 0) advance(1);
            return b;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            int n = super.read(b, off, len);
            if (n > 0) advance(n);
            return n;
        }

        private void advance(int n) {
            read += n;
            if (progress == null || total <= 0) return;

            int p = (int) Math.min(92, read * 92 / total);
            if (p != lastPercent) {
                lastPercent = p;
                progress.accept(p, "正在读取存档...");
            }
        }
    }

    //写的时候数已经写了多少字节
    private static final class CountingOutputStream extends FilterOutputStream {
        private final long estimate;
        private final BiConsumer<Integer, String> progress;
        private long written = 0;
        private int lastPercent = -1;

        CountingOutputStream(java.io.OutputStream out, long estimate, BiConsumer<Integer, String> progress) {
            super(out);
            this.estimate = estimate;
            this.progress = progress;
        }

        @Override
        public void write(int b) throws IOException {
            out.write(b);
            advance(1);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            out.write(b, off, len);
            advance(len);
        }

        private void advance(int n) {
            written += n;
            if (progress == null || estimate <= 0) return;

            int p = (int) Math.min(95, written * 95 / estimate);
            if (p != lastPercent) {
                lastPercent = p;
                progress.accept(p, "正在保存世界...");
            }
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
