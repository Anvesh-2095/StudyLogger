package com.example.logger.model;

import com.example.logger.util.AppTime;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter @Setter @NoArgsConstructor
@Table(indexes = {
		// Serves findByUserAndDateBetween... and the streak's distinct-dates query
		@Index(name = "idx_study_log_user_date", columnList = "user_id, date")
})
public class StudyLog
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@Column(nullable = false)
	private LocalDate date;

	@Column(nullable = false)
	private String subject;

	@Column
	private Integer minutes;

	@Column
	private Integer count;

	@Column
	private String unit;

	@Column(columnDefinition = "TEXT")
	private String notes;

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@PrePersist
	protected void onCreate()
	{
		createdAt = AppTime.now();
	}
}
