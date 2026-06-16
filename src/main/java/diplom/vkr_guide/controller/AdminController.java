package diplom.vkr_guide.controller;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.TableWidthType;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import diplom.vkr_guide.entity.Assignment;
import diplom.vkr_guide.entity.ProgressCheck;
import diplom.vkr_guide.entity.Student;
import diplom.vkr_guide.entity.Teacher;
import diplom.vkr_guide.entity.Topic;
import diplom.vkr_guide.model.AdminReportRow;
import diplom.vkr_guide.repository.AssignmentRepository;
import diplom.vkr_guide.repository.ProgressCheckRepository;
import diplom.vkr_guide.repository.StudentRepository;
import diplom.vkr_guide.repository.TeacherRepository;
import diplom.vkr_guide.repository.TopicRepository;
import diplom.vkr_guide.security.AppUserDetails;

@Controller
public class AdminController {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final AssignmentRepository assignmentRepository;
    private final TopicRepository topicRepository;
    private final ProgressCheckRepository progressCheckRepository;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public AdminController(StudentRepository studentRepository,
                           TeacherRepository teacherRepository,
                           AssignmentRepository assignmentRepository,
                           TopicRepository topicRepository,
                           ProgressCheckRepository progressCheckRepository) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.assignmentRepository = assignmentRepository;
        this.topicRepository = topicRepository;
        this.progressCheckRepository = progressCheckRepository;
    }

    @GetMapping("/admin")
    public String dashboard(@AuthenticationPrincipal AppUserDetails user, Model model) {
        model.addAttribute("user", user);
        model.addAttribute("studentsCount", studentRepository.count());
        model.addAttribute("teachersCount", teacherRepository.count());
        return "admin/dashboard";
    }

    @GetMapping("/admin/students")
    public String students(@AuthenticationPrincipal AppUserDetails user, Model model) {
        model.addAttribute("user", user);
        model.addAttribute("students", studentRepository.findAll());
        return "admin/students";
    }

    @GetMapping("/admin/teachers")
    public String teachers(@AuthenticationPrincipal AppUserDetails user, Model model) {
        model.addAttribute("user", user);
        model.addAttribute("teachers", teacherRepository.findAll());
        return "admin/teachers";
    }

    @GetMapping("/admin/students/{id}")
    public String studentProfile(@PathVariable Integer id,
                                 @AuthenticationPrincipal AppUserDetails user,
                                 Model model) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Студент не найден"));

        model.addAttribute("user", user);
        model.addAttribute("student", student);
        model.addAttribute("assignment", assignmentRepository.findByStudent(student).orElse(null));
        model.addAttribute("topic", topicRepository.findByStudent(student).orElse(null));
        model.addAttribute("teachers", teacherRepository.findAll());

        return "admin/student-profile";
    }

    @GetMapping("/admin/teachers/{id}")
    public String teacherProfile(@PathVariable Integer id,
                                 @AuthenticationPrincipal AppUserDetails user,
                                 Model model) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Преподаватель не найден"));

        model.addAttribute("user", user);
        model.addAttribute("teacher", teacher);
        model.addAttribute("assignments", assignmentRepository.findByTeacher(teacher));
        model.addAttribute("topics", topicRepository.findByTeacher(teacher));

        return "admin/teacher-profile";
    }

   @PostMapping("/admin/teachers/{id}/slots")
public String updateTeacherSlots(@PathVariable Integer id,
                                 @RequestParam Integer totalSlots,
                                 RedirectAttributes redirectAttributes) {
    Teacher teacher = teacherRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Преподаватель не найден"));

    teacher.setTotalSlots(totalSlots);
    recalculateAvailableSlots(teacher);

    redirectAttributes.addFlashAttribute("successMessage", "Количество мест обновлено");
    return "redirect:/admin/teachers/" + id;
}

   @Transactional
