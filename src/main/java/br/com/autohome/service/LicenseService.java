package br.com.autohome.service;

import br.com.autohome.dto.license.LicenseActivateDTO;
import br.com.autohome.enums.LicenseStatus;
import br.com.autohome.model.LicenseModel;
import br.com.autohome.model.MinecraftAccountModel;
import br.com.autohome.model.PlanModel;
import br.com.autohome.model.UserModel;
import br.com.autohome.repository.LicenseRepository;
import br.com.autohome.repository.MinecraftAccountRepository;
import br.com.autohome.repository.PlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LicenseService {

    private final LicenseRepository licenseRepository;
    private final MinecraftAccountRepository minecraftAccountRepository;
    private final PlanRepository planRepository;

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int SEGMENT_LENGTH = 4;
    private static final int NUM_SEGMENTS = 4;
    private final SecureRandom secureRandom = new SecureRandom();

    public LicenseModel generateLicense(Long planId, Long userId) {
        PlanModel plan = planRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("Plan not found"));
        
        UserModel user = new UserModel();
        user.setId(userId);

        String rawKey = generateRawKey();
        String prefix = rawKey.substring(0, 8); // e.g. AHC-XXXX

        LicenseModel license = LicenseModel.builder()
                .licenseHash(rawKey) // Em um sistema real, o ideal seria guardar apenas o hash, e retornar a chave crua apenas uma vez. Para simplificar, estamos guardando a chave crua como hash e usando ela diretamente nas validações.
                .licensePrefix(prefix)
                .user(user)
                .plan(plan)
                .status(LicenseStatus.PENDING)
                .build();

        return licenseRepository.save(license);
    }

    private LocalDateTime calculateStackedExpiry(MinecraftAccountModel account, int durationDays) {
        LocalDateTime now = LocalDateTime.now();
        List<LicenseModel> activeLicenses = licenseRepository.findByMinecraftAccountId(account.getId()).stream()
                .filter(license -> license.getStatus() == LicenseStatus.ACTIVE && license.getExpiresAt() != null
                        && !license.getExpiresAt().isBefore(now))
                .toList();

        LocalDateTime baseExpiration = activeLicenses.stream()
                .map(LicenseModel::getExpiresAt)
                .max(LocalDateTime::compareTo)
                .orElse(now);

        LocalDateTime stackedExpiration = baseExpiration.plusDays(durationDays);

        if (!activeLicenses.isEmpty()) {
            for (LicenseModel activeLicense : activeLicenses) {
                activeLicense.setExpiresAt(stackedExpiration);
            }
            licenseRepository.saveAll(activeLicenses);
        }

        return stackedExpiration;
    }

    private String generateRawKey() {
        StringBuilder sb = new StringBuilder("AHC");
        for (int i = 0; i < NUM_SEGMENTS; i++) {
            sb.append("-");
            for (int j = 0; j < SEGMENT_LENGTH; j++) {
                sb.append(CHARACTERS.charAt(secureRandom.nextInt(CHARACTERS.length())));
            }
        }
        return sb.toString();
    }

    public void activateLicense(LicenseActivateDTO dto) {
        LicenseModel license = licenseRepository.findByLicenseHash(dto.getLicenseKey())
                .orElseThrow(() -> new RuntimeException("License not found"));

        if (license.getStatus() != LicenseStatus.PENDING) {
            throw new RuntimeException("License is not in PENDING state");
        }

        UserModel owner = license.getUser();

        // Obter ou criar a conta minecraft vinculada ao dono da licença.
        MinecraftAccountModel account = minecraftAccountRepository.findByMinecraftUuid(dto.getMinecraftUuid())
                .orElseGet(() -> {
                    MinecraftAccountModel newAccount = MinecraftAccountModel.builder()
                            .minecraftUuid(dto.getMinecraftUuid())
                            .minecraftName(dto.getMinecraftName())
                            .user(owner)
                            .verified(true)
                            .lastSeen(LocalDateTime.now())
                            .build();
                    return minecraftAccountRepository.save(newAccount);
                });

        if (account.getUser() != null && !account.getUser().getId().equals(owner.getId())) {
            throw new RuntimeException("This Minecraft account is bound to another user");
        }

        account.setUser(owner);
        account.setMinecraftName(dto.getMinecraftName());
        account.setVerified(true);
        account.setLastSeen(LocalDateTime.now());
        minecraftAccountRepository.save(account);

        license.setMinecraftAccount(account);
        license.setStatus(LicenseStatus.ACTIVE);
        license.setActivatedAt(LocalDateTime.now());
        license.setExpiresAt(calculateStackedExpiry(account, license.getPlan().getDurationDays()));

        licenseRepository.save(license);
    }
}
