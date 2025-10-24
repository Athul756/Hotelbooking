import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.List;

public class HotelBookingGUI {
    private BookingManager bookingManager;
    private JFrame mainFrame;
    private JTabbedPane tabbedPane;
    
    // Colors for modern look
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private final Color ERROR_COLOR = new Color(231, 76, 60);

    public HotelBookingGUI() {
        bookingManager = new BookingManager();
        initializeGUI();
    }
    private void initializeGUI() {
    // Create main frame
    mainFrame = new JFrame("LuxStay Hotel Booking System");
    mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    mainFrame.setSize(1000, 700);
    mainFrame.setLocationRelativeTo(null);
    
    // Create tabbed pane
    tabbedPane = new JTabbedPane();
    tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));

    // Add tabs
    tabbedPane.addTab("🏠 Search Rooms", createSearchTab());
    tabbedPane.addTab("📅 Book Room", createBookingTab());
    tabbedPane.addTab("📋 Booking History", createHistoryTab());
    tabbedPane.addTab("👥 Add Customer", createCustomerTab());
    tabbedPane.addTab("ℹ️  All Rooms", createRoomsTab());

    mainFrame.add(tabbedPane);
    mainFrame.setVisible(true);
}
    

    private JPanel createSearchTab() {
        JPanel panel = createStyledPanel();
        panel.setLayout(new BorderLayout(10, 10));

        // Header
        JLabel headerLabel = new JLabel("Search Available Rooms", JLabel.CENTER);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerLabel.setForeground(PRIMARY_COLOR);
        panel.add(headerLabel, BorderLayout.NORTH);

        // Search criteria panel
        JPanel criteriaPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        criteriaPanel.setBorder(BorderFactory.createTitledBorder("Search Criteria"));
        criteriaPanel.setBackground(Color.WHITE);

        // Room type
        JLabel typeLabel = new JLabel("Room Type:");
        JComboBox<String> roomTypeCombo = new JComboBox<>(new String[]{"SINGLE", "DOUBLE", "SUITE", "DELUXE"});

        // Check-in date
        JLabel checkInLabel = new JLabel("Check-in Date:");
        JSpinner checkInSpinner = createDateSpinner();

        // Check-out date
        JLabel checkOutLabel = new JLabel("Check-out Date:");
        JSpinner checkOutSpinner = createDateSpinner();

        criteriaPanel.add(typeLabel);
        criteriaPanel.add(roomTypeCombo);
        criteriaPanel.add(checkInLabel);
        criteriaPanel.add(checkInSpinner);
        criteriaPanel.add(checkOutLabel);
        criteriaPanel.add(checkOutSpinner);

        // Search button
        JButton searchButton = createStyledButton("Search Available Rooms");
        searchButton.addActionListener(e -> {
            String roomType = (String) roomTypeCombo.getSelectedItem();
            LocalDate checkIn = LocalDate.parse(new SimpleDateFormat("yyyy-MM-dd").format(checkInSpinner.getValue()));
            LocalDate checkOut = LocalDate.parse(new SimpleDateFormat("yyyy-MM-dd").format(checkOutSpinner.getValue()));
            
            if (checkIn.isAfter(checkOut) || checkIn.equals(checkOut)) {
                showMessage("Error: Check-out date must be after check-in date", ERROR_COLOR);
                return;
            }

            performRoomSearch(roomType, checkIn, checkOut);
        });

        // Results area
        JTextArea resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(resultsArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Available Rooms"));

        // Layout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(criteriaPanel, BorderLayout.CENTER);
        topPanel.add(searchButton, BorderLayout.SOUTH);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createBookingTab() {
        JPanel panel = createStyledPanel();
        panel.setLayout(new GridLayout(6, 2, 10, 10));

        // Header
        JLabel headerLabel = new JLabel("Book a Room", JLabel.CENTER);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerLabel.setForeground(PRIMARY_COLOR);
        
        // Form fields
        JLabel customerIdLabel = new JLabel("Customer ID:");
        JTextField customerIdField = new JTextField();
        
        JLabel roomIdLabel = new JLabel("Room ID:");
        JTextField roomIdField = new JTextField();
        
        JLabel checkInLabel = new JLabel("Check-in Date:");
        JSpinner checkInSpinner = createDateSpinner();
        
        JLabel checkOutLabel = new JLabel("Check-out Date:");
        JSpinner checkOutSpinner = createDateSpinner();
        
        JButton bookButton = createStyledButton("Confirm Booking");
        JTextArea messageArea = new JTextArea(3, 20);
        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);

        bookButton.addActionListener(e -> {
            try {
                int customerId = Integer.parseInt(customerIdField.getText());
                int roomId = Integer.parseInt(roomIdField.getText());
                LocalDate checkIn = LocalDate.parse(new SimpleDateFormat("yyyy-MM-dd").format(checkInSpinner.getValue()));
                LocalDate checkOut = LocalDate.parse(new SimpleDateFormat("yyyy-MM-dd").format(checkOutSpinner.getValue()));

                if (checkIn.isAfter(checkOut) || checkIn.equals(checkOut)) {
                    messageArea.setForeground(ERROR_COLOR);
                    messageArea.setText("Error: Check-out date must be after check-in date");
                    return;
                }

                boolean success = bookingManager.bookRoom(customerId, roomId, checkIn, checkOut);
                if (success) {
                    messageArea.setForeground(SUCCESS_COLOR);
                    messageArea.setText("✅ Booking confirmed successfully!\n\n" +
                                      "Customer ID: " + customerId + "\n" +
                                      "Room ID: " + roomId + "\n" +
                                      "Dates: " + checkIn + " to " + checkOut);
                    
                    // Clear fields
                    customerIdField.setText("");
                    roomIdField.setText("");
                } else {
                    messageArea.setForeground(ERROR_COLOR);
                    messageArea.setText("❌ Booking failed. Please check room availability and try again.");
                }
            } catch (NumberFormatException ex) {
                messageArea.setForeground(ERROR_COLOR);
                messageArea.setText("❌ Error: Please enter valid numeric IDs");
            } catch (Exception ex) {
                messageArea.setForeground(ERROR_COLOR);
                messageArea.setText("❌ Error: " + ex.getMessage());
            }
        });

        // Add components to panel
        panel.add(headerLabel);
        panel.add(new JLabel()); // empty cell
        panel.add(customerIdLabel);
        panel.add(customerIdField);
        panel.add(roomIdLabel);
        panel.add(roomIdField);
        panel.add(checkInLabel);
        panel.add(checkInSpinner);
        panel.add(checkOutLabel);
        panel.add(checkOutSpinner);
        panel.add(bookButton);
        panel.add(new JScrollPane(messageArea));

        return panel;
    }

    private JPanel createHistoryTab() {
        JPanel panel = createStyledPanel();
        panel.setLayout(new BorderLayout(10, 10));

        // Header
        JLabel headerLabel = new JLabel("Booking History", JLabel.CENTER);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerLabel.setForeground(PRIMARY_COLOR);

        // Input panel
        JPanel inputPanel = new JPanel(new FlowLayout());
        JLabel customerIdLabel = new JLabel("Customer ID:");
        JTextField customerIdField = new JTextField(10);
        JButton viewHistoryButton = createStyledButton("View History");

        inputPanel.add(customerIdLabel);
        inputPanel.add(customerIdField);
        inputPanel.add(viewHistoryButton);

        // Results area
        JTextArea historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Booking History"));

        viewHistoryButton.addActionListener(e -> {
            try {
                int customerId = Integer.parseInt(customerIdField.getText());
                List<Booking> bookings = bookingManager.getBookingHistory(customerId);
                
                if (bookings.isEmpty()) {
                    historyArea.setText("No booking history found for customer ID: " + customerId);
                } else {
                    StringBuilder sb = new StringBuilder();
                    sb.append(String.format("%-10s %-8s %-12s %-12s %-10s %-12s\n", 
                                          "Booking ID", "Room ID", "Check-in", "Check-out", "Amount", "Status"));
                    sb.append("-".repeat(80)).append("\n");
                    
                    for (Booking booking : bookings) {
                        String statusColor = booking.getStatus().equals("CONFIRMED") ? "✅" : "❌";
                        sb.append(String.format("%-10d %-8d %-12s %-12s $%-9.2f %-12s\n",
                                              booking.getBookingId(),
                                              booking.getRoomId(),
                                              booking.getCheckInDate(),
                                              booking.getCheckOutDate(),
                                              booking.getTotalAmount(),
                                              statusColor + " " + booking.getStatus()));
                    }
                    historyArea.setText(sb.toString());
                }
            } catch (NumberFormatException ex) {
                historyArea.setText("❌ Error: Please enter a valid customer ID");
            }
        });

        panel.add(headerLabel, BorderLayout.NORTH);
        panel.add(inputPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCustomerTab() {
        JPanel panel = createStyledPanel();
        panel.setLayout(new GridLayout(7, 2, 10, 10));

        // Header
        JLabel headerLabel = new JLabel("Add New Customer", JLabel.CENTER);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerLabel.setForeground(PRIMARY_COLOR);

        // Form fields
        JLabel firstNameLabel = new JLabel("First Name:");
        JTextField firstNameField = new JTextField();
        
        JLabel lastNameLabel = new JLabel("Last Name:");
        JTextField lastNameField = new JTextField();
        
        JLabel emailLabel = new JLabel("Email:");
        JTextField emailField = new JTextField();
        
        JLabel phoneLabel = new JLabel("Phone:");
        JTextField phoneField = new JTextField();
        
        JLabel addressLabel = new JLabel("Address:");
        JTextArea addressArea = new JTextArea(3, 20);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        
        JButton addButton = createStyledButton("Add Customer");
        JTextArea messageArea = new JTextArea(3, 20);
        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);

        addButton.addActionListener(e -> {
            String firstName = firstNameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String address = addressArea.getText().trim();

            if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
                messageArea.setForeground(ERROR_COLOR);
                messageArea.setText("❌ Error: First Name, Last Name, and Email are required");
                return;
            }

            int customerId = bookingManager.addCustomer(firstName, lastName, email, phone, address);
            if (customerId != -1) {
                messageArea.setForeground(SUCCESS_COLOR);
                messageArea.setText("✅ Customer added successfully!\n\n" +
                                  "Customer ID: " + customerId + "\n" +
                                  "Name: " + firstName + " " + lastName + "\n" +
                                  "Email: " + email);
                
                // Clear fields
                firstNameField.setText("");
                lastNameField.setText("");
                emailField.setText("");
                phoneField.setText("");
                addressArea.setText("");
            } else {
                messageArea.setForeground(ERROR_COLOR);
                messageArea.setText("❌ Failed to add customer. Email might already exist.");
            }
        });

        // Add components
        panel.add(headerLabel);
        panel.add(new JLabel());
        panel.add(firstNameLabel);
        panel.add(firstNameField);
        panel.add(lastNameLabel);
        panel.add(lastNameField);
        panel.add(emailLabel);
        panel.add(emailField);
        panel.add(phoneLabel);
        panel.add(phoneField);
        panel.add(addressLabel);
        panel.add(new JScrollPane(addressArea));
        panel.add(addButton);
        panel.add(new JScrollPane(messageArea));

        return panel;
    }

    private JPanel createRoomsTab() {
        JPanel panel = createStyledPanel();
        panel.setLayout(new BorderLayout(10, 10));

        // Header
        JLabel headerLabel = new JLabel("All Rooms", JLabel.CENTER);
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerLabel.setForeground(PRIMARY_COLOR);

        // Refresh button
        JButton refreshButton = createStyledButton("Refresh Room List");
        
        // Rooms area
        JTextArea roomsArea = new JTextArea();
        roomsArea.setEditable(false);
        roomsArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(roomsArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("All Rooms Information"));

        refreshButton.addActionListener(e -> {
            try {
                List<Room> rooms = bookingManager.getAllRooms();
                
                if (rooms.isEmpty()) {
                    roomsArea.setText("No rooms found in the system.");
                } else {
                    StringBuilder sb = new StringBuilder();
                    sb.append(String.format("%-3s %-8s %-10s %-12s %-6s %-8s %-30s\n", 
                                          "ID", "Number", "Type", "Price/Night", "Max", "Available", "Amenities"));
                    sb.append("-".repeat(100)).append("\n");
                    
                    for (Room room : rooms) {
                        String available = room.isAvailable() ? "✅ Yes" : "❌ No";
                        sb.append(String.format("%-3d %-8s %-10s $%-11.2f %-6d %-8s %-30s\n",
                                              room.getRoomId(),
                                              room.getRoomNumber(),
                                              room.getRoomType(),
                                              room.getPricePerNight(),
                                              room.getMaxOccupancy(),
                                              available,
                                              room.getAmenities()));
                    }
                    roomsArea.setText(sb.toString());
                }
            } catch (Exception ex) {
                roomsArea.setText("❌ Error loading rooms: " + ex.getMessage());
            }
        });

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(refreshButton);

        panel.add(headerLabel, BorderLayout.NORTH);
        panel.add(buttonPanel, BorderLayout.CENTER);
        panel.add(scrollPane, BorderLayout.SOUTH);

        return panel;
    }

    // Utility methods
    private JPanel createStyledPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(BACKGROUND_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return panel;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(SECONDARY_COLOR);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(PRIMARY_COLOR);
            }
        });
        
        return button;
    }

    private JSpinner createDateSpinner() {
        SpinnerDateModel model = new SpinnerDateModel();
        JSpinner spinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "yyyy-MM-dd");
        spinner.setEditor(editor);
        spinner.setValue(new java.util.Date()); // Set to current date
        return spinner;
    }

    private void performRoomSearch(String roomType, LocalDate checkIn, LocalDate checkOut) {
        try {
            List<Room> availableRooms = bookingManager.searchAvailableRooms(roomType, checkIn, checkOut);
            
            JTextArea resultsArea = findResultsArea();
            if (resultsArea != null) {
                if (availableRooms.isEmpty()) {
                    resultsArea.setText("No available rooms found for:\n" +
                                      "Type: " + roomType + "\n" +
                                      "Dates: " + checkIn + " to " + checkOut);
                } else {
                    StringBuilder sb = new StringBuilder();
                    sb.append("Available " + roomType + " Rooms for " + checkIn + " to " + checkOut + ":\n\n");
                    sb.append(String.format("%-3s %-8s %-12s %-6s %-30s\n", 
                                          "ID", "Number", "Price/Night", "Max", "Amenities"));
                    sb.append("-".repeat(80)).append("\n");
                    
                    for (Room room : availableRooms) {
                        sb.append(String.format("%-3d %-8s $%-11.2f %-6d %-30s\n",
                                              room.getRoomId(),
                                              room.getRoomNumber(),
                                              room.getPricePerNight(),
                                              room.getMaxOccupancy(),
                                              room.getAmenities()));
                    }
                    resultsArea.setText(sb.toString());
                }
            }
        } catch (Exception ex) {
            showMessage("Error searching rooms: " + ex.getMessage(), ERROR_COLOR);
        }
    }

    private JTextArea findResultsArea() {
        Component searchTab = tabbedPane.getComponentAt(0);
        for (Component comp : ((JPanel) searchTab).getComponents()) {
            if (comp instanceof JScrollPane) {
                JScrollPane scrollPane = (JScrollPane) comp;
                if (scrollPane.getViewport().getView() instanceof JTextArea) {
                    return (JTextArea) scrollPane.getViewport().getView();
                }
            }
        }
        return null;
    }

    private void showMessage(String message, Color color) {
        JOptionPane.showMessageDialog(mainFrame, message, "Information", 
                                    JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        
        
        // Run the GUI
        SwingUtilities.invokeLater(() -> new HotelBookingGUI());
    }
}