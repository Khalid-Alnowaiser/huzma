package com.huzma.sndr.client;

import com.huzma.sndr.exception.SndrAuthenticationException;
import com.huzma.sndr.exception.SndrException;
import com.huzma.sndr.exception.SndrRateLimitException;
import com.huzma.sndr.exception.SndrServerException;
import com.huzma.sndr.exception.SndrValidationException;
import com.huzma.sndr.model.ApiKey;
import com.huzma.sndr.model.CreateApiKeyRequest;
import com.huzma.sndr.model.CreateDomainRequest;
import com.huzma.sndr.model.CreateTemplateRequest;
import com.huzma.sndr.model.CreateWebhookRequest;
import com.huzma.sndr.model.Domain;
import com.huzma.sndr.model.Email;
import com.huzma.sndr.model.EmailListRequest;
import com.huzma.sndr.model.EmailPage;
import com.huzma.sndr.model.SendEmailRequest;
import com.huzma.sndr.model.SendEmailResponse;
import com.huzma.sndr.model.Template;
import com.huzma.sndr.model.Webhook;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DefaultSndrClientTest {

    private MockWebServer server;
    private SndrClient client;

    @BeforeEach
    void setUp() throws Exception {
        server = new MockWebServer();
        server.start();
        client = SndrClient.builder()
                .apiKey("sndr_test_key")
                .baseUrl(server.url("/").toString())
                .timeout(Duration.ofSeconds(5))
                .build();
    }

    @AfterEach
    void tearDown() throws Exception {
        server.shutdown();
    }

    private void enqueueJson(int status, String body) {
        server.enqueue(new MockResponse()
                .setResponseCode(status)
                .addHeader("Content-Type", "application/json")
                .setBody(body));
    }

    @Test
    void sendEmail_success_parsesResponseAndSendsAuthAndPayload() throws Exception {
        enqueueJson(200, """
                {"id":"em_123","status":"queued"}""");

        SendEmailResponse response = client.sendEmail(SendEmailRequest.builder()
                .from("hello@example.com")
                .to("user@example.com")
                .subject("Welcome")
                .html("<h1>Hello</h1>")
                .build());

        assertThat(response.id()).isEqualTo("em_123");
        assertThat(response.status()).isEqualTo("queued");

        RecordedRequest request = server.takeRequest();
        assertThat(request.getMethod()).isEqualTo("POST");
        assertThat(request.getPath()).isEqualTo("/v1/send");
        assertThat(request.getHeader("Authorization")).isEqualTo("Bearer sndr_test_key");
        assertThat(request.getHeader("Content-Type")).contains("application/json");
        String sent = request.getBody().readUtf8();
        assertThat(sent).contains("\"from\":\"hello@example.com\"");
        assertThat(sent).contains("\"to\":[\"user@example.com\"]");
        // null optional fields must be omitted
        assertThat(sent).doesNotContain("reply_to");
        assertThat(sent).doesNotContain("\"cc\"");
    }

    @Test
    void sendEmail_withIdempotencyKey_setsHeader() throws Exception {
        enqueueJson(200, """
                {"id":"em_123"}""");

        client.sendEmail(SendEmailRequest.builder()
                .from("a@example.com").to("b@example.com").subject("Hi").text("hi").build(),
                "idem-abc-123");

        RecordedRequest request = server.takeRequest();
        assertThat(request.getHeader("Idempotency-Key")).isEqualTo("idem-abc-123");
    }

    @Test
    void unauthorized_mapsToAuthenticationException() {
        enqueueJson(401, """
                {"error":{"code":"unauthenticated","message":"Missing or invalid API key","request_id":"req_1"}}""");

        assertThatThrownBy(() -> client.sendEmail(validRequest()))
                .isInstanceOfSatisfying(SndrAuthenticationException.class, ex -> {
                    assertThat(ex.statusCode()).isEqualTo(401);
                    assertThat(ex.code()).isEqualTo("unauthenticated");
                    assertThat(ex.requestId()).isEqualTo("req_1");
                    assertThat(ex.getMessage()).isEqualTo("Missing or invalid API key");
                });
    }

    @Test
    void unprocessable_mapsToValidationException() {
        enqueueJson(422, """
                {"error":{"code":"invalid_recipient","message":"bad address","request_id":"req_2"}}""");

        assertThatThrownBy(() -> client.sendEmail(validRequest()))
                .isInstanceOfSatisfying(SndrValidationException.class, ex -> {
                    assertThat(ex.statusCode()).isEqualTo(422);
                    assertThat(ex.code()).isEqualTo("invalid_recipient");
                });
    }

    @Test
    void tooManyRequests_mapsToRateLimitExceptionWithRetryAfter() {
        server.enqueue(new MockResponse()
                .setResponseCode(429)
                .addHeader("Content-Type", "application/json")
                .addHeader("Retry-After", "30")
                .setBody("""
                        {"error":{"code":"rate_limited","message":"Slow down","request_id":"req_3"}}"""));

        assertThatThrownBy(() -> client.sendEmail(validRequest()))
                .isInstanceOfSatisfying(SndrRateLimitException.class, ex -> {
                    assertThat(ex.statusCode()).isEqualTo(429);
                    assertThat(ex.retryAfterSeconds()).isEqualTo(30L);
                });
    }

    @Test
    void serverError_mapsToServerException() {
        enqueueJson(500, """
                {"error":{"code":"server_error","message":"boom","request_id":"req_4"}}""");

        assertThatThrownBy(() -> client.sendEmail(validRequest()))
                .isInstanceOfSatisfying(SndrServerException.class, ex ->
                        assertThat(ex.statusCode()).isEqualTo(500));
    }

    @Test
    void timeout_mapsToSndrException() {
        SndrClient slowClient = SndrClient.builder()
                .apiKey("sndr_test_key")
                .baseUrl(server.url("/").toString())
                .timeout(Duration.ofMillis(200))
                .build();
        server.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"id\":\"em_1\"}")
                .setBodyDelay(2, TimeUnit.SECONDS));

        assertThatThrownBy(() -> slowClient.sendEmail(validRequest()))
                .isInstanceOf(SndrException.class)
                .hasMessageContaining("timed out");
    }

    @Test
    void listEmails_parsesPageAndSendsQueryParams() throws Exception {
        enqueueJson(200, """
                {"data":[{"id":"em_1","from":"a@b.com","to":["c@d.com"],"subject":"Hi","status":"delivered","created_at":"2026-05-24T09:00:00Z"}],"has_more":true,"next_cursor":"em_1"}""");

        EmailPage page = client.listEmails(EmailListRequest.builder().limit(25).cursor("em_0").build());

        assertThat(page.data()).hasSize(1);
        assertThat(page.data().get(0).id()).isEqualTo("em_1");
        assertThat(page.data().get(0).to()).containsExactly("c@d.com");
        assertThat(page.hasMore()).isTrue();
        assertThat(page.nextCursor()).isEqualTo("em_1");

        RecordedRequest request = server.takeRequest();
        assertThat(request.getPath()).isEqualTo("/v1/emails?limit=25&cursor=em_0");
        assertThat(request.getMethod()).isEqualTo("GET");
    }

    @Test
    void getEmail_parsesResponse() throws Exception {
        enqueueJson(200, """
                {"id":"em_42","from":"a@b.com","to":["c@d.com"],"subject":"Hi","status":"delivered","created_at":"2026-05-24T09:00:00Z"}""");

        Email email = client.getEmail("em_42");

        assertThat(email.id()).isEqualTo("em_42");
        assertThat(email.status()).isEqualTo("delivered");
        assertThat(email.createdAt()).isNotNull();

        RecordedRequest request = server.takeRequest();
        assertThat(request.getPath()).isEqualTo("/v1/emails/em_42");
    }

    @Test
    void createDomain_parsesDnsRecords() throws Exception {
        enqueueJson(200, """
                {"id":"dom_1","name":"example.com","status":"pending","dns_records":[{"type":"TXT","name":"_sndr","value":"v=sndr1","status":"pending"}],"created_at":"2026-05-24T09:00:00Z"}""");

        Domain domain = client.createDomain(CreateDomainRequest.of("example.com"));

        assertThat(domain.name()).isEqualTo("example.com");
        assertThat(domain.dnsRecords()).hasSize(1);
        assertThat(domain.dnsRecords().get(0).type()).isEqualTo("TXT");
        assertThat(server.takeRequest().getPath()).isEqualTo("/v1/domains");
    }

    @Test
    void createTemplate_parsesVersion() throws Exception {
        enqueueJson(200, """
                {"id":"tpl_1","name":"welcome","version":2,"subject":"Hi","html":"<h1>Hi</h1>","created_at":"2026-05-24T09:00:00Z"}""");

        Template template = client.createTemplate(CreateTemplateRequest.builder()
                .name("welcome").subject("Hi").html("<h1>Hi</h1>").build());

        assertThat(template.version()).isEqualTo(2);
        assertThat(server.takeRequest().getPath()).isEqualTo("/v1/templates");
    }

    @Test
    void createApiKey_returnsFullKeyOnce() throws Exception {
        enqueueJson(200, """
                {"id":"key_1","name":"ci","key":"sndr_test_secret","environment":"test","created_at":"2026-05-24T09:00:00Z"}""");

        ApiKey apiKey = client.createApiKey(CreateApiKeyRequest.of("ci", "test"));

        assertThat(apiKey.key()).isEqualTo("sndr_test_secret");
        assertThat(apiKey.environment()).isEqualTo("test");
        assertThat(server.takeRequest().getPath()).isEqualTo("/v1/api-keys");
    }

    @Test
    void createWebhook_parsesResponse() throws Exception {
        enqueueJson(200, """
                {"id":"wh_1","organization_id":"org_1","url":"https://app/y","events":["email.delivered"],"secret_prefix":"whsec__abc","active":true,"created_at":"2026-05-24T09:00:00Z"}""");

        Webhook webhook = client.createWebhook(CreateWebhookRequest.builder()
                .url("https://app/y").events("email.delivered").build());

        assertThat(webhook.id()).isEqualTo("wh_1");
        assertThat(webhook.organizationId()).isEqualTo("org_1");
        assertThat(webhook.secretPrefix()).isEqualTo("whsec__abc");
        assertThat(webhook.active()).isTrue();
        assertThat(webhook.events()).containsExactly("email.delivered");
        assertThat(server.takeRequest().getPath()).isEqualTo("/v1/webhooks");
    }

    private static SendEmailRequest validRequest() {
        return SendEmailRequest.builder()
                .from("a@example.com").to("b@example.com").subject("Hi").text("hi").build();
    }
}
