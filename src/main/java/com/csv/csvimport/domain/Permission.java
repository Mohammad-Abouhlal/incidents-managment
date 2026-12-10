package com.csv.csvimport.domain;
import jakarta.persistence.*;
@Entity @Table(name="permission")
public class Permission {@Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;@Column(nullable=false,unique=true)private String name;protected Permission(){}public Permission(String name){this.name=name;}public Long getId(){return id;}public String getName(){return name;}}

