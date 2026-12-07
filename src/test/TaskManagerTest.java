package test;

import model.Epic;
import model.Subtask;
import model.Task;
import model.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.TaskManager;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public abstract class TaskManagerTest<T extends TaskManager> {
    protected T manager;

    protected abstract T createManager();

    @BeforeEach
    void setUp() {
        manager = createManager();
    }

    @Test
    void shouldAddAndGetTask() {
        Task task = new Task("Task", "Details", TaskStatus.NEW);
        manager.addTask(task);
        Task saved = manager.getTaskById(task.getId());
        assertNotNull(saved);
        assertEquals(task, saved);
    }

    @Test
    void shouldAddAndGetEpic() {
        Epic epic = new Epic("Epic", "Details");
        manager.createEpic(epic);
        Epic saved = manager.getEpicById(epic.getId());
        assertNotNull(saved);
        assertEquals(epic, saved);
    }

    @Test
    void shouldAddAndGetSubtask() {
        Epic epic = new Epic("Epic", "Details");
        manager.createEpic(epic);
        Subtask sub = new Subtask("Sub", "Details", TaskStatus.NEW, epic.getId());
        manager.addSubtask(sub);
        Subtask saved = manager.getSubtaskById(sub.getId());
        assertNotNull(saved);
        assertEquals(sub, saved);
    }

    @Test
    void shouldReturnNullForWrongId() {
        assertNull(manager.getTaskById(999));
        assertNull(manager.getEpicById(999));
        assertNull(manager.getSubtaskById(999));
    }

    @Test
    void shouldRemoveTask() {
        Task task = new Task("Task", "Details", TaskStatus.NEW);
        manager.addTask(task);
        manager.removeTask(task.getId());
        assertNull(manager.getTaskById(task.getId()));
    }

    @Test
    void shouldRemoveEpicAndItsSubtasks() {
        Epic epic = new Epic("Epic", "Details");
        manager.createEpic(epic);
        Subtask sub = new Subtask("Sub", "Details", TaskStatus.NEW, epic.getId());
        manager.addSubtask(sub);

        manager.removeEpic(epic.getId());

        assertNull(manager.getEpicById(epic.getId()));
        assertNull(manager.getSubtaskById(sub.getId()));
    }

    @Test
    void shouldReturnPrioritizedTasks() {
        LocalDateTime now = LocalDateTime.now();
        Task t1 = new Task("T1", "d", TaskStatus.NEW, Duration.ofHours(1), now.plusHours(2));
        Task t2 = new Task("T2", "d", TaskStatus.NEW, Duration.ofHours(1), now.plusHours(1));
        
        manager.addTask(t1);
        manager.addTask(t2);

        List<Task> prioritized = manager.poluchitPoPrioritetu();
        assertEquals(2, prioritized.size());
        assertEquals(t2.getId(), prioritized.get(0).getId()); // T2 должна быть первой, так как раньше
    }

    @Test
    void shouldThrowExceptionOnOverlap() {
        LocalDateTime now = LocalDateTime.now();
        Task t1 = new Task("T1", "d", TaskStatus.NEW, Duration.ofHours(2), now);
        manager.addTask(t1);

        Task t2 = new Task("T2", "d", TaskStatus.NEW, Duration.ofHours(1), now.plusMinutes(30));

        assertThrows(IllegalArgumentException.class, () -> manager.addTask(t2));
    }
}