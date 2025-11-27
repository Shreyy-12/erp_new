package university.management.system.domain;

import java.time.LocalDate;

public class Enrollment {
    private int enrollmentId;
    private String courseCode;
    private String courseTitle;
    private String dayTime;
    private String room;
    private LocalDate dropDeadline;

    public Enrollment(int enrollmentId, String courseCode, String courseTitle, String dayTime, String room, LocalDate dropDeadline) {
        this.enrollmentId = enrollmentId;
        this.courseCode = courseCode;
        this.courseTitle = courseTitle;
        this.dayTime = dayTime;
        this.room = room;
        this.dropDeadline = dropDeadline;
    }

    public int getEnrollmentId() { return enrollmentId; }
    public String getCourseCode() { return courseCode; }
    public String getCourseTitle() { return courseTitle; }
    public String getDayTime() { return dayTime; }
    public String getRoom() { return room; }
    public LocalDate getDropDeadline() { return dropDeadline; }
}