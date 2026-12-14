package app.jalish.api;

import app.jalish.application.AuthProblem;
import app.jalish.application.LearningAttemptService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/learning/activities")
public class LearningAttemptController {
    private static final Set<String> UUID_FIELDS = Set.of("attemptId", "unitRevisionId",
            "activityRevisionId", "pairRevisionId", "selectedOptionId");
    private static final Set<String> ATTEMPT_FIELDS = Set.of("attemptId", "unitRevisionId",
            "activityRevisionId", "pairRevisionId", "selectedOptionId", "baseVersion");

    private final LearningAttemptService attempts;
    private final ObjectMapper json;

    public LearningAttemptController(LearningAttemptService attempts, ObjectMapper json) {
        this.attempts = attempts;
        this.json = json;
    }

    @Schema(name="LearningAttemptRequest", additionalProperties=Schema.AdditionalPropertiesValue.FALSE)
    public record AttemptRequest(
            @Schema(description="UUID v4 created once by the client; reuse it only to retry the same payload",
                    requiredMode=Schema.RequiredMode.REQUIRED) UUID attemptId,
            @Schema(requiredMode=Schema.RequiredMode.REQUIRED) UUID unitRevisionId,
            @Schema(requiredMode=Schema.RequiredMode.REQUIRED) UUID activityRevisionId,
            @Schema(requiredMode=Schema.RequiredMode.REQUIRED) UUID pairRevisionId,
            @Schema(requiredMode=Schema.RequiredMode.REQUIRED) UUID selectedOptionId,
            @Schema(description="progress.version read from the unit GET",minimum="0",
                    requiredMode=Schema.RequiredMode.REQUIRED) Long baseVersion) {}

    @PostMapping("/{activityId}/attempts")
    @SecurityRequirement(name="bearerAuth")
    @Operation(summary="Submit one practice attempt; the result is returned only after the transaction commits",
            requestBody=@io.swagger.v3.oas.annotations.parameters.RequestBody(required=true,
                    content=@Content(mediaType="application/json", schema=@Schema(implementation=AttemptRequest.class))))
    @ApiResponses({
        @ApiResponse(responseCode="200",description="Committed result, or the same learner's committed result replayed for the same attemptId and payload",
                content=@Content(mediaType="application/json",schema=@Schema(implementation=LearningAttemptService.Result.class))),
        @ApiResponse(responseCode="400",description="Invalid JSON, attempt fields or option. Unknown attempt fields, non-string IDs and a baseVersion that is not a JSON integer (string, decimal, boolean, null) return INVALID_ATTEMPT; a string that is not a UUID returns INVALID_JSON.",
                content=@Content(mediaType="application/json",schema=@Schema(implementation=ApiErrorResponse.class))),
        @ApiResponse(responseCode="401",description="Authentication required",
                content=@Content(mediaType="application/json",schema=@Schema(implementation=ApiErrorResponse.class))),
        @ApiResponse(responseCode="403",description="Learner role, saved profile or en → ja direction missing",
                content=@Content(mediaType="application/json",schema=@Schema(implementation=ApiErrorResponse.class))),
        @ApiResponse(responseCode="404",description="Activity or revisions not part of the published unit",
                content=@Content(mediaType="application/json",schema=@Schema(implementation=ApiErrorResponse.class))),
        @ApiResponse(responseCode="409",description="STALE_PROGRESS or IDEMPOTENCY_KEY_REUSED",
                content=@Content(mediaType="application/json",schema=@Schema(implementation=ApiErrorResponse.class))),
        @ApiResponse(responseCode="410",description="CONTENT_RETIRED: reload the unit; nothing was saved",
                content=@Content(mediaType="application/json",schema=@Schema(implementation=ApiErrorResponse.class))),
        @ApiResponse(responseCode="503",description="Dependency unavailable; outcome may be unknown, retry the same attemptId and payload",
                content=@Content(mediaType="application/json",schema=@Schema(implementation=ApiErrorResponse.class)))
    })
    public LearningAttemptService.Result submit(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID activityId,
            @RequestBody JsonNode body,HttpServletResponse response) throws JsonProcessingException {
        response.setHeader(HttpHeaders.CACHE_CONTROL,"no-store");
        if (jwt==null) throw new AuthProblem(401,"UNAUTHORIZED");
        UUID learner;
        try { learner=UUID.fromString(jwt.getSubject()); }
        catch(IllegalArgumentException | NullPointerException ex) { throw new AuthProblem(401,"UNAUTHORIZED"); }
        if (!body.isObject()) throw new AuthProblem(400,"INVALID_JSON");
        for (var fields = body.fieldNames(); fields.hasNext();) {
            if (!ATTEMPT_FIELDS.contains(fields.next())) throw new AuthProblem(400,"INVALID_ATTEMPT");
        }
        // No Jackson coercion for this contract: IDs must be JSON strings and baseVersion a JSON integer,
        // so "0", 0.9, true or null never become a valid attempt or replay a committed one.
        for (String field : UUID_FIELDS) {
            if (body.has(field) && !body.get(field).isTextual()) throw new AuthProblem(400,"INVALID_ATTEMPT");
        }
        JsonNode baseVersion = body.get("baseVersion");
        if (baseVersion != null && !(baseVersion.isIntegralNumber() && baseVersion.canConvertToLong()))
            throw new AuthProblem(400,"INVALID_ATTEMPT");
        AttemptRequest request = json.treeToValue(body, AttemptRequest.class);
        return attempts.submit(learner,activityId,new LearningAttemptService.Submit(request.attemptId(),
                request.unitRevisionId(),request.activityRevisionId(),request.pairRevisionId(),request.selectedOptionId(),
                request.baseVersion()));
    }
}
