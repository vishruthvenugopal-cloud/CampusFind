package com.lostfound.web;

import com.lostfound.claim.Claimable;
import com.lostfound.exception.InvalidClaimAnswerException;
import com.lostfound.exception.ItemAlreadyClaimedException;
import com.lostfound.item.CampusProperty;
import com.lostfound.item.CampusZone;
import com.lostfound.item.Item;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WebServer {

    private static final int PORT = 8080;
    private static final Path DATA_FILE = Paths.get("campusfind-data.txt");
    private static final Path WEB_ROOT = Paths.get("src", "main", "resources", "web");
    private static final List<Item> ITEMS = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        loadItems();

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/api/items", WebServer::handleItems);
        server.createContext("/api/stats", WebServer::handleStats);
        server.createContext("/api/items/lost", WebServer::handleReportLost);
        server.createContext("/api/items/found", WebServer::handleRegisterFound);
        server.createContext("/api/items/claim", WebServer::handleClaimItem);
        server.createContext("/", WebServer::handleStatic);

        server.setExecutor(null);
        System.out.println("==========================================");
        System.out.println("  CampusFind Web Server running on:");
        System.out.println("  http://localhost:" + PORT);
        System.out.println("==========================================");
        server.start();
    }

    private static synchronized void handleItems(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());
        String q = query.getOrDefault("q", "").trim().toLowerCase();
        String type = query.getOrDefault("type", "").trim().toUpperCase();
        String zone = query.getOrDefault("zone", "").trim().toUpperCase();

        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (int i = 0; i < ITEMS.size(); i++) {
            Item item = ITEMS.get(i);
            if (!q.isEmpty()) {
                String hay = (item.getItemName() + " " + item.getDescription() + " " + item.getTags() + " " + item.getLocation()).toLowerCase();
                if (!hay.contains(q)) continue;
            }
            if (!type.isEmpty() && !type.equals("ALL") && !item.getItemType().equalsIgnoreCase(type)) {
                continue;
            }
            if (!zone.isEmpty() && !zone.equals("ALL") && !item.getZone().name().equalsIgnoreCase(zone)) {
                continue;
            }
            if (!first) sb.append(",");
            first = false;
            sb.append(itemToJson(i, item));
        }
        sb.append("]");
        sendJson(exchange, 200, sb.toString());
    }

    private static synchronized void handleStats(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        int total = ITEMS.size();
        int lost = 0, found = 0, claimed = 0;
        for (Item item : ITEMS) {
            if ("LOST".equalsIgnoreCase(item.getItemType())) lost++;
            if ("FOUND".equalsIgnoreCase(item.getItemType())) found++;
            if (item.isClaimed()) claimed++;
        }
        String json = String.format(
                "{\"total\":%d,\"lost\":%d,\"found\":%d,\"claimed\":%d,\"unclaimed\":%d,\"campusCode\":\"%s\"}",
                total, lost, found, claimed, (found - claimed), CampusProperty.CAMPUS_CODE);
        sendJson(exchange, 200, json);
    }

    private static synchronized void handleReportLost(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Map<String, String> form = parseForm(readBody(exchange));
        String name = form.getOrDefault("itemName", "").trim();
        String desc = form.getOrDefault("description", "").trim();
        String loc = form.getOrDefault("location", "").trim();
        String student = form.getOrDefault("studentName", "").trim();
        String zoneStr = form.getOrDefault("zone", "MAIN_BLOCK").trim();
        String tags = form.getOrDefault("tags", name).trim();

        if (name.isEmpty() || desc.isEmpty() || loc.isEmpty() || student.isEmpty()) {
            sendJson(exchange, 400, "{\"error\":\"All required fields must be filled.\"}");
            return;
        }
        CampusZone zone;
        try {
            zone = CampusZone.parseZone(zoneStr);
        } catch (IllegalArgumentException e) {
            zone = CampusZone.MAIN_BLOCK;
        }
        Item item = new Item(name, desc, loc, student, "LOST", zone, "default", tags);
        ITEMS.add(item);
        saveItems();
        sendJson(exchange, 201, "{\"message\":\"Lost item reported successfully!\",\"id\":" + (ITEMS.size() - 1) + "}");
    }

    private static synchronized void handleRegisterFound(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Map<String, String> form = parseForm(readBody(exchange));
        String name = form.getOrDefault("itemName", "").trim();
        String desc = form.getOrDefault("description", "").trim();
        String loc = form.getOrDefault("location", "").trim();
        String student = form.getOrDefault("studentName", "").trim();
        String zoneStr = form.getOrDefault("zone", "MAIN_BLOCK").trim();
        String question = form.getOrDefault("verificationQuestion", "").trim();
        String answer = form.getOrDefault("verificationAnswer", "").trim();
        String tags = form.getOrDefault("tags", name).trim();

        if (name.isEmpty() || desc.isEmpty() || loc.isEmpty() || student.isEmpty() || question.isEmpty() || answer.isEmpty()) {
            sendJson(exchange, 400, "{\"error\":\"All required fields including verification question and answer must be filled.\"}");
            return;
        }
        CampusZone zone;
        try {
            zone = CampusZone.parseZone(zoneStr);
        } catch (IllegalArgumentException e) {
            zone = CampusZone.MAIN_BLOCK;
        }
        Item item = new Item(name, desc, loc, student, "FOUND", zone, answer, tags);
        item.setVerificationQuestion(question);
        ITEMS.add(item);
        saveItems();
        sendJson(exchange, 201, "{\"message\":\"Found item registered successfully!\",\"id\":" + (ITEMS.size() - 1) + "}");
    }

    private static synchronized void handleClaimItem(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendJson(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        Map<String, String> form = parseForm(readBody(exchange));
        String idStr = form.getOrDefault("id", "-1").trim();
        String claimant = form.getOrDefault("claimantName", "").trim();
        String answer = form.getOrDefault("answer", "").trim();

        int id;
        try {
            id = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            sendJson(exchange, 400, "{\"error\":\"Invalid item ID.\"}");
            return;
        }
        if (id < 0 || id >= ITEMS.size()) {
            sendJson(exchange, 404, "{\"error\":\"Item not found.\"}");
            return;
        }
        if (claimant.isEmpty()) {
            sendJson(exchange, 400, "{\"error\":\"Claimant name is required.\"}");
            return;
        }
        Item item = ITEMS.get(id);
        if (!"FOUND".equalsIgnoreCase(item.getItemType())) {
            sendJson(exchange, 400, "{\"error\":\"Only FOUND items can be claimed.\"}");
            return;
        }
        try {
            Claimable claimable = item;
            claimable.claimItem(claimant, answer);
            saveItems();
            String receipt = claimable.formatClaimReceipt(item.getItemName(), claimant);
            sendJson(exchange, 200, "{\"message\":\"" + escapeJson(receipt) + "\"}");
        } catch (InvalidClaimAnswerException | ItemAlreadyClaimedException e) {
            sendJson(exchange, 400, "{\"error\":\"" + escapeJson(e.getMessage()) + "\"}");
        }
    }

    private static void handleStatic(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";
        Path file = WEB_ROOT.resolve(path.substring(1)).normalize();
        if (!file.startsWith(WEB_ROOT) || !Files.exists(file) || Files.isDirectory(file)) {
            byte[] notFound = "404 Not Found".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(404, notFound.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(notFound);
            }
            return;
        }
        String contentType = "text/plain; charset=utf-8";
        if (path.endsWith(".html")) contentType = "text/html; charset=utf-8";
        else if (path.endsWith(".css")) contentType = "text/css; charset=utf-8";
        else if (path.endsWith(".js")) contentType = "application/javascript; charset=utf-8";

        byte[] bytes = Files.readAllBytes(file);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String itemToJson(int id, Item item) {
        return String.format(
                "{\"id\":%d,\"propertyId\":\"%s\",\"itemName\":\"%s\",\"description\":\"%s\",\"location\":\"%s\",\"studentName\":\"%s\",\"itemType\":\"%s\",\"zone\":\"%s\",\"claimed\":%s,\"tags\":\"%s\",\"verificationQuestion\":\"%s\"}",
                id,
                escapeJson(item.getPropertyId()),
                escapeJson(item.getItemName()),
                escapeJson(item.getDescription()),
                escapeJson(item.getLocation()),
                escapeJson(item.getStudentName()),
                escapeJson(item.getItemType()),
                escapeJson(item.getZone().name()),
                item.isClaimed(),
                escapeJson(item.getTags()),
                escapeJson(item.getVerificationQuestion())
        );
    }

    private static void saveItems() {
        List<String> lines = new ArrayList<>();
        for (Item item : ITEMS) {
            lines.add(String.join("|",
                    clean(item.getItemName()),
                    clean(item.getDescription()),
                    clean(item.getLocation()),
                    clean(item.getStudentName()),
                    clean(item.getItemType()),
                    item.getZone().name(),
                    clean(item.getVerificationAnswer()),
                    clean(item.getTags()),
                    String.valueOf(item.isClaimed()),
                    clean(item.getVerificationQuestion())
            ));
        }
        try {
            Files.write(DATA_FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Failed to save items: " + e.getMessage());
        }
    }

    private static void loadItems() {
        ITEMS.clear();
        if (!Files.exists(DATA_FILE)) return;
        try {
            List<String> lines = Files.readAllLines(DATA_FILE, StandardCharsets.UTF_8);
            for (String line : lines) {
                if (line.isBlank()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length >= 9) {
                    CampusZone zone = CampusZone.parseZone(parts[5]);
                    Item item = new Item(parts[0], parts[1], parts[2], parts[3], parts[4], zone, parts[6], parts[7]);
                    item.setClaimed(Boolean.parseBoolean(parts[8]));
                    if (parts.length >= 10) {
                        item.setVerificationQuestion(parts[9]);
                    }
                    ITEMS.add(item);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load items: " + e.getMessage());
        }
    }

    private static String clean(String s) {
        return s == null ? "" : s.replace("|", " ").replace("\n", " ").replace("\r", " ");
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "");
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static Map<String, String> parseQuery(String raw) {
        return parseForm(raw == null ? "" : raw);
    }

    private static Map<String, String> parseForm(String body) {
        Map<String, String> map = new HashMap<>();
        if (body == null || body.isEmpty()) return map;
        for (String pair : body.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                map.put(k, v);
            }
        }
        return map;
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
