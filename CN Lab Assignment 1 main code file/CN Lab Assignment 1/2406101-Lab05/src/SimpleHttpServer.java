import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SimpleHttpServer {

    // Server configuration
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 8081;
    private static final String DOCUMENT_ROOT = "./www";

    // Methods supported by this server
    private static final String ALLOWED_METHODS = "GET, HEAD, POST, OPTIONS";

    // In-memory session storage
    private static final Map<String, Integer> sessions =
            new ConcurrentHashMap<>();

    public static void main(String[] args) {

        System.out.println("Starting HTTP Server...");

        try (ServerSocket serverSocket = new ServerSocket()) {

            // Bind server to 127.0.0.1:8080
            serverSocket.bind(
                    new InetSocketAddress(HOST, PORT)
            );

            System.out.println("Server running at:");
            System.out.println("http://localhost:" + PORT + "/");
            System.out.println("Document root: " +
                    Paths.get(DOCUMENT_ROOT).toAbsolutePath());

            while (true) {

                // Wait for a browser/client connection
                Socket clientSocket = serverSocket.accept();

                System.out.println(
                        "\nClient connected: " +
                        clientSocket.getInetAddress()
                );

                // Handle client
                handleClient(clientSocket);
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    // Handles one HTTP request
    private static void handleClient(Socket socket) {

        try (Socket client = socket) {

            InputStream input = client.getInputStream();
            OutputStream output = client.getOutputStream();

            // Read the HTTP request
            byte[] requestBytes = readHttpRequest(input);

            if (requestBytes == null || requestBytes.length == 0) {
                sendError(output, 400, "Bad Request");
                return;
            }

            String request = new String(
                    requestBytes,
                    StandardCharsets.ISO_8859_1
            );

            System.out.println("\n----- RAW REQUEST -----");
            System.out.println(request);

            // Separate headers and body
            int headerEnd = request.indexOf("\r\n\r\n");

            if (headerEnd == -1) {
                sendError(output, 400, "Bad Request");
                return;
            }

            String headerPart = request.substring(0, headerEnd);

            byte[] body = Arrays.copyOfRange(
                    requestBytes,
                    headerEnd + 4,
                    requestBytes.length
            );

            // First line:
            // GET /index.html HTTP/1.1
            String[] headerLines = headerPart.split("\r\n");

            if (headerLines.length == 0) {
                sendError(output, 400, "Bad Request");
                return;
            }

            String requestLine = headerLines[0];

            String[] requestLineParts = requestLine.split(" ");

            if (requestLineParts.length != 3) {
                sendError(output, 400, "Bad Request");
                return;
            }

            String method = requestLineParts[0];
            String path = requestLineParts[1];
            String httpVersion = requestLineParts[2];

            // We only support HTTP/1.1
            if (!httpVersion.equals("HTTP/1.1")) {
                sendError(output, 400, "Bad Request");
                return;
            }

            // Store HTTP headers in a map
            Map<String, String> headers = new HashMap<>();

            for (int i = 1; i < headerLines.length; i++) {

                String line = headerLines[i];

                int colon = line.indexOf(':');

                if (colon == -1) {
                    continue;
                }

                String name = line.substring(0, colon)
                        .trim()
                        .toLowerCase();

                String value = line.substring(colon + 1)
                        .trim();

                headers.put(name, value);
            }

            // Validate Content-Length for POST
            if (method.equals("POST")) {

                String contentLengthHeader =
                        headers.get("content-length");

                if (contentLengthHeader == null) {
                    sendError(output, 400, "Bad Request");
                    return;
                }

                try {

                    int contentLength =
                            Integer.parseInt(contentLengthHeader);

                    if (contentLength < 0 ||
                            contentLength != body.length) {

                        sendError(output, 400, "Bad Request");
                        return;
                    }

                } catch (NumberFormatException e) {

                    sendError(output, 400, "Bad Request");
                    return;
                }
            }

            // Handle OPTIONS
            if (method.equals("OPTIONS")) {

                sendOptionsResponse(output);
                return;
            }

            // Reject unsupported methods
            if (!method.equals("GET") &&
                    !method.equals("HEAD") &&
                    !method.equals("POST")) {

                sendMethodNotAllowed(output);
                return;
            }

            // Session handling
            String sessionId = getSessionId(headers);

            boolean newSession = false;

            if (sessionId == null ||
                    !sessions.containsKey(sessionId)) {

                sessionId = UUID.randomUUID().toString();

                sessions.put(sessionId, 0);

                newSession = true;

                System.out.println(
                        "New session created: " + sessionId
                );
            }

            // POST processing
            if (method.equals("POST")) {

                String contentType =
                        headers.get("content-type");

                if (contentType == null ||
                        !contentType
                                .toLowerCase()
                                .startsWith(
                                        "application/x-www-form-urlencoded"
                                )) {

                    sendError(output, 400, "Bad Request");
                    return;
                }

                String formData = new String(
                        body,
                        StandardCharsets.UTF_8
                );

                Map<String, String> form =
                        parseFormData(formData);

                System.out.println("POST form data:");

                for (Map.Entry<String, String> entry :
                        form.entrySet()) {

                    System.out.println(
                            entry.getKey() + " = " +
                                    entry.getValue()
                    );
                }

                // Increase visit counter
                int count = sessions.get(sessionId);
                sessions.put(sessionId, count + 1);

                // Return index.html after POST
                Path file = resolveFile("/index.html");

                sendFileResponse(
                        output,
                        file,
                        method,
                        sessionId,
                        newSession
                );

                return;
            }

            // GET and HEAD
            Path file = resolveFile(path);

            if (file == null) {

                sendError(output, 403, "Forbidden");
                return;
            }

            if (!Files.exists(file)) {

                sendError(output, 404, "Not Found");
                return;
            }

            if (!Files.isRegularFile(file)) {

                sendError(output, 404, "Not Found");
                return;
            }

            // Increment visit counter only for GET /
            if (method.equals("GET") &&
                    (path.equals("/") ||
                            path.equals("/index.html"))) {

                int count = sessions.get(sessionId);

                sessions.put(sessionId, count + 1);
            }

            sendFileResponse(
                    output,
                    file,
                    method,
                    sessionId,
                    newSession
            );

        } catch (IOException e) {

            System.out.println(
                    "Client error: " + e.getMessage()
            );
        }
    }

    // Reads HTTP request headers and body
    private static byte[] readHttpRequest(InputStream input)
            throws IOException {

        ByteArrayOutputStream buffer =
                new ByteArrayOutputStream();

        byte[] temp = new byte[4096];

        int headerEnd = -1;

        while (headerEnd == -1) {

            int count = input.read(temp);

            if (count == -1) {
                break;
            }

            buffer.write(temp, 0, count);

            byte[] current = buffer.toByteArray();

            headerEnd = findHeaderEnd(current);

            // Prevent excessively large headers
            if (current.length > 1024 * 1024) {
                return null;
            }
        }

        if (headerEnd == -1) {
            return null;
        }

        byte[] current = buffer.toByteArray();

        // Convert only headers to text
        String headers = new String(
                current,
                0,
                headerEnd,
                StandardCharsets.ISO_8859_1
        );

        int contentLength = 0;

        String[] lines = headers.split("\r\n");

        for (String line : lines) {

            if (line.toLowerCase()
                    .startsWith("content-length:")) {

                try {

                    contentLength = Integer.parseInt(
                            line.substring(
                                    line.indexOf(':') + 1
                            ).trim()
                    );

                } catch (NumberFormatException e) {

                    return null;
                }
            }
        }

        int bodyAlreadyRead =
                current.length - headerEnd - 4;

        while (bodyAlreadyRead < contentLength) {

            int count = input.read(temp);

            if (count == -1) {
                break;
            }

            buffer.write(temp, 0, count);

            bodyAlreadyRead += count;
        }

        return buffer.toByteArray();
    }

    // Finds \r\n\r\n
    private static int findHeaderEnd(byte[] data) {

        for (int i = 0; i <= data.length - 4; i++) {

            if (data[i] == '\r' &&
                    data[i + 1] == '\n' &&
                    data[i + 2] == '\r' &&
                    data[i + 3] == '\n') {

                return i;
            }
        }

        return -1;
    }

    // Safely maps URL path to document root
    private static Path resolveFile(String requestPath) {

        try {

            // Remove query string
            int questionMark =
                    requestPath.indexOf('?');

            if (questionMark != -1) {
                requestPath =
                        requestPath.substring(0, questionMark);
            }

            // URL decoding
            String decodedPath =
                    URLDecoder.decode(
                            requestPath,
                            StandardCharsets.UTF_8
                    );

            // Reject traversal
            if (decodedPath.contains("..")) {
                return null;
            }

            // Root path becomes index.html
            if (decodedPath.equals("/")) {
                decodedPath = "/index.html";
            }

            // Remove leading slash
            if (decodedPath.startsWith("/")) {
                decodedPath =
                        decodedPath.substring(1);
            }

            Path root =
                    Paths.get(DOCUMENT_ROOT)
                            .toAbsolutePath()
                            .normalize();

            Path file =
                    root.resolve(decodedPath)
                            .normalize();

            // Final security check
            if (!file.startsWith(root)) {
                return null;
            }

            return file;

        } catch (Exception e) {

            return null;
        }
    }

    // Sends a file to the browser
    private static void sendFileResponse(
            OutputStream output,
            Path file,
            String method,
            String sessionId,
            boolean newSession)
            throws IOException {

        byte[] data = Files.readAllBytes(file);

        String contentType =
                getContentType(file);

        StringBuilder response =
                new StringBuilder();

        response.append(
                "HTTP/1.1 200 OK\r\n"
        );

        response.append(
                "Content-Type: "
                        + contentType
                        + "\r\n"
        );

        response.append(
                "Content-Length: "
                        + data.length
                        + "\r\n"
        );

        response.append(
                "Connection: close\r\n"
        );

        if (newSession) {

            response.append(
                    "Set-Cookie: sid="
                            + sessionId
                            + "; Path=/; HttpOnly\r\n"
            );
        }

        response.append("\r\n");

        output.write(
                response.toString()
                        .getBytes(StandardCharsets.ISO_8859_1)
        );

        // HEAD must have exactly the same headers
        // but no response body.
        if (!method.equals("HEAD")) {

            output.write(data);
        }

        output.flush();

        System.out.println(
                "\n----- RAW RESPONSE -----"
        );

        System.out.println(response);
    }

    // Determines MIME type
    private static String getContentType(Path file) {

        String name =
                file.getFileName()
                        .toString()
                        .toLowerCase();

        if (name.endsWith(".html") ||
                name.endsWith(".htm")) {

            return "text/html; charset=UTF-8";
        }

        if (name.endsWith(".css")) {

            return "text/css; charset=UTF-8";
        }

        if (name.endsWith(".js")) {

            return "application/javascript";
        }

        if (name.endsWith(".png")) {

            return "image/png";
        }

        if (name.endsWith(".jpg") ||
                name.endsWith(".jpeg")) {

            return "image/jpeg";
        }

        if (name.endsWith(".gif")) {

            return "image/gif";
        }

        if (name.endsWith(".txt")) {

            return "text/plain; charset=UTF-8";
        }

        return "application/octet-stream";
    }

    // Reads the Cookie header
    private static String getSessionId(
            Map<String, String> headers) {

        String cookie =
                headers.get("cookie");

        if (cookie == null) {
            return null;
        }

        String[] cookies =
                cookie.split(";");

        for (String item : cookies) {

            String[] pair =
                    item.trim().split("=", 2);

            if (pair.length == 2 &&
                    pair[0].equals("sid")) {

                String sid = pair[1];

                if (sessions.containsKey(sid)) {
                    return sid;
                }
            }
        }

        return null;
    }

    // Parses application/x-www-form-urlencoded data
    private static Map<String, String> parseFormData(
            String data) {

        Map<String, String> result =
                new HashMap<>();

        if (data.isEmpty()) {
            return result;
        }

        String[] pairs = data.split("&");

        for (String pair : pairs) {

            String[] parts =
                    pair.split("=", 2);

            try {

                String key =
                        URLDecoder.decode(
                                parts[0],
                                StandardCharsets.UTF_8
                        );

                String value = "";

                if (parts.length == 2) {

                    value =
                            URLDecoder.decode(
                                    parts[1],
                                    StandardCharsets.UTF_8
                            );
                }

                result.put(key, value);

            } catch (Exception e) {

                // Ignore malformed form field
            }
        }

        return result;
    }

    // OPTIONS response
    private static void sendOptionsResponse(
            OutputStream output)
            throws IOException {

        String response =
                "HTTP/1.1 200 OK\r\n" +
                "Allow: " + ALLOWED_METHODS + "\r\n" +
                "Content-Length: 0\r\n" +
                "Connection: close\r\n" +
                "\r\n";

        output.write(
                response.getBytes(
                        StandardCharsets.ISO_8859_1
                )
        );

        output.flush();

        System.out.println(
                "\n----- OPTIONS RESPONSE -----"
        );

        System.out.println(response);
    }

    // 405 Method Not Allowed
    private static void sendMethodNotAllowed(
            OutputStream output)
            throws IOException {

        String body =
                "<html><body>" +
                "<h1>405 Method Not Allowed</h1>" +
                "<p>Allowed methods: " +
                ALLOWED_METHODS +
                "</p>" +
                "</body></html>";

        String response =
                "HTTP/1.1 405 Method Not Allowed\r\n" +
                "Allow: " + ALLOWED_METHODS + "\r\n" +
                "Content-Type: text/html; charset=UTF-8\r\n" +
                "Content-Length: " +
                body.getBytes(StandardCharsets.UTF_8).length +
                "\r\n" +
                "Connection: close\r\n" +
                "\r\n" +
                body;

        output.write(
                response.getBytes(
                        StandardCharsets.UTF_8
                )
        );

        output.flush();
    }

    // Sends error responses
    private static void sendError(
            OutputStream output,
            int statusCode,
            String statusMessage)
            throws IOException {

        String body =
                "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<title>" + statusCode +
                "</title>" +
                "</head>" +
                "<body>" +
                "<h1>" + statusCode +
                " " + statusMessage +
                "</h1>" +
                "</body>" +
                "</html>";

        byte[] bodyBytes =
                body.getBytes(StandardCharsets.UTF_8);

        String response =
                "HTTP/1.1 " +
                statusCode +
                " " +
                statusMessage +
                "\r\n" +
                "Content-Type: text/html; charset=UTF-8\r\n" +
                "Content-Length: " +
                bodyBytes.length +
                "\r\n" +
                "Connection: close\r\n" +
                "\r\n";

        output.write(
                response.getBytes(
                        StandardCharsets.ISO_8859_1
                )
        );

        output.write(bodyBytes);

        output.flush();

        System.out.println(
                "\n----- ERROR RESPONSE -----"
        );

        System.out.println(response);
    }
}

//Conclusion

//In this program, I learned how to build a basic HTTP server from scratch using Java and TCP sockets. I understood how HTTP requests such as GET, HEAD, POST, and OPTIONS are processed and how files are served to a client. I also learned about session management using cookies, form-data processing, MIME types, and HTTP error responses. The program also demonstrates basic security by preventing path traversal and restricting the server to localhost. Overall, this exercise helped me understand the working of an HTTP server and web communication at a lower level.