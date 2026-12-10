package com.csv.csvimport.domain;
import jakarta.persistence.*;import java.time.Instant;import java.util.UUID;
@Entity @Table(name="refresh_token")
public class RefreshToken {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;
@Column(nullable=false,unique=true,length=64)private String tokenHash;
@ManyToOne(fetch=FetchType.LAZY,optional=false)@JoinColumn(name="user_account_id")private UserAccount userAccount;
@Column(nullable=false)private UUID tokenFamilyId;
@Column(nullable=false)private Instant expiresAt;
@Column(nullable=false,updatable=false)private Instant createdAt;private Instant revokedAt;
@ManyToOne(fetch=FetchType.LAZY)@JoinColumn(name="replaced_by_token_id")private RefreshToken replacedBy;
protected RefreshToken(){}
public RefreshToken(String tokenHash,UserAccount userAccount,UUID family,Instant expiresAt){this.tokenHash=tokenHash;this.userAccount=userAccount;this.tokenFamilyId=family;this.expiresAt=expiresAt;}
public Long getId(){return id;}public String getTokenHash(){return tokenHash;}public UserAccount getUserAccount(){return userAccount;}public UUID getTokenFamilyId(){return tokenFamilyId;}public Instant getExpiresAt(){return expiresAt;}public Instant getRevokedAt(){return revokedAt;}public RefreshToken getReplacedBy(){return replacedBy;}public boolean isActive(){return revokedAt==null&&Instant.now().isBefore(expiresAt);}public void revoke(){revokedAt=Instant.now();}public void replaceBy(RefreshToken replacement){this.replacedBy=replacement;revoke();}
@PrePersist void created(){createdAt=Instant.now();}
}

