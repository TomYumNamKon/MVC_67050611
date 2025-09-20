package model;
import java.util.Objects;

public class Subject {
    private final String id;
    private final String name;
    private final int credit;
    private final String teacher;
    private final String prerequisiteId;
    private final int maxSeats;  // -1 = ไม่จำกัด
    private int enrolled;

    public Subject(String id, String name, int credit, String teacher, String prerequisiteId, int maxSeats, int enrolled){
        this.id = id;
        this.name = name;
        this.credit = credit;
        this.teacher = teacher;
        this.prerequisiteId = prerequisiteId;
        this.maxSeats = maxSeats;
        this.enrolled = enrolled;
    }

    public String getId(){ return id; }
    public String getName(){ return name; }
    public int getCredit(){ return credit; }
    public String getTeacher(){ return teacher; }
    public String getPrerequisiteId(){ return prerequisiteId; }
    public int getMaxSeats(){ return maxSeats; }
    public int getEnrolled(){ return enrolled; }
    public boolean isUnlimited(){ return maxSeats < 0; }
    public boolean hasSeat(){ return isUnlimited() || enrolled < maxSeats; }
    public void incrementEnrolled(){ enrolled++; if (enrolled < 0) enrolled = 0; }

    @Override public boolean equals(Object o){
        if (this == o) return true;
        if (!(o instanceof Subject s)) return false;
        return Objects.equals(id, s.id);
    }
    @Override public int hashCode(){ return Objects.hash(id); }
}
