package Online2DGame.Game;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

//程序入口：主菜单 -> 存档列表 -> 进游戏
public class GameApp {

    //游戏名，想换就改这两处
    public static final String GAME_TITLE = "口袋世界";
    public static final String GAME_TITLE_EN = "POCKETWORLD";
    public static final String GAME_EDITION = "JAVA EDITION";
    public static final String WINDOW_TITLE = GAME_TITLE_EN + " - " + GAME_TITLE;

    //世界尺寸：高度固定，宽度由玩家在 500~2000 之间选
    public static final int WORLD_HEIGHT = 319;
    public static final int NETHER_HEIGHT = 128;
    public static final int END_HEIGHT = 256;
    public static final int MIN_WORLD_WIDTH = 500;
    public static final int MAX_WORLD_WIDTH = 2000;
    public static final int DEFAULT_WORLD_WIDTH = 2000;
    public static final String NETHER_PREVIEW_NAME = "下界预览";
    public static final String END_PREVIEW_NAME = "末地预览";

    private static JFrame frame;

    //当前正在玩的世界；退出、崩溃和关窗口时从这里找要保存的存档
    private static volatile GamePanel currentGame;
    private static final Object EXIT_SAVE_LOCK = new Object();
    private static GamePanel exitSavedGame;
    private static boolean exitHooksInstalled = false;

    //世界列表的轻量缓存，只在第一次进来时读磁盘
    private static List<GameSave> worldCache;

    public static void main(String[] args) {
        installExitHooks();
        SwingUtilities.invokeLater(GameApp::launch);
    }

