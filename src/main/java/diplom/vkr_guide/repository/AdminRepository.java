package diplom.vkr_guide.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import diplom.vkr_guide.entity.Admin;

public interface AdminRepository extends JpaRepository<Admin, Integer> {

    Optional<Admin> findByLogin(String login);
}