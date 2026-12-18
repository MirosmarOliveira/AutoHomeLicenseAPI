package br.com.autohome.mapper;

import br.com.autohome.dto.plan.PlanResponseDTO;
import br.com.autohome.model.PlanModel;
import org.springframework.stereotype.Component;

@Component
public class PlanMapper {
    public PlanResponseDTO toResponseDTO(PlanModel plan) {
        if (plan == null) {
            return null;
        }
        return PlanResponseDTO.builder()
                .id(plan.getId())
                .name(plan.getName())
                .description(plan.getDescription())
                .durationDays(plan.getDurationDays())
                .price(plan.getPrice())
                .active(plan.getActive())
                .createdAt(plan.getCreatedAt())
                .updatedAt(plan.getUpdatedAt())
                .build();
    }
}
