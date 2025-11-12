package ticket.booking;

import ticket.booking.entities.Train;
import ticket.booking.entities.User;
import ticket.booking.service.TrainService;
import ticket.booking.service.UserBookingService;
import ticket.booking.util.UserServiceUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;

public class App {

    public static void main(String[] args) {
        System.out.println("Running Train Booking System");
        Scanner scanner = new Scanner(System.in);
        int option = 0;
        String source=null;
        String dest=null;
        UserBookingService userBookingService;
        Train trainSelectedForBooking = new Train();
        try{
            userBookingService = new UserBookingService();
        }catch(IOException ex){
            System.out.println("There is something wrong");
            return;
        }
        while(option!=8){
            System.out.println("Choose option");
            System.out.println("1. Sign up");
            System.out.println("2. Login");
            System.out.println("3. Fetch Bookings");
            System.out.println("4. Search Trains");
            System.out.println("5. Book a Seat");
            System.out.println("6. Cancel my Booking");
            System.out.println("7. Exit the App");
            option = scanner.nextInt();

            switch (option){
                case 1:
                    System.out.println("Enter the username to signup");
                    scanner.nextLine();
                    String nameToSignUp = scanner.nextLine();
                    System.out.println("Enter the password to signup");
                    String passwordToSignUp = scanner.next();
                    User userToSignup = new User(nameToSignUp, passwordToSignUp, UserServiceUtil.hashPassword(passwordToSignUp), new ArrayList<>(), UUID.randomUUID().toString());
                    if(userBookingService.signUp(userToSignup))
                        System.out.println("singed in");
                    else
                        System.out.println("signed error");
                    break;
                case 2:
                    System.out.println("Enter the username to Login");
                    scanner.nextLine();
                    String nameToLogin = scanner.nextLine();
                    System.out.println("Enter the password to login");
                    String passwordToLogin = scanner.next();
                    User userToLogin = new User(nameToLogin, passwordToLogin, UserServiceUtil.hashPassword(passwordToLogin), new ArrayList<>(), UUID.randomUUID().toString());
                    try{
                        userBookingService = new UserBookingService(userToLogin);
                        if(userBookingService.loginUser())
                            System.out.println("user loggged in");
                        else
                            System.out.println(" login error");
                    }catch (IOException ex){
                        return;
                    }
                    break;
                case 3:
                    System.out.println("Fetching your bookings");
                    userBookingService.fetchBookings();
                    break;
                case 4:
                    System.out.println("Type your source station");
                    source = scanner.next();
                    System.out.println("Type your destination station");
                    dest = scanner.next();
                    List<Train> trains = userBookingService.getTrains(source, dest);
                    int index = 1;
                    if(trains.size()==0)
                        System.out.println(" train data not connected ");

                    for (Train t: trains){
                        System.out.println(index++ +" Train id : "+t.getTrainId());
                        for (Map.Entry<String, String> entry: t.getStationTimes().entrySet()){
                            System.out.println("station "+entry.getKey()+" time: "+entry.getValue());
                        }
                    }
                    System.out.println("Select a train by typing 1,2,3...");
                    trainSelectedForBooking = trains.get(scanner.nextInt()-1);
                    System.out.println(trainSelectedForBooking);
                    break;
                case 5:

                   if(trainSelectedForBooking.isEmpty())

                    {
                        System.out.println(" please select train ");
                        break;

                    }else {
                        System.out.println("selected train for booking : \n"+trainSelectedForBooking);
                    }
                    System.out.println("Select a seat out of these seats");
                    List<List<Integer>> seats = userBookingService.fetchSeats(trainSelectedForBooking);
                    for (List<Integer> row: seats){
                        for (Integer val: row){
                            System.out.print(val+" ");
                        }
                        System.out.println();
                    }

                    System.out.println("Select the seat by typing the seatRow and column");
                    System.out.println("Enter the seatRow");
                    int seatRow = scanner.nextInt();
                    System.out.println("Enter the column");
                    int seatColumn = scanner.nextInt();

                    System.out.println("Booking your seat....");
                    Boolean booked = userBookingService.bookTrainSeat(trainSelectedForBooking, seatRow, seatColumn);
                    if(booked.equals(Boolean.TRUE)){
                        if(source==null||dest==null) {
                            System.out.println("source and destination are not mentioned ,ticket not created");
                        }
                        else {
                            userBookingService.createTicket(source, dest, trainSelectedForBooking,seatRow,seatColumn);
                            System.out.println("Booked! Enjoy your journey");
                        }
                    }else{
                        System.out.println("Can't book this seat");
                    }
                    break;
                case 6:
                    System.out.println("Enter the ticket id to cancel");
                    String ticketId = scanner.next();
                    if(!userBookingService.cancelBooking(ticketId)){
                        System.out.println(" ***CANCEL INTERRUPTED**");
                    }
                    break;
                default:
                    break;
            }
        }
    }


}