    //关闭窗口、JVM 关闭和未捕获异常都尽量先把当前世界存下来
    private static void installExitHooks() {
        if (exitHooksInstalled) return;
        exitHooksInstalled = true;

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                saveCurrentGameForExit();
            } catch (Throwable ignored) {
            }
        }, "java01-exit-save"));

        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            try {
                saveCurrentGameForExit();
            } catch (Throwable ignored) {
            }
            error.printStackTrace();
        });
    }

    //保存当前世界，同一个世界只尝试一次，避免关窗口和关闭钩子重复写盘
    public static void saveCurrentGameForExit() {
        GamePanel game = currentGame;
        if (game == null) return;

        synchronized (EXIT_SAVE_LOCK) {
            if (exitSavedGame == game) return;
            exitSavedGame = game;
        }

        Runnable task = () -> {
            try {
                game.stopGameTimer();
                game.saveQuietly();
            } catch (Throwable ignored) {
            }
        };

        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
            return;
        }

        //关窗口或崩溃处理可能不在界面线程，尽量让快照在界面线程做
        final java.util.concurrent.CountDownLatch done = new java.util.concurrent.CountDownLatch(1);
        try {
            SwingUtilities.invokeLater(() -> {
                try {
                    task.run();
                } finally {
                    done.countDown();
                }
            });
        } catch (Throwable t) {
            task.run();
            return;
        }

        try {
            done.await(3, java.util.concurrent.TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void launch() {
        frame = new JFrame(WINDOW_TITLE);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1152, 720);
        setAppIcon(frame);
        frame.setLocationRelativeTo(null);

        //关窗口前把当前世界存一下
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (currentGame == null && frame.getContentPane() instanceof GamePanel) {
                    currentGame = (GamePanel) frame.getContentPane();
                }
                saveCurrentGameForExit();
            }
        });

        showMainMenu();
        frame.setVisible(true);
    }

    //窗口图标：草方块，没有就用草方块侧面图兜底
    private static void setAppIcon(JFrame frame) {
        try {
            java.io.File file = new java.io.File("res/icon.png");
            if (!file.isFile()) file = new java.io.File("res/blocks/grass_block_side.png");

            java.awt.image.BufferedImage source = javax.imageio.ImageIO.read(file);
            if (source == null) return;

            java.util.List<java.awt.Image> icons = new java.util.ArrayList<>();
            for (int size : new int[]{16, 32, 48, 64}) {
                icons.add(source.getScaledInstance(size, size, java.awt.Image.SCALE_REPLICATE));
            }
            frame.setIconImages(icons);
        } catch (Exception ignored) {
        }
    }

    public static void showMainMenu() {
        show(new MainMenuPanel());
    }

    public static void showWorldList() {
        List<GameSave> cached;
        synchronized (GameApp.class) {
            cached = worldCache;
        }

        if (cached != null) {
            show(new WorldListPanel(cached));
            return;
        }

        ProgressPanel progress = new ProgressPanel("单人游戏", "正在读取存档列表...");
        show(progress);

        Thread worker = new Thread(() -> {
            List<GameSave> saves;

            try {
                saves = SaveManager.listSaves((percent, message) ->
                        SwingUtilities.invokeLater(() -> progress.setProgress(percent, message)));
            } catch (Throwable t) {
                saves = new ArrayList<>();
            }

            final List<GameSave> loaded = saves;
            synchronized (GameApp.class) {
                worldCache = loaded;
            }

            SwingUtilities.invokeLater(() -> {
                progress.setProgress(100, "完成");
                show(new WorldListPanel(loaded));
            });
        }, "world-list");

        worker.setDaemon(true);
        worker.start();
    }

    //新世界创建完、改名或删除后，直接改缓存，不用再去读盘
    private static void cacheWorld(GameSave save) {
        if (save == null || save.name == null) return;

        synchronized (GameApp.class) {
            if (worldCache == null) return;

            GameSave meta = new GameSave();
            meta.name = save.name;
            meta.created = save.created;
            meta.lastPlayed = save.lastPlayed;

            worldCache.removeIf(s -> save.name.equals(s.name));
            worldCache.add(meta);
            worldCache.sort((a, b) -> Long.compare(b.lastPlayed, a.lastPlayed));
        }
    }

    public static void removeWorldFromCache(String name) {
        if (name == null) return;

        synchronized (GameApp.class) {
            if (worldCache != null) {
                worldCache.removeIf(s -> name.equals(s.name));
            }
        }
    }

    public static void touchCachedWorld(String name) {
        if (name == null) return;

        synchronized (GameApp.class) {
            if (worldCache == null) return;

            for (GameSave s : worldCache) {
                if (name.equals(s.name)) {
                    s.lastPlayed = System.currentTimeMillis();
                    worldCache.sort((a, b) -> Long.compare(b.lastPlayed, a.lastPlayed));
                    break;
                }
            }
        }
    }

    public static void showSettings() {
        show(new SettingsPanel());
    }

    public static void showCreateWorld() {
        show(new CreateWorldPanel());
    }

    public static void showEditWorld(GameSave save) {
        show(new EditWorldPanel(save));
    }

    //新建一个世界并进去
    public static void startNewWorld(String name) {
        startNewWorld(name, DEFAULT_WORLD_WIDTH);
    }

    public static void startNewWorld(String name, int width) {
        startNewWorld(name, width, false);
    }

    //临时入口：先生成一张单独的下界地形图，后面再接传送门
    public static void startNetherPreview() {
        String name = NETHER_PREVIEW_NAME;

        if (SaveManager.nameTaken(name)) {
            loadWorld(name);
            return;
        }

        startNewWorld(name, DEFAULT_WORLD_WIDTH, true);
    }

    public static void startEndPreview() {
        String name = END_PREVIEW_NAME;

        if (SaveManager.nameTaken(name)) {
            loadWorld(name);
            return;
        }

        startNewWorld(name, DEFAULT_WORLD_WIDTH, false, true);
    }

    private static void startNewWorld(String name, int width, boolean nether) {
        startNewWorld(name, width, nether, false);
    }

    private static void startNewWorld(String name, int width, boolean nether, boolean end) {
        if (width < MIN_WORLD_WIDTH) width = MIN_WORLD_WIDTH;
        if (width > MAX_WORLD_WIDTH) width = MAX_WORLD_WIDTH;

        final int worldWidth = width;
        ProgressPanel progress = new ProgressPanel(
                end ? "生成末地预览" : (nether ? "生成下界预览" : "创建新的世界"),
                "正在生成地形...");
        show(progress);

        Thread worker = new Thread(() -> {
            GameMap map;

            try {
                int mapHeight = end ? END_HEIGHT : (nether ? NETHER_HEIGHT : WORLD_HEIGHT);
                map = new GameMap(worldWidth, mapHeight,
                        (percent, message) ->
                                SwingUtilities.invokeLater(() ->
                                        progress.setProgress((int) (percent * 0.80), message)),
                        nether, end);
            } catch (Throwable t) {
                SwingUtilities.invokeLater(() -> {
                    StyledDialog.message(frame, "生成失败", "生成世界时出错了：\n" + t.getMessage());
                    showWorldList();
                });
                return;
            }

            final GameMap generated = map;

            //界面控制在事件线程上做，生成和写盘在后台跑
            SwingUtilities.invokeLater(() -> {
                try {
                    progress.setProgress(84, "正在生成出生点...");
                    GamePanel game = new GamePanel(generated);
                    game.stopGameTimer();
                    game.setSaveInfo(name, System.currentTimeMillis());

                    progress.setProgress(88, "正在保存世界...");
                    GameSave snapshot = game.toSave();

                    Thread saver = new Thread(() -> {
                        boolean ok = SaveManager.write(snapshot, (percent, message) ->
                                SwingUtilities.invokeLater(() ->
                                        progress.setProgress(88 + (int) (percent * 0.11), message)));

                        SwingUtilities.invokeLater(() -> {
                            if (!ok) {
                                StyledDialog.message(frame, "保存失败", "新世界保存失败，没能写进存档。");
                                showWorldList();
                                return;
                            }

                            progress.setProgress(100, "完成");
                            cacheWorld(snapshot);
                            showGame(game, name);
                            game.startGameTimer();
                        });
                    }, "world-save");
                    saver.setDaemon(true);
                    saver.start();
                } catch (Throwable t) {
                    StyledDialog.message(frame, "生成失败", "生成世界时出错了：\n" + t.getMessage());
                    showWorldList();
                }
            });
        }, "world-create");

        worker.setDaemon(true);
        worker.start();
    }

    //修改世界名字，写盘放后台，写完再回列表
    public static void renameWorld(GameSave save, String newName) {
        final String oldName = save.name;
        ProgressPanel progress = new ProgressPanel("修改世界", "正在保存修改...");
        show(progress);

        Thread worker = new Thread(() -> {
            boolean ok = SaveManager.rename(save, newName, (percent, message) ->
                    SwingUtilities.invokeLater(() -> progress.setProgress(percent, message)));

            SwingUtilities.invokeLater(() -> {
                if (!ok) {
                    StyledDialog.message(frame, "修改失败", "这个名字用不了，或者存档写入失败了。");
                    showWorldList();
                    return;
                }

                progress.setProgress(100, "完成");
                removeWorldFromCache(oldName);
                cacheWorld(save);
                showWorldList();
            });
        }, "world-rename");

        worker.setDaemon(true);
        worker.start();
    }

    //读档进游戏
    public static void loadWorld(String name) {
        ProgressPanel progress = new ProgressPanel("读取世界", "正在读取存档...");
        show(progress);

        Thread worker = new Thread(() -> {
            GameSave save = SaveManager.read(name, (percent, message) ->
                    SwingUtilities.invokeLater(() ->
                            progress.setProgress((int) (percent * 90.0 / 92.0), message)));

            if (save == null) {
                SwingUtilities.invokeLater(() -> {
                    StyledDialog.message(frame, "读档失败", "这个存档读不出来了。");
                    showWorldList();
                });
                return;
            }

            final GameSave loaded = save;

            SwingUtilities.invokeLater(() -> {
                try {
                    progress.setProgress(93, "正在载入世界...");
                    GamePanel panel = new GamePanel(loaded);
                    panel.setSaveInfo(loaded.name, loaded.created);
                    touchCachedWorld(loaded.name);
                    progress.setProgress(100, "完成");
                    showGame(panel, loaded.name);
                } catch (Throwable t) {
                    StyledDialog.message(frame, "读档失败", "载入世界时出错了：\n" + t.getMessage());
                    showWorldList();
                }
            });
        }, "world-load");

        worker.setDaemon(true);
        worker.start();
    }

    private static void showGame(GamePanel panel, String name) {
        if (currentGame != null && currentGame != panel) {
            saveCurrentGameForExit();
        }

        currentGame = panel;
        synchronized (EXIT_SAVE_LOCK) {
            exitSavedGame = null;
        }

        frame.setContentPane(panel);
        frame.setTitle(GAME_TITLE_EN + " - " + name);
        frame.revalidate();
        frame.repaint();
        panel.requestFocusInWindow();
    }

    private static void show(JPanel panel) {
        //离开正在玩的世界时先把它存下来，再切界面
        if (currentGame != null) {
            saveCurrentGameForExit();
            currentGame = null;
            synchronized (EXIT_SAVE_LOCK) {
                exitSavedGame = null;
            }
        }

        frame.setContentPane(panel);
        frame.setTitle(WINDOW_TITLE);
        frame.revalidate();
        frame.repaint();
    }
}
