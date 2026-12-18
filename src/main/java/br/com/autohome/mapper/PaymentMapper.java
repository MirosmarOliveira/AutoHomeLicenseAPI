package br.com.autohome.mapper;

import br.com.autohome.dto.payment.PaymentResponseDTO;
import br.com.autohome.model.PaymentModel;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {
    public PaymentResponseDTO toResponseDTO(PaymentModel payment) {
        if (payment == null) {
            return null;
        }
        return PaymentResponseDTO.builder()
                .id(payment.getId())
                .provider(payment.getProvider())
                .providerPaymentId(payment.getProviderPaymentId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus())
                .createdAt(payment.getCreatedAt())
                .paidAt(payment.getPaidAt())
                .build();
    }
}
