
package testingSystem;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class Dashboard extends JFrame {

    private User currentUser;
    private DefaultListModel<String> testListModel;
    private JList<String> testList;

    public Dashboard(User user) {
        currentUser = user;

        setTitle("Multiple-Choice Testing System - " + user.getRole());
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        if (user.getRole().equals("Instructor")) {
            tabs.addTab("Create Test", createTestPanel());
            tabs.addTab("View Tests", createViewTestsPanel());
            tabs.addTab("Student Results", createResultsPanel());
        } else {
            tabs.addTab("Available Tests", createStudentTestsPanel());
            tabs.addTab("My Results", createStudentResultsPanel());
        }

        add(tabs);
    }

    private JPanel createTestPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = new JLabel("Create a New Test");
        heading.setFont(new Font("Arial", Font.BOLD, 22));

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(heading, gbc);

        gbc.gridy = 1;
        panel.add(new JLabel("Enter a test title:"), gbc);

        JTextField titleField = new JTextField(25);
        gbc.gridy = 2;
        panel.add(titleField, gbc);

        JButton createButton = new JButton("Create Test");
        gbc.gridy = 3;
        panel.add(createButton, gbc);

        createButton.addActionListener(e -> {
            String title = titleField.getText().trim();

            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this, "Please enter a test title."
                );
                return;
            }

            String countInput = JOptionPane.showInputDialog(
                this, "How many questions should this test have?"
            );

            if (countInput == null) {
                return;
            }

            int questionCount;

            try {
                questionCount = Integer.parseInt(countInput.trim());

                if (questionCount < 1 || questionCount > 50) {
                    JOptionPane.showMessageDialog(
                        this, "Enter a number from 1 to 50."
                    );
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                    this, "Please enter a valid number."
                );
                return;
            }

            Test test = new Test(title);

            for (int i = 1; i <= questionCount; i++) {
                JTextField questionField = new JTextField(30);

                JTextField[] choiceFields = new JTextField[4];

                JPanel questionPanel = new JPanel(new GridLayout(0, 1, 5, 5));

                questionPanel.add(new JLabel("Question " + i + ":"));
                questionPanel.add(questionField);

                for (int j = 0; j < 4; j++) {
                    choiceFields[j] = new JTextField(25);
                    questionPanel.add(
                        new JLabel("Answer choice " + (j + 1) + ":")
                    );
                    questionPanel.add(choiceFields[j]);
                }

                String[] answerOptions = {
                    "1", "2", "3", "4"
                };

                JComboBox<String> correctAnswerBox =
                    new JComboBox<>(answerOptions);

                questionPanel.add(new JLabel("Correct answer:"));
                questionPanel.add(correctAnswerBox);

                int choice = JOptionPane.showConfirmDialog(
                    this,
                    questionPanel,
                    "Enter Question " + i,
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
                );

                if (choice != JOptionPane.OK_OPTION) {
                    return;
                }

                String questionText = questionField.getText().trim();
                String[] choices = new String[4];

                if (questionText.isEmpty()) {
                    JOptionPane.showMessageDialog(
                        this, "The question cannot be empty."
                    );
                    return;
                }

                for (int j = 0; j < 4; j++) {
                    choices[j] = choiceFields[j].getText().trim();

                    if (choices[j].isEmpty()) {
                        JOptionPane.showMessageDialog(
                            this, "Please fill in all four answer choices."
                        );
                        return;
                    }
                }

                int correctAnswer = correctAnswerBox.getSelectedIndex();

                test.addQuestion(
                    new Question(questionText, choices, correctAnswer)
                );
            }

            DatabaseManager.addTest(test);

            titleField.setText("");

            JOptionPane.showMessageDialog(
                this, "The test was created successfully!"
            );

            refreshTestList();
        });

        return panel;
    }

    private JPanel createViewTestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        testListModel = new DefaultListModel<>();
        testList = new JList<>(testListModel);

        panel.add(
            new JScrollPane(testList),
            BorderLayout.CENTER
        );

        JButton refreshButton = new JButton("Refresh Tests");

        refreshButton.addActionListener(e -> refreshTestList());

        panel.add(refreshButton, BorderLayout.SOUTH);

        refreshTestList();

        return panel;
    }

    private void refreshTestList() {
        if (testListModel == null) {
            return;
        }

        testListModel.clear();

        for (Test test : DatabaseManager.getTests()) {
            testListModel.addElement(
                test.getTitle() + " - "
                + test.getQuestions().size() + " questions"
            );
        }
    }

    private JPanel createStudentTestsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        DefaultListModel<String> model = new DefaultListModel<>();
        JList<String> availableTests = new JList<>(model);

        for (Test test : DatabaseManager.getTests()) {
            model.addElement(
                test.getTitle() + " - "
                + test.getQuestions().size() + " questions"
            );
        }

        panel.add(new JScrollPane(availableTests), BorderLayout.CENTER);

        JButton takeTestButton = new JButton("Take Selected Test");

        takeTestButton.addActionListener(e -> {
            int selectedIndex = availableTests.getSelectedIndex();

            if (selectedIndex == -1) {
                JOptionPane.showMessageDialog(
                    this, "Please select a test first."
                );
                return;
            }

            Test selectedTest =
                DatabaseManager.getTests().get(selectedIndex);

            takeTest(selectedTest);
        });

        panel.add(takeTestButton, BorderLayout.SOUTH);

        return panel;
    }

    private void takeTest(Test test) {
        ArrayList<Question> questions = test.getQuestions();

        if (questions.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "This test does not have any questions."
            );
            return;
        }

        JPanel quizPanel = new JPanel();
        quizPanel.setLayout(new BoxLayout(quizPanel, BoxLayout.Y_AXIS));

        ButtonGroup[] groups = new ButtonGroup[questions.size()];

        for (int i = 0; i < questions.size(); i++) {
            Question question = questions.get(i);

            JPanel questionPanel = new JPanel();
            questionPanel.setLayout(
                new BoxLayout(questionPanel, BoxLayout.Y_AXIS)
            );

            questionPanel.setBorder(
                BorderFactory.createTitledBorder("Question " + (i + 1))
            );

            questionPanel.add(
                new JLabel("<html>" + question.getQuestionText() + "</html>")
            );

            groups[i] = new ButtonGroup();

            String[] choices = question.getChoices();

            for (int j = 0; j < choices.length; j++) {
                JRadioButton option = new JRadioButton(choices[j]);
                option.setActionCommand(String.valueOf(j));
                groups[i].add(option);
                questionPanel.add(option);
            }

            quizPanel.add(questionPanel);
        }

        JScrollPane scrollPane = new JScrollPane(quizPanel);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        int choice = JOptionPane.showConfirmDialog(
            this,
            scrollPane,
            "Taking Test: " + test.getTitle(),
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        int correct = 0;

        for (int i = 0; i < questions.size(); i++) {
            if (groups[i].getSelection() == null) {
                JOptionPane.showMessageDialog(
                    this,
                    "Please answer every question before submitting."
                );
                return;
            }

            int selectedAnswer = Integer.parseInt(
                groups[i].getSelection().getActionCommand()
            );

            if (selectedAnswer == questions.get(i).getCorrectAnswer()) {
                correct++;
            }
        }

        Result result = new Result(
            currentUser.getUsername(),
            test.getTitle(),
            correct,
            questions.size()
        );

        DatabaseManager.addResult(result);

        JOptionPane.showMessageDialog(
            this,
            "Test submitted!\n\n"
            + "Correct answers: " + correct + " out of "
            + questions.size() + "\n"
            + String.format("Final score: %.1f%%", result.getPercentage())
        );
    }

    private JPanel createResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JTextArea resultsArea = new JTextArea();
        resultsArea.setEditable(false);

        for (Result result : DatabaseManager.getResults()) {
            resultsArea.append(
                "Student: " + result.getStudentUsername() + "\n"
                + "Test: " + result.getTestTitle() + "\n"
                + "Score: " + result.getCorrectAnswers() + " out of "
                + result.getTotalQuestions() + "\n"
                + String.format("Percentage: %.1f%%\n",
                    result.getPercentage())
                + "Date: " + result.getDate()
                + "\n-----------------------------\n"
            );
        }

        panel.add(new JScrollPane(resultsArea), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStudentResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JTextArea resultsArea = new JTextArea();
        resultsArea.setEditable(false);

        for (Result result : DatabaseManager.getResults()) {
            if (result.getStudentUsername().equals(
                    currentUser.getUsername())) {

                resultsArea.append(
                    "Test: " + result.getTestTitle() + "\n"
                    + "Score: " + result.getCorrectAnswers() + " out of "
                    + result.getTotalQuestions() + "\n"
                    + String.format("Percentage: %.1f%%\n",
                        result.getPercentage())
                    + "Date: " + result.getDate()
                    + "\n-----------------------------\n"
                );
            }
        }

        panel.add(new JScrollPane(resultsArea), BorderLayout.CENTER);

        return panel;
    }
}
