package diplom.vkr_guide.model;

public class AdminReportRow {

    private final String studentName;
    private final String groupName;
    private final String teacherName;
    private final String department;
    private final String topicTitle;
    private final String assignmentDate;

    public AdminReportRow(String studentName,
                          String groupName,
                          String teacherName,
                          String department,
                          String topicTitle,
                          String assignmentDate) {
        this.studentName = studentName;
        this.groupName = groupName;
        this.teacherName = teacherName;
        this.department = department;
        this.topicTitle = topicTitle;
        this.assignmentDate = assignmentDate;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getGroupName() {
        return groupName;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getDepartment() {
        return department;
    }

    public String getTopicTitle() {
        return topicTitle;
    }

    public String getAssignmentDate() {
        return assignmentDate;
    }
}