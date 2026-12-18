package br.com.autohome.repository;

import br.com.autohome.model.PaymentModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<PaymentModel, Long> {
    List<PaymentModel> findByUserId(Long userId);
    List<PaymentModel> findByLicenseId(Long licenseId);
}
