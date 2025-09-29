package utils;

import java.io.File;
import java.io.FileWriter;
import java.util.HashMap;
import java.util.Scanner;

import enums.SeatSection;
import enums.ShowTime;

public class SaleUtils {
	
	// Defining default values of seat counts
	public static final int defaultMainLowerSeatCountEarlyShow = 110;
	public static final int defaultMainUpperSeatCountEarlyShow = 280;
	public static final int defaultMezzanineSeatCountEarlyShow = 250;
	
	public static final int defaultMainLowerSeatCountLateShow = 110;
	public static final int defaultMainUpperSeatCountLateShow = 280;
	public static final int defaultMezzanineSeatCountLateShow = 250;
	
	// Defining all the pricing
	public static final float earlyTimeLowerSeatPrice = 60.00f;
	public static final float earlyTimeUpperSeatPrice = 40.00f;
	public static final float earlyTimeMezzanineSeatPrice = 20.00f;
	
	public static final float lateTimeLowerSeatPrice = 80.00f;
	public static final float lateTimeUpperSeatPrice = 60.00f;
	public static final float lateTimeMezzanineSeatPrice = 30.00f;
	
	// Defining a method to calculate prices of current purchase based on user input
	public static float calculatePrice(ShowTime showTime, SeatSection seatSection, int ticketNumber) {
		// Using variable to track pricing easily
		float choosenPricing = 0;
		// Early Shows - Setting choosenPricing to selected pricing plan
		if (showTime == ShowTime.EARLY_SHOW) {
			// Lower Seats
			if (seatSection == SeatSection.MAIN_LOWER) {
				choosenPricing = earlyTimeLowerSeatPrice;
			}
			// Upper Seats
			else if (seatSection == SeatSection.MAIN_UPPER) {
				choosenPricing = earlyTimeUpperSeatPrice;
			}
			// Mezzanine Seats
			else if (seatSection == SeatSection.MEZZANINE) {
				choosenPricing = earlyTimeMezzanineSeatPrice;
			}
		}
		// Late Shows - Setting choosenPricing to selected pricing plan
		else if (showTime == ShowTime.LATE_SHOW) {
			// Lower Seats
			if (seatSection == SeatSection.MAIN_LOWER) {
				choosenPricing = lateTimeLowerSeatPrice;
			}
			// Upper Seats
			else if (seatSection == SeatSection.MAIN_UPPER) {
				choosenPricing = lateTimeUpperSeatPrice;
			}
			// Mezzanine Seats
			else if (seatSection == SeatSection.MEZZANINE) {
				choosenPricing = lateTimeMezzanineSeatPrice;
			}
		}
		
		// Returning 0 if user selections are not valid (choosenPricing is not set) to prevent unexpected errors
		if (choosenPricing == 0) return 0;
		
		// Multiplying pricing with number of tickets
		return choosenPricing * ticketNumber;
	}
	
