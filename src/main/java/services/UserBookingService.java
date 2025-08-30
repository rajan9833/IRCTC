package services;

import Entites.Train;
import Entites.User;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import util.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class UserBookingService {
    private final User userToLogin;
    private ObjectMapper objectMapper = new ObjectMapper();
    private List<User> userList = new ArrayList<>();
    private User user;

    private static final String USER_FILE_PATH = "../localDb/users.json";

    public UserBookingService(User userToLogin) throws IOException {
        this.userToLogin = userToLogin;
        this.user = user;
        loadUserListFromFile();
    }

    // JSON se users load karna
    public void loadUserListFromFile() throws IOException {
        File file = new File(USER_FILE_PATH);
        if (file.exists()) {
            userList = objectMapper.readValue(file, new TypeReference<List<User>>() {});
        } else {
            userList = new ArrayList<>();
        }
    }

    // User login
    public Boolean loginUser() {
        Optional<User> foundUser = userList.stream()
                .filter(u -> u.getName().equals(user.getName()) &&
                        UserServiceUtil.checkPassword(user.getPassword(), u.getHashedPassword()))
                .findFirst();
        return foundUser.isPresent();
    }

    // User signup
    public Boolean signUp(User user1) {
        try {
            userList.add(user1);
            saveUserListToFile();
            return Boolean.TRUE;
        } catch (IOException ex) {
            return Boolean.FALSE;
        }
    }

    // Users save karna
    private void saveUserListToFile() throws IOException {
        File usersFile = new File(USER_FILE_PATH);
        objectMapper.writeValue(usersFile, userList);
    }

    // Booking fetch karna
    public void fetchBookings() {
        Optional<User> userFetched = userList.stream()
                .filter(u -> u.getName().equals(user.getName()) &&
                        UserServiceUtil.checkPassword(user.getPassword(), u.getHashedPassword()))
                .findFirst();

        userFetched.ifPresent(User::printTicket);
    }

    // Cancel booking
    public Boolean cancelBooking(String ticketId) {
        Scanner s = new Scanner(System.in);
        System.out.println("Please enter your ticket id To cancel: ");
        ticketId = s.nextLine();

        if (ticketId == null || ticketId.isEmpty()) {
            System.out.println("Ticket ID cannot be empty");
            return Boolean.FALSE;
        }

        String finalTicketId = ticketId;
        boolean removed = user.getTicketBooked()
                .removeIf(ticket -> ticket.getTicketId().equals(finalTicketId));

        if (removed) {
            System.out.println("Ticket with ID " + ticketId + " has been removed");
            return Boolean.TRUE;
        } else {
            System.out.println("Ticket with ID " + ticketId + " not found");
            return Boolean.FALSE;
        }
    }

    // Train search
    public List<Train> getTrains(String source, String destination) {
        try {
            TrainService trainService = new TrainService();
            return trainService.getTrain(source, destination);
        } catch (IOException ex) {
            return new ArrayList<>();
        }
    }

    // Seats fetch
    public List<List<Integer>> fetchSeats(Train train) {

        return train.getSeats();
    }

    // Book seat
    public Boolean bookTrainSeat(Train train, int row, int seat) {
        try {
            TrainService trainService = new TrainService();
            List<List<Integer>> seats = train.getSeats();

            if (row >= 0 && row < seats.size() && seat >= 0 && seat < seats.get(row).size()) {
                if (seats.get(row).get(seat) == 0) {
                    seats.get(row).set(seat, 1);
                    train.setSeats(seats);
                    trainService.addTrain(train);
                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        } catch (IOException ex) {
            return Boolean.FALSE;
        }
    }
}
