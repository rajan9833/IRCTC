import Entites.Train;
import Entites.User;
import services.UserBookingService;
import util.UserServiceUtil;

import java.io.IOException;
import java.sql.Time;
import java.util.*;

public class Main {

    public static void main(String[] args) {
    System.out.println("Running Train booking System");
    Scanner scanner = new Scanner(System.in);

    int option = 0;
        UserBookingService userBookingService;
        try{
            User userToLogin = new User();
            userBookingService= new UserBookingService(userToLogin);
        }catch (IOException ex ){
            System.out.println("there is somthing wrong ");
            return;
        }
        while(option != 7){
            System.out.println("Please choose option");
            System.out.println("1. Sign up");
            System.out.println("2. login");
            System.out.println("3. Fetch Booking");
            System.out.println("4. Search train");
            System.out.println("5. Book a seats");
            System.out.println("6. Cancle my booking");
            System.out.println("7. Exit the app");
            option = scanner.nextInt();
            Train trainSelectedForBooking =  new Train();
            switch (option){
                case 1:
                    System.out.println("Please enter  the userName to singnup");
                    String nameToSignUp = scanner.next();
                    System.out.println("Please enter the password ");
                    String passwordToSignUp = scanner.next();
                    User userToSignUp = new User(nameToSignUp, passwordToSignUp, UserServiceUtil.hashPassword(passwordToSignUp),new ArrayList<>(), UUID.randomUUID().toString());
                    userBookingService.signUp(userToSignUp);
                    break;
                    case 2:
                        System.out.println("Please enter the userName to Login");
                        String nameToLogin = scanner.next();
                        System.out.println("Please enter the password ");
                        String passwordToLogin = scanner.next();
                      User userToLogin = new User(nameToLogin,passwordToLogin,UserServiceUtil.hashPassword(passwordToLogin),new ArrayList<>(),UUID.randomUUID().toString());

                      try {
                          userBookingService = new UserBookingService(userToLogin);

                      }catch (IOException ex){
                          return;
                      }
                      break;
                      case 3:
                          System.out.println("Please enter the userName to Fetch Booking");
                          userBookingService.fetchBookings();
                          break;
                          case 4:
                              System.out.println("Please enter your source station");
                              String source = scanner.next();
                              System.out.println("Please enter Destation station");
                              String dest = scanner.next();
                              List<Train> trains = userBookingService.getTrains(source,dest);
                              int index = 1;
                              for (Train t : trains) {
                                  System.out.println(index+" Train id: "+t.getTrainId());
                                  for (Map.Entry<String, Time> entry:t.getStationTimes().entrySet()){
                                      System.out.println("station "+entry.getKey()+"time: "+entry.getValue());

                                  }
                              }
                              System.out.println("Select a train to search type 123...");
                              trainSelectedForBooking =  trains.get(scanner.nextInt());
                              break;
                              case 5:
                                  System.out.println("Please selsect a seat out of these seats");
                                  List<List<Integer>> seats = userBookingService.fetchSeats(trainSelectedForBooking);
                                  for (List<Integer> row : seats) {
                                      for (Integer val : row) {
                                          System.out.println("val+");

                                      }
                                      System.out.println();
                                  }
                                  System.out.println("Select a seat  by typing the row and column");
                                  System.out.println("Enter the row");
                                  int row = scanner.nextInt();
                                  System.out.println("Enter the column");
                                  int column = scanner.nextInt();
                                  System.out.println("Booking your seat...");
                                  Boolean booked = userBookingService.bookTrainSeat(trainSelectedForBooking,row,column);
                                  if(booked.equals(Boolean.TRUE)){
                                      System.out.println("Booked Enjoy your journey");

                                  }else {
                                      System.out.println("can't book your journey");
                                  } break;

           


            }

        }



    }
}
