package model;
import java.util.Objects;
import java.time.Duration;
import java.time.LocalDateTime;

public class Task{
    private int id;
    private String name;
    private String details;
    private TaskStatus status;
    protected Duration duration;
    protected LocalDateTime startTime;

    public Task(String name, String details, TaskStatus status) {
        this(name, details, status, null, null);
    }

    public Task(String name, String details, TaskStatus status, Duration duration, LocalDateTime startTime){
        this.name = name;
        this.details = details;
        this.status = status;
        this.duration = duration;
        this.startTime = startTime;
    }

    public int getId(){return id;}
    public String getName(){return name;}
    public String getDetails(){return details;}
    public TaskStatus getStatus(){return status;}
    public Duration getDuration(){return duration;}
    public LocalDateTime getStartTime(){return startTime;}

    public void setId(int id) { this.id = id; }
    public void setName(String name){this.name = name;}
    public void setDetails(String details){this.details = details;}
    public void setStatus(TaskStatus status){this.status = status;}
    public void setDuration(Duration duration){this.duration = duration;}
    public void setStartTime(LocalDateTime startTime){this.startTime = startTime;}

    public LocalDateTime getEndTime(){
        if (duration != null && startTime != null){
            return startTime.plus(duration);
        }
        return null;
    }

    @Override
    public boolean equals(Object o){
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task zadachi = (Task) o;
        return id == zadachi.id;  
    }

    @Override
    public int hashCode(){
        return Objects.hash(id);
    }

    @Override
    public String toString(){
        return "Task{id = " + id + ", name = " + name + ", details = " + details + ", status = " + status + ", startTime = " + startTime + ", endTime = " + getEndTime() + "}";
    }
}