interface IPayable {
    double calculateTotal();
    String getPaymentStatus();
    void processPayment();
}

class Booking implements IPayable {
    private String bookingId;
    private Passenger passenger;
    private Flight flight;
    private String seatNumber;
    private double totalAmount;
    private String paymentStatus;
    private String bookingDate;
    
    public Booking(String bookingId, Passenger passenger, Flight flight, 
                   String seatNumber, String bookingDate) {
        this.bookingId = bookingId;
        this.passenger = passenger;
        this.flight = flight;
        this.seatNumber = seatNumber;
        this.bookingDate = bookingDate;
        this.totalAmount = flight.getBaseFare();
        this.paymentStatus = "Pending";
    }
    
    // Encapsulation
    public String getBookingId() { return bookingId; }
    public Passenger getPassenger() { return passenger; }
    public Flight getFlight() { return flight; }
    public String getSeatNumber() { return seatNumber; }
    public String getBookingDate() { return bookingDate; }
    
    // Interface implementation - Polymorphism
    @Override
    public double calculateTotal() {
        // Add taxes and service charges
        return totalAmount * 1.18; // 18% tax
    }
    
    @Override
    public String getPaymentStatus() {
        return paymentStatus;
    }
    
    @Override
    public void processPayment() {
        this.paymentStatus = "Paid";
        this.totalAmount = calculateTotal();
    }
    
    public String toFileString() {
        return bookingId + "," + passenger.getId() + "," + flight.getFlightNumber() + "," + 
               seatNumber + "," + totalAmount + "," + paymentStatus + "," + bookingDate;
    }
    
    public static Booking fromFileString(String line, Passenger passenger, Flight flight) {
        String[] parts = line.split(",");
        Booking b = new Booking(parts[0], passenger, flight, parts[3], parts[6]);
        b.totalAmount = Double.parseDouble(parts[4]);
        b.paymentStatus = parts[5];
        return b;
    }
}