package app.jalish.api;

import app.jalish.application.AuthProblem;
import app.jalish.application.LearningContentService;
import app.jalish.application.LearningContentService.Create;
import app.jalish.application.LearningContentService.Review;
import app.jalish.application.LearningContentService.Revision;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class LearningContentController {
    private final LearningContentService content;
    public LearningContentController(LearningContentService content) { this.content=content; }
    private UUID actor(Jwt jwt) {
        if (jwt==null) throw new AuthProblem(401,"UNAUTHORIZED");
        return UUID.fromString(jwt.getSubject());
    }
    @PostMapping("/cms/units")
    @SecurityRequirement(name="bearerAuth")
    @Operation(summary="Create a draft Self-introduction unit with one single-choice activity")
    @ResponseStatus(HttpStatus.CREATED)
    public Revision create(@AuthenticationPrincipal Jwt jwt, @RequestBody Create input) {
        return content.create(actor(jwt),input);
    }
    @GetMapping("/cms/units/revisions/{id}")
    @SecurityRequirement(name="bearerAuth")
    @Operation(summary="Review unit, answer and per-component provenance in CMS")
    public Review review(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id) {
        return content.review(actor(jwt),id);
    }
    @PostMapping("/cms/units/revisions/{id}/submit")
    @SecurityRequirement(name="bearerAuth")
    public Revision submit(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestBody Version input) {
        return content.submit(actor(jwt),id,input.version());
    }
    @PostMapping("/cms/units/revisions/{id}/approve")
    @SecurityRequirement(name="bearerAuth")
    public Revision approve(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestBody Approval input) {
        return content.approve(actor(jwt),id,input.version(),input.rightsConfirmed());
    }
    @PostMapping("/cms/units/revisions/{id}/publish")
    @SecurityRequirement(name="bearerAuth")
    public Revision publish(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestBody Version input) {
        return content.publish(actor(jwt),id,input.version());
    }
    public record Version(long version) {}
    public record Approval(long version,boolean rightsConfirmed) {}
}