	// Defining a method to read targeted file and return data as HashMap
	public static HashMap<ShowTime, HashMap<SeatSection, Integer>> getSaleDataFromFile(File file) {
		// Defining HashMaps to store read data
		HashMap<ShowTime, HashMap<SeatSection, Integer>> data = new HashMap<ShowTime, HashMap<SeatSection, Integer>>();
		
		HashMap<SeatSection, Integer> earlyShowData = new HashMap<SeatSection, Integer>();
		HashMap<SeatSection, Integer> lateShowData = new HashMap<SeatSection, Integer>();
		
		boolean isFileEmpty = false;
		
		try {
			// Creating scanner to scan every line of file
			Scanner scanner = new Scanner(file);
			
			// Checking if file is empty or not
			if (!scanner.hasNextLine()) {
				// Inserting default values if text file is empty
				earlyShowData.put(SeatSection.MAIN_LOWER, defaultMainLowerSeatCountEarlyShow);
				earlyShowData.put(SeatSection.MAIN_UPPER, defaultMainUpperSeatCountEarlyShow);
				earlyShowData.put(SeatSection.MEZZANINE, defaultMezzanineSeatCountEarlyShow);
				
				lateShowData.put(SeatSection.MAIN_LOWER, defaultMainLowerSeatCountLateShow);
				lateShowData.put(SeatSection.MAIN_UPPER, defaultMainUpperSeatCountLateShow);
				lateShowData.put(SeatSection.MEZZANINE, defaultMezzanineSeatCountLateShow);
				isFileEmpty = true;
			} else {				
				// Looping through file to set all values
				while (scanner.hasNextLine()) {
					// Defining a string variable to read line from file and defining a separator to extract label and value from line
					String line = scanner.nextLine();
					int separator = line.indexOf(':');
					
					// Getting stored label and value from line
					String foundLabel = line.substring(0, separator);
					String foundValue = line.substring(separator + 1, line.length());
					
					// Parsing foundValue to integer to use it properly
					int ticketSold = Integer.parseInt(foundValue);
					
					// Putting sold ticket numbers to HashMap by separating them with labels
					switch (foundLabel) {
					case "mainLowerEarlyShowTicketsLeft": {
						earlyShowData.put(SeatSection.MAIN_LOWER, ticketSold);
					}
					case "mainUpperEarlyShowTicketsLeft": {
						earlyShowData.put(SeatSection.MAIN_UPPER, ticketSold);
					}
					case "mezzanineEarlyShowTicketsLeft": {
						earlyShowData.put(SeatSection.MEZZANINE, ticketSold);
					}
					case "mainLowerLateShowTicketsLeft": {
						lateShowData.put(SeatSection.MAIN_LOWER, ticketSold);
					}
					case "mainUpperLateShowTicketsLeft": {
						lateShowData.put(SeatSection.MAIN_UPPER, ticketSold);
					}
					case "mezzanineLateShowTicketsLeft": {
						lateShowData.put(SeatSection.MEZZANINE, ticketSold);
					}
					default:
					}
				}
			}
			
			// Closing scanner
			scanner.close();
		} catch (Exception e) {
			// Catching possible errors and logging them to console
			System.out.println("An error occured while looping through file named: " + file.getName());
			e.printStackTrace();
		}
		
		data.put(ShowTime.EARLY_SHOW, earlyShowData);
		data.put(ShowTime.LATE_SHOW, lateShowData);
		
		// Updating file with default values if its empty 
		if (isFileEmpty) {
			updateTargetFile(file, data);
		}
		return data;
	}
	
	// Defining a method to update targeted file with data provided in HashMap
	public static boolean updateTargetFile(File file, HashMap<ShowTime, HashMap<SeatSection, Integer>> data) {
		try {
			// Creating FileWriter to write data
			FileWriter writer = new FileWriter(file);
			
			// Defining early and late show data
			HashMap<SeatSection, Integer> earlyShowData = data.get(ShowTime.EARLY_SHOW);
			HashMap<SeatSection, Integer> lateShowData = data.get(ShowTime.LATE_SHOW);
			
			// Erasing old data and changing it with new
			writer.write("mainLowerEarlyShowTicketsLeft:" + earlyShowData.get(SeatSection.MAIN_LOWER) + "\n");
			writer.write("mainUpperEarlyShowTicketsLeft:" + earlyShowData.get(SeatSection.MAIN_UPPER) + "\n");
			writer.write("mezzanineEarlyShowTicketsLeft:" + earlyShowData.get(SeatSection.MEZZANINE) + "\n");
			writer.write("mainLowerLateShowTicketsLeft:" + lateShowData.get(SeatSection.MAIN_LOWER) + "\n");
			writer.write("mainUpperLateShowTicketsLeft:" + lateShowData.get(SeatSection.MAIN_UPPER) + "\n");
			writer.write("mezzanineLateShowTicketsLeft:" + lateShowData.get(SeatSection.MEZZANINE) + "\n");
			
			// Closing writer
			writer.close();
			
			// Logging interactions
			System.out.println("Targeted file named '" + file.getName() + "' has been successfully updated!");
			return true;
		} catch (Exception e) {
			// Catching possible errors and logging them to console
			System.out.println("An error occured while updating targeted file");
			e.printStackTrace();
			return false;
		}
	}
}
