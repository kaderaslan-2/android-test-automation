package com.android.test.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

public class TestReportBuilder {
    private static final Logger logger = LoggerFactory.getLogger(TestReportBuilder.class);
    private static final String REPORTS_DIR = "reports/";
    private final String testName;
    private final long startTime;
    private final List<Map<String, Object>> steps;
    private long endTime;

    static {
        new java.io.File(REPORTS_DIR).mkdirs();
    }

    public TestReportBuilder(String testName) {
        this.testName = testName;
        this.startTime = System.currentTimeMillis();
        this.endTime = startTime;
        this.steps = new ArrayList<>();
    }

    public void addStep(String stepName, String status, String details) {
        Map<String, Object> step = new LinkedHashMap<>();
        step.put("name", stepName);
        step.put("status", status);
        step.put("timestamp", LocalDateTime.now().toString());
        step.put("details", details);
        steps.add(step);
    }

    public void addStep(String stepName, String status) {
        addStep(stepName, status, "");
    }

    public void addAttachment(String attachmentName, String filePath) {
        if (!steps.isEmpty()) {
            Map<String, Object> lastStep = steps.get(steps.size() - 1);
            if (!lastStep.containsKey("attachments")) {
                lastStep.put("attachments", new ArrayList<>());
            }
            List<Map<String, String>> attachments = (List<Map<String, String>>) lastStep.get("attachments");
            Map<String, String> attachment = new LinkedHashMap<>();
            attachment.put("name", attachmentName);
            attachment.put("path", filePath);
            attachments.add(attachment);
        }
    }

    public void generateReport() {
        try {
            this.endTime = System.currentTimeMillis();
            long duration = endTime - startTime;
            String status = steps.stream().anyMatch(s -> "failed".equals(s.get("status"))) ? "failed" : "passed";

            Map<String, Object> report = new LinkedHashMap<>();
            report.put("testName", testName);
            report.put("startTime", new Date(startTime));
            report.put("endTime", new Date(endTime));
            report.put("duration", duration);
            report.put("status", status);
            report.put("steps", steps);
            report.put("environment", Map.of(
                    "javaVersion", System.getProperty("java.version"),
                    "platform", System.getProperty("os.name")
            ));

            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            String json = gson.toJson(report);

            String filepath = REPORTS_DIR + testName + ".json";
            try (FileWriter writer = new FileWriter(filepath)) {
                writer.write(json);
            }

            logger.info("✓ JSON Rapor oluşturuldu: " + filepath);
        } catch (IOException e) {
            logger.error("✗ Rapor oluşturulurken hata: " + e.getMessage());
        }
    }
}
