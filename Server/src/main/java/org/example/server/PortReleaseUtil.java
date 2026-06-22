package org.example.server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;

public final class PortReleaseUtil {

    private static final Logger LOG = LoggerFactory.getLogger(PortReleaseUtil.class);

    private PortReleaseUtil() {
    }

    public static void releasePorts(int... ports) {
        for (int port : ports) {
            releasePort(port);
        }
        try {
            Thread.sleep(400);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void releasePort(int port) {
        Set<Long> pids = findListeningPids(port);
        long currentPid = ProcessHandle.current().pid();
        for (long pid : pids) {
            if (pid == currentPid) {
                continue;
            }
            killPid(pid, port);
        }
    }

    private static Set<Long> findListeningPids(int port) {
        Set<Long> pids = new HashSet<>();
        String portMarker = ":" + port;
        try {
            Process process = new ProcessBuilder("netstat", "-ano").start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!line.contains("LISTENING")) {
                        continue;
                    }
                    String[] parts = line.trim().split("\\s+");
                    if (parts.length < 5) {
                        continue;
                    }
                    String localAddress = parts[1];
                    if (!localAddress.endsWith(portMarker)) {
                        continue;
                    }
                    try {
                        pids.add(Long.parseLong(parts[parts.length - 1]));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            process.waitFor();
        } catch (Exception e) {
            LOG.warn("Nu pot verifica portul {}: {}", port, e.getMessage());
        }
        return pids;
    }

    private static void killPid(long pid, int port) {
        try {
            Process process = new ProcessBuilder("taskkill", "/F", "/PID", String.valueOf(pid)).start();
            int code = process.waitFor();
            if (code == 0) {
                LOG.info("Port {} eliberat (proces vechi oprit, PID {})", port, pid);
            }
        } catch (Exception e) {
            LOG.warn("Nu pot opri PID {} de pe portul {}: {}", pid, port, e.getMessage());
        }
    }
}
