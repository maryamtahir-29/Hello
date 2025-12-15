class Flight {
    private String flightNumber;
    private String source;
    private String destination;
    private String departureTime;
    private String arrivalTime;
    private int totalSeats;
    private int availableSeats;
    private double baseFare;
    
    public Flight(String flightNumber, String source, String destination, 
                  String departureTime, String arrivalTime, int totalSeats, double baseFare) {
        this.flightNumber = flightNumber;
        this.source = source;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.totalSeats = totalSeats;
        this.availableSeats = totalSeats;
        this.baseFare = baseFare;
    }
    
    // Encapsulation - Getters and Setters
    public String getFlightNumber() { return flightNumber; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public String getDepartureTime() { return departureTime; }
    public String getArrivalTime() { return arrivalTime; }
    public int getTotalSeats() { return totalSeats; }
    public int getAvailableSeats() { return availableSeats; }
    public double getBaseFare() { return baseFare; }
    
    public void setDepartureTime(String time) { this.departureTime = time; }
    public void setArrivalTime(String time) { this.arrivalTime = time; }
    public void setBaseFare(double fare) { this.baseFare = fare; }
    
    public boolean bookSeat() {
        if (availableSeats > 0) {
            availableSeats--;
            return true;
        }
        return false;
    }
    
    public void cancelSeat() {
        if (availableSeats < totalSeats) {
            availableSeats++;
        }
    }
    
    public String toFileString() {
        return flightNumber + "," + source + "," + destination + "," + 
               departureTime + "," + arrivalTime + "," + totalSeats + "," + 
               availableSeats + "," + baseFare;
    }
    
    public static Flight fromFileString(String line) {
        String[] parts = line.split(",");
        Flight f = new Flight(parts[0], parts[1], parts[2], parts[3], 
                             parts[4], Integer.parseInt(parts[5]), Double.parseDouble(parts[7]));
        f.availableSeats = Integer.parseInt(parts[6]);
        return f;
    }
}