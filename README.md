# Smart Campus Room Booking

A Java Swing desktop application that lets students log in, find campus rooms by type, book an available room, view their bookings and cancel a booking.

Built for the Agile Software Design 3 individual project. Work was planned and tracked in Jira over two sprints.

## Features

| Feature | Description |
|---|---|
| Login | Students sign in before they can use the system |
| Dashboard | Find Rooms, View User Profile and Log Out |
| Find and filter rooms | List all rooms, or filter by Study Room, Meeting Room or Computer Lab |
| Book a room | Book an available room and see a confirmation window |
| View bookings | See the rooms you have booked |
| Cancel a booking | Cancel one of your bookings; the room becomes available again |

## Project structure

```
src/
  AuthenticationWindow.java   Login screen (entry point)
  MainDashboard.java          Dashboard after login
  RoomFiltering.java          Find, book, view and cancel rooms (GUI only)
  BookingConfirmation.java    Booking confirmation window
  BookingService.java         Booking rules: filter, book, cancel (no GUI code)
  Room.java                   A bookable room (name, type, booked status)
test/
  BookingServiceTest.java     JUnit 5 unit tests for BookingService
```

## Requirements

- Java 8 or later
- Eclipse IDE (JUnit 5 comes with Eclipse)

## How to run

1. In Eclipse, choose **File > Import > Existing Projects into Workspace** and select this folder.
2. Open `src/AuthenticationWindow.java` and choose **Run As > Java Application**.
3. Log in with the demo account: username `student`, password `password123`.

## How to run the tests

In Eclipse, right-click the `test` folder (or `BookingServiceTest.java`) and choose **Run As > JUnit Test**.

The tests cover:

- filtering rooms by type, including "All Rooms" and a type with no rooms
- booking an available room, an already booked room, a room that does not exist and a blank room name
- cancelling a booking, cancelling a room the user did not book, and booking a room again after cancelling
- data integrity: unique room names, read-only booking list, and independent data for each service

## Design and quality improvements

- Booking rules were moved out of the Swing window (`RoomFiltering`) into `BookingService`, so they can be unit-tested without opening a GUI.
- Rooms are now `Room` objects instead of `String[]` arrays with fixed index positions.
- The shared `static` room and booking lists were removed from the GUI class. Each `BookingService` owns its own data, and the dashboard shares one service between windows.
- Invalid actions (empty name, unknown room, double booking, cancelling someone else's booking) are rejected with clear error messages.

## Known limitations

- Data is stored in memory only, so bookings are lost when the application closes.
- There is one hard-coded demo login, and no real user accounts.
- Bookings have no date or time slot. A room is either booked or available.
- "View User Profile" shows a placeholder message.

## Future improvements

- Save rooms, users and bookings in a database or file
- Add booking dates and time slots
- Real user registration and secure password storage
- An admin screen for adding and managing rooms
