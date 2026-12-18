package br.com.autohome.dto.license;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LicenseGenerateDTO {
    @NotNull
    private Long planId;

    @NotNull
    private Long userId;
}
