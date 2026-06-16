package diplom.vkr_guide.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import diplom.vkr_guide.entity.Student;
import diplom.vkr_guide.entity.TopicHistory;

public interface TopicHistoryRepository extends JpaRepository<TopicHistory, Integer> {

    List<TopicHistory> findByStudentOrderByDateDesc(Student student);
}