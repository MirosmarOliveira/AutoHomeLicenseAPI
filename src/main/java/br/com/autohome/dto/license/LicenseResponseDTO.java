package br.com.autohome.dto.license;

import br.com.autohome.dto.minecraft.MinecraftAccountResponseDTO;
import br.com.autohome.dto.plan.PlanResponseDTO;
import br.com.autohome.enums.LicenseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LicenseResponseDTO {
    private Long id;
    private String licensePrefix;
    private PlanResponseDTO plan;
    private MinecraftAccountResponseDTO minecraftAccount;
    private LicenseStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime activatedAt;
    private LocalDateTime expiresAt;
    private LocalDateTime revokedAt;
    private LocalDateTime updatedAt;
}
