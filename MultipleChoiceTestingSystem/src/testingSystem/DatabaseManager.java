
package testingSystem;

import java.io.*;
import java.util.ArrayList;

public class DatabaseManager {

    private static final String FILE_NAME = "testingSystemData.dat";

    private static ArrayList<User> users = new ArrayList<>();
    private static ArrayList<Test> tests = new ArrayList<>();
    private static ArrayList<Result> results = new ArrayList<>();

    private static class SavedData implements Serializable {
        private static final long serialVersionUID = 1L;

        ArrayList<User> users;
        ArrayList<Test> tests;
        ArrayList<Result> results;

        SavedData(ArrayList<User> users,
                  ArrayList<Test> tests,
                  ArrayList<Result> results) {
            this.users = users;
            this.tests = tests;
            this.results = results;
        }
    }

    public static void loadData() {
        File file = new File(FILE_NAME);

        if (file.exists()) {
            try (ObjectInputStream input =
                     new ObjectInputStream(new FileInputStream(file))) {

                SavedData data = (SavedData) input.readObject();

                users = data.users;
                tests = data.tests;
                results = data.results;

            } catch (Exception e) {
                System.out.println("Could not load saved data: " + e.getMessage());
            }
        }

        if (users.isEmpty()) {
            users.add(new User("student", "student123", "Student"));
            users.add(new User("instructor", "admin123", "Instructor"));
            saveData();
        }
    }

    public static void saveData() {
        SavedData data = new SavedData(users, tests, results);

        try (ObjectOutputStream output =
                 new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {

            output.writeObject(data);

        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    public static User login(String username, String password) {
        for (User user : users) {
            if (user.getUsername().equals(username)
                    && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    public static ArrayList<Test> getTests() {
        return tests;
    }

    public static ArrayList<Result> getResults() {
        return results;
    }

    public static void addTest(Test test) {
        tests.add(test);
        saveData();
    }

    public static void addResult(Result result) {
        results.add(result);
        saveData();
    }
}
