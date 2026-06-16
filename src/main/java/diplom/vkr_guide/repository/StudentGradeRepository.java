package diplom.vkr_guide.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import diplom.vkr_guide.entity.Student;
import diplom.vkr_guide.entity.StudentGrade;

public interface StudentGradeRepository
        extends JpaRepository<StudentGrade, Integer> {

    List<StudentGrade> findByStudentOrderByCourseAscSemesterAscIdAsc(Student student);
}