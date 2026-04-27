package re.miniprj.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import re.todo_app.model.entity.Todo;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {
}