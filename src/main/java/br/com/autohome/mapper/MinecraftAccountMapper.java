package br.com.autohome.mapper;

import br.com.autohome.dto.minecraft.MinecraftAccountResponseDTO;
import br.com.autohome.model.MinecraftAccountModel;
import org.springframework.stereotype.Component;

@Component
public class MinecraftAccountMapper {
    public MinecraftAccountResponseDTO toResponseDTO(MinecraftAccountModel account) {
        if (account == null) {
            return null;
        }
        return MinecraftAccountResponseDTO.builder()
                .id(account.getId())
                .minecraftUuid(account.getMinecraftUuid())
                .minecraftName(account.getMinecraftName())
                .verified(account.getVerified())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .lastSeen(account.getLastSeen())
                .build();
    }
}
