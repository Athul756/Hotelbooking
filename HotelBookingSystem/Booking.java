// Remove this line: import java.sql.Date;
// Keep only these imports:

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Booking {
    private int bookingId;
    private int customerId;
    private int roomId;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private double totalAmount;
    private LocalDate bookingDate;
    private String status;
    
    public Booking(int bookingId, int customerId, int roomId, LocalDate checkInDate, 
                  LocalDate checkOutDate, double totalAmount, LocalDate bookingDate, String status) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.roomId = roomId;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.totalAmount = totalAmount;
        this.bookingDate = bookingDate;
        this.status = status;
    }
    
    // Getters and Setters
    public int getBookingId() { return bookingId; }
    public int getCustomerId() { return customerId; }
    public int getRoomId() { return roomId; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public double getTotalAmount() { return totalAmount; }
    public LocalDate getBookingDate() { return bookingDate; }
    public String getStatus() { return status; }
    
    public void setStatus(String status) { this.status = status; }
    
    public long getNumberOfNights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }
    
    @Override
    public String toString() {
        return String.format("Booking #%d: Room %d for %s to %s - $%.2f", 
                           bookingId, roomId, checkInDate, checkOutDate, totalAmount);
    }
}