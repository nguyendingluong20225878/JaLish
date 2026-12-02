package app.jalish.api;

import app.jalish.application.AuthProblem;
import app.jalish.application.ContentService;
import app.jalish.application.ContentService.Create;
import app.jalish.application.ContentService.Draft;
import app.jalish.application.ContentService.Pair;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ContentController {
    private final ContentService content;
    public ContentController(ContentService content) { this.content=content; }
    private UUID actor(Jwt jwt) { if (jwt==null) throw new AuthProblem(401,"UNAUTHORIZED");return UUID.fromString(jwt.getSubject()); }
    @PostMapping("/cms/pairs")
    @SecurityRequirement(name="bearerAuth")
    @ResponseStatus(HttpStatus.CREATED)
    public Draft create(@AuthenticationPrincipal Jwt jwt,@RequestBody Create input) { return content.create(actor(jwt),input); }
    @PostMapping("/cms/revisions/{id}/submit")
    @SecurityRequirement(name="bearerAuth")
    public Draft submit(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestBody Version input) {
        return content.submit(actor(jwt),id,input.version());
    }
    @PostMapping("/cms/revisions/{id}/approve")
    @SecurityRequirement(name="bearerAuth")
    public Draft approve(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestBody Approval input) {
        return content.approve(actor(jwt),id,input.version(),input.rightsConfirmed());
    }
    @PostMapping("/cms/revisions/{id}/publish")
    @SecurityRequirement(name="bearerAuth")
    public Draft publish(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id,@RequestBody Version input) {
        return content.publish(actor(jwt),id,input.version());
    }
    @GetMapping("/cms/revisions/{id}")
    @SecurityRequirement(name="bearerAuth")
    public ContentService.Review review(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id) {
        return content.review(actor(jwt),id);
    }
    @GetMapping("/pairs/{id}")
    public Pair detail(@PathVariable UUID id) { return content.detail(id); }
    @GetMapping("/vocabulary")
    public List<Pair> search(@RequestParam String query,@RequestParam(required=false) UUID cursor,
                             @RequestParam(defaultValue="20") int limit) { return content.search(query,cursor,limit); }
    public record Version(long version) {}
    public record Approval(long version,boolean rightsConfirmed) {}
}
