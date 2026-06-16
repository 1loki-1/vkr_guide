package diplom.vkr_guide.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import diplom.vkr_guide.entity.Student;
import diplom.vkr_guide.security.AppUserDetails;
import diplom.vkr_guide.service.ApplicationService;
import diplom.vkr_guide.service.AssignmentService;
import diplom.vkr_guide.service.CurrentUserService;
import diplom.vkr_guide.service.ProgressCheckService;
import diplom.vkr_guide.service.StudentGradeService;
import diplom.vkr_guide.service.TeacherCatalogService;
import diplom.vkr_guide.service.TopicService;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final CurrentUserService currentUserService;
    private final TeacherCatalogService teacherCatalogService;
    private final ApplicationService applicationService;
    private final AssignmentService assignmentService;
    private final TopicService topicService;
    private final ProgressCheckService progressCheckService;

    public StudentController(CurrentUserService currentUserService,
                             TeacherCatalogService teacherCatalogService,
                             ApplicationService applicationService,
                             AssignmentService assignmentService,
                             TopicService topicService,
                             ProgressCheckService progressCheckService,
                             StudentGradeService studentGradeService) {
        this.currentUserService = currentUserService;
        this.teacherCatalogService = teacherCatalogService;
        this.applicationService = applicationService;
        this.assignmentService = assignmentService;
        this.topicService = topicService;
        this.progressCheckService = progressCheckService;
    }

    @GetMapping
    public String dashboard(Model model) {
        Student student = currentUserService.currentStudent();
        AppUserDetails user = currentUserService.current();

        model.addAttribute("user", user);
        model.addAttribute("student", student);
        model.addAttribute("assignment", assignmentService.findByStudent(student).orElse(null));
        model.addAttribute("applications", applicationService.findByStudent(student));
        model.addAttribute("topic", topicService.findByStudent(student).orElse(null));
        model.addAttribute("progressChecks", progressCheckService.findByStudent(student));
        model.addAttribute("hasAssignment", assignmentService.hasAssignment(student));

        return "student/dashboard";
    }

    @GetMapping("/teachers")
    public String teachers(Model model) {
        Student student = currentUserService.currentStudent();

        model.addAttribute("user", currentUserService.current());
        model.addAttribute("student", student);
        model.addAttribute("teachers", teacherCatalogService.findAllWithSlots());
        model.addAttribute("hasAssignment", assignmentService.hasAssignment(student));

        return "student/teachers";
    }

    @PostMapping("/apply")
    public String apply(@RequestParam Integer teacherId,
                        RedirectAttributes redirectAttributes) {
        try {
            applicationService.submitApplication(currentUserService.currentStudent(), teacherId);
            redirectAttributes.addFlashAttribute("successMessage", "Заявка отправлена");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/student/teachers";
    }

    @GetMapping("/topic")
    public String topicForm(Model model) {
        Student student = currentUserService.currentStudent();

        model.addAttribute("user", currentUserService.current());
        model.addAttribute("student", student);

        if (!assignmentService.hasAssignment(student)) {
            model.addAttribute("warningMessage", "Сначала необходимо выбрать научного руководителя");
            return "student/topic";
        }

        model.addAttribute("topic", topicService.findByStudent(student).orElse(null));
        model.addAttribute("assignment", assignmentService.findByStudent(student).orElse(null));
        model.addAttribute("topicHistory", topicService.findHistoryByStudent(student));

        return "student/topic";
    }

    @PostMapping("/topic")
    public String saveTopic(@RequestParam String title,
                            @RequestParam(required = false) String description,
                            RedirectAttributes redirectAttributes) {
        try {
            topicService.submitOrUpdateTopic(currentUserService.currentStudent(), title, description);
            redirectAttributes.addFlashAttribute("successMessage", "Тема диплома отправлена на согласование");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/student/topic";
    }

    @GetMapping("/progress")
    public String progress(Model model) {
        Student student = currentUserService.currentStudent();

        model.addAttribute("user", currentUserService.current());
        model.addAttribute("student", student);
        model.addAttribute("progressChecks", progressCheckService.findByStudent(student));

        return "student/progress";
    }
}