
package testingSystem;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Result implements Serializable {
    private static final long serialVersionUID = 1L;

    private String studentUsername;
    private String testTitle;
    private int correctAnswers;
    private int totalQuestions;
    private double percentage;
    private String date;

    public Result(String studentUsername, String testTitle,
                  int correctAnswers, int totalQuestions) {
        this.studentUsername = studentUsername;
        this.testTitle = testTitle;
        this.correctAnswers = correctAnswers;
        this.totalQuestions = totalQuestions;

        if (totalQuestions > 0) {
            this.percentage = (correctAnswers * 100.0) / totalQuestions;
        } else {
            this.percentage = 0;
        }

        this.date = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm")
        );
    }

    public String getStudentUsername() {
        return studentUsername;
    }

    public String getTestTitle() {
        return testTitle;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public double getPercentage() {
        return percentage;
    }

    public String getDate() {
        return date;
    }
}

