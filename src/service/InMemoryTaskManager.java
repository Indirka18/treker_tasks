package service;

import model.Epic;
import model.Subtask;
import model.Task;
import model.TaskStatus;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Set;
import java.util.TreeSet;

public class InMemoryTaskManager implements TaskManager {
    protected Map<Integer, Task> tasks = new HashMap<>();
    protected Map<Integer, Subtask> subtasks = new HashMap<>();
    protected Map<Integer, Epic> epics = new HashMap<>();
    protected final HistoryManager historyManager = Managers.getDefaultHistory();

    protected final Set<Task> poPrioritetu = new TreeSet<>(
        Comparator.comparing(Task::getStartTime,
                        Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Task::getId)
);

    protected int countId = 1;
    protected int generateId(){
        return countId++;
    }

    // Task
    @Override
    public List<Task> getListTask() {
        return new ArrayList<>(tasks.values());
    }

    @Override
    public void deleteAllTasks(){
        for (Task t : tasks.values()) {
            poPrioritetu.remove(t);
            historyManager.remove(t.getId());
        }
        tasks.clear();
    }

    @Override
    public Task getTaskById(int id){
        Task task = tasks.get(id);
        if (task != null) {
            historyManager.add(task);
        }
        return task;
    }

    @Override
    public void addTask(Task task){
        proveritPeresechenie(task, -1);
        task.setId(generateId());
        tasks.put(task.getId(), task);
        poPrioritetu.add(task);
    }

    @Override
    public void updateTask(Task task) {
        Task old = tasks.get(task.getId());
        if (old == null) return;
        proveritPeresechenie(task, task.getId());
        poPrioritetu.remove(old);
        tasks.put(task.getId(), task);
        poPrioritetu.add(task);
    }

    @Override
    public void removeTask(int id) {
        Task t = tasks.remove(id);
        if (t != null) {
            poPrioritetu.remove(t);
            historyManager.remove(id);
        }
    }

    // Epic
    @Override
    public List<Epic> getListEpic(){
        return new ArrayList<>(epics.values());
    }

    @Override
    public void deleteAllEpics(){
        for (Epic e : epics.values()) historyManager.remove(e.getId());
        for (Subtask s : subtasks.values()) {
            poPrioritetu.remove(s);
            historyManager.remove(s.getId());
        }
        epics.clear();
        subtasks.clear();
    }

    @Override
    public Epic getEpicById(int id){
        Epic epic = epics.get(id);
        if (epic != null) {
            historyManager.add(epic);
        }
        return epic;
    }

    @Override
    public void createEpic(Epic epic){
        epic.setId(generateId());
        epics.put(epic.getId(), epic);
        updateEpicStatus(epic);
        updateEpicTime(epic);
    }

    @Override
    public void updateEpic(Epic epic){
        if (epics.containsKey(epic.getId())) {
            epics.put(epic.getId(), epic);
            updateEpicStatus(epic);
            updateEpicTime(epic);
        }
    }

    @Override
    public void removeEpic(int id) {
        Epic epic = epics.get(id);
        if (epic == null) return;
        for (int idSub : epic.getIdSubtasks()) {
            Subtask s = subtasks.remove(idSub);
            if (s != null) poPrioritetu.remove(s);
            historyManager.remove(idSub);
        }
        epics.remove(id);
        historyManager.remove(id);
    }
    

    @Override
    public List<Subtask> getSubtaskInEpic(int idEpic) {
        List<Subtask> result = new ArrayList<>();
        Epic epic = epics.get(idEpic);
        if (epic != null) {
            for (int idSub : epic.getIdSubtasks()) {
                Subtask sub = subtasks.get(idSub);
                if (sub != null) {
                    result.add(sub);
                }
            }
        }
        return result;
    }

    // Subtask
    @Override
    public List<Subtask> getListSubtask() {
        return new ArrayList<>(subtasks.values());
    }

    @Override
    public void deleteAllSubtasks(){
        for (Subtask s : subtasks.values()){ 
            poPrioritetu.remove(s); 
            historyManager.remove(s.getId());
        }
        subtasks.clear();
        for (Epic epic: epics.values()){
            List<Integer> subIds = new ArrayList<>(epic.getIdSubtasks());
            for (int idSub: subIds){
                epic.removeIdSubtask(idSub);
            }
        }
        for (Epic epic : epics.values()) {
            updateEpicStatus(epic);
            updateEpicTime(epic);
        }
    }

    @Override
    public Subtask getSubtaskById(int id){
        Subtask subtask = subtasks.get(id);
        if (subtask != null) {
            historyManager.add(subtask);
        }
        return subtask;
    } 

