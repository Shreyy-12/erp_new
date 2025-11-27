package university.management.system.domain;

public class Section {
    // --- WEEK 4 FIELDS (Required for Student) ---
    private int sectionId;
    private String courseCode;
    private String title;
    private int credits;
    private String instructorName;
    private String dayTime;
    private String room;
    private int capacity;

    // --- WEEK 5 FIELDS (Required for Instructor) ---
    private double weightMidSem;
    private double weightEndSem;
    private double weightQuiz;

    // Empty Constructor
    public Section() {}

    // Master Constructor (Week 4 + Week 5)
    public Section(int sectionId, String courseCode, String title, int credits, String instructorName,
                   String dayTime, String room, int capacity,
                   double weightMidSem, double weightEndSem, double weightQuiz) {
        this.sectionId = sectionId;
        this.courseCode = courseCode;
        this.title = title;
        this.credits = credits;
        this.instructorName = instructorName;
        this.dayTime = dayTime;
        this.room = room;
        this.capacity = capacity;
        this.weightMidSem = weightMidSem;
        this.weightEndSem = weightEndSem;
        this.weightQuiz = weightQuiz;
    }

    // --- Getters ---
    public int getSectionId() { return sectionId; }
    public String getCourseCode() { return courseCode; }
    public String getTitle() { return title; }
    public int getCredits() { return credits; }
    public String getInstructorName() { return instructorName; }
    public String getDayTime() { return dayTime; }
    public String getRoom() { return room; }
    public int getCapacity() { return capacity; }

    public double getWeightMidSem() { return weightMidSem; }
    public double getWeightEndSem() { return weightEndSem; }
    public double getWeightQuiz() { return weightQuiz; }

    // --- Setters ---
    public void setSectionId(int sectionId) { this.sectionId = sectionId; }
}