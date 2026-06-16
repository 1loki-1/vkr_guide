package diplom.vkr_guide.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import diplom.vkr_guide.entity.Assignment;
import diplom.vkr_guide.entity.ProgressCheck;
import diplom.vkr_guide.entity.Student;
import diplom.vkr_guide.entity.Teacher;
import diplom.vkr_guide.repository.AssignmentRepository;
import diplom.vkr_guide.repository.ProgressCheckRepository;

@Service
public class ProgressCheckService {

    private final ProgressCheckRepository progressCheckRepository;
    private final AssignmentRepository assignmentRepository;

    public ProgressCheckService(ProgressCheckRepository progressCheckRepository,
                                AssignmentRepository assignmentRepository) {
        this.progressCheckRepository = progressCheckRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @Transactional(readOnly = true)
    public List<ProgressCheck> findByStudent(Student student) {
        return progressCheckRepository.findByStudentOrderByDateDesc(student);
    }

    @Transactional(readOnly = true)
    public List<ProgressCheck> findByTeacher(Teacher teacher) {
        return progressCheckRepository.findByTeacherOrderByDateDesc(teacher);
    }

    @Transactional
    public ProgressCheck addProgressCheck(Teacher teacher, Integer studentId, String comment) {
        Assignment assignment = assignmentRepository.findByTeacher(teacher).stream()
                .filter(a -> a.getStudent().getId().equals(studentId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Студент не закреплён за вами"));

        ProgressCheck check = new ProgressCheck();
        check.setStudent(assignment.getStudent());
        check.setTeacher(teacher);
        check.setDate(LocalDateTime.now());
        check.setComment(comment);
        return progressCheckRepository.save(check);
    }
}
