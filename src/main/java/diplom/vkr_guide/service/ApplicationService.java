package diplom.vkr_guide.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import diplom.vkr_guide.entity.AdvisorApplication;
import diplom.vkr_guide.entity.Assignment;
import diplom.vkr_guide.entity.Student;
import diplom.vkr_guide.entity.Teacher;
import diplom.vkr_guide.model.ApplicationStatus;
import diplom.vkr_guide.repository.AdvisorApplicationRepository;
import diplom.vkr_guide.repository.AssignmentRepository;
import diplom.vkr_guide.repository.TeacherRepository;

@Service
public class ApplicationService {

    private final AdvisorApplicationRepository applicationRepository;
    private final AssignmentRepository assignmentRepository;
    private final TeacherRepository teacherRepository;

    public ApplicationService(AdvisorApplicationRepository applicationRepository,
                              AssignmentRepository assignmentRepository,
                              TeacherRepository teacherRepository) {
        this.applicationRepository = applicationRepository;
        this.assignmentRepository = assignmentRepository;
        this.teacherRepository = teacherRepository;
    }

    @Transactional(readOnly = true)
    public List<AdvisorApplication> findByStudent(Student student) {
        return applicationRepository.findByStudentOrderByDateDesc(student);
    }

    @Transactional(readOnly = true)
    public List<AdvisorApplication> findPendingByTeacher(Teacher teacher) {
        return applicationRepository.findByTeacherOrderByDateDesc(teacher).stream()
                .filter(a -> ApplicationStatus.PENDING.name().equals(a.getStatus()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AdvisorApplication> findAllByTeacher(Teacher teacher) {
        return applicationRepository.findByTeacherOrderByDateDesc(teacher);
    }

    @Transactional
    public AdvisorApplication submitApplication(Student student, Integer teacherId) {
        if (assignmentRepository.existsByStudent(student)) {
            throw new IllegalStateException("У вас уже есть назначенный научный руководитель");
        }

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new IllegalArgumentException("Преподаватель не найден"));

        if (teacher.getAvailableSlots() == null || teacher.getAvailableSlots() <= 0) {
            throw new IllegalStateException("У преподавателя нет свободных мест");
        }

        if (applicationRepository.existsByStudentAndTeacherAndStatus(
                student,
                teacher,
                ApplicationStatus.PENDING.name()
        )) {
            throw new IllegalStateException("Заявка этому преподавателю уже отправлена");
        }

        AdvisorApplication application = new AdvisorApplication();
        application.setStudent(student);
        application.setTeacher(teacher);
        application.setDate(LocalDateTime.now());
        application.setStatusEnum(ApplicationStatus.PENDING);

        return applicationRepository.save(application);
    }

    @Transactional
    public void acceptApplication(Integer applicationId, Teacher teacher) {
        AdvisorApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Заявка не найдена"));

        if (!application.getTeacher().getId().equals(teacher.getId())) {
            throw new IllegalStateException("Нет доступа к этой заявке");
        }

        if (!ApplicationStatus.PENDING.name().equals(application.getStatus())) {
            throw new IllegalStateException("Заявка уже обработана");
        }

        Teacher managedTeacher = teacherRepository.findById(teacher.getId())
                .orElseThrow();

        if (managedTeacher.getAvailableSlots() == null || managedTeacher.getAvailableSlots() <= 0) {
            throw new IllegalStateException("Нет свободных мест у преподавателя");
        }

        Student student = application.getStudent();

        if (assignmentRepository.existsByStudent(student)) {
            throw new IllegalStateException("У студента уже есть назначение");
        }

        application.setStatusEnum(ApplicationStatus.ACCEPTED);
        applicationRepository.save(application);

        List<AdvisorApplication> otherPending =
                applicationRepository.findByStudentAndStatus(student, ApplicationStatus.PENDING.name());

        for (AdvisorApplication other : otherPending) {
            if (!other.getId().equals(application.getId())) {
                other.setStatusEnum(ApplicationStatus.WITHDRAWN);
                applicationRepository.save(other);
            }
        }

        Assignment assignment = new Assignment();
        assignment.setStudent(student);
        assignment.setTeacher(managedTeacher);
        assignment.setDate(LocalDateTime.now());
        assignmentRepository.save(assignment);

        managedTeacher.setAvailableSlots(managedTeacher.getAvailableSlots() - 1);
        teacherRepository.save(managedTeacher);
    }

    @Transactional
    public void rejectApplication(Integer applicationId, Teacher teacher) {
        AdvisorApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Заявка не найдена"));

        if (!application.getTeacher().getId().equals(teacher.getId())) {
            throw new IllegalStateException("Нет доступа к этой заявке");
        }

        if (!ApplicationStatus.PENDING.name().equals(application.getStatus())) {
            throw new IllegalStateException("Заявка уже обработана");
        }

        application.setStatusEnum(ApplicationStatus.REJECTED);
        applicationRepository.save(application);
    }
}