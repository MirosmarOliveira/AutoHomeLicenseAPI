package br.com.autohome.repository;

import br.com.autohome.model.LicenseEventModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LicenseEventRepository extends JpaRepository<LicenseEventModel, Long> {
    List<LicenseEventModel> findByLicenseId(Long licenseId);
}
