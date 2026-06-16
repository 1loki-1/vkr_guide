package diplom.vkr_guide.service;

import org.springframework.stereotype.Service;

import diplom.vkr_guide.entity.Student;
import diplom.vkr_guide.entity.Teacher;
import diplom.vkr_guide.model.UserRole;
import diplom.vkr_guide.repository.StudentRepository;
import diplom.vkr_guide.repository.TeacherRepository;
import diplom.vkr_guide.security.AppUserDetails;
import diplom.vkr_guide.security.SecurityUtils;

@Service
public class CurrentUserService {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;

    public CurrentUserService(StudentRepository studentRepository, TeacherRepository teacherRepository) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
    }

    public AppUserDetails current() {
        return SecurityUtils.currentUser();
    }

    public Student currentStudent() {
        AppUserDetails user = current();
        if (user.getRole() != UserRole.STUDENT) {
            throw new IllegalStateException("Требуется роль студента");
        }
        return studentRepository.findById(user.getUserId())
                .orElseThrow(() -> new IllegalStateException("Студент не найден"));
    }

    public Teacher currentTeacher() {
        AppUserDetails user = current();
        if (user.getRole() != UserRole.TEACHER) {
            throw new IllegalStateException("Требуется роль преподавателя");
        }
        return teacherRepository.findById(user.getUserId())
                .orElseThrow(() -> new IllegalStateException("Преподаватель не найден"));
    }
}
