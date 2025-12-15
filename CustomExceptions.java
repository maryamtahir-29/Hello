class FlightNotFoundException extends Exception {
    public FlightNotFoundException(String message) {
        super(message);
    }
}

class SeatNotAvailableException extends Exception {
    public SeatNotAvailableException(String message) {
        super(message);
    }
}

class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }
}