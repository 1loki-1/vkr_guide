package diplom.vkr_guide.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import diplom.vkr_guide.entity.Student;
import diplom.vkr_guide.entity.Teacher;
import diplom.vkr_guide.repository.StudentRepository;
import diplom.vkr_guide.repository.TeacherRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(StudentRepository studentRepository,
                           TeacherRepository teacherRepository,
                           PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (studentRepository.count() == 0 && teacherRepository.count() == 0) {
            log.info("База пуста — создаём тестовых пользователей (student1 / teacher1)");

            Student student = new Student();
            student.setId(1);
            student.setLastName("Иванов");
            student.setFirstName("Иван");
            student.setMiddleName("Иванович");
            student.setGroupName("ИСТ-41");
            student.setEmail("student1@ygtu.ru");
            student.setLogin("student1");
            student.setPassword(passwordEncoder.encode("student1"));
            studentRepository.save(student);

            Teacher teacher = new Teacher();
            teacher.setId(1);
            teacher.setLastName("Петров");
            teacher.setFirstName("Пётр");
            teacher.setMiddleName("Петрович");
            teacher.setDepartment("ИСТ");
            teacher.setEmail("teacher1@ygtu.ru");
            teacher.setLogin("teacher1");
            teacher.setPassword(passwordEncoder.encode("teacher1"));
            teacher.setAvailableSlots(5);
            teacherRepository.save(teacher);
        }
    }
}
