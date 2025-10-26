package org.ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.ticket.booking.entities.Ticket;
import org.ticket.booking.entities.Train;
import org.ticket.booking.entities.User;
import org.ticket.booking.util.UserServiceUtil;
import java.io.File;
import java.io.IOException;
import java.util.*;

public class UserBookingService{

    private final ObjectMapper objectMapper = new ObjectMapper();

    private List<User> userList;

    private User user; // currently set user (credentials provided at login)

    private final String USER_FILE_PATH = "app/src/main/java/org/ticket/booking/localDB/users.json";

    public UserBookingService(User user) throws IOException {
        this.user = user;
        loadUserListFromFile();
    }

    public UserBookingService() throws IOException {
        loadUserListFromFile();
    }

    private void loadUserListFromFile() throws IOException {
        userList = objectMapper.readValue(new File(USER_FILE_PATH), new TypeReference<List<User>>() {});
    }

    public Boolean loginUser(){
        Optional<User> foundUser = userList.stream().filter(user1 -> {
            return user1.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword());
        }).findFirst();
        return foundUser.isPresent();
    }

    public void signUp(User user1){
        try{
            if (userList == null) userList = new ArrayList<>();
            userList.add(user1);
            saveUserListToFile();
        }catch (IOException ignored){
        }
    }

    private void saveUserListToFile() throws IOException {
        File usersFile = new File(USER_FILE_PATH);
        objectMapper.writeValue(usersFile, userList);
    }

    public void fetchBookings(){
        Optional<User> userFetched = userList.stream().filter(user1 -> {
            return user1.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword());
        }).findFirst();
        if(userFetched.isPresent()){
            List<Ticket> tickets = userFetched.get().getTicketsBooked();
            if (tickets == null || tickets.isEmpty()) {
                System.out.println("No bookings found.");
            } else {
                for (Ticket ticket : tickets) {
                    System.out.println("Ticket ID: " + ticket.getTicketId() + ", Source: " + ticket.getSource() + ", Destination: " + ticket.getDestination() + ", Date: " + ticket.getDateOfTravel());
                }
            }
        } else {
            System.out.println("No user logged in or user not found.");
        }
    }

    public List<Train> getTrains(String source, String destination){
        try{
            TrainService trainService = new TrainService();
            return trainService.searchTrains(source, destination);
        }catch(IOException ex){
            return new ArrayList<>();
        }
    }

    public List<List<Integer>> fetchSeats(Train train){
        return train.getSeats();
    }

    /**
     * Book a seat and create a ticket for the logged-in user.
     * Returns true if booking succeeds.
     */
    public Boolean bookTrainSeat(Train train, int row, int seat, String source, String destination) {
        if (this.user == null) {
            System.out.println("You must be logged in to book a seat.");
            return Boolean.FALSE;
        }
        try{
            // Find the stored user object (the one persisted) to update its tickets
            Optional<User> storedUserOpt = userList.stream()
                    .filter(u -> u.getName().equals(this.user.getName()) && UserServiceUtil.checkPassword(this.user.getPassword(), u.getHashedPassword()))
                    .findFirst();
            if (storedUserOpt.isEmpty()){
                System.out.println("Logged-in user not found in the database.");
                return Boolean.FALSE;
            }
            User storedUser = storedUserOpt.get();

            TrainService trainService = new TrainService();
            // perform seat validation on the provided train
            List<List<Integer>> seats = train.getSeats();
            if (seats == null || row < 0 || row >= seats.size() || seat < 0 || seat >= seats.get(row).size()) {
                System.out.println("Invalid row or seat index");
                return Boolean.FALSE;
            }
            if (seats.get(row).get(seat) == 1) {
                System.out.println("Seat already booked");
                return Boolean.FALSE;
            }

            // mark seat as booked
            seats.get(row).set(seat, 1);
            train.setSeats(seats);
            // Persist train changes
            trainService.addTrain(train);

            // Create ticket
            Ticket ticket = new Ticket();
            ticket.setTicketId(UUID.randomUUID().toString());
            ticket.setUserId(storedUser.getUserId());
            ticket.setSource(source == null ? "" : source);
            ticket.setDestination(destination == null ? "" : destination);
            ticket.setDateOfTravel(new Date());
            ticket.setTrain(train);

            if (storedUser.getTicketsBooked() == null) storedUser.setTicketsBooked(new ArrayList<>());
            storedUser.getTicketsBooked().add(ticket);

            // Persist user list
            saveUserListToFile();

            return Boolean.TRUE;
        }catch (IOException ex){
            System.out.println("Booking failed: " + ex.getMessage());
            return Boolean.FALSE;
        }
    }
}