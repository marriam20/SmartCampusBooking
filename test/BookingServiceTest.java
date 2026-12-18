import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Unit tests for the user story:
 * "As a student, I want to find, book and cancel campus rooms,
 *  so that I can reserve a space to study or meet."
 *
 * Sample data (BookingService.withSampleRooms):
 *   Study Room 1    - Study Room   - Available
 *   Study Room 2    - Study Room   - Booked
 *   Meeting Room 1  - Meeting Room - Available
 *   Meeting Room 2  - Meeting Room - Available
 *   Computer Lab 1  - Computer Lab - Booked
 */
@DisplayName("BookingService")
class BookingServiceTest {

    private BookingService service;

    @BeforeEach
    void setUp() {
        // A fresh service for every test, so tests do not affect each other
        service = BookingService.withSampleRooms();
    }

    @Nested
    @DisplayName("Filtering rooms")
    class Filtering {

        @Test
        @DisplayName("'All Rooms' returns every room")
        void allRoomsReturnsEveryRoom() {
            assertEquals(5, service.filterByType(BookingService.ALL_ROOMS).size());
        }

        @Test
        @DisplayName("Filtering by type returns only rooms of that type")
        void filterByTypeReturnsOnlyThatType() {
            List<Room> result = service.filterByType("Study Room");

            assertEquals(2, result.size());
            for (Room room : result) {
                assertEquals("Study Room", room.getType());
            }
        }

        @Test
        @DisplayName("A type with no rooms returns an empty list")
        void unknownTypeReturnsEmptyList() {
            assertTrue(service.filterByType("Lecture Hall").isEmpty());
        }
    }

    @Nested
    @DisplayName("Booking a room")
    class Booking {

        @Test
        @DisplayName("Booking an available room marks it booked and adds it to my bookings")
        void bookAvailableRoom() {
            service.bookRoom("Study Room 1");

            assertTrue(service.findRoom("Study Room 1").isBooked());
            assertEquals("Booked", service.findRoom("Study Room 1").getStatus());
            assertTrue(service.getMyBookings().contains("Study Room 1"));
        }

        @Test
        @DisplayName("Booking an already booked room is rejected")
        void bookAlreadyBookedRoomIsRejected() {
            IllegalStateException ex = assertThrows(IllegalStateException.class,
                    () -> service.bookRoom("Study Room 2"));

            assertEquals("Study Room 2 is already booked", ex.getMessage());
            assertTrue(service.getMyBookings().isEmpty());
        }

        @Test
        @DisplayName("The same room cannot be booked twice")
        void cannotDoubleBook() {
            service.bookRoom("Meeting Room 1");

            assertThrows(IllegalStateException.class, () -> service.bookRoom("Meeting Room 1"));
            assertEquals(1, service.getMyBookings().size());
        }

        @Test
        @DisplayName("Booking a room that does not exist is rejected")
        void bookUnknownRoomIsRejected() {
            assertThrows(IllegalArgumentException.class, () -> service.bookRoom("Room 999"));
        }

        @ParameterizedTest(name = "name = \"{0}\"")
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("Booking with a missing room name is rejected")
        void bookWithBlankNameIsRejected(String name) {
            assertThrows(IllegalArgumentException.class, () -> service.bookRoom(name));
        }
    }

    @Nested
    @DisplayName("Cancelling a booking")
    class Cancelling {

        @Test
        @DisplayName("Cancelling my booking makes the room available again")
        void cancelMakesRoomAvailable() {
            service.bookRoom("Meeting Room 2");

            service.cancelBooking("Meeting Room 2");

            assertFalse(service.findRoom("Meeting Room 2").isBooked());
            assertTrue(service.getMyBookings().isEmpty());
        }

        @Test
        @DisplayName("I cannot cancel a room that someone else booked")
        void cannotCancelSomeoneElsesBooking() {
            assertThrows(IllegalStateException.class, () -> service.cancelBooking("Computer Lab 1"));

            // The room must stay booked for the other person
            assertTrue(service.findRoom("Computer Lab 1").isBooked());
        }

        @Test
        @DisplayName("Regression: a room can be booked again after it is cancelled")
        void bookCancelRebook() {
            service.bookRoom("Study Room 1");
            service.cancelBooking("Study Room 1");
            service.bookRoom("Study Room 1");

            assertTrue(service.findRoom("Study Room 1").isBooked());
            assertEquals(1, service.getMyBookings().size());
        }
    }

    @Nested
    @DisplayName("Data integrity (quality improvements)")
    class DataIntegrity {

        @Test
        @DisplayName("Two rooms cannot have the same name")
        void duplicateRoomNamesRejected() {
            assertThrows(IllegalArgumentException.class,
                    () -> service.addRoom(new Room("Study Room 1", "Study Room", false)));
        }

        @Test
        @DisplayName("My bookings cannot be changed from outside the service")
        void myBookingsIsReadOnly() {
            service.bookRoom("Study Room 1");

            assertThrows(UnsupportedOperationException.class,
                    () -> service.getMyBookings().clear());
        }

        @Test
        @DisplayName("Each service has its own data (no shared static state)")
        void servicesAreIndependent() {
            BookingService other = BookingService.withSampleRooms();

            service.bookRoom("Study Room 1");

            assertFalse(other.findRoom("Study Room 1").isBooked());
            assertTrue(other.getMyBookings().isEmpty());
        }
    }
}
