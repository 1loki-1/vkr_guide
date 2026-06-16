package diplom.vkr_guide.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import diplom.vkr_guide.entity.AdvisorApplication;
import diplom.vkr_guide.entity.Student;
import diplom.vkr_guide.entity.Teacher;

public interface AdvisorApplicationRepository extends JpaRepository<AdvisorApplication, Integer> {

    List<AdvisorApplication> findByStudentOrderByDateDesc(Student student);

    List<AdvisorApplication> findByTeacherOrderByDateDesc(Teacher teacher);

    List<AdvisorApplication> findByStudentAndStatus(Student student, String status);

    List<AdvisorApplication> findByStudentAndStatusNot(Student student, String status);

    Optional<AdvisorApplication> findByStudentAndTeacherAndStatus(Student student, Teacher teacher, String status);

    boolean existsByStudentAndTeacherAndStatus(Student student, Teacher teacher, String status);
}
