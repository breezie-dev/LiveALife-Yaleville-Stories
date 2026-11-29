package yaleville;

import yaleville.app.YalevilleApp;

/*
 * Kelas main yang tidak mewarisi Application, supaya game bisa dijalankan dari JAR biasa
 * maupun dari launcher .exe dengan JavaFX di classpath atau module path.
 */
public final class Launcher {
    private Launcher() { }

    public static void main(String[] args) {
        YalevilleApp.main(args);
    }
}
