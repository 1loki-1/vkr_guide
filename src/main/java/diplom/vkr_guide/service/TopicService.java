package diplom.vkr_guide.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import diplom.vkr_guide.entity.Assignment;
import diplom.vkr_guide.entity.Student;
import diplom.vkr_guide.entity.Teacher;
import diplom.vkr_guide.entity.Topic;
import diplom.vkr_guide.entity.TopicHistory;
import diplom.vkr_guide.model.TopicStatus;
import diplom.vkr_guide.repository.AssignmentRepository;
import diplom.vkr_guide.repository.TopicHistoryRepository;
import diplom.vkr_guide.repository.TopicRepository;

@Service
public class TopicService {

    private final TopicRepository topicRepository;
    private final AssignmentRepository assignmentRepository;
    private final TopicHistoryRepository topicHistoryRepository;

    public TopicService(TopicRepository topicRepository,
                        AssignmentRepository assignmentRepository,
                        TopicHistoryRepository topicHistoryRepository) {
        this.topicRepository = topicRepository;
        this.assignmentRepository = assignmentRepository;
        this.topicHistoryRepository = topicHistoryRepository;
    }

    @Transactional(readOnly = true)
    public Optional<Topic> findByStudent(Student student) {
        return topicRepository.findByStudent(student);
    }

    @Transactional(readOnly = true)
    public List<Topic> findByTeacher(Teacher teacher) {
        return topicRepository.findByTeacher(teacher);
    }

    @Transactional(readOnly = true)
    public List<TopicHistory> findHistoryByStudent(Student student) {
        return topicHistoryRepository.findByStudentOrderByDateDesc(student);
    }

    @Transactional
public Topic submitOrUpdateTopic(Student student, String title, String description) {

    Assignment assignment = assignmentRepository.findByStudent(student)
            .orElseThrow(() -> new IllegalStateException(
                    "Сначала необходимо получить назначение научного руководителя"));

    Optional<Topic> existingTopic = topicRepository.findByStudent(student);

    Topic topic = existingTopic.orElse(new Topic());

    boolean isNew = existingTopic.isEmpty();

    String oldTitle = topic.getTitle();
    String oldDescription = topic.getDescription();
    String oldStatus = topic.getStatus();
    String oldComment = topic.getComment();

    boolean changed =
            isNew ||
            !java.util.Objects.equals(title, oldTitle) ||
            !java.util.Objects.equals(description, oldDescription);

    if (!changed) {
        return topic;
    }

    if (!isNew) {

        TopicHistory history = new TopicHistory();

        history.setTopic(topic);
        history.setStudent(topic.getStudent());
        history.setTeacher(topic.getTeacher());

        history.setTitle(oldTitle);
        history.setDescription(oldDescription);

        history.setNewTitle(title);
        history.setNewDescription(description);

        history.setStatus(oldStatus);
        history.setComment(oldComment);

        history.setAction("Изменение студентом");
        history.setDate(LocalDateTime.now());

        topicHistoryRepository.save(history);
    }

    topic.setStudent(student);
    topic.setTeacher(assignment.getTeacher());

    topic.setTitle(title);
    topic.setDescription(description);

    topic.setStatusEnum(TopicStatus.PENDING_APPROVAL);
    topic.setComment(null);

    Topic savedTopic = topicRepository.save(topic);

    if (isNew) {
        saveCurrentHistory(savedTopic, "Создана тема");
    }

    return savedTopic;
}

    @Transactional
    public void updateTopicByTeacher(Integer topicId, Teacher teacher, TopicStatus status, String comment) {

        Topic topic = topicRepository.findByIdAndTeacher(topicId, teacher)
                .orElseThrow(() -> new IllegalArgumentException("Тема не найдена"));

        topic.setStatusEnum(status);
        topic.setComment(comment);

        Topic savedTopic = topicRepository.save(topic);
        saveCurrentHistory(savedTopic, "Решение преподавателя");
    }

    private void saveCurrentHistory(Topic topic, String action) {
        TopicHistory history = new TopicHistory();

        history.setTopic(topic);
        history.setStudent(topic.getStudent());
        history.setTeacher(topic.getTeacher());

        history.setTitle(topic.getTitle());
        history.setDescription(topic.getDescription());

        history.setNewTitle(topic.getTitle());
        history.setNewDescription(topic.getDescription());

        history.setStatus(topic.getStatus());
        history.setComment(topic.getComment());
        history.setAction(action);
        history.setDate(LocalDateTime.now());

        topicHistoryRepository.save(history);
    }
}