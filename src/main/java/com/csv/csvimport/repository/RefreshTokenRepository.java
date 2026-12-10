package com.csv.csvimport.repository;
import com.csv.csvimport.domain.RefreshToken;import java.util.*;import org.springframework.data.jpa.repository.*;import org.springframework.data.repository.query.Param;
public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long>{Optional<RefreshToken> findByTokenHash(String tokenHash);@Query("select r from RefreshToken r where r.userAccount.id=:userId")List<RefreshToken> findByUserId(@Param("userId")Long userId);}

