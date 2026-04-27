package re.miniprj.model.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "todos")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Todo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "{todo.content.notblank}")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @NotNull(message = "{todo.dueDate.notnull}")
    @FutureOrPresent(message = "{todo.dueDate.futureOrPresent}")
    @Column(nullable = false)
    private LocalDate dueDate;

    @NotBlank(message = "{todo.status.notblank}")
    @Column(nullable = false)
    private String status;

    @NotBlank(message = "{todo.priority.notblank}")
    @Column(nullable = false)
    private String priority;
}
