package com.bfhl.qualifier;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class QualifierService {
    private static final Logger log = LoggerFactory.getLogger(QualifierService.class);

    private final WebClient webClient;
    private final StudentProperties props;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public QualifierService(WebClient webClient, StudentProperties props) {
        this.webClient = webClient;
        this.props = props;
    }

    public void execute() throws IOException {
        validateProps();

        log.info("Step 1/4: Generating webhook for {} ({}) ...", props.getName(), props.getRegNo());
        GenerateWebhookResponse genResp = generateWebhook();
        log.info("Received accessToken and webhook URL.");
        log.debug("webhook: {}", genResp.webhook());

        String questionLink = QuestionLinkResolver.resolve(props.getRegNo());
        log.info("Step 2/4: Your assigned question link based on regNo '{}': {}", props.getRegNo(), questionLink);
        log.info("Open the link above, solve the SQL, and place the final SQL into application.yml (student.final-query).");

        String finalQuery = props.getFinalQuery();
        if (finalQuery == null || finalQuery.isBlank()) {
            log.warn("No final SQL found in configuration (student.final-query). Skipping submission.");
            persistSubmission(genResp, questionLink, null, 0, "SKIPPED_NO_SQL");
            return;
        }

        log.info("Step 3/4: Submitting final SQL to the assessment endpoint...");
        SubmissionResult submit = submitFinalQuery(genResp.accessToken(), finalQuery);

        log.info("Step 4/4: Persisting a local copy of the submission result (submission.json).");
        persistSubmission(genResp, questionLink, finalQuery, submit.statusCode(), submit.bodySnippet());
        log.info("Done.");
    }

    private void validateProps() {
        if (isBlank(props.getName()) || isBlank(props.getRegNo()) || isBlank(props.getEmail())) {
            throw new IllegalArgumentException("student.name, student.reg-no, and student.email must be set in application.yml");
        }
    }

    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }

    private GenerateWebhookResponse generateWebhook() {
        GenerateWebhookRequest req = new GenerateWebhookRequest(props.getName(), props.getRegNo(), props.getEmail());

        return webClient.post()
                .uri("/hiring/generateWebhook/JAVA")
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(req))
                .retrieve()
                .bodyToMono(GenerateWebhookResponse.class)
                .block();
    }

    private SubmissionResult submitFinalQuery(String accessToken, String finalSql) {
        // Per problem statement, send the token in Authorization header (raw). If your token already
        // includes 'Bearer ', we keep it as-is.
        String authHeader = accessToken != null && accessToken.startsWith("Bearer ") ? accessToken : accessToken;

        FinalQueryRequest payload = new FinalQueryRequest(finalSql);

        String responseBody = webClient.post()
                .uri("/hiring/testWebhook/JAVA")
                .header("Authorization", authHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .body(BodyInserters.fromValue(payload))
                .exchangeToMono(clientResponse ->
                        clientResponse.bodyToMono(String.class)
                                .defaultIfEmpty("")
                                .map(body -> body)
                                .zipWith(Mono.just(clientResponse.rawStatusCode()))
                )
                .map(tuple -> tuple.getT2() + "::" + tuple.getT1())
                .block();

        int status = 0;
        String body = "";
        if (responseBody != null) {
            int idx = responseBody.indexOf("::");
            if (idx > 0) {
                status = Integer.parseInt(responseBody.substring(0, idx));
                body = responseBody.substring(idx + 2);
            } else {
                body = responseBody;
            }
        }
        return new SubmissionResult(status, body);
    }

    private void persistSubmission(GenerateWebhookResponse genResp, String questionLink,
                                   String finalSql, int statusCode, String responseSnippet) throws IOException {
        Map<String, Object> map = new HashMap<>();
        map.put("name", props.getName());
        map.put("regNo", props.getRegNo());
        map.put("email", props.getEmail());
        map.put("questionLink", questionLink);
        map.put("finalQuery", finalSql);
        map.put("submittedAt", OffsetDateTime.now().toString());
        map.put("serverStatusCode", statusCode);
        map.put("serverResponseSnippet", responseSnippet);

        String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(map);
        Path out = Path.of("submission.json");
        Files.writeString(out, json);
        log.info("Wrote {}", out.toAbsolutePath());
    }

    private record SubmissionResult(int statusCode, String bodySnippet) {}
}
