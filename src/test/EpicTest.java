package test;

import model.Epic;
import model.Subtask;
import model.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import service.InMemoryTaskManager;
import service.TaskManager;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EpicTest {
    private TaskManager manager;
    private Epic epic;

    @BeforeEach
    void setUp() {
        manager = new InMemoryTaskManager();
        epic = new Epic("Test Epic", "Details");
        manager.createEpic(epic);
    }

    @Test
    void shouldBeNewWhenNoSubtasks() {
        assertEquals(TaskStatus.NEW, manager.getEpicById(epic.getId()).getStatus());
    }

    @Test
    void shouldBeNewWhenAllSubtasksNew() {
        manager.addSubtask(new Subtask("Sub1", "d", TaskStatus.NEW, epic.getId()));
        manager.addSubtask(new Subtask("Sub2", "d", TaskStatus.NEW, epic.getId()));
        assertEquals(TaskStatus.NEW, manager.getEpicById(epic.getId()).getStatus());
    }

    @Test
    void shouldBeDoneWhenAllSubtasksDone() {
        manager.addSubtask(new Subtask("Sub1", "d", TaskStatus.DONE, epic.getId()));
        manager.addSubtask(new Subtask("Sub2", "d", TaskStatus.DONE, epic.getId()));
        assertEquals(TaskStatus.DONE, manager.getEpicById(epic.getId()).getStatus());
    }

    @Test
    void shouldBeInProgressWhenSubtasksNewAndDone() {
        manager.addSubtask(new Subtask("Sub1", "d", TaskStatus.NEW, epic.getId()));
        manager.addSubtask(new Subtask("Sub2", "d", TaskStatus.DONE, epic.getId()));
        assertEquals(TaskStatus.IN_PROGRESS, manager.getEpicById(epic.getId()).getStatus());
    }

    @Test
    void shouldBeInProgressWhenSubtasksInProgress() {
        manager.addSubtask(new Subtask("Sub1", "d", TaskStatus.IN_PROGRESS, epic.getId()));
        assertEquals(TaskStatus.IN_PROGRESS, manager.getEpicById(epic.getId()).getStatus());
    }

    @Test
    void shouldCalculateEpicTimeCorrectly() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 10, 0);
        Subtask sub1 = new Subtask("Sub1", "d", TaskStatus.NEW, epic.getId(), Duration.ofHours(1), start);
        Subtask sub2 = new Subtask("Sub2", "d", TaskStatus.NEW, epic.getId(), Duration.ofHours(2), start.plusHours(3));
        
        manager.addSubtask(sub1);
        manager.addSubtask(sub2);

        Epic updatedEpic = manager.getEpicById(epic.getId());
        
        assertEquals(Duration.ofHours(3), updatedEpic.getDuration());
        assertEquals(start, updatedEpic.getStartTime());
        assertEquals(start.plusHours(5), updatedEpic.getEndTime());
    }
}