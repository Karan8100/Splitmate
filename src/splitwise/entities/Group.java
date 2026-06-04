package src.splitwise.entities;
import java.util.UUID;

public class Group {
    private final String id;
    private final String name;

    // Constructor 1: For creating a NEW Group
    public Group(String name) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
    }

    // Constructor 2: For loading an EXISTING Group from MySQL
    public Group(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
}
