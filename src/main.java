import model.Epic;
import model.Subtask;
import model.Task;
import model.TaskStatus;
import service.FileBackedTaskManager;

import java.io.File;
import java.time.Duration;
import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {
        File file = new File("tasks.csv");
        
        FileBackedTaskManager manager1 = new FileBackedTaskManager(file);
        
        LocalDateTime now = LocalDateTime.now();
        
        Task task1 = new Task("Task 1", "Описание", TaskStatus.NEW, 
                Duration.ofMinutes(30), now.plusHours(1));
        manager1.addTask(task1);
        
        Epic epic1 = new Epic("Epic 1", "Описание эпика");
        manager1.createEpic(epic1);
        
        Subtask sub1 = new Subtask("Sub 1", "Описание", TaskStatus.NEW, epic1.getId(), 
                Duration.ofHours(1), now.plusHours(2));
        manager1.addSubtask(sub1);
        
        Subtask sub2 = new Subtask("Sub 2", "Описание 2", TaskStatus.IN_PROGRESS, epic1.getId(), 
                Duration.ofHours(2), now.plusHours(4));
        manager1.addSubtask(sub2);

        System.out.println("Смотрим задачи");
        
        System.out.println("Смотрим Задачу 1");
        manager1.getTaskById(task1.getId());
        
        System.out.println("Смотрим Эпик 1");
        manager1.getEpicById(epic1.getId());
        
        System.out.println("Смотрим Подзадачу 1");
        manager1.getSubtaskById(sub1.getId());

        System.out.println("Смотрим Задачу 1");
        manager1.getTaskById(task1.getId());

        System.out.println("\nСписок задач по приоритету:");
        for (Task t : manager1.poluchitPoPrioritetu()) {
            System.out.println(t);
        }

        System.out.println("\nЭпик 1 после добавления подзадач:");
        System.out.println(manager1.getEpicById(epic1.getId()));

        System.out.println("\nПробуем добавить задачу с пересечением:");
        try {
            Task overlapTask = new Task("Overlap", "Пересечение", TaskStatus.NEW, 
                    Duration.ofMinutes(30), now.plusHours(1).plusMinutes(10));
            manager1.addTask(overlapTask);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка валидации: " + e.getMessage());
        }

        manager1.save();
        
        System.out.println("\nИстория 1-го менеджера: " + manager1.history());
        
        System.out.println("\nЗагружаем из файла");
        FileBackedTaskManager manager2 = FileBackedTaskManager.loadFromFile(file);
        
        System.out.println("Задачи: " + manager2.getListTask());
        System.out.println("Эпики: " + manager2.getListEpic());
        System.out.println("Подзадачи: " + manager2.getListSubtask());
        System.out.println("История: " + manager2.history());
        
        System.out.println("\nДобавляем новую задачу в загруженный менеджер:");
        Task newTask = new Task("New Task After Load", "Проверка ID", TaskStatus.NEW);
        manager2.addTask(newTask);
        System.out.println("ID новой задачи: " + newTask.getId());
    }
}