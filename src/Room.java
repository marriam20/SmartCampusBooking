/**
 * A bookable campus room.
 *
 * Replaces the old String[] {name, type, status} arrays, so code no longer
 * depends on "magic" index positions such as room[2].
 */
public class Room {

    private final String name;
    private final String type;
    private boolean booked;

    public Room(String name, String type, boolean booked) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Room name must not be empty");
        }
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Room type must not be empty");
        }
        this.name = name.trim();
        this.type = type.trim();
        this.booked = booked;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public boolean isBooked() {
        return booked;
    }

    void setBooked(boolean booked) {
        this.booked = booked;
    }

    public String getStatus() {
        return booked ? "Booked" : "Available";
    }

    @Override
    public String toString() {
        return name + " | " + type + " | " + getStatus();
    }
}
