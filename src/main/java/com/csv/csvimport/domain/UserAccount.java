package com.csv.csvimport.domain;
import jakarta.persistence.*;import java.time.*;import java.util.*;
@Entity @Table(name="user_account")
public class UserAccount {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;
@Column(nullable=false,unique=true)private String username;
@Column(nullable=false,unique=true)private String email;
@Column(nullable=false)private String passwordHash;
@OneToOne(fetch=FetchType.LAZY)@JoinColumn(name="employee_id",unique=true)private Employee employee;
@Column(nullable=false)private boolean enabled=true;
@Column(nullable=false)private boolean accountNonLocked=true;
@Column(nullable=false)private boolean credentialsNonExpired=true;
@ManyToMany(fetch=FetchType.EAGER)@JoinTable(name="user_role",joinColumns=@JoinColumn(name="user_account_id"),inverseJoinColumns=@JoinColumn(name="role_id"))private Set<Role> roles=new HashSet<>();
@Column(nullable=false,updatable=false)private Instant createdAt;private Instant updatedAt;private Instant lastLoginAt;
protected UserAccount(){}
public UserAccount(String username,String email,String passwordHash){if(username==null||username.isBlank())throw new IllegalArgumentException("Username ist erforderlich");if(email==null||email.isBlank())throw new IllegalArgumentException("E-Mail ist erforderlich");this.username=username.trim();this.email=email.trim().toLowerCase();this.passwordHash=passwordHash;}
public Long getId(){return id;}public String getUsername(){return username;}public String getEmail(){return email;}public String getPasswordHash(){return passwordHash;}public Employee getEmployee(){return employee;}public boolean isEnabled(){return enabled;}public boolean isAccountNonLocked(){return accountNonLocked;}public boolean isCredentialsNonExpired(){return credentialsNonExpired;}public Set<Role> getRoles(){return Set.copyOf(roles);}public Instant getLastLoginAt(){return lastLoginAt;}
public void setEmployee(Employee employee){this.employee=employee;}public void changePasswordHash(String hash){if(hash==null||hash.isBlank())throw new IllegalArgumentException("Passwort ist erforderlich");this.passwordHash=hash;}public void setEmail(String email){if(email==null||email.isBlank())throw new IllegalArgumentException("E-Mail ist erforderlich");this.email=email.trim().toLowerCase();}public void removeRole(Role role){roles.remove(role);}public void setEnabled(boolean enabled){this.enabled=enabled;}public void setAccountNonLocked(boolean accountNonLocked){this.accountNonLocked=accountNonLocked;}public void addRole(Role role){roles.add(role);}public void loginSucceeded(){lastLoginAt=Instant.now();}
@PrePersist void created(){createdAt=updatedAt=Instant.now();}@PreUpdate void updated(){updatedAt=Instant.now();}
}

