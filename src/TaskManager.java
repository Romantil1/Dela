import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TaskManager implements Serializable {
    private static final long serialVersionUID = 1L;
    private List<Task> tasks = new ArrayList<>();

    public void addTask(Task t) {
        tasks.add(t);
    }

    public void removeTask(Task t) {
        tasks.remove(t);
    }

    public List<Task> getAllTasks() {
        return tasks;
    }

    public List<Task> getTasksForDate(LocalDate date) {
        return tasks.stream()
                .filter(t -> t.getDate().equals(date))
                .collect(Collectors.toList());
    }

    public List<Task> getTasksForDateSorted(LocalDate date) {
        return getTasksForDate(date).stream()
                .sorted(Comparator.comparing(Task::getPriority).reversed()) // HIGH first
                .collect(Collectors.toList());
    }

    public void saveToFile(File f) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(f))) {
            oos.writeObject(this);
        }
    }

    public static TaskManager loadFromFile(File f) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            Object obj = ois.readObject();
            if (obj instanceof TaskManager) return (TaskManager) obj;
            else throw new IOException("File does not contain TaskManager data");
        }
    }
}
