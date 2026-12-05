package app.jalish.api;

import app.jalish.application.AuthProblem;
import app.jalish.application.LearningAttemptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletResponse;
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
    private final LearningAttemptService attempts;
    public LearningAttemptController(LearningAttemptService attempts) { this.attempts=attempts; }

    /**
     * Request body. There is deliberately no user field: the learner is the Auth principal, and an extra
     * {@code userId} sent by a client is ignored like any other unknown property.
     */
    @Schema(name="LearningAttemptRequest")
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
    @Operation(summary="Submit one practice attempt; the result is returned only after the transaction commits")
    @ApiResponses({
        @ApiResponse(responseCode="200",description="Committed result, or the same learner's committed result replayed for the same attemptId and payload",
                content=@Content(mediaType="application/json",schema=@Schema(implementation=LearningAttemptService.Result.class))),
        @ApiResponse(responseCode="400",description="Invalid JSON, attempt fields or option",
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
            @RequestBody AttemptRequest body,HttpServletResponse response) {
        response.setHeader(HttpHeaders.CACHE_CONTROL,"no-store");
        if (jwt==null) throw new AuthProblem(401,"UNAUTHORIZED");
        UUID learner;
        try { learner=UUID.fromString(jwt.getSubject()); }
        catch(IllegalArgumentException | NullPointerException ex) { throw new AuthProblem(401,"UNAUTHORIZED"); }
        if (body==null) throw new AuthProblem(400,"INVALID_ATTEMPT");
        return attempts.submit(learner,activityId,new LearningAttemptService.Submit(body.attemptId(),
                body.unitRevisionId(),body.activityRevisionId(),body.pairRevisionId(),body.selectedOptionId(),
                body.baseVersion()));
    }
}
