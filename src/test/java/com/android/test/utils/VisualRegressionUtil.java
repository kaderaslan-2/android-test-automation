package com.android.test.utils;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import javax.imageio.ImageIO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VisualRegressionUtil {
    private static final Logger logger = LoggerFactory.getLogger(VisualRegressionUtil.class);
    private static final String BASELINE_DIR = "reports/baselines";
    private static final String ACTUAL_DIR = "reports/actual";
    private static final String DIFF_DIR = "reports/diff";
    private static final double SIMILARITY_THRESHOLD = 0.95; // 95% match required
    private static final int TOLERANCE = 10; // Pixel color tolerance

    static {
        try {
            Files.createDirectories(Paths.get(BASELINE_DIR));
            Files.createDirectories(Paths.get(ACTUAL_DIR));
            Files.createDirectories(Paths.get(DIFF_DIR));
        } catch (IOException e) {
            logger.error("Failed to create visual regression directories", e);
        }
    }

    public static void saveBaseline(String testName, File screenshot) {
        try {
            String baselinePath = BASELINE_DIR + File.separator + testName + ".png";
            Files.copy(screenshot.toPath(), Paths.get(baselinePath),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            logger.info("Baseline saved: {}", baselinePath);
        } catch (IOException e) {
            logger.error("Failed to save baseline for: {}", testName, e);
        }
    }

    public static VisualRegressionResult compareWithBaseline(String testName, File actualScreenshot) {
        try {
            String baselinePath = BASELINE_DIR + File.separator + testName + ".png";
            String actualPath = ACTUAL_DIR + File.separator + testName + ".png";
            String diffPath = DIFF_DIR + File.separator + testName + "_diff.png";

            Files.copy(actualScreenshot.toPath(), Paths.get(actualPath),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            File baselineFile = new File(baselinePath);
            if (!baselineFile.exists()) {
                logger.warn("Baseline not found for: {}, saving as new baseline", testName);
                saveBaseline(testName, actualScreenshot);
                return new VisualRegressionResult(true, 1.0, "Baseline created");
            }

            BufferedImage baseline = ImageIO.read(baselineFile);
            BufferedImage actual = ImageIO.read(actualScreenshot);

            if (baseline == null || actual == null) {
                return new VisualRegressionResult(false, 0.0, "Failed to read images");
            }

            VisualRegressionResult result = compareImages(baseline, actual, testName, diffPath);
            return result;
        } catch (IOException e) {
            logger.error("Visual comparison failed for: {}", testName, e);
            return new VisualRegressionResult(false, 0.0, "Comparison error: " + e.getMessage());
        }
    }

    private static VisualRegressionResult compareImages(BufferedImage baseline, BufferedImage actual,
                                                         String testName, String diffPath) {
        int baselineWidth = baseline.getWidth();
        int baselineHeight = baseline.getHeight();
        int actualWidth = actual.getWidth();
        int actualHeight = actual.getHeight();

        if (baselineWidth != actualWidth || baselineHeight != actualHeight) {
            logger.warn("Image dimensions differ for {}: baseline={}x{}, actual={}x{}",
                    testName, baselineWidth, baselineHeight, actualWidth, actualHeight);
            return new VisualRegressionResult(false, 0.0, "Dimension mismatch");
        }

        BufferedImage diffImage = new BufferedImage(baselineWidth, baselineHeight, BufferedImage.TYPE_INT_RGB);
        int totalPixels = baselineWidth * baselineHeight;
        int matchingPixels = 0;
        int differentPixels = 0;

        for (int y = 0; y < baselineHeight; y++) {
            for (int x = 0; x < baselineWidth; x++) {
                int baselinePixel = baseline.getRGB(x, y);
                int actualPixel = actual.getRGB(x, y);

                if (pixelsMatch(baselinePixel, actualPixel, TOLERANCE)) {
                    matchingPixels++;
                    diffImage.setRGB(x, y, 0xFFFFFF); // White for matching
                } else {
                    differentPixels++;
                    diffImage.setRGB(x, y, 0xFF0000); // Red for different
                }
            }
        }

        double similarity = (double) matchingPixels / totalPixels;
        boolean passed = similarity >= SIMILARITY_THRESHOLD;

        try {
            ImageIO.write(diffImage, "png", new File(diffPath));
        } catch (IOException e) {
            logger.error("Failed to save diff image", e);
        }

        String message = String.format("Similarity: %.2f%% (%d matching / %d total pixels)",
                similarity * 100, matchingPixels, totalPixels);
        logger.info("Visual comparison for {}: {}", testName, message);

        return new VisualRegressionResult(passed, similarity, message);
    }

    private static boolean pixelsMatch(int pixel1, int pixel2, int tolerance) {
        int r1 = (pixel1 >> 16) & 0xFF;
        int g1 = (pixel1 >> 8) & 0xFF;
        int b1 = pixel1 & 0xFF;

        int r2 = (pixel2 >> 16) & 0xFF;
        int g2 = (pixel2 >> 8) & 0xFF;
        int b2 = pixel2 & 0xFF;

        return Math.abs(r1 - r2) <= tolerance &&
               Math.abs(g1 - g2) <= tolerance &&
               Math.abs(b1 - b2) <= tolerance;
    }

    public static class VisualRegressionResult {
        public boolean passed;
        public double similarity;
        public String message;
        public long timestamp;

        public VisualRegressionResult(boolean passed, double similarity, String message) {
            this.passed = passed;
            this.similarity = similarity;
            this.message = message;
            this.timestamp = System.currentTimeMillis();
        }

        @Override
        public String toString() {
            return String.format("[%s] %s (%.2f%% match)",
                    passed ? "PASS" : "FAIL", message, similarity * 100);
        }
    }
}
