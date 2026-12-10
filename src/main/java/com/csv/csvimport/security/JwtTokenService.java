package com.csv.csvimport.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.OctetSequenceKey;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

@Service
public class JwtTokenService {
    private final JwtEncoder encoder;
    private final JwtDecoder decoder;
    private final String issuer;
    private final String audience;
    private final long accessMinutes;

    public JwtTokenService(@Value("${app.security.jwt.secret:0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef}") String secret,
                           @Value("${app.security.jwt.issuer:http://localhost}") String issuer,
                           @Value("${app.security.jwt.audience:csv-import-api}") String audience,
                           @Value("${app.security.jwt.access-token-minutes:15}") long accessMinutes) {
        this.issuer=issuer; this.audience=audience; this.accessMinutes=accessMinutes;
        OctetSequenceKey key=new OctetSequenceKey.Builder(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8)).algorithm(JWSAlgorithm.HS256).build();
        JWKSource<SecurityContext> source=new ImmutableSecret<SecurityContext>(secret.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        this.encoder=new NimbusJwtEncoder(source);
        this.decoder=NimbusJwtDecoder.withSecretKey(key.toSecretKey()).macAlgorithm(MacAlgorithm.HS256).build();
    }

    public String createAccessToken(com.csv.csvimport.domain.UserAccount account) {
        Instant now=Instant.now();
        String authorities=account.getRoles().stream().flatMap(r->java.util.stream.Stream.concat(java.util.stream.Stream.of("ROLE_"+r.getName()),r.getPermissions().stream().map(p->p.getName()))).collect(Collectors.joining(" "));
        JwtClaimsSet.Builder builder=JwtClaimsSet.builder().issuer(issuer).audience(java.util.List.of(audience)).subject(account.getUsername()).issuedAt(now).expiresAt(now.plus(accessMinutes,ChronoUnit.MINUTES)).id(java.util.UUID.randomUUID().toString()).claim("authorities",authorities);
        if(account.getEmployee()!=null){
            builder.claim("employeeId",account.getEmployee().getId());
            if(account.getEmployee().getDepartmentEntity()!=null){builder.claim("departmentId",account.getEmployee().getDepartmentEntity().getId());builder.claim("departmentName",account.getEmployee().getDepartmentEntity().getName());}
            builder.claim("displayName",((account.getEmployee().getFirstName()==null?"":account.getEmployee().getFirstName())+" "+(account.getEmployee().getLastName()==null?"":account.getEmployee().getLastName())).trim());
        }
        JwsHeader header=JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header,builder.build())).getTokenValue();
    }

    public JwtDecoder decoder(){return decoder;}
}
