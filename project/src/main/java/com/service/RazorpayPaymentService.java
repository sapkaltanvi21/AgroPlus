package com.service;

import java.awt.Desktop;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.json.JSONObject;

/** Razorpay Standard Checkout for the desktop crop purchase flow. */
public final class RazorpayPaymentService {

    private static final String API_BASE = "https://api.razorpay.com/v1";
    // Replace both values with the Test Mode credentials from Razorpay Dashboard.
    private static final String KEY_ID = "rzp_test_UGyXfiteCkzUYE";
    private static final String KEY_SECRET = "wqBKSDd9udsu8esDTEoEGCuX";
    private static final Duration API_TIMEOUT = Duration.ofSeconds(30);
    private static final long CHECKOUT_TIMEOUT_MINUTES = 10;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    public PaymentResult pay(
            long amountPaise,
            String buyerName,
            String mobile,
            String description) throws Exception {
        validateConfiguration();
        if (amountPaise < 100) {
            throw new IllegalArgumentException("The crop price must be at least ₹1.00.");
        }

        String receipt = "KN" + UUID.randomUUID().toString().replace("-", "");
        String razorpayOrderId = createOrder(amountPaise, receipt);
        try (LocalCheckout checkout = new LocalCheckout(
                razorpayOrderId, amountPaise, buyerName, mobile, description)) {
            if (!Desktop.isDesktopSupported()
                    || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                throw new IllegalStateException(
                        "A default web browser is required to open Razorpay Checkout.");
            }
            Desktop.getDesktop().browse(checkout.checkoutUri());
            try {
                return checkout.result().get(
                        CHECKOUT_TIMEOUT_MINUTES, TimeUnit.MINUTES);
            } catch (TimeoutException exception) {
                throw new IllegalStateException(
                        "Razorpay Checkout timed out. No order was confirmed.", exception);
            } catch (ExecutionException exception) {
                Throwable cause = exception.getCause();
                throw new IllegalStateException(cause == null
                        ? "Razorpay payment was not completed."
                        : cause.getMessage(), cause);
            }
        }
    }

    private void validateConfiguration() {
        if (KEY_ID.contains("REPLACE_WITH") || KEY_SECRET.contains("REPLACE_WITH")
                || KEY_ID.isBlank() || KEY_SECRET.isBlank()) {
            throw new IllegalStateException(
                    "Add your Razorpay Test Key ID and Key Secret in RazorpayPaymentService.java.");
        }
    }

    private boolean isTestMode() {
        return KEY_ID.startsWith("rzp_test_");
    }

    private String createOrder(long amountPaise, String receipt) throws Exception {
        JSONObject payload = new JSONObject()
                .put("amount", amountPaise)
                .put("currency", "INR")
                .put("receipt", receipt);
        HttpResponse<String> response = sendApiRequest(
                "POST", API_BASE + "/orders", payload.toString());
        JSONObject body = new JSONObject(response.body());
        requireSuccess(response, body);
        String orderId = body.optString("id", "");
        if (orderId.isBlank()) {
            throw new IllegalStateException("Razorpay did not return an order ID.");
        }
        return orderId;
    }

    private JSONObject verifyAndCapture(
            JSONObject checkoutResponse,
            String expectedOrderId,
            long expectedAmountPaise) throws Exception {
        String paymentId = checkoutResponse.optString("razorpay_payment_id", "");
        String returnedOrderId = checkoutResponse.optString("razorpay_order_id", "");
        String signature = checkoutResponse.optString("razorpay_signature", "");
        if (paymentId.isBlank() || !expectedOrderId.equals(returnedOrderId)
                || signature.isBlank()) {
            throw new IllegalStateException("Razorpay returned incomplete payment details.");
        }
        if (!verifySignature(expectedOrderId, paymentId, signature)) {
            throw new IllegalStateException("Razorpay payment signature verification failed.");
        }

        JSONObject payment = fetchPayment(paymentId);
        validatePayment(payment, expectedOrderId, expectedAmountPaise);
        if ("authorized".equalsIgnoreCase(payment.optString("status"))) {
            try {
                HttpResponse<String> captureResponse = sendApiRequest(
                        "POST",
                        API_BASE + "/payments/" + pathSegment(paymentId) + "/capture",
                        new JSONObject()
                                .put("amount", expectedAmountPaise)
                                .put("currency", "INR")
                                .toString());
                JSONObject captureBody = new JSONObject(captureResponse.body());
                requireSuccess(captureResponse, captureBody);
            } catch (IllegalStateException captureError) {
                // Auto-capture may complete between the fetch and capture requests.
                payment = fetchPayment(paymentId);
                validatePayment(payment, expectedOrderId, expectedAmountPaise);
                if (!"captured".equalsIgnoreCase(payment.optString("status"))) {
                    throw captureError;
                }
            }
            payment = fetchPayment(paymentId);
            validatePayment(payment, expectedOrderId, expectedAmountPaise);
        }
        if (!"captured".equalsIgnoreCase(payment.optString("status"))) {
            throw new IllegalStateException(
                    "Payment is not captured yet. The order will stay unconfirmed.");
        }
        return payment;
    }

