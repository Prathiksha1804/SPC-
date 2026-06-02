package examples.org.cloudbus.cloudsim.examples;

import org.cloudbus.cloudsim.core.CloudSim;
import java.util.*;

/**
 * Cloud Log Forensics Simulation using CloudSim
 */
class LogEntry {
    String time;
    String sourceIP;
    String activity;
    boolean status;

    LogEntry(String time, String sourceIP, String activity, boolean status) {
        this.time = time;
        this.sourceIP = sourceIP;
        this.activity = activity;
        this.status = status;
    }
}

public class LogForensicsSimulation {

    public static void main(String[] args) {

        int numUsers = 1;
        Calendar calendar = Calendar.getInstance();
        CloudSim.init(numUsers, calendar, false);

        System.out.println("=== Cloud Log Forensics Simulation Started ===");

        List<LogEntry> logs = generateLogData();

        List<LogEntry> suspicious = detectSuspiciousActivities(logs);
        List<LogEntry> anomalies = detectAnomalies(logs);

        printSuspiciousActivities(suspicious);
        printAnomalies(anomalies);

        CloudSim.stopSimulation();
        System.out.println("\n=== Simulation Completed ===");
    }

    // Generate sample log data
    private static List<LogEntry> generateLogData() {
        List<LogEntry> logList = new ArrayList<>();

        logList.add(new LogEntry("10:10", "192.168.1.2", "Login Success", true));
        logList.add(new LogEntry("10:12", "192.168.1.5", "Login Failed", false));
        logList.add(new LogEntry("10:15", "10.10.10.9", "Unauthorized Access", false));
        logList.add(new LogEntry("10:18", "192.168.1.2", "File Download", true));
        logList.add(new LogEntry("10:20", "172.16.0.4", "Multiple Login Failures", false));

        return logList;
    }

    // Detect suspicious activities
    private static List<LogEntry> detectSuspiciousActivities(List<LogEntry> logs) {
        List<LogEntry> suspicious = new ArrayList<>();

        for (LogEntry log : logs) {
            if (log.activity.contains("Unauthorized")
                    || log.activity.contains("Multiple")) {
                suspicious.add(log);
            }
        }
        return suspicious;
    }

    // Detect anomalies
    private static List<LogEntry> detectAnomalies(List<LogEntry> logs) {
        List<LogEntry> anomalies = new ArrayList<>();

        for (LogEntry log : logs) {
            if (!log.status) {
                anomalies.add(log);
            }
        }
        return anomalies;
    }

    // Print suspicious activities
    private static void printSuspiciousActivities(List<LogEntry> list) {
        System.out.println("\n--- Suspicious Activities ---");
        for (LogEntry log : list) {
            System.out.println(
                log.time + " | " + log.sourceIP + " | " + log.activity
            );
        }
    }

    // Print anomalies
    private static void printAnomalies(List<LogEntry> list) {
        System.out.println("\n--- Detected Anomalies ---");
        for (LogEntry log : list) {
            System.out.println(
                log.time + " | " + log.sourceIP + " | " + log.activity
            );
        }
    }
}