import java.io.*;
import java.util.*;

/**
 * Handles saving, loading, releasing and clearing booked cinema seats in
 * CinemaHall.txt so that seat availability is persistent between program runs.
 * File format (one booked seat per line): MovieTitle|Row|Column
 * Example: Wonder|A|1
 *
 * @author (Nabil, Ahmad Adam, Rafiq, Eman)
 * @version (28/12/2026)
 */
public class CinemaHallFile {
    // mark booked seats from CinemaHall.txt onto the halls of the loaded movies
    public static void loadSeats(Movie[] movieList, String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            return;
        }
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    String movieTitle = parts[0].trim();
                    String rowText = parts[1].trim().toUpperCase();
                    int col = Integer.parseInt(parts[2].trim());

                    if (!rowText.isEmpty()) {
                        char rowChar = rowText.charAt(0);
                        int r = rowChar - 'A' + 1;

                        for (int i = 0; i < movieList.length; i++) {
                            if (movieList[i] != null && movieList[i].getTitle().equalsIgnoreCase(movieTitle)) {
                                movieList[i].getHall().bookSeat(r, col);
                                break;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading seats from file: " + e.getMessage());
        }
    }

    // append one booked seat to CinemaHall.txt
    public static void saveSeat(String movieTitle, char row, int col, String filename) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename, true))) {
            pw.println(movieTitle + "|" + row + "|" + col);
        } catch (IOException e) {
            System.out.println("Error saving seat to file: " + e.getMessage());
        }
    }

    // remove one released seat from CinemaHall.txt
    public static void removeSeat(String movieTitle, char row, int col, String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            return;
        }

        ArrayList<String> remainingLines = new ArrayList<>();
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String trimmed = line.trim();
                boolean isMatch = false;

                if (!trimmed.isEmpty()) {
                    String[] parts = trimmed.split("\\|");
                    if (parts.length >= 3) {
                        try {
                            String fileTitle = parts[0].trim();
                            String fileRowText = parts[1].trim().toUpperCase();
                            int fileCol = Integer.parseInt(parts[2].trim());

                            if (fileTitle.equalsIgnoreCase(movieTitle)
                                    && !fileRowText.isEmpty()
                                    && fileRowText.charAt(0) == row
                                    && fileCol == col) {
                                isMatch = true;
                            }
                        } catch (Exception e) {
                            // keep malformed lines untouched
                        }
                    }
                }

                if (!isMatch && !trimmed.isEmpty()) {
                    remainingLines.add(line);
                }
            }
        } catch (Exception e) {
            System.out.println("Error reading seats file: " + e.getMessage());
            return;
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            for (int i = 0; i < remainingLines.size(); i++) {
                pw.println(remainingLines.get(i));
            }
        } catch (IOException e) {
            System.out.println("Error updating seats file: " + e.getMessage());
        }
    }

    // empty CinemaHall.txt (used for reset demo data)
    public static void clearSeats(String filename) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            // empty file = clean sheet
        } catch (IOException e) {
            System.out.println("Error clearing seats file: " + e.getMessage());
        }
    }
}
