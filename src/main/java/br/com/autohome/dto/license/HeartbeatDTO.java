package br.com.autohome.dto.license;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payload do endpoint /api/v1/licenses/heartbeat.
 * Intencionalmente mínimo — apenas o necessário para identificar a sessão ativa.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HeartbeatDTO {
    @NotBlank
    private String licenseKey;

    @NotBlank
    private String minecraftUuid;
}
