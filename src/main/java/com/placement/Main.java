package com.placement;

import com.sun.net.httpserver.*;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Main {
    public static void main(String[] args) throws Exception {
        Db.init();
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/api/", Main::api);
        server.createContext("/", Main::staticFile);
        server.start();
        System.out.println("Placement Tracker running at http://localhost:8080");
    }

    private static void api(HttpExchange x) throws IOException {
        String path = x.getRequestURI().getPath();
        try {
            Map<String, String> p = params(x);
            Object out = switch (path) {
                case "/api/students" -> Dao.query("SELECT * FROM students ORDER BY cgpa DESC");
                case "/api/companies" -> Dao.query("SELECT * FROM companies ORDER BY id");
                case "/api/applications" -> Dao.applications();
                case "/api/stats" -> Dao.stats();
                case "/api/apply" -> {
                    Dao.apply(Integer.parseInt(p.get("studentId")), Integer.parseInt(p.get("companyId")));
                    yield Map.of("ok", true);
                }
                case "/api/status" -> {
                    String st = p.get("status");
                    if (!List.of("APPLIED", "SHORTLISTED", "REJECTED", "SELECTED").contains(st))
                        throw new EligibilityException("Invalid status");
                    Dao.updateStatus(Integer.parseInt(p.get("id")), st);
                    yield Map.of("ok", true);
                }
                case "/api/ai/questions" -> Map.of("text",
                    AiService.interviewQuestions(p.getOrDefault("company", "Cognizant"),
                                                 p.getOrDefault("skill", "Java")));
                default -> throw new NoSuchElementException("No such endpoint");
            };
            send(x, 200, "application/json", Json.write(out));
        } catch (EligibilityException | NumberFormatException | NoSuchElementException e) {
            send(x, 400, "application/json", Json.write(Map.of("error", String.valueOf(e.getMessage()))));
        } catch (Exception e) {
            send(x, 500, "application/json", Json.write(Map.of("error", "Server error: " + e.getMessage())));
        }
    }

    private static void staticFile(HttpExchange x) throws IOException {
        String path = x.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";
        if (path.contains("..")) { send(x, 400, "text/plain", "Bad path"); return; }
        try (var in = Main.class.getResourceAsStream("/static" + path)) {
            if (in == null) { send(x, 404, "text/plain", "Not found"); return; }
            String type = path.endsWith(".css") ? "text/css" : path.endsWith(".js") ? "text/javascript" : "text/html";
            send(x, 200, type, new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static Map<String, String> params(HttpExchange x) throws IOException {
        String q = x.getRequestURI().getRawQuery();
        String body = new String(x.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String all = (q == null ? "" : q) + "&" + body;
        Map<String, String> map = new HashMap<>();
        for (String pair : all.split("&")) {
            int i = pair.indexOf('=');
            if (i > 0) map.put(URLDecoder.decode(pair.substring(0, i), StandardCharsets.UTF_8),
                               URLDecoder.decode(pair.substring(i + 1), StandardCharsets.UTF_8));
        }
        return map;
    }

    private static void send(HttpExchange x, int code, String type, String body) throws IOException {
        byte[] b = body.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        x.sendResponseHeaders(code, b.length);
        x.getResponseBody().write(b);
        x.close();
    }
}
