package diplom.vkr_guide.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import diplom.vkr_guide.entity.ProgressCheck;
import diplom.vkr_guide.entity.Student;
import diplom.vkr_guide.entity.Teacher;

import java.util.List;

public interface ProgressCheckRepository extends JpaRepository<ProgressCheck, Integer> {

    List<ProgressCheck> findByStudentOrderByDateDesc(Student student);

    List<ProgressCheck> findByStudentAndTeacherOrderByDateDesc(Student student, Teacher teacher);

    List<ProgressCheck> findByTeacherOrderByDateDesc(Teacher teacher);
}
