import java.awt.Desktop;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import com.sun.net.httpserver.HttpServer;

/** Local UI preview only. For Java EE deployment, use the generated WAR. */
public class PreviewServer {
    public static void main(String[] args) throws IOException {
        Path webRoot = Path.of(args.length > 0 ? args[0] : "web").toAbsolutePath().normalize();
        int port = 8088;
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", exchange -> {
            String uri = exchange.getRequestURI().getPath();
            if (uri.equals("/") || uri.equals("/index.jsp")) uri = "/index.html";
            Path file = webRoot.resolve(uri.substring(1)).normalize();
            if (!file.startsWith(webRoot) || uri.contains("WEB-INF") || !Files.isRegularFile(file)) {
                byte[] response = "Not found".getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(404, response.length);
                try (var output = exchange.getResponseBody()) { output.write(response); }
                return;
            }
            String name = file.getFileName().toString();
            String type = name.endsWith(".css") ? "text/css" :
                    name.endsWith(".js") ? "application/javascript" :
                    name.endsWith(".html") ? "text/html" :
                    name.endsWith(".jpg") || name.endsWith(".jpeg") ? "image/jpeg" :
                    name.endsWith(".png") ? "image/png" : "application/octet-stream";
            byte[] bytes = Files.readAllBytes(file);
            exchange.getResponseHeaders().set("Content-Type", type.startsWith("image/") ? type : type + "; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (var output = exchange.getResponseBody()) { output.write(bytes); }
        });
        server.start();
        URI url = URI.create("http://127.0.0.1:" + port + "/");
        System.out.println("TechZone UI demo: " + url);
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            try { Desktop.getDesktop().browse(url); } catch (Exception ignored) {}
        }
    }
}
