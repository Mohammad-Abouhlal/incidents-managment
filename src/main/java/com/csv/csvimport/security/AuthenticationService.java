package com.csv.csvimport.security;

import com.csv.csvimport.domain.RefreshToken;
import com.csv.csvimport.domain.Role;
import com.csv.csvimport.domain.UserAccount;
import com.csv.csvimport.repository.EmployeeRepository;
import com.csv.csvimport.repository.RefreshTokenRepository;
import com.csv.csvimport.repository.RoleRepository;
import com.csv.csvimport.repository.UserAccountRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HexFormat;
import java.util.UUID;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationService {
    private final UserAccountRepository users; private final RoleRepository roles; private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder encoder; private final JwtTokenService jwt; private final EmployeeRepository employees;
    public AuthenticationService(UserAccountRepository users,RoleRepository roles,RefreshTokenRepository refreshTokens,PasswordEncoder encoder,JwtTokenService jwt,EmployeeRepository employees){this.users=users;this.roles=roles;this.refreshTokens=refreshTokens;this.encoder=encoder;this.jwt=jwt;this.employees=employees;}

    @Transactional
    public AuthResult register(String username,String email,String password){return register(username,email,password,null);}

    @Transactional
    public AuthResult register(String username,String email,String password,Long employeeId){
        if(users.existsByUsernameIgnoreCase(username)||users.existsByEmailIgnoreCase(email))throw new IllegalArgumentException("Benutzer existiert bereits");
        UserAccount user=new UserAccount(username,email,encoder.encode(password));
        if(employeeId!=null)user.setEmployee(employees.findById(employeeId).orElseThrow(()->new IllegalArgumentException("Mitarbeiter nicht gefunden")));
        Role employee=roles.findByName("EMPLOYEE").orElseGet(()->roles.save(new Role("EMPLOYEE")));user.addRole(employee);users.save(user);return issue(user);
    }

    @Transactional
    public AuthResult login(String usernameOrEmail,String password){
        UserAccount user=users.findByUsernameIgnoreCase(usernameOrEmail).or(()->users.findByEmailIgnoreCase(usernameOrEmail)).orElseThrow(()->new BadCredentialsException("Ungültige Zugangsdaten"));
        if(!user.isEnabled()||!user.isAccountNonLocked()||!user.isCredentialsNonExpired()||!encoder.matches(password,user.getPasswordHash()))throw new BadCredentialsException("Ungültige Zugangsdaten");
        user.loginSucceeded();users.save(user);return issue(user);
    }

    @Transactional
    public AuthResult refresh(String refreshToken){
        RefreshToken stored=refreshTokens.findByTokenHash(hash(refreshToken)).orElseThrow(()->new BadCredentialsException("Ungültiger Refresh Token"));
        if(stored.getRevokedAt()!=null){revokeFamily(stored);throw new BadCredentialsException("Refresh Token Reuse erkannt");}
        if(Instant.now().isAfter(stored.getExpiresAt()))throw new BadCredentialsException("Refresh Token abgelaufen");
        UserAccount user=stored.getUserAccount();AuthResult result=issue(user,stored.getTokenFamilyId());stored.replaceBy(findLatest(result.refreshToken()));refreshTokens.save(stored);return result;
    }

    @Transactional public void logout(String refreshToken){refreshTokens.findByTokenHash(hash(refreshToken)).ifPresent(RefreshToken::revoke);}
    @Transactional public void logoutAll(Long userId){refreshTokens.findByUserId(userId).forEach(RefreshToken::revoke);}
    @Transactional public void logoutAll(String username){users.findByUsernameIgnoreCase(username).or(()->users.findByEmailIgnoreCase(username)).ifPresent(user->logoutAll(user.getId()));}

    private AuthResult issue(UserAccount user){return issue(user,UUID.randomUUID());}
    private AuthResult issue(UserAccount user,UUID family){
        String raw=UUID.randomUUID()+"."+UUID.randomUUID();RefreshToken token=new RefreshToken(hash(raw),user,family,Instant.now().plus(30,ChronoUnit.DAYS));refreshTokens.save(token);return new AuthResult(jwt.createAccessToken(user),raw,user);
    }
    private void revokeFamily(RefreshToken token){refreshTokens.findByUserId(token.getUserAccount().getId()).stream().filter(t->token.getTokenFamilyId().equals(t.getTokenFamilyId())).forEach(RefreshToken::revoke);}
    private RefreshToken findLatest(String raw){return refreshTokens.findByTokenHash(hash(raw)).orElseThrow();}
    public static String hash(String raw){try{byte[] digest=MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));return HexFormat.of().formatHex(digest);}catch(Exception e){throw new IllegalStateException("Token Hashing fehlgeschlagen",e);}}

    public record AuthResult(String accessToken,String refreshToken,UserAccount user){}
}
