package re.miniprj.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import re.todo_app.model.entity.Todo;
import re.todo_app.repository.TodoRepository;

@Controller
public class TodoController {

    private final TodoRepository todoRepository;

    public TodoController(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    // =========================
    // WELCOME - NHẬP TÊN CHỦ SỞ HỮU
    // =========================

    @GetMapping({"/", "/welcome"})
    public String showWelcomePage() {
        return "welcome";
    }

    @PostMapping("/save-owner")
    public String saveOwnerName(@RequestParam("ownerName") String ownerName,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {

        /*
         * Không cho nhập tên trống.
         * Đáp ứng yêu cầu: Nhập tên trống không được cho qua.
         */
        if (ownerName == null || ownerName.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Tên chủ sở hữu không được để trống");
            return "redirect:/welcome";
        }

        /*
         * Lưu tên chủ sở hữu vào HttpSession.
         * Không dùng biến toàn cục trong Controller.
         */
        session.setAttribute("ownerName", ownerName.trim());

        return "redirect:/todos";
    }

    // =========================
    // READ - HIỂN THỊ DANH SÁCH TODO
    // =========================

    @GetMapping("/todos")
    public String listTodos(Model model, HttpSession session) {

        Object ownerName = session.getAttribute("ownerName");

        /*
         * Bảo mật mức thấp:
         * Nếu người dùng vào thẳng /todos mà chưa nhập tên thì redirect về /welcome.
         */
        if (ownerName == null) {
            return "redirect:/welcome";
        }

        model.addAttribute("ownerName", ownerName);
        model.addAttribute("todos", todoRepository.findAll());

        return "todo-list";
    }

    // =========================
    // CREATE - HIỂN THỊ FORM THÊM MỚI
    // =========================

    @GetMapping("/todos/add")
    public String showAddForm(Model model, HttpSession session) {

        if (session.getAttribute("ownerName") == null) {
            return "redirect:/welcome";
        }

        model.addAttribute("todo", new Todo());

        return "todo-form";
    }

    // =========================
    // CREATE + UPDATE - XỬ LÝ LƯU TODO
    // =========================

    @PostMapping("/todos/save")
    public String saveTodo(@Valid @ModelAttribute("todo") Todo todo,
                           BindingResult bindingResult,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {

        if (session.getAttribute("ownerName") == null) {
            return "redirect:/welcome";
        }

        /*
         * BindingResult phải đặt ngay sau @Valid.
         * Nếu có lỗi validation thì trả lại form.
         */
        if (bindingResult.hasErrors()) {
            return "todo-form";
        }

        /*
         * save() dùng được cho cả thêm mới và cập nhật.
         * Nếu id == null: Hibernate thêm mới.
         * Nếu id đã tồn tại: Hibernate cập nhật.
         */
        todoRepository.save(todo);

        if (todo.getId() == null) {
            redirectAttributes.addFlashAttribute("success", "Thêm task thành công");
        } else {
            redirectAttributes.addFlashAttribute("success", "Cập nhật task thành công");
        }

        return "redirect:/todos";
    }

    // =========================
    // UPDATE - HIỂN THỊ FORM SỬA
    // =========================

    @GetMapping("/todos/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id,
                               Model model,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {

        if (session.getAttribute("ownerName") == null) {
            return "redirect:/welcome";
        }

        Todo todo = todoRepository.findById(id).orElse(null);

        if (todo == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy task có ID = " + id);
            return "redirect:/todos";
        }

        model.addAttribute("todo", todo);

        return "todo-form";
    }

    // =========================
    // DELETE - XÓA TODO
    // =========================

    @PostMapping("/todos/delete/{id}")
    public String deleteTodo(@PathVariable("id") Long id,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {

        if (session.getAttribute("ownerName") == null) {
            return "redirect:/welcome";
        }

        if (!todoRepository.existsById(id)) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy task cần xóa");
            return "redirect:/todos";
        }

        todoRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Xóa task thành công");

        return "redirect:/todos";
    }
}