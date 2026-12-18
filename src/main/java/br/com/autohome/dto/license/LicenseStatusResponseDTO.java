package br.com.autohome.dto.license;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Resposta de validação de licença enviada ao mod cliente.
 * Propositalmente mínima — não expõe dados do usuário, plano ou chave.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LicenseStatusResponseDTO {
    /** Status da licença: ACTIVE, EXPIRED, REVOKED, SUSPENDED, INVALID, ACCOUNT_MISMATCH */
    private String status;

    /** Mensagem legível ao usuário (exibida no chat do Minecraft). */
    private String message;

    /**
     * Data/hora de expiração em ISO-8601 (UTC), ou null se a licença não tiver prazo.
     * Enviada apenas quando status == ACTIVE para o mod calcular o tempo restante.
     */
    private String expiresAt;
}
