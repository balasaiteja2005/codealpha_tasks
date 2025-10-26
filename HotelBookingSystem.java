package com;
import java.io.*;
import java.util.*;

class Room implements Serializable {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private int roomId;
    private String category;
    private double pricePerNight;
    private boolean isBooked;

    public Room(int roomId, String category, double pricePerNight) {
        this.roomId = roomId;
        this.category = category;
        this.pricePerNight = pricePerNight;
        this.isBooked = false;
    }

    public int getRoomId() {
        return roomId;
    }

    public String getCategory() {
        return category;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public boolean isBooked() {
        return isBooked;
    }

    public void bookRoom() {
        isBooked = true;
    }

    public void cancelBooking() {
        isBooked = false;
    }

    public String toString() {
        return "Room ID: " + roomId + " | Category: " + category +
               " | Price: ₹" + pricePerNight + " | Status: " + (isBooked ? "Booked" : "Available");
    }
}

class Booking implements Serializable {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private int bookingId;
    private String customerName;
    private Room room;
    private int nights;
    private double totalCost;
    private boolean paymentStatus;

    public Booking(int bookingId, String customerName, Room room, int nights) {
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.room = room;
        this.nights = nights;
        this.totalCost = room.getPricePerNight() * nights;
        this.paymentStatus = false;
    }

    public int getBookingId() {
        return bookingId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Room getRoom() {
        return room;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void makePayment() {
        this.paymentStatus = true;
    }

    public boolean isPaymentDone() {
        return paymentStatus;
    }

    @Override
    public String toString() {
        return "Booking ID: " + bookingId +
                " | Customer: " + customerName +
                " | Room: " + room.getCategory() +
                " | Nights: " + nights +
                " | Total: ₹" + totalCost +
                " | Payment: " + (paymentStatus ? "Paid" : "Pending");
    }
}

class HotelSystem {
    private ArrayList<Room> rooms;
    private ArrayList<Booking> bookings;
    private final String DATA_FILE = "hotelData.ser";

    public HotelSystem() {
        rooms = new ArrayList<>();
        bookings = new ArrayList<>();
        loadData();
        if (rooms.isEmpty()) initializeRooms();
    }

    private void initializeRooms() {
        rooms.add(new Room(101, "Standard", 2000));
        rooms.add(new Room(102, "Standard", 2000));
        rooms.add(new Room(201, "Deluxe", 3500));
        rooms.add(new Room(202, "Deluxe", 3500));
        rooms.add(new Room(301, "Suite", 5000));
        rooms.add(new Room(302, "Suite", 5000));
        saveData();
    }

    public void searchRooms(String category) {
        for (Room room : rooms) {
            if (room.getCategory().equalsIgnoreCase(category) && !room.isBooked()) {
                System.out.println(room);
            }
        }
    }

    public void bookRoom(String name, String category, int nights) {
        for (Room room : rooms) {
            if (room.getCategory().equalsIgnoreCase(category) && !room.isBooked()) {
                room.bookRoom();
                Booking booking = new Booking(bookings.size() + 1, name, room, nights);
                bookings.add(booking);
                System.out.println("Room booked successfully! " + booking);
                saveData();
                return;
            }
        }
        System.out.println("No available rooms in this category.");
    }

    public void cancelBooking(int bookingId) {
        for (Booking booking : bookings) {
            if (booking.getBookingId() == bookingId) {
                booking.getRoom().cancelBooking();
                bookings.remove(booking);
                System.out.println("Booking " + bookingId + " has been canceled.");
                saveData();
                return;
            }
        }
        System.out.println("Booking ID not found.");
    }

    public void showAllBookings() {
        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }
        for (Booking b : bookings) {
            System.out.println(b);
        }
    }

    public void simulatePayment(int bookingId) {
        for (Booking b : bookings) {
            if (b.getBookingId() == bookingId) {
                b.makePayment();
                System.out.println("Payment completed for Booking ID: " + bookingId);
                saveData();
                return;
            }
        }
        System.out.println("Booking not found.");
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            rooms = (ArrayList<Room>) ois.readObject();
            bookings = (ArrayList<Booking>) ois.readObject();
        } catch (Exception e) {
            rooms = new ArrayList<>();
            bookings = new ArrayList<>();
        }
    }

    private void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(rooms);
            oos.writeObject(bookings);
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }
}

public class HotelBookingSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        HotelSystem hotel = new HotelSystem();

        while (true) {
            System.out.println("\n--- Hotel Booking System ---");
            System.out.println("1. Search Rooms");
            System.out.println("2. Make Booking");
            System.out.println("3. View All Bookings");
            System.out.println("4. Cancel Booking");
            System.out.println("5. Simulate Payment");
            System.out.println("6. Exit");
            System.out.print("Choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter room category (Standard, Deluxe, Suite): ");
                    hotel.searchRooms(sc.nextLine());
                    break;
                case 2:
                    System.out.print("Enter your name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter room category: ");
                    String category = sc.nextLine();
                    System.out.print("Enter number of nights: ");
                    int nights = sc.nextInt();
                    hotel.bookRoom(name, category, nights);
                    break;
                case 3:
                    hotel.showAllBookings();
                    break;
                case 4:
                    System.out.print("Enter Booking ID to cancel: ");
                    hotel.cancelBooking(sc.nextInt());
                    break;
                case 5:
                    System.out.print("Enter Booking ID for payment: ");
                    hotel.simulatePayment(sc.nextInt());
                    break;
                case 6:
                    System.out.println("Exiting... Thank you for using the system!");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}

