// Room.java
public class Room {
    private int roomId;
    private String roomNumber;
    private String roomType;
    private double pricePerNight;
    private int maxOccupancy;
    private String amenities;
    private boolean isAvailable;
    
    public Room(int roomId, String roomNumber, String roomType, double pricePerNight, 
                int maxOccupancy, String amenities, boolean isAvailable) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.pricePerNight = pricePerNight;
        this.maxOccupancy = maxOccupancy;
        this.amenities = amenities;
        this.isAvailable = isAvailable;
    }
    
    // Getters and Setters
    public int getRoomId() { return roomId; }
    public String getRoomNumber() { return roomNumber; }
    public String getRoomType() { return roomType; }
    public double getPricePerNight() { return pricePerNight; }
    public int getMaxOccupancy() { return maxOccupancy; }
    public String getAmenities() { return amenities; }
    public boolean isAvailable() { return isAvailable; }
    
    public void setAvailable(boolean available) { isAvailable = available; }
    
    @Override
    public String toString() {
        return String.format("Room %s (%s) - $%.2f/night - %s", 
                           roomNumber, roomType, pricePerNight, amenities);
    }
}