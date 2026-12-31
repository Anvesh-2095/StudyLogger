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
		// Serves "all todos of this user" (todo list, partner view, streak)
		@Index(name = "idx_todo_user", columnList = "user_id")
})
public class Todo
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@Column(nullable = false)
	private String title;

	@Column(nullable = false)
	private boolean done;

	@Column
	private LocalDateTime doneAt; // set together with done

	@Column
	private LocalDate dueDate; // optional, unlike Target

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@PrePersist
	protected void onCreate()
	{
		this.createdAt = AppTime.now();
	}
}
