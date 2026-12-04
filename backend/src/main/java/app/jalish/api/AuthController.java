package app.jalish.api;

import app.jalish.application.AuthProblem;
import app.jalish.application.AuthService;
import app.jalish.application.AuthService.Profile;
import app.jalish.application.AuthService.ProfileUpdate;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ResponseStatus;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/v1")
public class AuthController {
    private final AuthService auth;
    private final boolean local;
    public AuthController(AuthService auth,@Value("${jalish.auth.local-key:false}") boolean local) { this.auth=auth;this.local=local; }
    private void noStore(HttpServletResponse response) { response.setHeader(HttpHeaders.CACHE_CONTROL,"no-store"); }
    private String ip(HttpServletRequest request) { return request.getRemoteAddr(); }
    private void cookie(HttpServletResponse response,String token,Duration age) {
        ResponseCookie value=ResponseCookie.from("jalish_refresh",token).httpOnly(true).secure(!local).sameSite("Lax")
                .path("/api/v1/auth").maxAge(age).build();
        response.addHeader(HttpHeaders.SET_COOKIE,value.toString());
    }
    @GetMapping("/auth/csrf")
    public Map<String,String> csrf(CsrfToken token,HttpServletResponse response) {
        noStore(response);return Map.of("token",token.getToken());
    }
    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String,String> register(@RequestBody Register input,HttpServletRequest request,HttpServletResponse response) {
        noStore(response);auth.register(input.email(),input.password(),ip(request));return Map.of("status","accepted");
    }
    @PostMapping("/auth/resend-verification")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String,String> resend(@RequestBody Email input,HttpServletRequest request,HttpServletResponse response) {
        noStore(response);auth.resend(input.email(),ip(request));return Map.of("status","accepted");
    }
    @PostMapping("/auth/verify")
    public Map<String,String> verify(@RequestBody Verify input,HttpServletResponse response) {
        noStore(response);response.setHeader("Referrer-Policy","no-referrer");auth.verify(input.token());return Map.of("status","verified");
    }
    @PostMapping("/auth/login")
    public Access login(@RequestBody Login input,HttpServletRequest request,HttpServletResponse response) {
        noStore(response);var session=auth.login(input.email(),input.password(),ip(request));cookie(response,session.refreshToken(),Duration.ofDays(30));
        return new Access(session.accessToken(),900);
    }
    @PostMapping("/auth/refresh")
    public Access refresh(@CookieValue(value="jalish_refresh",required=false) String token,HttpServletResponse response) {
        noStore(response);var result=auth.refresh(token);
        if (result.error()!=null) { cookie(response,"",Duration.ZERO);throw new AuthProblem(401,result.error()); }
        cookie(response,result.session().refreshToken(),Duration.ofDays(30));return new Access(result.session().accessToken(),900);
    }
    @PostMapping("/auth/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@CookieValue(value="jalish_refresh",required=false) String token,HttpServletResponse response) {
        noStore(response);auth.logout(token);cookie(response,"",Duration.ZERO);
    }
    @GetMapping("/users/me")
    @SecurityRequirement(name="bearerAuth")
    public Profile me(@AuthenticationPrincipal Jwt jwt,HttpServletResponse response) {
        noStore(response);return auth.me(subject(jwt));
    }
    @PutMapping("/users/me")
    @SecurityRequirement(name="bearerAuth")
    public Profile updateMe(@AuthenticationPrincipal Jwt jwt,@RequestBody ProfileUpdateRequest input,HttpServletResponse response) {
        noStore(response);return auth.updateMe(subject(jwt),input==null ? null : new ProfileUpdate(
                input.knownLanguage(),input.targetLanguage(),input.englishLevel(),input.japaneseLevel(),
                input.timezone(),input.dailyGoalMinutes(),input.version()));
    }
    private UUID subject(Jwt jwt) { if (jwt==null) throw new AuthProblem(401,"UNAUTHORIZED");return UUID.fromString(jwt.getSubject()); }
    public record Register(String email,String password) { @Override public String toString() { return "Register[redacted]"; } }
    public record Email(String email) { @Override public String toString() { return "Email[redacted]"; } }
    public record Verify(String token) { @Override public String toString() { return "Verify[redacted]"; } }
    public record Login(String email,String password) { @Override public String toString() { return "Login[redacted]"; } }
    public record Access(String accessToken,int expiresIn) { @Override public String toString() { return "Access[redacted]"; } }
    public record ProfileUpdateRequest(
            @Schema(allowableValues={"en","ja"}) String knownLanguage,
            @Schema(allowableValues={"en","ja"}) String targetLanguage,
            @Schema(allowableValues={"A2","B1","B2","C1"},nullable=true) String englishLevel,
            @Schema(allowableValues={"N5","N4","N3","N2","N1"},nullable=true) String japaneseLevel,
            @Schema(description="IANA timezone name, for example Asia/Ho_Chi_Minh") String timezone,
            int dailyGoalMinutes,long version) {}
}
