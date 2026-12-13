package test;

import model.Task;
import model.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.HistoryManager;
import service.InMemoryHistoryManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryHistoryManagerTest {
    private HistoryManager historyManager;
    private Task task1;
    private Task task2;

    @BeforeEach
    void setUp() {
        historyManager = new InMemoryHistoryManager();
        task1 = new Task("T1", "d", TaskStatus.NEW);
        task1.setId(1);
        task2 = new Task("T2", "d", TaskStatus.NEW);
        task2.setId(2);
    }

    @Test
    void shouldBeEmptyInitially() {
        assertTrue(historyManager.getHistory().isEmpty());
    }

    @Test
    void shouldAddTask() {
        historyManager.add(task1);
        assertEquals(1, historyManager.getHistory().size());
        assertEquals(task1, historyManager.getHistory().get(0));
    }

    @Test
    void shouldNotDuplicateTasks() {
        historyManager.add(task1);
        historyManager.add(task2);
        historyManager.add(task1);
        
        List<Task> history = historyManager.getHistory();
        assertEquals(2, history.size());
    }

    @Test
    void shouldRemoveFromBeginningMiddleEnd() {
        historyManager.add(task1);
        historyManager.add(task2);
        Task task3 = new Task("T3", "d", TaskStatus.NEW);
        task3.setId(3);
        historyManager.add(task3);

        // Удаляем из середины
        historyManager.remove(task2.getId());
        assertEquals(2, historyManager.getHistory().size());
        assertEquals(task1, historyManager.getHistory().get(0));
        assertEquals(task3, historyManager.getHistory().get(1));

        // Удаляем из начала
        historyManager.remove(task1.getId());
        assertEquals(1, historyManager.getHistory().size());
        assertEquals(task3, historyManager.getHistory().get(0));

        // Удаляем из конца
        historyManager.remove(task3.getId());
        assertTrue(historyManager.getHistory().isEmpty());
    }
}