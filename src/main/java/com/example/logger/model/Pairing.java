package com.example.logger.model;

import com.example.logger.util.AppTime;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter @Setter @NoArgsConstructor
@Table(indexes = {
		// Two separate indexes: findByUser uses "requester = ? OR partner = ?",
		// and Postgres can combine single-column indexes for an OR
		@Index(name = "idx_pairing_requester", columnList = "requester_id"),
		@Index(name = "idx_pairing_partner", columnList = "partner_id")
})
public class Pairing
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "requester_id", nullable = false)
	private User requester;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "partner_id", nullable = true)
	private User partner;

	@Column(unique = true)
	private String inviteCode;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private PairingStatus status;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@PrePersist
	protected void onCreate()
	{
		this.createdAt = AppTime.now();
		if (status == null)
			status = PairingStatus.PENDING;
	}

	@Version
	private Long version;
}
