package app.jalish.api;

import app.jalish.application.DemoProblem;
import app.jalish.application.DemoService;
import app.jalish.application.DemoService.Attempt;
import app.jalish.application.DemoService.Profile;
import app.jalish.application.DemoService.Review;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/demo")
@ConditionalOnProperty(name="jalish.demo.enabled", havingValue="true")
@ApiResponse(responseCode = "503", description = "Temporary database dependency failure",
        content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiErrorResponse.class)))
public class DemoController {
    private final DemoService service;
    public DemoController(DemoService service) { this.service = service; }

    @PostMapping("/sessions")
    public Map<String,Object> session(@RequestHeader(value="X-JaLish-Demo",required=false) String marker, HttpServletResponse response) {
        requireMarker(marker);
        DemoService.Session session=service.newSession();
        ResponseCookie cookie=ResponseCookie.from("jalish_demo",session.id().toString())
                .httpOnly(true).sameSite("Lax").path("/api/v1/demo").maxAge(Duration.ofDays(1)).build();
        response.addHeader(HttpHeaders.SET_COOKIE,cookie.toString());
        response.setHeader(HttpHeaders.CACHE_CONTROL,"no-store");
        return Map.of("mode","connected-demo","profile",Map.of());
    }

    @PutMapping("/profile")
    public Map<String,Object> profile(@CookieValue(value="jalish_demo",required=false) String session,
            @RequestHeader(value="X-JaLish-Demo",required=false) String marker,@RequestBody Profile input) {
        requireMarker(marker);
        return service.saveProfile(service.learner(session),input);
    }

    @GetMapping("/unit")
    public Map<String,Object> unit(@CookieValue(value="jalish_demo",required=false) String session,HttpServletResponse response) {
        response.setHeader(HttpHeaders.CACHE_CONTROL,"no-store");
        return service.unit(service.learner(session));
    }

    @PostMapping("/attempts")
    public Map<String,Object> attempt(@CookieValue(value="jalish_demo",required=false) String session,
            @RequestHeader(value="X-JaLish-Demo",required=false) String marker,@RequestBody Attempt input) {
        requireMarker(marker);
        return service.submit(service.learner(session),input);
    }

    @GetMapping("/reviews")
    public Map<String,Object> reviews(@CookieValue(value="jalish_demo",required=false) String session,
            @RequestParam String direction,HttpServletResponse response) {
        response.setHeader(HttpHeaders.CACHE_CONTROL,"no-store");
        return service.reviews(service.learner(session),direction);
    }

    @PostMapping("/reviews")
    public Map<String,Object> review(@CookieValue(value="jalish_demo",required=false) String session,
            @RequestHeader(value="X-JaLish-Demo",required=false) String marker,@RequestBody Review input) {
        requireMarker(marker);
        return service.review(service.learner(session),input);
    }

    private void requireMarker(String marker) {
        if (!"1".equals(marker)) throw new DemoProblem(HttpStatus.FORBIDDEN.value(),"DEMO_HEADER_REQUIRED","Use the local demo client.");
    }
}
