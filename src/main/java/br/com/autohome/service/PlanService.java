package br.com.autohome.service;

import br.com.autohome.model.PlanModel;
import br.com.autohome.repository.PlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanService {
    
    private final PlanRepository planRepository;

    public List<PlanModel> getActivePlans() {
        return planRepository.findByActiveTrue();
    }

    public PlanModel createPlan(br.com.autohome.dto.plan.PlanCreateDTO request) {
        PlanModel plan = PlanModel.builder()
                .name(request.getName())
                .description(request.getDescription())
                .durationDays(request.getDurationDays())
                .price(request.getPrice())
                .active(true)
                .build();
        return planRepository.save(plan);
    }
}
