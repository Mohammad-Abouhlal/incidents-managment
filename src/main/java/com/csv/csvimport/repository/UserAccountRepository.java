package com.csv.csvimport.repository;
import com.csv.csvimport.domain.UserAccount;import java.util.Optional;import org.springframework.data.jpa.repository.JpaRepository;
public interface UserAccountRepository extends JpaRepository<UserAccount,Long>{Optional<UserAccount> findByUsernameIgnoreCase(String username);Optional<UserAccount> findByEmailIgnoreCase(String email);boolean existsByUsernameIgnoreCase(String username);boolean existsByEmailIgnoreCase(String email);
 @org.springframework.data.jpa.repository.Query("select u from UserAccount u where u.employee.departmentEntity.id = :departmentId order by u.username")
 java.util.List<UserAccount> findByDepartment(@org.springframework.data.repository.query.Param("departmentId") Long departmentId);}

