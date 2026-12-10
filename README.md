PARKING RESERVATION & MANAGEMENT SYSTEM

=======================================



A desktop Parking Management and Slot Reservation application built in Java (Swing), featuring user authentication/account management, an interactive visual parking map, and table-based reservation handling.





KEY FEATURES

------------

- User Management (`User.java`): Handles user profiles, roles/permissions, and authentication workflows.

- Interactive Parking Map (`ParkingMap.java`): Visual representation of parking zones and real-time slot availability.

- Reservation System (`Reservation.java`): Manages booking creation, scheduling, cancellation, and reservation tracking.

- Desktop GUI & Controls (`ParkingApp.java`, `ButtonRenderer.java`, `ButtonEditor.java`): Swing-based user interface with interactive action buttons embedded directly inside `JTable` views.





PROJECT STRUCTURE

-----------------

- ParkingApp.java       Main application entry point and primary Swing GUI controller

- User.java             User data model and account/session handling

- ParkingMap.java       Visual parking layout and slot status management

- Reservation.java      Parking spot reservation model and booking logic

- ButtonRenderer.java   Custom Swing `TableCellRenderer` for interactive table buttons

- ButtonEditor.java     Custom Swing `TableCellEditor` for handling table button clicks





GETTING STARTED

---------------

1. Prerequisites:

   - Java Development Kit (JDK) 8 or higher installed (`javac` and `java` available in PATH).



2. Compile the source files:

   javac *.java



3. Run the application:

   java ParkingApp





NOTES

-----

- Built as a Java object-oriented programming and GUI application project.

- Update the project title, data storage details (e.g., file/database persistence if configured), and license section as needed for your GitHub repository.
