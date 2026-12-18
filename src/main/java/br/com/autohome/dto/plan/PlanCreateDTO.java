package br.com.autohome.dto.plan;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlanCreateDTO {
    @NotBlank
    private String name;

    private String description;

    @NotNull
    private Integer durationDays;

    @NotNull
    private BigDecimal price;
}
