package br.com.autohome.repository;

import br.com.autohome.model.MinecraftAccountModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MinecraftAccountRepository extends JpaRepository<MinecraftAccountModel, Long> {
    Optional<MinecraftAccountModel> findByMinecraftUuid(String minecraftUuid);
    List<MinecraftAccountModel> findByUserId(Long userId);
    boolean existsByMinecraftUuid(String minecraftUuid);
}
