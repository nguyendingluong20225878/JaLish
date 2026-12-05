package app.jalish.api;

import app.jalish.application.AuthProblem;
import app.jalish.application.LearningUnitService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/learning/units")
public class LearningUnitController {
    private final LearningUnitService learning;
    public LearningUnitController(LearningUnitService learning) { this.learning=learning; }

    @GetMapping("/self-introduction")
    @SecurityRequirement(name="bearerAuth")
    @Operation(summary="Read the approved Self-introduction unit before any practice attempt")
    @ApiResponses({
        @ApiResponse(responseCode="200",description="Published unit, safe activity and unpersisted initial progress",
                content=@Content(mediaType="application/json",schema=@Schema(implementation=LearningUnitService.Unit.class))),
        @ApiResponse(responseCode="401",description="Authentication required",
                content=@Content(mediaType="application/json",schema=@Schema(implementation=ApiErrorResponse.class))),
        @ApiResponse(responseCode="403",description="Learner profile incomplete or wrong direction",
                content=@Content(mediaType="application/json",schema=@Schema(implementation=ApiErrorResponse.class))),
        @ApiResponse(responseCode="404",description="Published unit unavailable",
                content=@Content(mediaType="application/json",schema=@Schema(implementation=ApiErrorResponse.class))),
        @ApiResponse(responseCode="503",description="Auth or content dependency unavailable",
                content=@Content(mediaType="application/json",schema=@Schema(implementation=ApiErrorResponse.class)))
    })
    public LearningUnitService.Unit get(@AuthenticationPrincipal Jwt jwt,HttpServletResponse response) {
        response.setHeader(HttpHeaders.CACHE_CONTROL,"no-store");
        if (jwt==null) throw new AuthProblem(401,"UNAUTHORIZED");
        UUID learner;
        try { learner=UUID.fromString(jwt.getSubject()); }
        catch(IllegalArgumentException | NullPointerException ex) { throw new AuthProblem(401,"UNAUTHORIZED"); }
        return learning.get(learner);
    }
}
