package com.museummate;

import atlantafx.base.theme.PrimerLight;
import com.museummate.model.Pengguna;
import com.museummate.model.PeranPengguna;
import com.museummate.util.SessionManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class UiSnapshotTest {

    private static final String OUTPUT_DIR = "C:/Users/ASUS/.gemini/antigravity/brain/bb6885d5-0086-4a38-81d3-d15c8b3e3556/screenshots/";

    @BeforeAll
    public static void initJavaFX() throws Exception {
        new File(OUTPUT_DIR).mkdirs();
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            latch.countDown();
        }
        latch.await(5, TimeUnit.SECONDS);

        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());

        Pengguna admin = new Pengguna("admin", "hash", "Ahmad Syifa", PeranPengguna.ADMIN, "SEMUA", true);
        admin.setIdPengguna(1);
        SessionManager.getInstance().login(admin);
    }

    private void captureFxml(String fxmlPath, String outName, int width, int height) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        final Throwable[] error = new Throwable[1];

        Platform.runLater(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                Parent root = loader.load();
                Scene scene = new Scene(root, width, height);
                scene.getStylesheets().add(getClass().getResource("/com/museummate/css/style.css").toExternalForm());
                root.applyCss();
                root.layout();

                WritableImage image = scene.snapshot(null);
                int w = (int) image.getWidth();
                int h = (int) image.getHeight();
                PixelReader pr = image.getPixelReader();
                BufferedImage bi = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        bi.setRGB(x, y, pr.getArgb(x, y));
                    }
                }
                File outFile = new File(OUTPUT_DIR, outName);
                ImageIO.write(bi, "png", outFile);
                System.out.println("Snapshot saved: " + outFile.getAbsolutePath());
            } catch (Throwable t) {
                error[0] = t;
            } finally {
                latch.countDown();
            }
        });

        latch.await(10, TimeUnit.SECONDS);
        if (error[0] != null) {
            System.err.println("Error capturing " + fxmlPath + ": " + error[0].getMessage());
            error[0].printStackTrace();
        }
    }

    @Test
    public void testCaptureScreenshots() throws Exception {
        captureFxml("/com/museummate/view/login.fxml", "snapshot_login.png", 980, 640);
        captureFxml("/com/museummate/view/main_layout.fxml", "snapshot_main_dashboard.png", 1200, 750);
        captureFxml("/com/museummate/view/catat_pemeriksaan_dialog.fxml", "snapshot_catat_pemeriksaan.png", 650, 680);
        captureFxml("/com/museummate/view/pemeriksaan_view.fxml", "snapshot_pemeriksaan_view.png", 1100, 700);
        captureFxml("/com/museummate/view/tambah_jadwal_dialog.fxml", "snapshot_tambah_jadwal.png", 620, 560);
        captureFxml("/com/museummate/view/log_audit_view.fxml", "snapshot_log_audit.png", 1100, 700);
        captureFxml("/com/museummate/view/notifikasi_view.fxml", "snapshot_notifikasi_view.png", 1100, 700);
        captureFxml("/com/museummate/view/prioritas_view.fxml", "snapshot_prioritas_view.png", 1100, 700);
        captureFxml("/com/museummate/view/koleksi_view.fxml", "snapshot_koleksi_view.png", 1150, 720);
        captureFxml("/com/museummate/view/jadwal_view.fxml", "snapshot_jadwal_view.png", 1150, 720);
    }
}
