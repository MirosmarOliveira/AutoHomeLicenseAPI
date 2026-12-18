package br.com.autohome.repository;

import br.com.autohome.enums.LicenseStatus;
import br.com.autohome.model.LicenseModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LicenseRepository extends JpaRepository<LicenseModel, Long> {
    Optional<LicenseModel> findByLicenseHash(String licenseHash);
    List<LicenseModel> findByUserId(Long userId);
    List<LicenseModel> findByMinecraftAccountId(Long minecraftAccountId);
    List<LicenseModel> findByStatus(LicenseStatus status);
}
