package br.com.autohome.model;

import br.com.autohome.enums.LicenseEventType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "license_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LicenseEventModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "license_id", nullable = false)
    private LicenseModel license;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "minecraft_account_id")
    private MinecraftAccountModel minecraftAccount;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private LicenseEventType eventType;

    @Column(name = "ip_hash")
    private String ipHash;

    @Column(columnDefinition = "TEXT")
    private String metadata;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
