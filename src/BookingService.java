import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Booking logic for Smart Campus Room Booking.
 *
 * This class holds the rules for filtering, booking and cancelling rooms.
 * It has no Swing code, so it can be unit-tested with JUnit. The GUI
 * (RoomFiltering) only displays results and calls these methods.
 */
public class BookingService {

    public static final String ALL_ROOMS = "All Rooms";

    private final List<Room> rooms = new ArrayList<>();
    private final List<String> myBookings = new ArrayList<>();

    /** Creates a service with the sample rooms used by the application. */
    public static BookingService withSampleRooms() {
        BookingService service = new BookingService();
        service.addRoom(new Room("Study Room 1", "Study Room", false));
        service.addRoom(new Room("Study Room 2", "Study Room", true));
        service.addRoom(new Room("Meeting Room 1", "Meeting Room", false));
        service.addRoom(new Room("Meeting Room 2", "Meeting Room", false));
        service.addRoom(new Room("Computer Lab 1", "Computer Lab", true));
        return service;
    }

    /** Adds a room. Room names must be unique (ignoring case). */
    public void addRoom(Room room) {
        if (room == null) {
            throw new IllegalArgumentException("Room must not be null");
        }
        if (findRoom(room.getName()) != null) {
            throw new IllegalArgumentException("A room called '" + room.getName() + "' already exists");
        }
        rooms.add(room);
    }

    /** All rooms, read-only. */
    public List<Room> getRooms() {
        return Collections.unmodifiableList(rooms);
    }

    /**
     * Returns the rooms of the given type.
     * "All Rooms" (or null) returns every room.
     */
    public List<Room> filterByType(String type) {
        List<Room> result = new ArrayList<>();
        for (Room room : rooms) {
            if (type == null || ALL_ROOMS.equals(type) || room.getType().equals(type)) {
                result.add(room);
            }
        }
        return result;
    }

    /** Finds a room by name (ignoring case), or returns null if there is none. */
    public Room findRoom(String name) {
        if (name == null) {
            return null;
        }
        for (Room room : rooms) {
            if (room.getName().equalsIgnoreCase(name.trim())) {
                return room;
            }
        }
        return null;
    }

    /**
     * Books a room for the current user.
     *
     * @throws IllegalArgumentException if the name is empty or the room does not exist
     * @throws IllegalStateException    if the room is already booked
     */
    public void bookRoom(String roomName) {
        Room room = requireRoom(roomName);
        if (room.isBooked()) {
            throw new IllegalStateException(room.getName() + " is already booked");
        }
        room.setBooked(true);
        myBookings.add(room.getName());
    }

    /**
     * Cancels one of the current user's bookings and makes the room available again.
     *
     * @throws IllegalArgumentException if the name is empty or the room does not exist
     * @throws IllegalStateException    if the user has not booked this room
     */
    public void cancelBooking(String roomName) {
        Room room = requireRoom(roomName);
        if (!myBookings.remove(room.getName())) {
            throw new IllegalStateException("You have no booking for " + room.getName());
        }
        room.setBooked(false);
    }

    /** The current user's bookings, read-only. */
    public List<String> getMyBookings() {
        return Collections.unmodifiableList(myBookings);
    }

    private Room requireRoom(String roomName) {
        if (roomName == null || roomName.trim().isEmpty()) {
            throw new IllegalArgumentException("Room name must not be empty");
        }
        Room room = findRoom(roomName);
        if (room == null) {
            throw new IllegalArgumentException("Room not found: " + roomName);
        }
        return room;
    }
}
