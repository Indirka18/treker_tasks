package model;
import java.util.ArrayList;
import java.util.List;
import java.time.Duration;
import java.time.LocalDateTime;

public class Epic extends Task{
    private List<Integer> idSubtasks = new ArrayList<>();
    private LocalDateTime endTime;

    public Epic(String name, String details){
        super(name, details, TaskStatus.NEW);
    }

    @Override
    public Duration getDuration(){return duration;}
    @Override
    public LocalDateTime getStartTime(){return startTime;}
    @Override
    public LocalDateTime getEndTime() {return endTime;}
    
    public List<Integer> getIdSubtasks(){return new ArrayList<>(idSubtasks);}

    public void zapolnitVremya(Duration duration, LocalDateTime startTime, LocalDateTime endTime){
        this.duration = duration;
        this.startTime = startTime;
        this.endTime = endTime;
    }
    
    public void addIdSubtask(int idSub){
        idSubtasks.add(idSub);
    }

    public void removeIdSubtask(int idSub){
        idSubtasks.remove((Integer) idSub);
    }

    @Override
    public String toString(){
        return "Epic{id = " + getId() + ", name = " + getName() + ", details = " + getDetails() + ", status = " + getStatus() + ", idSubtasks = " + idSubtasks + ", startTime = " + getStartTime() + ", endTime = " + getEndTime() + "}";
    }
}