package br.com.autohome.mapper;

import br.com.autohome.dto.license.LicenseResponseDTO;
import br.com.autohome.model.LicenseModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LicenseMapper {
    
    private final PlanMapper planMapper;
    private final MinecraftAccountMapper minecraftAccountMapper;

    public LicenseResponseDTO toResponseDTO(LicenseModel license) {
        if (license == null) {
            return null;
        }
        return LicenseResponseDTO.builder()
                .id(license.getId())
                .licensePrefix(license.getLicensePrefix())
                .plan(planMapper.toResponseDTO(license.getPlan()))
                .minecraftAccount(minecraftAccountMapper.toResponseDTO(license.getMinecraftAccount()))
                .status(license.getStatus())
                .createdAt(license.getCreatedAt())
                .activatedAt(license.getActivatedAt())
                .expiresAt(license.getExpiresAt())
                .revokedAt(license.getRevokedAt())
                .updatedAt(license.getUpdatedAt())
                .build();
    }
}
