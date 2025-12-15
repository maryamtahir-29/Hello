import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AirlineManagementSystem extends JFrame {
    private List<Flight> flights = new ArrayList<>();
    private List<Passenger> passengers = new ArrayList<>();
    private List<Booking> bookings = new ArrayList<>();
    private DefaultTableModel flightsModel, passengersModel, bookingsModel;

    public AirlineManagementSystem() {
        loadData();
        setTitle("Airline Management System");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Flights", createFlightsPanel());
        tabs.addTab("Passengers", createPassengersPanel());
        tabs.addTab("Bookings", createBookingsPanel());
        tabs.addTab("Search", createSearchPanel());
        add(tabs);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { saveData(); }
        });
    }

    private JPanel createFlightsPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        flightsModel = new DefaultTableModel(new String[]{"Flight No", "Source", "Destination", "Departure", "Arrival", "Seats", "Fare"}, 0);
        JTable table = new JTable(flightsModel);
        refreshFlights();

        JPanel btnPanel = new JPanel();
        JButton addBtn = new JButton("Add Flight"), delBtn = new JButton("Delete"), refBtn = new JButton("Refresh");
        addBtn.addActionListener(e -> addFlight());
        delBtn.addActionListener(e -> delete(table, flights, this::refreshFlights));
        refBtn.addActionListener(e -> refreshFlights());
        btnPanel.add(addBtn); btnPanel.add(delBtn); btnPanel.add(refBtn);

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(btnPanel, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createPassengersPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        passengersModel = new DefaultTableModel(new String[]{"ID", "Name", "Email", "Phone", "Passport"}, 0);
        JTable table = new JTable(passengersModel);
        refreshPassengers();

        JPanel btnPanel = new JPanel();
        JButton addBtn = new JButton("Add Passenger"), delBtn = new JButton("Delete"), refBtn = new JButton("Refresh");
        addBtn.addActionListener(e -> addPassenger());
        delBtn.addActionListener(e -> delete(table, passengers, this::refreshPassengers));
        refBtn.addActionListener(e -> refreshPassengers());
        btnPanel.add(addBtn); btnPanel.add(delBtn); btnPanel.add(refBtn);

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(btnPanel, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createBookingsPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bookingsModel = new DefaultTableModel(new String[]{"ID", "Passenger", "Flight", "Seat", "Amount", "Status", "Date"}, 0);
        JTable table = new JTable(bookingsModel);
        refreshBookings();

        JPanel btnPanel = new JPanel();
        JButton bookBtn = new JButton("New Booking"), payBtn = new JButton("Pay"), cancelBtn = new JButton("Cancel"), refBtn = new JButton("Refresh");
        bookBtn.addActionListener(e -> createBooking());
        payBtn.addActionListener(e -> processPayment(table));
        cancelBtn.addActionListener(e -> cancelBooking(table));
        refBtn.addActionListener(e -> refreshBookings());
        btnPanel.add(bookBtn); btnPanel.add(payBtn); btnPanel.add(cancelBtn); btnPanel.add(refBtn);

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(btnPanel, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createSearchPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel searchPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        JTextField srcField = new JTextField(), dstField = new JTextField();
        JButton searchBtn = new JButton("Search");
        searchPanel.add(new JLabel("Source:")); searchPanel.add(srcField);
        searchPanel.add(new JLabel("Destination:")); searchPanel.add(dstField);
        searchPanel.add(new JLabel()); searchPanel.add(searchBtn);

        DefaultTableModel searchModel = new DefaultTableModel(new String[]{"Flight No", "Source", "Destination", "Departure", "Arrival", "Seats", "Fare"}, 0);
        JTable table = new JTable(searchModel);

        searchBtn.addActionListener(e -> {
            searchModel.setRowCount(0);
            String src = srcField.getText().toLowerCase(), dst = dstField.getText().toLowerCase();
            for (Flight f : flights) {
                if ((src.isEmpty() || f.getSource().toLowerCase().contains(src)) &&
                    (dst.isEmpty() || f.getDestination().toLowerCase().contains(dst))) {
                    searchModel.addRow(new Object[]{f.getFlightNumber(), f.getSource(), f.getDestination(),
                        f.getDepartureTime(), f.getArrivalTime(), f.getAvailableSeats(), String.format("$%.2f", f.getBaseFare())});
                }
            }
        });

        p.add(searchPanel, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private void addFlight() {
        JDialog dlg = new JDialog(this, "Add Flight", true);
        dlg.setLayout(new GridLayout(8, 2, 10, 10));
        JTextField[] fields = new JTextField[7];
        String[] labels = {"Flight No:", "Source:", "Destination:", "Departure:", "Arrival:", "Seats:", "Fare:"};
        for (int i = 0; i < 7; i++) {
            dlg.add(new JLabel(labels[i]));
            dlg.add(fields[i] = new JTextField());
        }

        JButton okBtn = new JButton("Add"), cancelBtn = new JButton("Cancel");
        okBtn.addActionListener(e -> {
            try {
                for (JTextField f : fields) {
                    if (f.getText().trim().isEmpty()) {
                        showMsg("All fields are required!", true);
                        return;
                    }
                }
                if (flights.stream().anyMatch(f -> f.getFlightNumber().equalsIgnoreCase(fields[0].getText().trim()))) {
                    showMsg("Flight already exists!", true);
                    return;
                }
                int seats = Integer.parseInt(fields[5].getText().trim());
                double fare = Double.parseDouble(fields[6].getText().trim());
                if (seats <= 0 || fare <= 0) {
                    showMsg("Seats and Fare must be positive!", true);
                    return;
                }
                flights.add(new Flight(fields[0].getText().trim(), fields[1].getText().trim(),
                    fields[2].getText().trim(), fields[3].getText().trim(), fields[4].getText().trim(), seats, fare));
                refreshFlights();
                saveData();
                dlg.dispose();
                showMsg("Flight added!", false);
            } catch (NumberFormatException ex) {
                showMsg("Invalid number format!", true);
            }
        });
        cancelBtn.addActionListener(e -> dlg.dispose());
        dlg.add(okBtn); dlg.add(cancelBtn);
        dlg.setSize(400, 350);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void addPassenger() {
        JDialog dlg = new JDialog(this, "Add Passenger", true);
        dlg.setLayout(new GridLayout(6, 2, 10, 10));
        JTextField[] fields = new JTextField[5];
        String[] labels = {"ID:", "Name:", "Email:", "Phone:", "Passport:"};
        for (int i = 0; i < 5; i++) {
            dlg.add(new JLabel(labels[i]));
            dlg.add(fields[i] = new JTextField());
        }

        JButton okBtn = new JButton("Add"), cancelBtn = new JButton("Cancel");
        okBtn.addActionListener(e -> {
            for (JTextField f : fields) {
                if (f.getText().trim().isEmpty()) {
                    showMsg("All fields are required!", true);
                    return;
                }
            }
            if (passengers.stream().anyMatch(p -> p.getId().equalsIgnoreCase(fields[0].getText().trim()))) {
                showMsg("Passenger ID already exists!", true);
                return;
            }
            if (!fields[2].getText().contains("@") || !fields[2].getText().contains(".")) {
                showMsg("Invalid email format!", true);
                return;
            }
            passengers.add(new Passenger(fields[0].getText().trim(), fields[1].getText().trim(),
                fields[2].getText().trim(), fields[3].getText().trim(), fields[4].getText().trim()));
            refreshPassengers();
            saveData();
            dlg.dispose();
            showMsg("Passenger added!", false);
        });
        cancelBtn.addActionListener(e -> dlg.dispose());
        dlg.add(okBtn); dlg.add(cancelBtn);
        dlg.setSize(400, 280);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void createBooking() {
        if (passengers.isEmpty() || flights.isEmpty()) {
            showMsg("Add passengers and flights first!", true);
            return;
        }

        JDialog dlg = new JDialog(this, "Create Booking", true);
        dlg.setLayout(new GridLayout(5, 2, 10, 10));
        JTextField idField = new JTextField("BK" + System.currentTimeMillis());
        idField.setEditable(false);
        JComboBox<String> psgBox = new JComboBox<>();
        passengers.forEach(p -> psgBox.addItem(p.getId() + " - " + p.getName()));
        JComboBox<String> fltBox = new JComboBox<>();
        List<Flight> avail = new ArrayList<>();
        flights.stream().filter(f -> f.getAvailableSeats() > 0).forEach(f -> {
            avail.add(f);
            fltBox.addItem(f.getFlightNumber() + " (" + f.getSource() + " → " + f.getDestination() + ")");
        });
        JTextField seatField = new JTextField();

        dlg.add(new JLabel("Booking ID:")); dlg.add(idField);
        dlg.add(new JLabel("Passenger:")); dlg.add(psgBox);
        dlg.add(new JLabel("Flight:")); dlg.add(fltBox);
        dlg.add(new JLabel("Seat:")); dlg.add(seatField);

        JButton bookBtn = new JButton("Book"), cancelBtn = new JButton("Cancel");
        bookBtn.addActionListener(e -> {
            try {
                if (seatField.getText().trim().isEmpty()) {
                    showMsg("Seat number is required!", true);
                    return;
                }
                Flight f = avail.get(fltBox.getSelectedIndex());
                if (!f.bookSeat()) throw new SeatNotAvailableException("No seats!");
                bookings.add(new Booking(idField.getText(), passengers.get(psgBox.getSelectedIndex()),
                    f, seatField.getText().trim(), LocalDate.now().toString()));
                refreshBookings();
                refreshFlights();
                saveData();
                dlg.dispose();
                showMsg("Booking created!", false);
            } catch (Exception ex) {
                showMsg("Error: " + ex.getMessage(), true);
            }
        });
        cancelBtn.addActionListener(e -> dlg.dispose());
        dlg.add(bookBtn); dlg.add(cancelBtn);
        dlg.setSize(400, 250);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void processPayment(JTable t) {
        if (t.getSelectedRow() == -1) { showMsg("Select booking!", true); return; }
        Booking b = bookings.get(t.getSelectedRow());
        if ("Paid".equals(b.getPaymentStatus())) { showMsg("Already paid!", true); return; }
        b.processPayment();
        refreshBookings();
        saveData();
        showMsg("Payment processed!", false);
    }

    private void cancelBooking(JTable t) {
        if (t.getSelectedRow() == -1) { showMsg("Select booking!", true); return; }
        Booking b = bookings.get(t.getSelectedRow());
        b.getFlight().cancelSeat();
        bookings.remove(t.getSelectedRow());
        refreshBookings();
        refreshFlights();
        saveData();
        showMsg("Booking cancelled!", false);
    }

    private void delete(JTable t, List<?> list, Runnable refresh) {
        if (t.getSelectedRow() == -1) { showMsg("Select a row!", true); return; }
        list.remove(t.getSelectedRow());
        refresh.run();
        saveData();
    }

    private void refreshFlights() {
        flightsModel.setRowCount(0);
        flights.forEach(f -> flightsModel.addRow(new Object[]{f.getFlightNumber(), f.getSource(),
            f.getDestination(), f.getDepartureTime(), f.getArrivalTime(),
            f.getAvailableSeats(), String.format("$%.2f", f.getBaseFare())}));
    }

    private void refreshPassengers() {
        passengersModel.setRowCount(0);
        passengers.forEach(p -> passengersModel.addRow(new Object[]{p.getId(), p.getName(),
            p.getEmail(), p.getPhone(), p.getPassportNumber()}));
    }

    private void refreshBookings() {
        bookingsModel.setRowCount(0);
        bookings.forEach(b -> bookingsModel.addRow(new Object[]{b.getBookingId(),
            b.getPassenger().getName(), b.getFlight().getFlightNumber(), b.getSeatNumber(),
            String.format("$%.2f", b.calculateTotal()), b.getPaymentStatus(), b.getBookingDate()}));
    }

    private void loadData() {
        try {
            flights = FileHandler.loadFlights();
            passengers = FileHandler.loadPassengers();
            bookings = FileHandler.loadBookings(passengers, flights);
        } catch (IOException e) {
            flights = new ArrayList<>();
            passengers = new ArrayList<>();
            bookings = new ArrayList<>();
        }
    }

    private void saveData() {
        try {
            FileHandler.saveFlights(flights);
            FileHandler.savePassengers(passengers);
            FileHandler.saveBookings(bookings);
        } catch (IOException e) { showMsg("Save error!", true); }
    }

    private void showMsg(String msg, boolean error) {
        JOptionPane.showMessageDialog(this, msg, error ? "Error" : "Success",
            error ? JOptionPane.ERROR_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AirlineManagementSystem().setVisible(true));
    }
}