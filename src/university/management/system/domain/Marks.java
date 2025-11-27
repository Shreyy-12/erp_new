package university.management.system.domain;

public class Marks {
    private int marksId;
    private String studentId; // Stores Roll Number
    private int sectionId;
    private Integer midSem;
    private Integer endSem;
    private Integer quiz;
    private Double finalScore;
    private String letterGrade;

    // Constructors
    public Marks() {}

    public Marks(String studentId, int sectionId, Integer midSem, Integer endSem, Integer quiz) {
        this.studentId = studentId;
        this.sectionId = sectionId;
        this.midSem = midSem;
        this.endSem = endSem;
        this.quiz = quiz;
    }

    // Getters and Setters
    public int getMarksId() { return marksId; }
    public void setMarksId(int marksId) { this.marksId = marksId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public int getSectionId() { return sectionId; }
    public void setSectionId(int sectionId) { this.sectionId = sectionId; }

    public Integer getMidSem() { return midSem; }
    public void setMidSem(Integer midSem) { this.midSem = midSem; }

    public Integer getEndSem() { return endSem; }
    public void setEndSem(Integer endSem) { this.endSem = endSem; }

    public Integer getQuiz() { return quiz; }
    public void setQuiz(Integer quiz) { this.quiz = quiz; }

    public Double getFinalScore() { return finalScore; }
    public void setFinalScore(Double finalScore) { this.finalScore = finalScore; }

    public String getLetterGrade() { return letterGrade; }
    public void setLetterGrade(String letterGrade) { this.letterGrade = letterGrade; }
}