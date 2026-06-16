package diplom.vkr_guide.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import diplom.vkr_guide.entity.Student;
import diplom.vkr_guide.entity.Teacher;
import diplom.vkr_guide.model.TopicStatus;
import diplom.vkr_guide.repository.StudentRepository;
import diplom.vkr_guide.service.ApplicationService;
import diplom.vkr_guide.service.AssignmentService;
import diplom.vkr_guide.service.CurrentUserService;
import diplom.vkr_guide.service.ProgressCheckService;
import diplom.vkr_guide.service.StudentGradeService;
import diplom.vkr_guide.service.TopicService;

@Controller
@RequestMapping("/teacher")
public class TeacherController {

    private final CurrentUserService currentUserService;
    private final ApplicationService applicationService;
    private final AssignmentService assignmentService;
    private final TopicService topicService;
    private final ProgressCheckService progressCheckService;
    private final StudentRepository studentRepository;

    public TeacherController(CurrentUserService currentUserService,
                             ApplicationService applicationService,
                             AssignmentService assignmentService,
                             TopicService topicService,
                             ProgressCheckService progressCheckService,
                             StudentGradeService studentGradeService,
                             StudentRepository studentRepository) {
        this.currentUserService = currentUserService;
        this.applicationService = applicationService;
        this.assignmentService = assignmentService;
        this.topicService = topicService;
        this.progressCheckService = progressCheckService;
        this.studentRepository = studentRepository;
    }

    @GetMapping
    public String dashboard(Model model) {
        Teacher teacher = currentUserService.currentTeacher();

        model.addAttribute("user", currentUserService.current());
        model.addAttribute("teacher", teacher);
        model.addAttribute("pendingApplications", applicationService.findPendingByTeacher(teacher));
        model.addAttribute("assignments", assignmentService.findByTeacher(teacher));
        model.addAttribute("topics", topicService.findByTeacher(teacher));

        return "teacher/dashboard";
    }

    @GetMapping("/applications")
    public String applications(Model model) {
        Teacher teacher = currentUserService.currentTeacher();

        model.addAttribute("user", currentUserService.current());
        model.addAttribute("teacher", teacher);
        model.addAttribute("applications", applicationService.findAllByTeacher(teacher));

        return "teacher/applications";
    }

    @PostMapping("/applications/accept")
    public String accept(@RequestParam Integer applicationId,
                         RedirectAttributes redirectAttributes) {
        try {
            applicationService.acceptApplication(applicationId, currentUserService.currentTeacher());
            redirectAttributes.addFlashAttribute("successMessage", "Заявка принята, студент закреплён");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/teacher/applications";
    }

    @PostMapping("/applications/reject")
    public String reject(@RequestParam Integer applicationId,
                         RedirectAttributes redirectAttributes) {
        try {
            applicationService.rejectApplication(applicationId, currentUserService.currentTeacher());
            redirectAttributes.addFlashAttribute("successMessage", "Заявка отклонена");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/teacher/applications";
    }

    @GetMapping("/topics")
    public String topics(Model model) {
        Teacher teacher = currentUserService.currentTeacher();

        model.addAttribute("user", currentUserService.current());
        model.addAttribute("teacher", teacher);
        model.addAttribute("topics", topicService.findByTeacher(teacher));
        model.addAttribute("topicStatuses", TopicStatus.values());

        return "teacher/topics";
    }

    @PostMapping("/topics/update")
    public String updateTopic(@RequestParam Integer topicId,
                              @RequestParam TopicStatus status,
                              @RequestParam(required = false) String comment,
                              RedirectAttributes redirectAttributes) {
        try {
            topicService.updateTopicByTeacher(topicId, currentUserService.currentTeacher(), status, comment);
            redirectAttributes.addFlashAttribute("successMessage", "Тема обновлена");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/teacher/topics";
    }

    @GetMapping("/progress")
    public String progress(Model model) {
        Teacher teacher = currentUserService.currentTeacher();

        model.addAttribute("user", currentUserService.current());
        model.addAttribute("teacher", teacher);
        model.addAttribute("assignments", assignmentService.findByTeacher(teacher));
        model.addAttribute("progressChecks", progressCheckService.findByTeacher(teacher));

        return "teacher/progress";
    }

    @PostMapping("/progress")
    public String addProgress(@RequestParam Integer studentId,
                              @RequestParam String comment,
                              RedirectAttributes redirectAttributes) {
        try {
            progressCheckService.addProgressCheck(currentUserService.currentTeacher(), studentId, comment);
            redirectAttributes.addFlashAttribute("successMessage", "Процентовка добавлена");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/teacher/progress";
    }

    @GetMapping("/students/{studentId}")
    public String studentProfile(@PathVariable Integer studentId,
                                 Model model) {
        Teacher teacher = currentUserService.currentTeacher();

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Студент не найден"));

        model.addAttribute("user", currentUserService.current());
        model.addAttribute("teacher", teacher);
        model.addAttribute("student", student);
        model.addAttribute("assignment", assignmentService.findByStudent(student).orElse(null));
        model.addAttribute("applications", applicationService.findByStudent(student));
        model.addAttribute("topic", topicService.findByStudent(student).orElse(null));
        model.addAttribute("progressChecks", progressCheckService.findByStudent(student));

        return "teacher/student-profile";
    }
}