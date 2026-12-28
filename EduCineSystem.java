import java.util.*;
import java.io.*;

/**
 * Main Class of EduCine: Educational Charity Movie Ticketing and Donation System (SDG 4 & SDG 1)
 * Uses Custom ADT (LinkedList, Queue, Node) by Roslan S. (UiTM)
 * 
 * @author (Nabil, Ahmad Adam, Rafiq, Eman)
 * @version (15/12/2026)
 */
public class EduCineSystem {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        Scanner admin = new Scanner(System.in);
        
        // Load lists of Movies and lists of Snack
        Movie[] movieList = MovieLoader.loadMovies("movies.txt");
        Snack[] snackList = Snack.loadSnacks("snacks.txt");

    
        LinkedList<BookingNode> charityBookingList = new LinkedList<>();
        WaitListManager waitlistManager = new WaitListManager();
        
        loadBookingsFromFile(charityBookingList, "bookings.txt");

        int bookingCounter = 101;

        System.out.println("WELCOME TO EDU-CINE CHARITY SYSTEM");
        System.out.print("Do you want to start? (Y/N): ");
        String start = in.next();

        if (start.equalsIgnoreCase("Y")) {
            int choice = 0;
            do {
                // Main Menu
                System.out.println("\n========================================");
                System.out.println("1. Buy Charity Ticket & Donate");
                System.out.println("2. View Seat Map");
                System.out.println("3. View Promotions & Announcements");
                System.out.println("4. View Waitlist Queue");
                System.out.println("5. Admin Interface (Manage Bookings & Prices)");
                System.out.println("6. Join Waitlist Queue");
                System.out.println("7. Exit");
                System.out.print("Enter Choice: ");
                choice = in.nextInt();
        
                if (choice == 1) {
                    in.nextLine();
                    System.out.print("Enter Name: ");
                    String name = in.nextLine();
                        
                    System.out.print("Enter IC: ");
                    String ic = in.next();
                        
                    System.out.print("Are you a VIP Donor? (Y/N): ");
                    String inputVIP = in.next();
                    boolean vipStatus = inputVIP.equalsIgnoreCase("Y");
                    
                    int birthYear = Integer.parseInt(ic.substring(0, 2));
                    if (birthYear <= 26) {
                        birthYear += 2000;
                    } else {
                        birthYear += 1900;
                    }
                    int age = 2026 - birthYear;
                    
                    Customer cust;
                    if (age <= 21) {
                        cust = new StudentCustomer(name, ic, vipStatus);
                    } else if (age >= 60) {
                        cust = new SeniorCustomer(name, ic, vipStatus);
                    } else {
                        cust = new NormalCustomer(name, ic, vipStatus);
                    }
                    
                    System.out.println("\nWelcome, " + cust.getName() + "!");
                    System.out.println("Category: " + cust.getCategory());
                    
                    System.out.println("\n--- Available Charity Screening Movies ---");
                    displayActiveMovies(movieList);
                    
                    System.out.print("Select movie number: ");
                    int choiceNum = in.nextInt();
                    
                    int selectedMovieIndex = -1;
                    int activeCount = 0;
                    for (int i = 0; i < movieList.length; i++) {
                        if (movieList[i] != null) {
                            activeCount++;
                            if (activeCount == choiceNum) {
                                selectedMovieIndex = i;
                                break;
                            }
                        }
                    }
                    if (selectedMovieIndex != -1) {
                        Movie selectedMovie = movieList[selectedMovieIndex];
        
                        System.out.print("Quantity of tickets: ");
                        int qty = in.nextInt();
                        
                        System.out.print("Enter Additional Donation Amount for Education Fund (RM): ");
                        double extraDonation = in.nextDouble();
                        
                        CinemaHall selectedHall = selectedMovie.getHall();
                        
                        // Seat booking processes
                        String bookedSeats = "";
                        for (int i = 1; i <= qty; i++) {
                            selectedHall.displayHall(selectedMovie.getTitle());
                            System.out.println("Booking seat " + i + " of " + qty);
                            
                            System.out.print("Enter row (A-E): ");
                            char rowInput = in.next().toUpperCase().charAt(0);
                            int r = rowInput - 'A';
                            
                            System.out.print("Enter column (1-8): ");
                            int columnInput = in.nextInt();
                            
                            if (r >= 0 && r < 5 && columnInput >= 1 && columnInput <= 8) {
                                if (!selectedHall.bookSeat(r + 1, columnInput)) {
                                    System.out.println("Seat occupied!");
                                    i--;
                                } else {
                                    if (bookedSeats.equals("")) {
                                        bookedSeats = "(" + rowInput + "," + columnInput + ")";
                                    } else {
                                        bookedSeats += ", (" + rowInput + "," + columnInput + ")";
                                    }
                                }
                            } else {
                                System.out.println("Invalid row or column! Please enter Row A-E and Column 1-8.");
                                i--;
                            }
                        }
                        
                        // Calculation part
                        double priceBeforeDiscount = selectedMovie.calculateTotal(qty);
                        double finalPrice = priceBeforeDiscount - (cust.getDiscount() * qty) - (cust.getDiscountVIP() * qty);
                        double discountTotal = priceBeforeDiscount - finalPrice;
                        double tax = finalPrice * 0.06;
                        double grandTotal = finalPrice + tax + extraDonation;
                        
                        String bookingID = "B" + (bookingCounter++);
                        
                        BookingNode newBooking = new BookingNode(bookingID, name, selectedMovie.getTitle(), qty, bookedSeats, extraDonation, grandTotal);
                        charityBookingList.addLast(newBooking);
                        
                        // Receipt
                        System.out.println("\n--- CHARITY RECEIPT ---");
                        System.out.println("Booking ID: " + bookingID);
                        System.out.println("Movie: " + selectedMovie.getTitle());
                        System.out.println("Tickets: " + qty + " pcs");
                        System.out.println("Tickets Seats: " + bookedSeats);
                        System.out.println("Extra Education Donation: RM " + extraDonation);
                        System.out.printf("Grand Total (Inc. Tax & Donation): RM %.2f\n", grandTotal);
                        
                        saveBookingsToFile(charityBookingList, "bookings.txt");
                        saveToFile(name, ic, vipStatus);
                        saveToFile(bookingID, name, selectedMovie.getTitle(), qty, bookedSeats, grandTotal);
                    } else {
                        System.out.println("Invalid movie selection!");
                    }
                }
                
                if (choice == 2) {
                    System.out.println("\n--- VIEW SEAT AVAILABILITY ---");
                    displayActiveMovies(movieList);
                    System.out.print("Select movie number: ");
                    int choiceNum = in.nextInt();
                    
                    int selectedMovieIndex = -1;
                    int activeCount = 0;
                    for (int i = 0; i < movieList.length; i++) {
                        if (movieList[i] != null) {
                            activeCount++;
                            if (activeCount == choiceNum) {
                                selectedMovieIndex = i;
                                break;
                            }
                        }
                    }
                    
                    if (selectedMovieIndex != -1) {
                        movieList[selectedMovieIndex].getHall().displayHall(movieList[selectedMovieIndex].getTitle());
                    } else {
                        System.out.println("Invalid movie selection!");
                    }
                }

                if (choice == 3) {
                    // Menu Announcement
                    System.out.println("\n========================================");
                    System.out.println("     EDU-CINE PROMOTIONS & ANNOUNCEMENTS");
                    System.out.println("========================================");
                    System.out.println("1. [STUDENT SPECIAL] Get special ticket discounts if you are still called student (automatically applied during checkout)");
                    System.out.println("2. [BUY 1 FREE 1 WEEKEND] Buy any charity screening ticket on Sunday and get a free second ticket for a rural school student!");
                    System.out.println("3. [OUR INITIATIVE]Every ticket purchase directly contributes to building digital libraries for underprivileged kids.");
                    System.out.println("========================================");
                }

                if (choice == 4) {
                    waitlistManager.displayWaitlist();
                }

                if (choice == 5) {
                    System.out.print("Username: ");
                    String username = admin.next();
                    System.out.print("Password: ");
                    String password = admin.next(); 
                    
                    if(username.equals("admin") && (password.equals("admin"))) {
                        System.out.println("\n~Welcome Admin!!~");
                        int adminChoice = 0;
                        
                        do {
                            System.out.print("\n========================================");
                            System.out.print("\n--- ADMIN MANAGEMENT INTERFACE ---");
                            System.out.print("\n1. Read Daily Sales File");
                            System.out.print("\n2. Movie Management");
                            System.out.print("\n3. Read & Update Snacks Prices");
                            System.out.print("\n4. View & Manage Charity Bookings");
                            System.out.print("\n5. Exit Admin Menu");
                            System.out.print("\nEnter Choice: ");
                            adminChoice = in.nextInt();
                            
                            if (adminChoice == 1) {
                                System.out.print("Enter Date (Example: Jun 23): ");
                                admin.nextLine();
                                String date = admin.nextLine(); 
                                
                                ReadSalesFile dailyReader = new ReadSalesFile();
                                dailyReader.processFile(date);
                            }
                            else if (adminChoice == 2) {
                                int adminMovieChoice = 0;
                                do {
                                    System.out.println("\n--- MOVIE MANAGEMENT ---");
                                    System.out.println("1. Update Movie Price");
                                    System.out.println("2. Add New Movie");
                                    System.out.println("3. Removed Movie");
                                    System.out.println("4. Exit Movie Menu");
                                    System.out.print("Enter Choice: ");
                                    adminMovieChoice = in.nextInt();

                                    if (adminMovieChoice == 1) {
                                        System.out.println("******************");
                                        displayActiveMovies(movieList);
                                        
                                        System.out.print("Choose movie number to update: ");
                                        int movieNum = in.nextInt();
                                        
                                        int selectedMovieIndex = -1;
                                        int activeCount = 0;
                                        for (int i = 0; i < movieList.length; i++) {
                                            if (movieList[i] != null) {
                                                activeCount++;
                                                if (activeCount == movieNum) {
                                                    selectedMovieIndex = i;
                                                    break;
                                                }
                                            }
                                        }
                                        
                                        if (selectedMovieIndex != -1) {
                                            System.out.print("New Price: RM ");
                                            double newPrice = in.nextDouble();
                                            
                                            movieList[selectedMovieIndex].setBasePrice(newPrice);
                                            MovieLoader.saveMovies(movieList, "movies.txt");
                                            System.out.println("Movie Price Successfully Updated!!!");
                                        } else {
                                            System.out.println("Error, Invalid movie selection");
                                        }
                                    }
                                    else if (adminMovieChoice == 2) {
                                        int currentMovieCount = 0;
                                        for (int i = 0; i < movieList.length; i++) {
                                            if (movieList[i] != null) {
                                                currentMovieCount++;
                                            }
                                        }

                                        if (currentMovieCount < movieList.length) {
                                            in.nextLine();
                                            System.out.print("New Movie Title: ");
                                            String newTitle = in.nextLine();
                                            System.out.print("Base Ticket Price: RM ");
                                            double newPrice = in.nextDouble();

                                            
                                            movieList[currentMovieCount] = new Movie(newTitle, newPrice);
                                            MovieLoader.saveMovies(movieList, "movies.txt");
                                            System.out.println("New movie successfully added!");
                                        } else {
                                            System.out.println("Movie list is full!");
                                        }
                                    }
                                    else if (adminMovieChoice == 3) {
                                        System.out.println("\n--- DELETE MOVIE ---");
                                        
                                        int count = 0;
                                        for (int i = 0; i < movieList.length; i++) {
                                            if (movieList[i] != null) {
                                                System.out.println((count + 1) + ". " + movieList[i].getTitle() + " - RM " + movieList[i].getBasePrice());
                                                count++;
                                            }
                                        }
                                        
                                        System.out.print("Choose movie number to delete: ");
                                        int choiceNum = in.nextInt();
                                        
                                        int targetIndex = -1;
                                        int activeCount = 0;
                                        for (int i = 0; i < movieList.length; i++) {
                                            if (movieList[i] != null) {
                                                activeCount++;
                                                if (activeCount == choiceNum) {
                                                    targetIndex = i;
                                                    break;
                                                }
                                            }
                                        }
                                        
                                        if (targetIndex != -1) {
                                            System.out.println("Movie '" + movieList[targetIndex].getTitle() + "' has been removed.");
                                            movieList[targetIndex] = null;
                                            MovieLoader.saveMovies(movieList, "movies.txt");
                                            System.out.println("Movie list updated successfully!");
                                        } else {
                                            System.out.println("Invalid selection!");
                                        }
                                    }
                                } while (adminMovieChoice != 4);
                            }
                            else if (adminChoice == 3) {
                                int adminSnackChoice = 0;
                                
                                do {
                                    System.out.println("\n--- SNACK MANAGEMENT ---");
                                    System.out.println("1. Update Snack Price");
                                    System.out.println("2. Add New Snack");
                                    System.out.println("3. Remove Snack");
                                    System.out.println("4. Exit Snack Menu");
                                    System.out.print("Enter Choice: ");
                                    adminSnackChoice = in.nextInt();
                               
                                    if (adminSnackChoice == 1) {
                                        for (int i = 0; i < snackList.length; i++) {
                                            if (snackList[i] != null) {
                                                System.out.println((i + 1) + ". " + snackList[i].getSnackName() + " - RM " + snackList[i].getSnackPrice());
                                            }
                                        }
                                        System.out.print("Choose Snack to update (1-" + snackList.length + "): ");
                                        int sNum = in.nextInt();
                                        
                                        if (sNum >= 1 && sNum <= snackList.length && snackList[sNum - 1] != null) {
                                            int sIdx = sNum - 1;
                                            System.out.print("New Price: RM ");
                                            double newPrice = in.nextDouble();
                                            snackList[sIdx] = new Snack(snackList[sIdx].getSnackName(), newPrice);
                                            Snack.saveSnacks(snackList, "snacks.txt");
                                            System.out.println("Price updated");
                                        } else {
                                            System.out.println("Invalid selection");
                                        }
                                    }
                                    else if (adminSnackChoice == 2) {
                                        int currentCount = 0;
                                        for (int i = 0; i < snackList.length; i++) {
                                            if (snackList[i] != null) {
                                                currentCount++;
                                            }
                                        }
                               
                                        if (currentCount < snackList.length) {
                                            in.nextLine();
                                            System.out.print("New Snack Name: ");
                                            String newName = in.nextLine();
                                            System.out.print("New Price: RM ");
                                            double newPrice = in.nextDouble();
                                            
                                            snackList[currentCount] = new Snack(newName, newPrice);
                                            Snack.saveSnacks(snackList, "snacks.txt");
                                            System.out.println("Snack added");
                                        }
                                        else {
                                            System.out.println("Snack list full");
                                        }
                                    }
                                    else if (adminSnackChoice == 3) {
                                        for (int i = 0; i < snackList.length; i++) {
                                            if (snackList[i] != null) {
                                                System.out.println((i + 1) + ". " + snackList[i].getSnackName());
                                            }
                                        }
                                        
                                        System.out.print("Choose Snack: ");
                                        int sNum = in.nextInt();
                                        
                                        if (sNum >= 1 && sNum <= snackList.length && snackList[sNum - 1] != null) {
                                            snackList[sNum - 1] = null;
                                            Snack.saveSnacks(snackList, "snacks.txt");
                                            System.out.println("Snack Removed Successfully");
                                        } else {
                                            System.out.println("Invalid selection.");
                                        }
                                    }
                                } while (adminSnackChoice != 5);
                            }
                            else if (adminChoice == 4) {
                                System.out.println("\n--- CHARITY BOOKING MANAGEMENT ---");
                                System.out.println("1. Display All Bookings & Total Funds");
                                System.out.println("2. Cancel First Booking");
                                System.out.print("Enter choice: ");
                                int manageOpt = in.nextInt();
                                //System.out.print("This section is under mantainence");
                                if (manageOpt == 1) {
                                    System.out.println("\n--- ALL CHARITY BOOKINGS ---");
                                    if (charityBookingList.isEmpty()) {
                                        System.out.println("No bookings recorded yet.");
                                    } else {
                                        double totalFunds = 0;
                                        BookingNode currentBooking = charityBookingList.getFirst();
                                        while (currentBooking != null) {
                                            System.out.println(currentBooking);
                                            totalFunds += currentBooking.totalPaid;
                                            currentBooking = charityBookingList.getNext();
                                        }
                                        System.out.println("-------------------------------------------");
                                        System.out.println("Total Educational Funds Raised: RM " + totalFunds);
                                    }
                                } else if (manageOpt == 2) {
                                    BookingNode removed = charityBookingList.removeFirst();
                                    if (removed != null) {
                                        System.out.println("Successfully removed booking ID: " + removed.bookingID);
                                        
                                        // ---> KEMASKINI FAIL BOOKINGS.TXT SELEPAS TEMPAHAN DIBUANG <---
                                        saveBookingsToFile(charityBookingList, "bookings.txt");
                                        
                                        if (!waitlistManager.isEmpty()) {
                                            WaitListQueue promotedUser = waitlistManager.promoteNext();
                                            System.out.println("Promoted from Waitlist Queue: " + promotedUser);
                                        }
                                    } else {
                                        System.out.println("Booking list is empty.");
                                    }
                                }
                            }
                        } while (adminChoice != 5);
                    } else {
                        System.out.println("Invalid admin credentials!");
                    }
                }

                if (choice == 6) {
                    System.out.println("\n--- JOIN WAITLIST QUEUE ---");
                    displayActiveMovies(movieList);
                    
                    in.nextLine();
                    System.out.print("Enter Name: ");
                    String waitName = in.nextLine();
                    
                    System.out.print("Select movie number: ");
                    int waitMovieChoice = in.nextInt();
                    
                    int waitMovieIndex = -1;
                    int waitActiveCount = 0;
                    for (int i = 0; i < movieList.length; i++) {
                        if (movieList[i] != null) {
                            waitActiveCount++;
                            if (waitActiveCount == waitMovieChoice) {
                                waitMovieIndex = i;
                                break;
                            }
                        }
                    }
                    
                    if (waitMovieIndex != -1) {
                        System.out.print("Snack Quantity: ");
                        int snackQty = in.nextInt();
                        
                        System.out.print("Extra Fee (RM): ");
                        double extraFee = in.nextDouble();
                        
                        waitlistManager.addToWaitlist(waitName, movieList[waitMovieIndex].getTitle(), snackQty, extraFee);
                    } else {
                        System.out.println("Invalid movie selection!");
                    }
                }
            } while (choice != 7);
            System.out.print("\nThank you for supporting Education for All! Bye-Bye!!<3");
        }
    }

        public static void displayActiveMovies(Movie[] movieList) {
        int num = 1;
        for (int i = 0; i < movieList.length; i++) {
            if (movieList[i] != null) {
                System.out.println(num + ". " + movieList[i].getTitle() + " - RM " + movieList[i].getBasePrice());
                num++;
            }
        }
    }
    
    public static void saveToFile(String name, String ic, boolean vipStatus) {
        try {
            FileWriter fw = new FileWriter("daily_sales.txt", true);
            PrintWriter pw = new PrintWriter(fw);
            
            Date currentDate = new Date();
            
            
            pw.println("\n\n---------------------------------");
            pw.println("Date: " + currentDate.toString());
            pw.println("Name: " + name);
            pw.println("IC Number: " + ic);
            pw.println("VIP Status: " + vipStatus);
            pw.println("*******************");
            
            pw.close();
        } 
        catch (IOException e) {
            System.out.println("Error");
        }
    }
    
    public static void saveToFile(String bookingID, String name, String movie, int qty, String bookedSeats, double grandTotal) {
        try {
            FileWriter fw = new FileWriter("daily_sales.txt", true);
            PrintWriter pw = new PrintWriter(fw);
            pw.println("Booking ID: " + bookingID);
            pw.println("Name: " + name);
            pw.println("Movie: " + movie);
            pw.println("Ticket Quantity: " + qty);
            pw.println("Ticket Seats: " + bookedSeats);
            pw.println("Total Bill (inc Donation): RM " + grandTotal);
            pw.println("---------------------------------");
            pw.close();
        } catch (IOException e) {
            System.out.println("Error saving to file.");
        }
    }

    public static void saveBookingsToFile(LinkedList<BookingNode> list, String filename) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            BookingNode current = list.getFirst();
            while (current != null) {
                pw.println(current.bookingID + "," + current.customerName + "," + current.movieTitle + "," + current.tickets + "," + current.ticketSeat + "," + current.donationAmount + "," + current.totalPaid);
                current = list.getNext();
            }
        } catch (IOException e) {
            System.out.println("Error saving bookings to file: " + e.getMessage());
        }
    }

    public static void loadBookingsFromFile(LinkedList<BookingNode> list, String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            return; 
        }
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                if (!line.trim().isEmpty()) {
                    String[] parts = line.split(",");
                    if (parts.length >= 7) {
                        String bID = parts[0];
                        String name = parts[1];
                        String movie = parts[2];
                        int qty = Integer.parseInt(parts[3]);
                        String seats = parts[4];
                        double donation = Double.parseDouble(parts[5]);
                        double totalPaid = Double.parseDouble(parts[6]);
                        
                        BookingNode node = new BookingNode(bID, name, movie, qty, seats, donation, totalPaid);
                        list.addLast(node);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading bookings from file: " + e.getMessage());
        }
    }
    
}