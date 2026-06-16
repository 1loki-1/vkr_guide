package diplom.vkr_guide.service;

import org.springframework.stereotype.Service;

import diplom.vkr_guide.entity.Teacher;
import diplom.vkr_guide.repository.TeacherRepository;

import java.util.Comparator;
import java.util.List;

@Service
public class TeacherCatalogService {

    private final TeacherRepository teacherRepository;

    public TeacherCatalogService(TeacherRepository teacherRepository) {
        this.teacherRepository = teacherRepository;
    }

    public List<Teacher> findAllWithSlots() {
        return teacherRepository.findAll().stream()
                .sorted(Comparator.comparing(Teacher::getLastName).thenComparing(Teacher::getFirstName))
                .toList();
    }
}