    @Override
    public void addSubtask(Subtask subtask) {
        Epic epic = epics.get(subtask.getIdEpic());
        if (epic == null) return;
        proveritPeresechenie(subtask, -1);
        subtask.setId(generateId());
        subtasks.put(subtask.getId(), subtask);
        poPrioritetu.add(subtask);
        if (epic != null){
            epic.addIdSubtask(subtask.getId());
            updateEpicStatus(epic);
            updateEpicTime(epic);
        }
    }

    @Override
    public void updateSubtask(Subtask subtask) {
        Subtask old = subtasks.get(subtask.getId());
        if (old == null) return;

        proveritPeresechenie(subtask, subtask.getId());

        if (old.getIdEpic() != subtask.getIdEpic()) {
            Epic oldEpic = epics.get(old.getIdEpic());
            if (oldEpic != null) {
                oldEpic.removeIdSubtask(subtask.getId());
                updateEpicStatus(oldEpic);
                updateEpicTime(oldEpic);
            }
            Epic newEpic = epics.get(subtask.getIdEpic());
            if (newEpic != null) {
                newEpic.addIdSubtask(subtask.getId());
                updateEpicStatus(newEpic);
                updateEpicTime(newEpic);
            }
        }

        poPrioritetu.remove(old);
        subtasks.put(subtask.getId(), subtask);
        poPrioritetu.add(subtask);

        Epic epic = epics.get(subtask.getIdEpic());
        if (epic != null) {
            updateEpicStatus(epic);
            updateEpicTime(epic);
        }
    }
    
    @Override
    public void removeSubtask(int id){
        Subtask subtask = subtasks.remove(id);
        if (subtask != null) {
            poPrioritetu.remove(subtask);
            Epic epic = epics.get(subtask.getIdEpic());
            if (epic != null) {
                epic.removeIdSubtask(id);
                updateEpicStatus(epic);
                updateEpicTime(epic);
            }
            historyManager.remove(id);
        }
    }

    protected void updateEpicStatus(Epic epic) {
        List<Integer> subIds = epic.getIdSubtasks();
        
        if (subIds.isEmpty()) {
            epic.setStatus(TaskStatus.NEW);
            return;
        }

        boolean allNew = true;
        boolean allDone = true;

        for (int id : subIds) {
            Subtask sub = subtasks.get(id);
            if (sub == null) continue;
            
            if (sub.getStatus() != TaskStatus.NEW) {
                allNew = false;
            }
            if (sub.getStatus() != TaskStatus.DONE) {
                allDone = false;
            }
        }

        if (allNew) {
            epic.setStatus(TaskStatus.NEW);
        } else if (allDone) {
            epic.setStatus(TaskStatus.DONE);
        } else {
            epic.setStatus(TaskStatus.IN_PROGRESS);
        }
    }

    protected void updateEpicTime(Epic epic) {
        List<Subtask> subs = getSubtaskInEpic(epic.getId());
        if (subs.isEmpty()) {
            epic.zapolnitVremya(null, null, null);
            return;
        }

        Duration total = Duration.ZERO;
        LocalDateTime minStart = null;
        LocalDateTime maxEnd = null;

        for (Subtask s : subs) {
            if (s.getDuration() != null) {
                total = total.plus(s.getDuration());
            }
            if (s.getStartTime() != null &&
                    (minStart == null || s.getStartTime().isBefore(minStart))) {
                minStart = s.getStartTime();
            }
            if (s.getEndTime() != null &&
                    (maxEnd == null || s.getEndTime().isAfter(maxEnd))) {
                maxEnd = s.getEndTime();
            }
        }

        epic.zapolnitVremya(total, minStart, maxEnd);
    }

    private boolean estPeresechenie(Task a, Task b) {
        if (a.getStartTime() == null || a.getEndTime() == null) return false;
        if (b.getStartTime() == null || b.getEndTime() == null) return false;
        return a.getStartTime().isBefore(b.getEndTime())
                && b.getStartTime().isBefore(a.getEndTime());
    }

    protected void proveritPeresechenie(Task candidate, int ignoreId) {
        for (Task t : poPrioritetu) {
            if (t.getId() == ignoreId) continue;
            if (estPeresechenie(candidate, t)) {
                throw new IllegalArgumentException(
                        "Задача пересекается по времени с id=" + t.getId());
            }
        }
    }

    @Override
    public List<Task> poluchitPoPrioritetu() {
        return new ArrayList<>(poPrioritetu);
    }

    @Override
    public List<Task> history(){
        return historyManager.getHistory();
    }

    
       
}