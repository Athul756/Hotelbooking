import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingManager {
    
    // Search available rooms based on type and date
    public List<Room> searchAvailableRooms(String roomType, java.time.LocalDate checkIn, java.time.LocalDate checkOut) {
        List<Room> availableRooms = new ArrayList<>();
        String query = """
            SELECT r.* FROM rooms r 
            WHERE r.room_type = ? AND r.is_available = TRUE 
            AND r.room_id NOT IN (
                SELECT b.room_id FROM bookings b 
                WHERE b.status = 'CONFIRMED' 
                AND (b.check_in_date < ? AND b.check_out_date > ?)
            )
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, roomType);
            stmt.setDate(2, Date.valueOf(checkOut));
            stmt.setDate(3, Date.valueOf(checkIn));
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Room room = new Room(
                    rs.getInt("room_id"),
                    rs.getString("room_number"),
                    rs.getString("room_type"),
                    rs.getDouble("price_per_night"),
                    rs.getInt("max_occupancy"),
                    rs.getString("amenities"),
                    rs.getBoolean("is_available")
                );
                availableRooms.add(room);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return availableRooms;
    }
    
    // Book a room
    public boolean bookRoom(int customerId, int roomId, java.time.LocalDate checkIn, java.time.LocalDate checkOut) {
        String checkAvailabilityQuery = """
            SELECT COUNT(*) FROM bookings 
            WHERE room_id = ? AND status = 'CONFIRMED' 
            AND (check_in_date < ? AND check_out_date > ?)
            """;
        
        String insertBookingQuery = """
            INSERT INTO bookings (customer_id, room_id, check_in_date, check_out_date, total_amount) 
            VALUES (?, ?, ?, ?, ?)
            """;
        
        String getRoomPriceQuery = "SELECT price_per_night FROM rooms WHERE room_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            // Check if room is available for the dates
            try (PreparedStatement checkStmt = conn.prepareStatement(checkAvailabilityQuery)) {
                checkStmt.setInt(1, roomId);
                checkStmt.setDate(2, Date.valueOf(checkOut));
                checkStmt.setDate(3, Date.valueOf(checkIn));
                
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    System.out.println("Room not available for selected dates");
                    return false;
                }
            }
            
            // Calculate total amount
            double pricePerNight = 0;
            try (PreparedStatement priceStmt = conn.prepareStatement(getRoomPriceQuery)) {
                priceStmt.setInt(1, roomId);
                ResultSet rs = priceStmt.executeQuery();
                if (rs.next()) {
                    pricePerNight = rs.getDouble("price_per_night");
                }
            }
            
            long numberOfNights = java.time.temporal.ChronoUnit.DAYS.between(checkIn, checkOut);
            double totalAmount = pricePerNight * numberOfNights;
            
            // Create booking
            try (PreparedStatement insertStmt = conn.prepareStatement(insertBookingQuery)) {
                insertStmt.setInt(1, customerId);
                insertStmt.setInt(2, roomId);
                insertStmt.setDate(3, Date.valueOf(checkIn));
                insertStmt.setDate(4, Date.valueOf(checkOut));
                insertStmt.setDouble(5, totalAmount);
                
                int rowsAffected = insertStmt.executeUpdate();
                if (rowsAffected > 0) {
                    conn.commit();
                    System.out.println("Booking confirmed! Total amount: $" + totalAmount);
                    return true;
                }
            }
            
            conn.rollback();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    // Cancel a booking
    public boolean cancelBooking(int bookingId) {
        String query = "UPDATE bookings SET status = 'CANCELLED' WHERE booking_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, bookingId);
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                System.out.println("Booking cancelled successfully!");
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    // Generate booking history for a customer
    public List<Booking> getBookingHistory(int customerId) {
        List<Booking> bookings = new ArrayList<>();
        String query = """
            SELECT * FROM bookings 
            WHERE customer_id = ? 
            ORDER BY booking_date DESC
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Booking booking = new Booking(
                    rs.getInt("booking_id"),
                    rs.getInt("customer_id"),
                    rs.getInt("room_id"),
                    rs.getDate("check_in_date").toLocalDate(),
                    rs.getDate("check_out_date").toLocalDate(),
                    rs.getDouble("total_amount"),
                    rs.getTimestamp("booking_date").toLocalDateTime().toLocalDate(),
                    rs.getString("status")
                );
                bookings.add(booking);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }
    
    // Add new customer
    public int addCustomer(String firstName, String lastName, String email, String phone, String address) {
        String query = "INSERT INTO customers (first_name, last_name, email, phone, address) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setString(3, email);
            stmt.setString(4, phone);
            stmt.setString(5, address);
            
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // Get all rooms
    public List<Room> getAllRooms() {
        List<Room> rooms = new ArrayList<>();
        String query = "SELECT * FROM rooms ORDER BY room_id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Room room = new Room(
                    rs.getInt("room_id"),
                    rs.getString("room_number"),
                    rs.getString("room_type"),
                    rs.getDouble("price_per_night"),
                    rs.getInt("max_occupancy"),
                    rs.getString("amenities"),
                    rs.getBoolean("is_available")
                );
                rooms.add(room);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rooms;
    }
}