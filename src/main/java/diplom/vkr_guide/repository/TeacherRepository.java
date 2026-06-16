package diplom.vkr_guide.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import diplom.vkr_guide.entity.Teacher;

import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Integer> {

    Optional<Teacher> findByLogin(String login);

    boolean existsByLogin(String login);
}
