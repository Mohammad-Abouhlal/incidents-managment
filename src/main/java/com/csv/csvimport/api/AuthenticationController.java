package com.csv.csvimport.api;

import com.csv.csvimport.domain.Role;
import com.csv.csvimport.security.AuthenticationService;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {
    private final AuthenticationService authentication;
    public AuthenticationController(AuthenticationService authentication){this.authentication=authentication;}

    public record LoginRequest(String usernameOrEmail,String password){}
    public record RegisterRequest(String username,String email,String password,Long employeeId){}
    public record RefreshRequest(String refreshToken){}
    public record AuthResponse(String accessToken,String refreshToken,String tokenType){}

    @PostMapping("/register") public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request){var result=authentication.register(request.username(),request.email(),request.password());return ResponseEntity.ok(new AuthResponse(result.accessToken(),result.refreshToken(),"Bearer"));}
    @PostMapping("/login") public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request){var result=authentication.login(request.usernameOrEmail(),request.password());return ResponseEntity.ok(new AuthResponse(result.accessToken(),result.refreshToken(),"Bearer"));}
    @PostMapping("/refresh") public ResponseEntity<AuthResponse> refresh(@RequestBody RefreshRequest request){var result=authentication.refresh(request.refreshToken());return ResponseEntity.ok(new AuthResponse(result.accessToken(),result.refreshToken(),"Bearer"));}
    @PostMapping("/logout") public ResponseEntity<Void> logout(@RequestBody RefreshRequest request){authentication.logout(request.refreshToken());return ResponseEntity.noContent().build();}
    @PostMapping("/logout-all") public ResponseEntity<Void> logoutAll(@AuthenticationPrincipal Jwt jwt){authentication.logoutAll(jwt.getSubject());return ResponseEntity.noContent().build();}
    @GetMapping("/me") public ResponseEntity<Map<String,Object>> me(@AuthenticationPrincipal Jwt jwt){return ResponseEntity.ok(Map.of("username",jwt.getSubject(),"authorities",jwt.getClaimAsString("authorities")));}
    @GetMapping("/validate") public ResponseEntity<Map<String,Object>> validate(@AuthenticationPrincipal Jwt jwt){return ResponseEntity.ok(Map.of("valid",true,"username",jwt.getSubject()));}
}
