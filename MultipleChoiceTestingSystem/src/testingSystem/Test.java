
package testingSystem;

import java.io.Serializable;
import java.util.ArrayList;

public class Test implements Serializable {
    private static final long serialVersionUID = 1L;

    private String title;
    private ArrayList<Question> questions;

    public Test(String title) {
        this.title = title;
        this.questions = new ArrayList<>();
    }

    public String getTitle() {
        return title;
    }

    public ArrayList<Question> getQuestions() {
        return questions;
    }

    public void addQuestion(Question question) {
        questions.add(question);
    }
}
