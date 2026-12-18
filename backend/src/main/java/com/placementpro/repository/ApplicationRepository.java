package com.placementpro.repository;

import com.placementpro.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ApplicationRepository
        extends JpaRepository<Application, Application.ApplicationId> {

    List<Application> findByUsername(String username);

    List<Application> findByCompanyId(Long companyId);

    List<Application> findByStatusIgnoreCase(String status);

    boolean existsByUsernameAndCompanyId(
            String username, Long companyId);

    long countByUsername(String username);

    long countByUsernameAndStatusIgnoreCase(
            String username, String status);
}