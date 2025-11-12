
package ticket.booking.service;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import ticket.booking.entities.Ticket;
import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.util.UserServiceUtil;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class UserBookingService{

    private ObjectMapper objectMapper = new ObjectMapper();

    private List<User> userList;

    private User user;

    private final String USER_FILE_PATH = "app/src/main/java/ticket/booking/localDB/user.json";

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
        Optional<User> foundUser = userList.stream().filter(user1 -> user1.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword())
        ).findFirst();

        return foundUser.isPresent();
    }

    public Boolean signUp(User user1){
        try{
            userList.add(user1);
            saveUserListToFile();
            System.out.println("signnin...");
            return Boolean.TRUE;
        }catch (IOException ex){
            return Boolean.FALSE;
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
            userFetched.get().printTickets();
            //user.printTickets();

        }
        if(userFetched.get().getTicketsBooked().isEmpty())
        {
            System.out.println(" ticket not  booked yet");
        }
    }

    // todo: Complete this function
    public Boolean cancelBooking(String ticketId){

        if (ticketId == null || ticketId.isEmpty()) {
            System.out.println("Ticket ID cannot be null or empty.");
            return Boolean.FALSE;
        }
        Optional<User> userFetched = userList.stream().filter(user1 -> {
            return user1.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword());
        }).findFirst();
        Optional<Ticket> ticket=userFetched.get().getTicketsBooked().stream().filter(ticket1 ->ticket1.getTicketId().equals(ticketId) ).findFirst();

        if(userFetched.isPresent()||ticket.isPresent()) {
            boolean  removed = userFetched.get().getTicketsBooked().remove(ticket.get());

            if (removed) {
                try {
                    saveUserListToFile();
                } catch (IOException e) {
                    System.out.println("cancelled data not updated on db" );
                }
                System.out.println("Ticket with ID " + ticketId + " has been canceled.");
                revokeSeat(ticket.get());

                return Boolean.TRUE;
            }
            else{
                System.out.println("issue during cancelling : not removed ");
                return Boolean.FALSE;
            }
        }
        else {
                System.out.println("user not found: log in please ");
                return Boolean.FALSE;
        }

    }

    private void revokeSeat(Ticket ticket) {
        Train train=ticket.getTrain();
        int row=ticket.getSeatRow();
        int column=ticket.getSeatColumn();
        List<List<Integer>>oldSeats=train.getSeats();

        if(oldSeats.get(row).get(column)==1) {
            oldSeats.get(row).set(column, 0);
            train.setSeats(oldSeats);
            try{
                TrainService trainService = new TrainService();
                trainService.saveTrainListToFile();
                System.out.println("Seat status updated:now free");
            }
            catch(IOException e) {
                System.out.println(" not connected empty array list shared");
            }


        }

        else {
            System.out.println(" seat is  not booked yet ");
        }
    }


    public List<Train> getTrains(String source, String destination){
        try{
            TrainService trainService = new TrainService();
            return trainService.searchTrains(source, destination);
        }catch(IOException ex){
            System.out.println(" not connected empty array list shared");
            return new ArrayList<>();
        }
    }

    public List<List<Integer>> fetchSeats(Train train){
        List<List<Integer>>fetchSeats=train.getSeats();

        return fetchSeats;
    }

    public Boolean bookTrainSeat(Train train, int row, int seat) {
        try{
            TrainService trainService = new TrainService();
            List<List<Integer>> seats = train.getSeats();
            if (row >= 0 && row < seats.size() && seat >= 0 && seat < seats.get(row).size()) {
                if (seats.get(row).get(seat) == 0) {
                    seats.get(row).set(seat, 1);
                    train.setSeats(seats);
                    trainService.addTrain(train);
                    return true; // Booking successful
                } else {
                    return false; // Seat is already booked
                }
            } else {
                return false; // Invalid row or seat index
            }
        }catch (IOException ex){
            return Boolean.FALSE;
        }
    }
    public void createTicket(String source,String destination,Train train,int seatRow,int seatColumn)
    {
        Random random=new Random();
        Ticket bookedTicket=new Ticket( String.valueOf(100+random.nextInt(10000)), user.getUserId(), source,destination,java.time.LocalDate.now().toString(),train,seatRow,seatColumn);
        Optional<User> userFetched = userList.stream().filter(user1 ->user1.getName().equals(user.getName())).findFirst();
        if(userFetched.isPresent()){
            List<Ticket> previousTickets=userFetched.get().getTicketsBooked();
            previousTickets.add(bookedTicket);
            userFetched.get().setTicketsBooked(previousTickets);
            try {
                saveUserListToFile();
            } catch (IOException e) {
                System.out.println("Ticket not saved in database");;
            }
        }

    }

}
