package test;

import model.Epic;
import model.Task;
import model.TaskStatus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import service.FileBackedTaskManager;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.*;

public class FileBackedTaskManagerTest extends TaskManagerTest<FileBackedTaskManager> {
    private File tempFile;

    @Override
    protected FileBackedTaskManager createManager() {
        try {
            tempFile = File.createTempFile("test_tasks", ".csv");
            tempFile.deleteOnExit();
            return new FileBackedTaskManager(tempFile);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать временный файл", e);
        }
    }

    @AfterEach
    void tearDown() {
        if (tempFile != null) {
            tempFile.delete();
        }
    }

    @Test
    void shouldSaveAndLoadEmptyFile() {
        FileBackedTaskManager manager = createManager();
        manager.save();
        
        FileBackedTaskManager loaded = FileBackedTaskManager.loadFromFile(tempFile);
        assertTrue(loaded.getListTask().isEmpty());
        assertTrue(loaded.getListEpic().isEmpty());
        assertTrue(loaded.getListSubtask().isEmpty());
        assertTrue(loaded.history().isEmpty());
    }

    @Test
    void shouldSaveAndLoadTasksWithHistory() {
        FileBackedTaskManager manager = createManager();
        Task task = new Task("Task", "Details", TaskStatus.NEW);
        manager.addTask(task);
        manager.getTaskById(task.getId()); // добавляем в историю
        
        manager.save();

        FileBackedTaskManager loaded = FileBackedTaskManager.loadFromFile(tempFile);
        
        assertEquals(1, loaded.getListTask().size());
        assertEquals(task.getId(), loaded.getListTask().get(0).getId());
        assertEquals(1, loaded.history().size());
        assertEquals(task.getId(), loaded.history().get(0).getId());
    }
}