package diplom.vkr_guide.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import diplom.vkr_guide.entity.Assignment;
import diplom.vkr_guide.entity.Student;
import diplom.vkr_guide.entity.Teacher;
import diplom.vkr_guide.repository.AssignmentRepository;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;

    public AssignmentService(AssignmentRepository assignmentRepository) {
        this.assignmentRepository = assignmentRepository;
    }

    @Transactional(readOnly = true)
    public Optional<Assignment> findByStudent(Student student) {
        return assignmentRepository.findByStudent(student);
    }

    @Transactional(readOnly = true)
    public boolean hasAssignment(Student student) {
        return assignmentRepository.existsByStudent(student);
    }

    @Transactional(readOnly = true)
    public List<Assignment> findByTeacher(Teacher teacher) {
        return assignmentRepository.findByTeacher(teacher);
    }

    @Transactional(readOnly = true)
    public long countByTeacher(Teacher teacher) {
        return assignmentRepository.countByTeacher(teacher);
    }
}