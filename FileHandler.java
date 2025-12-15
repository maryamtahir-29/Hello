import java.io.*;
import java.util.*;

class FileHandler {
    private static final String FLIGHTS_FILE = "flights.txt";
    private static final String PASSENGERS_FILE = "passengers.txt";
    private static final String BOOKINGS_FILE = "bookings.txt";
    
    // Save flights to file
    public static void saveFlights(List<Flight> flights) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FLIGHTS_FILE))) {
            for (Flight flight : flights) {
                writer.write(flight.toFileString());
                writer.newLine();
            }
        }
    }
    
    // Load flights from file
    public static List<Flight> loadFlights() throws IOException {
        List<Flight> flights = new ArrayList<>();
        File file = new File(FLIGHTS_FILE);
        
        if (!file.exists()) {
            return flights;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    flights.add(Flight.fromFileString(line));
                }
            }
        }
        return flights;
    }
    
    // Save passengers to file
    public static void savePassengers(List<Passenger> passengers) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PASSENGERS_FILE))) {
            for (Passenger passenger : passengers) {
                writer.write(passenger.toFileString());
                writer.newLine();
            }
        }
    }
    
    // Load passengers from file
    public static List<Passenger> loadPassengers() throws IOException {
        List<Passenger> passengers = new ArrayList<>();
        File file = new File(PASSENGERS_FILE);
        
        if (!file.exists()) {
            return passengers;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    passengers.add(Passenger.fromFileString(line));
                }
            }
        }
        return passengers;
    }
    
    // Save bookings to file
    public static void saveBookings(List<Booking> bookings) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(BOOKINGS_FILE))) {
            for (Booking booking : bookings) {
                writer.write(booking.toFileString());
                writer.newLine();
            }
        }
    }
    
    // Load bookings from file
    public static List<Booking> loadBookings(List<Passenger> passengers, 
                                            List<Flight> flights) throws IOException {
        List<Booking> bookings = new ArrayList<>();
        File file = new File(BOOKINGS_FILE);
        
        if (!file.exists()) {
            return bookings;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    String[] parts = line.split(",");
                    String passengerId = parts[1];
                    String flightNumber = parts[2];
                    
                    // Find corresponding passenger and flight
                    Passenger passenger = passengers.stream()
                        .filter(p -> p.getId().equals(passengerId))
                        .findFirst()
                        .orElse(null);
                    
                    Flight flight = flights.stream()
                        .filter(f -> f.getFlightNumber().equals(flightNumber))
                        .findFirst()
                        .orElse(null);
                    
                    if (passenger != null && flight != null) {
                        bookings.add(Booking.fromFileString(line, passenger, flight));
                    }
                }
            }
        }
        return bookings;
    }
}