package app.jalish.api;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.time.Duration;
import java.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class AuthSecurity {
    @Bean PasswordEncoder passwordEncoder() { return PasswordEncoderFactories.createDelegatingPasswordEncoder(); }

    @Bean SecurityFilterChain apiSecurity(HttpSecurity http, JwtDecoder decoder,ObjectMapper json) throws Exception {
        var csrf=CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrf.setCookiePath("/");
        http.csrf(c -> c.csrfTokenRepository(csrf)
                .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                .ignoringRequestMatchers("/api/v1/demo/**"));
        http.authorizeHttpRequests(a -> a
                .requestMatchers("/api/v1/users/**","/api/v1/cms/**","/api/v1/learning/**").authenticated()
                .anyRequest().permitAll());
        http.oauth2ResourceServer(o -> o.jwt(j -> j.decoder(decoder))
                .authenticationEntryPoint((request,response,error) -> {
                    if (request.getRequestURI().startsWith("/api/v1/learning/")) {
                        response.setStatus(HttpStatus.UNAUTHORIZED.value());
                        response.setHeader("Cache-Control","no-store");
                        response.setContentType("application/json");
                        json.writeValue(response.getWriter(),new ApiErrorResponse(
                                "UNAUTHORIZED","Authentication required.",RequestCorrelationFilter.id(request)));
                    } else response.sendError(HttpStatus.UNAUTHORIZED.value());
                }));
        // Resource server support exempts bearer requests from Spring's default CSRF matcher.
        // Browser writes still require the cookie plus the JavaScript header.
        http.addFilterBefore(new OncePerRequestFilter() {
            @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)
                    throws ServletException,IOException {
                String method=request.getMethod();
                if (!method.equals("GET") && !method.equals("HEAD") && !method.equals("OPTIONS") && !method.equals("TRACE")
                        && !request.getRequestURI().startsWith("/api/v1/demo/")) {
                    String cookieValue=null;
                    if (request.getCookies()!=null) for (var cookie:request.getCookies())
                        if (cookie.getName().equals("XSRF-TOKEN")) cookieValue=cookie.getValue();
                    String header=request.getHeader("X-XSRF-TOKEN");
                    if (cookieValue==null || header==null || !MessageDigest.isEqual(
                            cookieValue.getBytes(StandardCharsets.UTF_8),header.getBytes(StandardCharsets.UTF_8))) {
                        response.sendError(403);return;
                    }
                }
                chain.doFilter(request,response);
            }
        },CsrfFilter.class);
        http.sessionManagement(s -> s.sessionCreationPolicy(org.springframework.security.config.http.SessionCreationPolicy.STATELESS));
        return http.build();
    }

    @Bean KeyPair authKeyPair(@Value("${jalish.auth.local-key:false}") boolean local,
                             @Value("${jalish.auth.private-key-file:}") String privateFile,
                             @Value("${jalish.auth.public-key-file:}") String publicFile) throws Exception {
        if (local) { KeyPairGenerator generator=KeyPairGenerator.getInstance("RSA"); generator.initialize(3072); return generator.generateKeyPair(); }
        if (privateFile.isBlank() || publicFile.isBlank()) throw new IllegalStateException("Auth key files are required");
        KeyFactory factory=KeyFactory.getInstance("RSA");
        byte[] privateBytes=pem(Files.readString(Path.of(privateFile)));
        byte[] publicBytes=pem(Files.readString(Path.of(publicFile)));
        return new KeyPair(factory.generatePublic(new X509EncodedKeySpec(publicBytes)),
                factory.generatePrivate(new PKCS8EncodedKeySpec(privateBytes)));
    }
    private static byte[] pem(String input) { return Base64.getMimeDecoder().decode(input.replaceAll("-----[^-]+-----", "").replaceAll("\\s", "")); }

    @Bean JwtEncoder jwtEncoder(KeyPair pair,@Value("${jalish.auth.key-id:local-rsa-v1}") String kid) {
        RSAKey key=new RSAKey.Builder((RSAPublicKey)pair.getPublic()).privateKey((RSAPrivateKey)pair.getPrivate()).keyID(kid).build();
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(key)));
    }
    @Bean JwtDecoder jwtDecoder(KeyPair pair,@Value("${jalish.auth.issuer:jalish-local}") String issuer,
                                @Value("${jalish.auth.key-id:local-rsa-v1}") String kid) {
        NimbusJwtDecoder decoder=NimbusJwtDecoder.withPublicKey((RSAPublicKey)pair.getPublic()).build();
        JwtTimestampValidator timestamps=new JwtTimestampValidator(Duration.ofSeconds(60));
        OAuth2TokenValidator<Jwt> standard=JwtValidators.createDefaultWithIssuer(issuer);
        decoder.setJwtValidator(jwt -> {
            var first=standard.validate(jwt); if (first.hasErrors()) return first;
            var second=timestamps.validate(jwt); if (second.hasErrors()) return second;
            if (!jwt.getAudience().contains("jalish-web") || !kid.equals(jwt.getHeaders().get("kid")))
                return OAuth2TokenValidatorResult.failure(new org.springframework.security.oauth2.core.OAuth2Error("invalid_token"));
            return OAuth2TokenValidatorResult.success();
        });
        return decoder;
    }
}
