package br.com.autohome.controller;

import br.com.autohome.dto.license.LicenseGenerateDTO;
import br.com.autohome.dto.plan.PlanCreateDTO;
import br.com.autohome.model.LicenseModel;
import br.com.autohome.model.PlanModel;
import br.com.autohome.service.LicenseService;
import br.com.autohome.service.PlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final PlanService planService;
    private final LicenseService licenseService;

    @PostMapping("/plans")
    public ResponseEntity<PlanModel> createPlan(@Valid @RequestBody PlanCreateDTO request) {
        return ResponseEntity.ok(planService.createPlan(request));
    }

    @PostMapping("/licenses/generate")
    public ResponseEntity<LicenseModel> generateLicense(@Valid @RequestBody LicenseGenerateDTO request) {
        return ResponseEntity.ok(licenseService.generateLicense(request.getPlanId(), request.getUserId()));
    }
}
