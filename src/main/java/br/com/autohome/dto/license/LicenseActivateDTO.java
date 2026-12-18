package br.com.autohome.dto.license;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LicenseActivateDTO {
    @NotBlank
    private String licenseKey;
    
    @NotBlank
    private String minecraftUuid;
    
    @NotBlank
    private String minecraftName;
}
