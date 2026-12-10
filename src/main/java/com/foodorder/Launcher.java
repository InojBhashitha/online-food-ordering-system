package com.foodorder;

/**
 * Non-JavaFX launcher wrapper so `mvn compile exec:java` and IDE Run buttons
 * launch JavaFX smoothly on classpath without module-path issues.
 */
public class Launcher {
    public static void main(String[] args) {
        Main.main(args);
    }
}
