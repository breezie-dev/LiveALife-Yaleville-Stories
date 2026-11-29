package yaleville.app;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import yaleville.assets.AppIcon;
import yaleville.assets.Assets;
import yaleville.audio.Sfx;
import yaleville.save.SaveManager;

/*
 * Titik masuk JavaFX "Live a Life: Yaleville Stories". Satu kanvas memenuhi jendela; dunia digambar
 * dengan skala bilangan bulat (pixel tajam) dan UI pixel di atasnya
 */
public final class YalevilleApp extends Application {
    public static final String VERSION = "3.1.0";
    public static final String TITLE = "Live a Life: Yaleville Stories";

    private Stage stage;
    private GameController controller;
    private final Canvas canvas = new Canvas(1280, 720);

    public static void main(String[] args) {
        for (String a : args) {
            if (a.equalsIgnoreCase("--software") || a.equalsIgnoreCase("--safe-mode")) 
                System.setProperty("prism.order", "sw");
        }
        redirectLogIfRequested();
        launch(YalevilleApp.class, args);
    }

    // Jika  dijalankan dari .exe (tanpa konsol), catatan error ditulis ke folder data
    private static void redirectLogIfRequested() {
        if (!Boolean.getBoolean("yaleville.log")) 
            return;
        try {
            Path dir = SaveManager.dataDir();
            Files.createDirectories(dir);
            PrintStream ps = new PrintStream(new FileOutputStream(dir.resolve("yaleville.log").toFile(), false), 
                                true, StandardCharsets.UTF_8);
            ps.println(TITLE + " " + VERSION + " - " + LocalDateTime.now() + " - Java " + System.getProperty("java.version")
                    + " - " + System.getProperty("os.name")
                    + (System.getProperty("prism.order") != null ? " - grafis: " + System.getProperty("prism.order") : ""));
            System.setOut(ps);
            System.setErr(ps);
        } catch (IOException | RuntimeException e) {
            // tetap jalan tanpa log berkas
        }
    }

    @Override
    public void start(Stage primary) {
        this.stage = primary;
        Thread.setDefaultUncaughtExceptionHandler((th, ex) -> {
            System.err.println("Error tak terduga di thread " + th.getName());
            ex.printStackTrace();
        });
        SaveManager.migrateLegacy();
        controller = new GameController(VERSION, this::quit, () -> stage.setFullScreen(!stage.isFullScreen()));

        Pane root = new Pane(canvas);
        root.setStyle("-fx-background-color: #140c10;");
        Rectangle2D vb = Screen.getPrimary().getVisualBounds();
        double w = 1280, h = 720;
        if (vb.getWidth() < 1300 || vb.getHeight() < 760) {
            double k = Math.min((vb.getWidth() - 40) / 1280, (vb.getHeight() - 60) / 720);
            w = Math.max(640, Math.floor(1280 * k));
            h = Math.max(360, Math.floor(720 * k));
        } else if (vb.getWidth() >= 1960 && vb.getHeight() >= 1150) {
            w = 1920;
            h = 1080;
        }
        Scene scene = new Scene(root, w, h, Color.web("#140c10"));
        canvas.widthProperty().bind(scene.widthProperty());
        canvas.heightProperty().bind(scene.heightProperty());
        scene.widthProperty().addListener((o, a, b) -> controller.resize(canvas.getWidth(), canvas.getHeight()));
        scene.heightProperty().addListener((o, a, b) -> controller.resize(canvas.getWidth(), canvas.getHeight()));

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.ENTER && e.isAltDown()) {
                stage.setFullScreen(!stage.isFullScreen());
                return;
            }
            controller.keyPressed(e.getCode());
            e.consume();
        });
        scene.setOnKeyReleased(e -> controller.keyReleased(e.getCode()));
        scene.setOnMouseMoved(e -> controller.mouseMoved(e.getX(), e.getY()));
        scene.setOnMouseDragged(e -> controller.mouseMoved(e.getX(), e.getY()));
        scene.setOnMousePressed(e -> controller.mouseClicked(e.getX(), e.getY(), e.getButton() == MouseButton.PRIMARY));
        scene.setOnScroll(e -> controller.scroll(e.getDeltaY()));

        primary.setTitle(TITLE);
        for (int s : new int[]{16, 32, 48, 64, 128, 256}) primary.getIcons().add(Assets.img(AppIcon.image(s)));
        primary.setScene(scene);
        primary.setMinWidth(660);
        primary.setMinHeight(400);
        primary.setFullScreenExitHint("Tekan F11 untuk keluar dari layar penuh");
        primary.setFullScreenExitKeyCombination(KeyCombination.keyCombination("F11"));
        primary.setOnCloseRequest(e -> {
            controller.saveNow();
            shutdown();
        });
        controller.resize(w, h);

        boolean selfTest = Boolean.getBoolean("yaleville.selftest");
        if (selfTest) Sfx.setMuted(true);
        Sfx.startMusic();
        controller.showTitle();
        primary.show();
        primary.focusedProperty().addListener((o, a, b) -> { if (!b) controller.releaseKeys(); });

        new AnimationTimer() {
            private long last = -1;

            @Override
            public void handle(long now) {
                double dt = last < 0 ? 0 : (now - last) / 1e9;
                last = now;
                if (!selfTest) controller.update(Math.min(0.05, dt));
                controller.render(canvas.getGraphicsContext2D());
            }
        }.start();

        if (selfTest) 
            new SelfTest(controller, canvas, stage).start();
    }

    private void quit() {
        shutdown();
        stage.close();
    }

    private void shutdown() {
        Sfx.stopMusic();
        Platform.exit();
        Thread killer = new Thread(() -> {
            try {
                Thread.sleep(800);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            System.exit(0);
        }, "exit");
        killer.setDaemon(true);
        killer.start();
    }

    @Override
    public void stop() { Sfx.stopMusic(); }
}
