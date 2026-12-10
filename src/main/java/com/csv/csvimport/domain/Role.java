package com.csv.csvimport.domain;
import jakarta.persistence.*;import java.util.*;
@Entity @Table(name="role")
public class Role {@Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;@Column(nullable=false,unique=true)private String name;@ManyToMany(fetch=FetchType.EAGER)@JoinTable(name="role_permission",joinColumns=@JoinColumn(name="role_id"),inverseJoinColumns=@JoinColumn(name="permission_id"))private Set<Permission> permissions=new HashSet<>();protected Role(){}public Role(String name){this.name=name;}public Long getId(){return id;}public String getName(){return name;}public Set<Permission> getPermissions(){return Set.copyOf(permissions);}public void addPermission(Permission permission){permissions.add(permission);}}

