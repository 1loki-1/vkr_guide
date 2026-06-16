package diplom.vkr_guide.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import diplom.vkr_guide.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    Optional<Student> findByLogin(String login);

    boolean existsByLogin(String login);
}