    private JSONObject fetchPayment(String paymentId) throws Exception {
        HttpResponse<String> response = sendApiRequest(
                "GET", API_BASE + "/payments/" + pathSegment(paymentId), null);
        JSONObject body = new JSONObject(response.body());
        requireSuccess(response, body);
        return body;
    }

    private void validatePayment(
            JSONObject payment,
            String expectedOrderId,
            long expectedAmountPaise) {
        if (!expectedOrderId.equals(payment.optString("order_id"))
                || payment.optLong("amount", -1) != expectedAmountPaise
                || !"INR".equalsIgnoreCase(payment.optString("currency"))
                || (!isTestMode()
                    && !"upi".equalsIgnoreCase(payment.optString("method")))) {
            throw new IllegalStateException(
                    "Razorpay payment details did not match this crop order.");
        }
    }

    private boolean verifySignature(String orderId, String paymentId, String signature)
            throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(
                KEY_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] digest = mac.doFinal(
                (orderId + "|" + paymentId).getBytes(StandardCharsets.UTF_8));
        byte[] supplied = signature.toLowerCase().getBytes(StandardCharsets.US_ASCII);
        byte[] expected = HexFormat.of().formatHex(digest).getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(expected, supplied);
    }

    private HttpResponse<String> sendApiRequest(String method, String url, String body)
            throws Exception {
        String credentials = Base64.getEncoder().encodeToString(
                (KEY_ID + ":" + KEY_SECRET).getBytes(StandardCharsets.UTF_8));
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url))
                .timeout(API_TIMEOUT)
                .header("Authorization", "Basic " + credentials)
                .header("Content-Type", "application/json");
        if ("GET".equals(method)) {
            request.GET();
        } else {
            request.method(method, HttpRequest.BodyPublishers.ofString(
                    body == null ? "{}" : body));
        }
        return httpClient.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private void requireSuccess(HttpResponse<String> response, JSONObject body) {
        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return;
        }
        JSONObject error = body.optJSONObject("error");
        String description = error == null ? "" : error.optString("description", "");
        throw new IllegalStateException(description.isBlank()
                ? "Razorpay request failed (HTTP " + response.statusCode() + ")."
                : "Razorpay: " + description);
    }

    private String pathSegment(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private String jsString(String value) {
        return JSONObject.quote(value == null ? "" : value)
                .replace("<", "\\u003c")
                .replace(">", "\\u003e")
                .replace("&", "\\u0026");
    }

    public record PaymentResult(
            String orderId, String paymentId, long amountPaise, String method) { }

    private final class LocalCheckout implements AutoCloseable {
        private final String orderId;
        private final long amountPaise;
        private final String buyerName;
        private final String mobile;
        private final String description;
        private final CompletableFuture<PaymentResult> result = new CompletableFuture<>();
        private final HttpServer server;
        private final ExecutorService executor;

        private LocalCheckout(String orderId, long amountPaise,
                String buyerName, String mobile, String description) throws IOException {
            this.orderId = orderId;
            this.amountPaise = amountPaise;
            this.buyerName = buyerName;
            this.mobile = mobile;
            this.description = description;
            server = HttpServer.create(
                    new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 0);
            executor = Executors.newCachedThreadPool(task -> {
                Thread thread = new Thread(task, "razorpay-local-checkout");
                thread.setDaemon(true);
                return thread;
            });
            server.setExecutor(executor);
            server.createContext("/checkout", this::serveCheckout);
            server.createContext("/verify", this::verifyCheckout);
            server.createContext("/cancel", this::cancelCheckout);
            server.start();
        }

        private URI checkoutUri() {
            return URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/checkout");
        }

        private CompletableFuture<PaymentResult> result() {
            return result;
        }

        private void serveCheckout(HttpExchange exchange) throws IOException {
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                respond(exchange, 405, "Method not allowed.", "text/plain; charset=utf-8");
                return;
            }
            String page = "<!doctype html><html><head><meta charset=\"utf-8\">"
                    + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
                    + "<title>KrushiNext Razorpay Checkout</title></head><body>"
                    + "<h2>Opening secure Razorpay checkout…</h2>"
                    + "<p id=\"status\">Keep this page open until payment is complete.</p>"
                    + "<script src=\"https://checkout.razorpay.com/v1/checkout.js\"></script>"
                    + "<script>const statusEl=document.getElementById('status');"
                    + "const options={key:" + jsString(KEY_ID)
                    + ",amount:" + amountPaise
                    + ",currency:'INR',name:'KrushiNext',description:" + jsString(description)
                    + ",order_id:" + jsString(orderId)
                    + ",prefill:{name:" + jsString(buyerName)
                    + ",contact:" + jsString(mobile) + "}"
                    + (isTestMode() ? ""
                        : ",config:{display:{blocks:{upi:{name:'Pay via UPI',instruments:[{method:'upi'}]}},"
                        + "sequence:['block.upi'],preferences:{show_default_blocks:false}}}")
                    + ",handler:function(payment){statusEl.textContent='Verifying payment…';"
                    + "fetch('/verify',{method:'POST',headers:{'Content-Type':'application/json'},"
                    + "body:JSON.stringify(payment)}).then(async r=>{const d=await r.json();"
                    + "statusEl.textContent=r.ok?d.message:(d.message||'Payment verification failed.');"
                    + "}).catch(()=>statusEl.textContent='Could not verify payment. Keep this page open and contact support.');}"
                    + ",modal:{ondismiss:function(){fetch('/cancel',{method:'POST'}).catch(()=>{});"
                    + "statusEl.textContent='Checkout closed. No order was confirmed.';}}};"
                    + "const checkout=new Razorpay(options);"
                    + "checkout.on('payment.failed',function(event){statusEl.textContent="
                    + "event.error.description||'Payment failed. You can retry.';});"
                    + "checkout.open();</script></body></html>";
            respond(exchange, 200, page, "text/html; charset=utf-8");
        }

        private void verifyCheckout(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                respond(exchange, 405, "Method not allowed.", "text/plain; charset=utf-8");
                return;
            }
            try {
                String body = new String(exchange.getRequestBody().readAllBytes(),
                        StandardCharsets.UTF_8);
                JSONObject paymentResponse = new JSONObject(body);
                JSONObject payment = verifyAndCapture(
                        paymentResponse, orderId, amountPaise);
                String paymentId = payment.getString("id");
                result.complete(new PaymentResult(
                        orderId, paymentId, amountPaise, payment.optString("method", "upi")));
                respond(exchange, 200, new JSONObject()
                        .put("message", "Payment verified. Return to KrushiNext to continue.")
                        .toString(), "application/json; charset=utf-8");
            } catch (Exception error) {
                String message = error.getMessage() == null
                        ? "Payment verification failed." : error.getMessage();
                respond(exchange, 400, new JSONObject().put("message", message).toString(),
                        "application/json; charset=utf-8");
            }
        }

        private void cancelCheckout(HttpExchange exchange) throws IOException {
            result.completeExceptionally(
                    new IllegalStateException("Razorpay Checkout was closed. No order was confirmed."));
            respond(exchange, 200, "Checkout closed.", "text/plain; charset=utf-8");
        }

        private void respond(HttpExchange exchange, int status, String body, String contentType)
                throws IOException {
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            exchange.sendResponseHeaders(status, bytes.length);
            try (var output = exchange.getResponseBody()) {
                output.write(bytes);
            }
        }

        @Override
        public void close() {
            server.stop(0);
            executor.shutdownNow();
        }
    }
}
