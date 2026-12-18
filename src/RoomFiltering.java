
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * "Find Rooms" window.
 *
 * Refactored: the booking rules now live in BookingService. This class only
 * handles the user interface and shows messages for the results.
 */
public class RoomFiltering extends JFrame {

    private final BookingService bookingService;

    private JComboBox<String> roomTypeBox;
    private DefaultListModel<String> roomListModel;
    private JList<String> roomList;

    // Rooms currently shown in the list, in the same order as the list rows
    private List<Room> displayedRooms = new ArrayList<>();

    public RoomFiltering() {
        this(BookingService.withSampleRooms());
    }

    public RoomFiltering(BookingService bookingService) {

        this.bookingService = bookingService;

        setTitle("Smart Campus Booking - Find Rooms");
        setSize(550, 420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        // Room filter
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JLabel filterLabel = new JLabel("Filter by room type:");

        String[] roomTypes = {
            BookingService.ALL_ROOMS,
            "Study Room",
            "Meeting Room",
            "Computer Lab"
        };

        roomTypeBox = new JComboBox<>(roomTypes);

        filterPanel.add(filterLabel);
        filterPanel.add(roomTypeBox);

        // Room list
        roomListModel = new DefaultListModel<>();
        roomList = new JList<>(roomListModel);
        roomList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(roomList);

        // Buttons
        JButton filterButton = new JButton("Filter Rooms");
        JButton bookButton = new JButton("Book Room");
        JButton viewButton = new JButton("View Bookings");
        JButton cancelButton = new JButton("Cancel Booking");

        filterButton.addActionListener(e -> filterRooms());
        bookButton.addActionListener(e -> bookRoom());
        viewButton.addActionListener(e -> viewBookings());
        cancelButton.addActionListener(e -> cancelBooking());

        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));

        buttonPanel.add(filterButton);
        buttonPanel.add(bookButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(cancelButton);

        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        add(panel);

        filterRooms();
    }

    // Filter rooms by type
    private void filterRooms() {

        roomListModel.clear();

        String selectedType = (String) roomTypeBox.getSelectedItem();
        displayedRooms = bookingService.filterByType(selectedType);

        for (Room room : displayedRooms) {
            roomListModel.addElement(room.toString());
        }
    }

    // Book selected room
    private void bookRoom() {

        int selectedIndex = roomList.getSelectedIndex();

        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "Please select a room first.");
            return;
        }

        Room selectedRoom = displayedRooms.get(selectedIndex);

        if (selectedRoom.isBooked()) {
            JOptionPane.showMessageDialog(this, "This room is already booked.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            this,
            "Do you want to book " + selectedRoom.getName() + "?",
            "Confirm Booking",
            JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            try {
                bookingService.bookRoom(selectedRoom.getName());
                new BookingConfirmation(selectedRoom.getName()).setVisible(true);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
            filterRooms();
        }
    }

    // View existing bookings
    private void viewBookings() {

        List<String> myBookings = bookingService.getMyBookings();

        if (myBookings.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "You have no bookings."
            );
            return;
        }

        StringBuilder bookingList = new StringBuilder("Your Bookings:\n\n");

        for (String booking : myBookings) {
            bookingList.append("- ").append(booking).append("\n");
        }

        JOptionPane.showMessageDialog(
            this,
            bookingList.toString(),
            "My Bookings",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // Cancel an existing booking
    private void cancelBooking() {

        List<String> myBookings = bookingService.getMyBookings();

        if (myBookings.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "You have no bookings to cancel."
            );
            return;
        }

        String selectedBooking = (String) JOptionPane.showInputDialog(
            this,
            "Select a booking to cancel:",
            "Cancel Booking",
            JOptionPane.QUESTION_MESSAGE,
            null,
            myBookings.toArray(new String[0]),
            myBookings.get(0)
        );

        if (selectedBooking == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to cancel " + selectedBooking + "?",
            "Confirm Cancellation",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                bookingService.cancelBooking(selectedBooking);
                JOptionPane.showMessageDialog(
                    this,
                    "Booking cancelled successfully."
                );
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
            filterRooms();
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new RoomFiltering().setVisible(true);
        });
    }
}