@PostMapping("/admin/students/{id}/assignment")
public String changeAssignment(@PathVariable Integer id,
                               @RequestParam Integer teacherId,
                               RedirectAttributes redirectAttributes) {
    Student student = studentRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Студент не найден"));

    Teacher newTeacher = teacherRepository.findById(teacherId)
            .orElseThrow(() -> new IllegalArgumentException("Преподаватель не найден"));

    Assignment assignment = assignmentRepository.findByStudent(student)
            .orElse(new Assignment());

    Teacher oldTeacher = assignment.getTeacher();

    assignment.setStudent(student);
    assignment.setTeacher(newTeacher);
    assignment.setDate(LocalDateTime.now());

    assignmentRepository.save(assignment);

    if (oldTeacher != null) {
        recalculateAvailableSlots(oldTeacher);
    }

    recalculateAvailableSlots(newTeacher);

    redirectAttributes.addFlashAttribute("successMessage", "Научный руководитель изменён");
    return "redirect:/admin/students/" + id;
}

    @Transactional
    @PostMapping("/admin/students/{id}/unassign")
public String unassignStudent(@PathVariable Integer id,
                              RedirectAttributes redirectAttributes) {
    Student student = studentRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Студент не найден"));

    assignmentRepository.findByStudent(student).ifPresent(assignment -> {
        Teacher teacher = assignment.getTeacher();
        assignmentRepository.delete(assignment);

        if (teacher != null) {
            recalculateAvailableSlots(teacher);
        }
    });

    redirectAttributes.addFlashAttribute("successMessage", "Студент откреплён от научного руководителя");
    return "redirect:/admin/students/" + id;
}

    @GetMapping("/admin/progress")
    public String adminProgress(@AuthenticationPrincipal AppUserDetails user, Model model) {
        model.addAttribute("user", user);
        model.addAttribute("assignments", assignmentRepository.findAllByOrderByStudentLastNameAscStudentFirstNameAsc());
        model.addAttribute("checks", progressCheckRepository.findAll());
        return "admin/progress";
    }

    @PostMapping("/admin/progress")
    public String addAdminProgress(@RequestParam Integer studentId,
                                   @RequestParam String comment,
                                   RedirectAttributes redirectAttributes) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Студент не найден"));

        Assignment assignment = assignmentRepository.findByStudent(student)
                .orElseThrow(() -> new IllegalStateException("Студент не закреплён за научным руководителем"));

        ProgressCheck check = new ProgressCheck();
        check.setStudent(student);
        check.setTeacher(assignment.getTeacher());
        check.setDate(LocalDateTime.now());
        check.setComment(comment);

        progressCheckRepository.save(check);

        redirectAttributes.addFlashAttribute("successMessage", "Процентовка добавлена");
        return "redirect:/admin/progress";
    }

    @GetMapping("/admin/reports")
    public String reports(@AuthenticationPrincipal AppUserDetails user, Model model) {
        model.addAttribute("user", user);
        model.addAttribute("teachers", teacherRepository.findAll());
        model.addAttribute("assignments", assignmentRepository.findAllByOrderByStudentLastNameAscStudentFirstNameAsc());
        model.addAttribute("topicRows", buildTopicRows());
        return "admin/reports";
    }

    @GetMapping("/admin/reports/teachers/csv")
    public ResponseEntity<byte[]> downloadTeachersCsv() {
        StringBuilder csv = new StringBuilder();
        csv.append('\uFEFF');
        csv.append("Преподаватель;Кафедра;Всего мест;Осталось мест;Занято мест\n");

        for (Teacher teacher : teacherRepository.findAll()) {
            int total = safeNumber(teacher.getTotalSlots());
            int occupied = (int) assignmentRepository.countByTeacher(teacher);
            int available = Math.max(total - occupied, 0);

            csv.append(escapeCsv(teacher.getFullName())).append(";");
            csv.append(escapeCsv(teacher.getDepartment())).append(";");
            csv.append(total).append(";");
            csv.append(available).append(";");
            csv.append(occupied).append("\n");
        }

        return download(csv.toString(), "otchet_mesta_prepodavatelei.csv", "text/csv");
    }

    @GetMapping("/admin/reports/teachers/docx")
    public ResponseEntity<byte[]> downloadTeachersDocx() throws Exception {
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            createHeader(document);
            createTitle(document, "ОТЧЁТ", "о распределении мест научных руководителей");

            XWPFTable table = document.createTable();
            table.setWidthType(TableWidthType.PCT);
            table.setWidth("100%");

            table.getRow(0).getCell(0).setText("Преподаватель");
            table.getRow(0).addNewTableCell().setText("Кафедра");
            table.getRow(0).addNewTableCell().setText("Всего мест");
            table.getRow(0).addNewTableCell().setText("Осталось мест");
            table.getRow(0).addNewTableCell().setText("Занято мест");

            for (Teacher teacher : teacherRepository.findAll()) {
                int total = safeNumber(teacher.getTotalSlots());
int occupied = (int) assignmentRepository.countByTeacher(teacher);
int available = Math.max(total - occupied, 0);

                var row = table.createRow();
                row.getCell(0).setText(teacher.getFullName());
                row.getCell(1).setText(teacher.getDepartment());
                row.getCell(2).setText(String.valueOf(total));
                row.getCell(3).setText(String.valueOf(available));
                row.getCell(4).setText(String.valueOf(occupied));
            }

            createFooterDate(document);
            document.write(out);

            return downloadDocx(out.toByteArray(), "otchet_mesta_prepodavatelei.docx");
        }
    }

    @GetMapping("/admin/reports/assignments/csv")
    public ResponseEntity<byte[]> downloadAssignmentsCsv() {
        StringBuilder csv = new StringBuilder();
        csv.append('\uFEFF');
        csv.append("Научный руководитель;Кафедра;Студент;Группа;Дата закрепления\n");

        for (Assignment assignment : assignmentRepository.findAllByOrderByStudentLastNameAscStudentFirstNameAsc()) {
            csv.append(escapeCsv(assignment.getTeacher().getFullName())).append(";");
            csv.append(escapeCsv(assignment.getTeacher().getDepartment())).append(";");
            csv.append(escapeCsv(assignment.getStudent().getFullName())).append(";");
            csv.append(escapeCsv(assignment.getStudent().getGroupName())).append(";");
            csv.append(escapeCsv(formatDate(assignment))).append("\n");
        }

        return download(csv.toString(), "vedomost_zakrepleniya_studentov.csv", "text/csv");
    }

    @GetMapping("/admin/reports/assignments/docx")
    public ResponseEntity<byte[]> downloadAssignmentsDocx() throws Exception {
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            createHeader(document);
            createTitle(document, "ВЕДОМОСТЬ", "закрепления студентов за научными руководителями");

            XWPFTable table = document.createTable();
            table.setWidthType(TableWidthType.PCT);
            table.setWidth("100%");

            table.getRow(0).getCell(0).setText("Научный руководитель");
            table.getRow(0).addNewTableCell().setText("Кафедра");
            table.getRow(0).addNewTableCell().setText("Студент");
            table.getRow(0).addNewTableCell().setText("Группа");
            table.getRow(0).addNewTableCell().setText("Дата закрепления");

            for (Assignment assignment : assignmentRepository.findAllByOrderByStudentLastNameAscStudentFirstNameAsc()) {
                var row = table.createRow();
                row.getCell(0).setText(assignment.getTeacher().getFullName());
                row.getCell(1).setText(assignment.getTeacher().getDepartment());
                row.getCell(2).setText(assignment.getStudent().getFullName());
                row.getCell(3).setText(assignment.getStudent().getGroupName());
                row.getCell(4).setText(formatDate(assignment));
            }

            createFooterDate(document);
            document.write(out);

            return downloadDocx(out.toByteArray(), "vedomost_zakrepleniya_studentov.docx");
        }
    }

    @GetMapping("/admin/reports/topics/csv")
    public ResponseEntity<byte[]> downloadTopicsCsv() {
        StringBuilder csv = new StringBuilder();
        csv.append('\uFEFF');
        csv.append("Научный руководитель;Кафедра;Студент;Группа;Тема дипломной работы;Дата закрепления\n");

        for (AdminReportRow row : buildTopicRows()) {
            csv.append(escapeCsv(row.getTeacherName())).append(";");
            csv.append(escapeCsv(row.getDepartment())).append(";");
            csv.append(escapeCsv(row.getStudentName())).append(";");
            csv.append(escapeCsv(row.getGroupName())).append(";");
            csv.append(escapeCsv(row.getTopicTitle())).append(";");
            csv.append(escapeCsv(row.getAssignmentDate())).append("\n");
        }

        return download(csv.toString(), "svodnaya_vedomost_vkr.csv", "text/csv");
    }

    @GetMapping("/admin/reports/topics/docx")
    public ResponseEntity<byte[]> downloadTopicsDocx() throws Exception {
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            createHeader(document);
            createTitle(document, "СВОДНАЯ ВЕДОМОСТЬ", "студентов, научных руководителей и тем ВКР");

            XWPFTable table = document.createTable();
            table.setWidthType(TableWidthType.PCT);
            table.setWidth("100%");

            table.getRow(0).getCell(0).setText("Научный руководитель");
            table.getRow(0).addNewTableCell().setText("Кафедра");
            table.getRow(0).addNewTableCell().setText("Студент");
            table.getRow(0).addNewTableCell().setText("Группа");
            table.getRow(0).addNewTableCell().setText("Тема ВКР");
            table.getRow(0).addNewTableCell().setText("Дата закрепления");

            for (AdminReportRow row : buildTopicRows()) {
                var tableRow = table.createRow();
                tableRow.getCell(0).setText(row.getTeacherName());
                tableRow.getCell(1).setText(row.getDepartment());
                tableRow.getCell(2).setText(row.getStudentName());
                tableRow.getCell(3).setText(row.getGroupName());
                tableRow.getCell(4).setText(row.getTopicTitle());
                tableRow.getCell(5).setText(row.getAssignmentDate());
            }

            createFooterDate(document);
            document.write(out);

            return downloadDocx(out.toByteArray(), "svodnaya_vedomost_vkr.docx");
        }
    }

    private List<AdminReportRow> buildTopicRows() {
        return assignmentRepository.findAllByOrderByStudentLastNameAscStudentFirstNameAsc()
                .stream()
                .map(assignment -> {
                    Student student = assignment.getStudent();
                    Teacher teacher = assignment.getTeacher();

                    String topicTitle = topicRepository.findByStudent(student)
                            .map(Topic::getTitle)
                            .orElse("-");

                    return new AdminReportRow(
                            student.getFullName(),
                            student.getGroupName(),
                            teacher.getFullName(),
                            teacher.getDepartment(),
                            topicTitle,
                            formatDate(assignment)
                    );
                })
                .toList();
    }

    private void createHeader(XWPFDocument document) {
        XWPFParagraph header = document.createParagraph();
        header.setAlignment(ParagraphAlignment.RIGHT);

        XWPFRun run = header.createRun();
        run.setText("ФГБОУ ВО «ЯГТУ»");
        run.addBreak();
        run.setText("ИС «Назначение НР»");
        run.setFontSize(10);
    }

    private void createTitle(XWPFDocument document, String mainTitle, String subtitle) {
        XWPFParagraph title = document.createParagraph();
        title.setAlignment(ParagraphAlignment.CENTER);

        XWPFRun run = title.createRun();
        run.setText(mainTitle);
        run.addBreak();
        run.setText(subtitle);
        run.setBold(true);
        run.setFontSize(14);

        XWPFParagraph empty = document.createParagraph();
        empty.createRun().addBreak();
    }

    private void createFooterDate(XWPFDocument document) {
        XWPFParagraph dateParagraph = document.createParagraph();
        dateParagraph.setAlignment(ParagraphAlignment.RIGHT);

        XWPFRun run = dateParagraph.createRun();
        run.addBreak();
        run.setText("Дата формирования отчёта: " + LocalDateTime.now().format(formatter));
        run.setFontSize(10);
    }

    private String formatDate(Assignment assignment) {
        return assignment.getDate() != null ? assignment.getDate().format(formatter) : "-";
    }

    private int safeNumber(Integer value) {
        return value != null ? value : 0;
    }

    private ResponseEntity<byte[]> download(String content, String fileName, String contentType) {
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.parseMediaType(contentType + ";charset=UTF-8"))
                .body(bytes);
    }

    private ResponseEntity<byte[]> downloadDocx(byte[] bytes, String fileName) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .body(bytes);
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "-";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

private void recalculateAvailableSlots(Teacher teacher) {
    int total = safeNumber(teacher.getTotalSlots());
    int occupied = (int) assignmentRepository.countByTeacher(teacher);
    int available = Math.max(total - occupied, 0);

    teacher.setAvailableSlots(available);
    teacherRepository.save(teacher);
}

}