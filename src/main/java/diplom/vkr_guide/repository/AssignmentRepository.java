package diplom.vkr_guide.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import diplom.vkr_guide.entity.Assignment;
import diplom.vkr_guide.entity.Student;
import diplom.vkr_guide.entity.Teacher;

public interface AssignmentRepository extends JpaRepository<Assignment, Integer> {

    Optional<Assignment> findByStudent(Student student);

    boolean existsByStudent(Student student);

    List<Assignment> findByTeacher(Teacher teacher);

    long countByTeacher(Teacher teacher);

    List<Assignment> findAllByOrderByStudentLastNameAscStudentFirstNameAsc();
}