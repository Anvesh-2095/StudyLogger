package com.example.logger.service;

import com.example.logger.model.Todo;
import com.example.logger.model.User;
import com.example.logger.repository.TodoRepository;
import com.example.logger.util.AppTime;
import com.example.logger.util.TextUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TodoService
{
	private final TodoRepository todoRepository;

	public Todo addTodo(User user, String title, LocalDate dueDate)
	{
		if (title == null || title.isBlank())
			throw new IllegalArgumentException("Title cannot be empty");

		Todo todo = new Todo();
		todo.setUser(user);
		todo.setTitle(TextUtils.blankToNull(title));
		todo.setDueDate(dueDate);

		return todoRepository.save(todo);
	}

	public List<Todo> getTodos(User user)
	{
		return todoRepository.findAllByUserOrderByDoneAscDueDateAscCreatedAtAsc(user);
	}

	public void toggleDone(User user, Long todoId)
	{
		Todo todo = findOwned(user, todoId);

		if (todo.isDone())
		{
			todo.setDone(false);
			todo.setDoneAt(null);
		}
		else
		{
			todo.setDone(true);
			todo.setDoneAt(AppTime.now());
		}

		todoRepository.save(todo);
	}

	public void deleteTodo(User user, Long todoId)
	{
		todoRepository.delete(findOwned(user, todoId));
	}

	// Same message for "doesn't exist" and "not yours", so ids can't be probed
	private Todo findOwned(User user, Long todoId)
	{
		Todo todo = todoRepository.findById(todoId)
								.orElseThrow(() -> new IllegalArgumentException("Todo not found"));

		if (!todo.getUser().getId().equals(user.getId()))
			throw new IllegalArgumentException("Todo not found");

		return todo;
	}
}
