package diplom.vkr_guide.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import diplom.vkr_guide.entity.Student;
import diplom.vkr_guide.entity.Teacher;
import diplom.vkr_guide.entity.Topic;

import java.util.List;
import java.util.Optional;

public interface TopicRepository extends JpaRepository<Topic, Integer> {

    Optional<Topic> findByStudent(Student student);

    List<Topic> findByTeacher(Teacher teacher);

    Optional<Topic> findByIdAndTeacher(Integer id, Teacher teacher);
}
