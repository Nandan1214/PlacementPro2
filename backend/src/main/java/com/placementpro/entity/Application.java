package com.placementpro.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "applications")
@IdClass(Application.ApplicationId.class)
public class Application {

    @Id
    @Column(length = 80)
    private String username;

    @Id
    @Column(name = "company_id")
    private Long companyId;

    @Column(nullable = false, length = 30)
    private String status = "Applied";

    public Application() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public static class ApplicationId
            implements Serializable {

        private String username;
        private Long companyId;

        public ApplicationId() {
        }

        public ApplicationId(String username,
                             Long companyId) {
            this.username = username;
            this.companyId = companyId;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;

            if (!(obj instanceof ApplicationId other))
                return false;

            return Objects.equals(username, other.username)
                    && Objects.equals(companyId, other.companyId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(username, companyId);
        }
    }
}