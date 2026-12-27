package com.incident.repository;
import com.incident.domain.Permission;import java.util.Optional;import org.springframework.data.jpa.repository.JpaRepository;
public interface PermissionRepository extends JpaRepository<Permission,Long>{Optional<Permission> findByName(String name);}

