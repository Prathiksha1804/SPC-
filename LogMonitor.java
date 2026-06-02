package org.cloudbus.cloudsim.examples;

import java.util.*;   // ✅ IMPORTANT FIX

// Incident class
class Incident {
    int id;
    String message;
    String severity;
    String status;

    Incident(int id, String message, String severity) {
        this.id = id;
        this.message = message;
        this.severity = severity;
        this.status = "OPEN";
    }

    void closeIncident() {
        this.status = "CLOSED";
    }

    void display() {
        System.out.println("ID: " + id);
        System.out.println("Message: " + message);
        System.out.println("Severity: " + severity);
        System.out.println("Status: " + status);
        System.out.println("----------------------");
    }
}

// LogMonitor class
public class LogMonitor {
    List<Incident> incidents = new ArrayList<>();
    int incidentCounter = 1;

    // Analyze logs
    void analyzeLog(String log) {
        if (log.contains("ERROR")) {
            createIncident(log, "HIGH");
        } else if (log.contains("WARNING")) {
            createIncident(log, "MEDIUM");
        }
    }

    // Create incident
    void createIncident(String message, String severity) {
        Incident incident = new Incident(incidentCounter++, message, severity);
        incidents.add(incident);
        System.out.println("Incident Created: " + message);
    }

    // Show all incidents
    void showIncidents() {
        if (incidents.isEmpty()) {
            System.out.println("No incidents found.");
            return;
        }

        for (Incident i : incidents) {
            i.display();
        }
    }

    // Close incident by ID
    void closeIncident(int id) {
        for (Incident i : incidents) {
            if (i.id == id) {
                i.closeIncident();
                System.out.println("Incident " + id + " closed.");
                return;
            }
        }
        System.out.println("Incident not found.");
    }

    // Main method
    public static void main(String[] args) {
        LogMonitor monitor = new LogMonitor();

        String[] logs = {
            "INFO: System started",
            "WARNING: Memory usage high",
            "ERROR: Database connection failed",
            "INFO: User logged in",
            "ERROR: Disk failure detected"
        };

        for (String log : logs) {
            monitor.analyzeLog(log);
        }

        System.out.println("\n--- All Incidents ---");
        monitor.showIncidents();

        monitor.closeIncident(1);

        System.out.println("\n--- After Closing Incident ---");
        monitor.showIncidents();
    }
}