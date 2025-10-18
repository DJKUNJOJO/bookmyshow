import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StudentDAO {
    private final List<Student> students = new ArrayList<>();
    private int nextId = 1;

    public List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    public boolean addStudent(Student s) {
        s.setId(nextId++);
        students.add(s);
        return true;
    }

    public boolean updateStudent(Student updated) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId() == updated.getId()) {
                students.set(i, updated);
                return true;
            }
        }
        return false;
    }

    public boolean deleteStudent(int id) {
        return students.removeIf(s -> s.getId() == id);
    }

    public List<Student> searchStudentsByName(String term) {
        List<Student> result = new ArrayList<>();
        if (term == null) return result;
        String lower = term.toLowerCase(Locale.ROOT);
        for (Student s : students) {
            if (s.getName() != null && s.getName().toLowerCase(Locale.ROOT).contains(lower)) {
                result.add(s);
            }
        }
        return result;
    }
}
