package view.dto;

public class SubjectDto {
    public final String id;
    public final String name;
    public final int credit;
    public final String teacher;
    public final String prerequisiteId;
    public final int maxSeats;
    public final int enrolled;

    public SubjectDto(String id, String name, int credit, String teacher, String prerequisiteId, int maxSeats,
            int enrolled) {
        this.id = id;
        this.name = name;
        this.credit = credit;
        this.teacher = teacher;
        this.prerequisiteId = prerequisiteId;
        this.maxSeats = maxSeats;
        this.enrolled = enrolled;
    }
}
