package br.com.autohome.service;

import br.com.autohome.dto.license.LicenseStatusResponseDTO;
import br.com.autohome.dto.license.LicenseValidateDTO;
import br.com.autohome.enums.LicenseEventType;
import br.com.autohome.enums.LicenseStatus;
import br.com.autohome.model.LicenseEventModel;
import br.com.autohome.model.LicenseModel;
import br.com.autohome.repository.LicenseEventRepository;
import br.com.autohome.repository.LicenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class LicenseValidationService {

    private final LicenseRepository licenseRepository;
    private final LicenseEventRepository licenseEventRepository;

    private static final DateTimeFormatter ISO_UTC = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");

    public LicenseStatusResponseDTO validate(LicenseValidateDTO dto) {
        LicenseModel license = licenseRepository.findByLicenseHash(dto.getLicenseKey())
                .orElse(null);

        if (license == null) {
            return denied("INVALID", "A licença informada é inválida.");
        }

        if (license.getMinecraftAccount() == null
                || !license.getMinecraftAccount().getMinecraftUuid().equals(dto.getMinecraftUuid())) {
            return denied("ACCOUNT_MISMATCH", "Esta licença não pertence a esta conta Minecraft.");
        }

        if (license.getExpiresAt() != null && license.getExpiresAt().isBefore(LocalDateTime.now())) {
            if (license.getStatus() == LicenseStatus.ACTIVE) {
                license.setStatus(LicenseStatus.EXPIRED);
                licenseRepository.save(license);
                recordEvent(license, LicenseEventType.LICENSE_EXPIRED);
            }
            return denied("EXPIRED", "Sua licença expirou.");
        }

        if (license.getStatus() == LicenseStatus.REVOKED) {
            return denied("REVOKED", "Sua licença foi revogada.");
        }

        if (license.getStatus() == LicenseStatus.SUSPENDED) {
            return denied("SUSPENDED", "Sua licença está suspensa.");
        }

        if (license.getStatus() != LicenseStatus.ACTIVE) {
            return denied(license.getStatus().name(), "Licença não está ativa.");
        }

        // Registra evento de validação bem-sucedida
        recordEvent(license, LicenseEventType.LICENSE_VALIDATED);

        // Formata expiresAt em ISO-8601 UTC (ou null se ilimitada)
        String expiresAt = null;
        if (license.getExpiresAt() != null) {
            expiresAt = license.getExpiresAt().atOffset(ZoneOffset.UTC).format(ISO_UTC);
        }

        return LicenseStatusResponseDTO.builder()
                .status("ACTIVE")
                .message("Licença válida.")
                .expiresAt(expiresAt)
                .build();
    }

    // ── helpers ────────────────────────────────────────────────────────────────

    /** Resposta de negação — nunca inclui expiresAt para não vazar informação. */
    private LicenseStatusResponseDTO denied(String status, String message) {
        return LicenseStatusResponseDTO.builder()
                .status(status)
                .message(message)
                .build();
    }

    private void recordEvent(LicenseModel license, LicenseEventType type) {
        licenseEventRepository.save(
                LicenseEventModel.builder()
                        .license(license)
                        .minecraftAccount(license.getMinecraftAccount())
                        .eventType(type)
                        .build()
        );
    }
}
