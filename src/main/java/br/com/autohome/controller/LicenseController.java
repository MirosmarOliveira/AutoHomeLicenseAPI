package br.com.autohome.controller;

import br.com.autohome.dto.license.HeartbeatDTO;
import br.com.autohome.dto.license.LicenseActivateDTO;
import br.com.autohome.dto.license.LicenseStatusResponseDTO;
import br.com.autohome.dto.license.LicenseValidateDTO;
import br.com.autohome.enums.LicenseEventType;
import br.com.autohome.enums.LicenseStatus;
import br.com.autohome.model.LicenseEventModel;
import br.com.autohome.model.LicenseModel;
import br.com.autohome.repository.LicenseEventRepository;
import br.com.autohome.repository.LicenseRepository;
import br.com.autohome.service.LicenseService;
import br.com.autohome.service.LicenseValidationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/licenses")
@RequiredArgsConstructor
public class LicenseController {

    private final LicenseService licenseService;
    private final LicenseValidationService licenseValidationService;
    private final LicenseRepository licenseRepository;
    private final LicenseEventRepository licenseEventRepository;

    @Value("${autohome.client.min-version}")
    private String minClientVersion;

    // ── Endpoints públicos (protegidos pelo ClientSecretFilter) ─────────────

    @PostMapping("/activate")
    public ResponseEntity<String> activate(@Valid @RequestBody LicenseActivateDTO request) {
        licenseService.activateLicense(request);
        return ResponseEntity.ok("ACTIVE");
    }

    @PostMapping("/validate")
    public ResponseEntity<LicenseStatusResponseDTO> validate(@Valid @RequestBody LicenseValidateDTO request) {
        return ResponseEntity.ok(licenseValidationService.validate(request));
    }

    /**
     * Heartbeat periódico do mod — registra sinal de vida da sessão.
     * Retorna status atual da licença para que o mod detecte revogações em tempo real.
     */
    @PostMapping("/heartbeat")
    public ResponseEntity<Map<String, String>> heartbeat(@Valid @RequestBody HeartbeatDTO request) {
        LicenseModel license = licenseRepository.findByLicenseHash(request.getLicenseKey())
                .orElse(null);

        if (license == null
                || license.getMinecraftAccount() == null
                || !license.getMinecraftAccount().getMinecraftUuid().equals(request.getMinecraftUuid())) {
            return ResponseEntity.ok(Map.of("status", "INVALID"));
        }

        if (license.getStatus() != LicenseStatus.ACTIVE) {
            return ResponseEntity.ok(Map.of("status", license.getStatus().name()));
        }

        // Registra o heartbeat no histórico
        licenseEventRepository.save(
                LicenseEventModel.builder()
                        .license(license)
                        .minecraftAccount(license.getMinecraftAccount())
                        .eventType(LicenseEventType.HEARTBEAT)
                        .build()
        );

        return ResponseEntity.ok(Map.of("status", "ACTIVE"));
    }

    // ── Endpoint de versão mínima ───────────────────────────────────────────

    @GetMapping("/version")
    public ResponseEntity<Map<String, String>> minVersion() {
        return ResponseEntity.ok(Map.of("minVersion", minClientVersion));
    }
}
