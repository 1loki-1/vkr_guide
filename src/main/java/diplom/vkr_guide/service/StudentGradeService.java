package diplom.vkr_guide.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import diplom.vkr_guide.entity.Student;
import diplom.vkr_guide.entity.StudentGrade;
import diplom.vkr_guide.repository.StudentGradeRepository;

@Service
public class StudentGradeService {

    private final StudentGradeRepository repository;

    public StudentGradeService(StudentGradeRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<StudentGrade> findByStudent(Student student) {
        return repository.findByStudentOrderByCourseAscSemesterAscIdAsc(student);
    }
}