package utils;

import java.io.File;
import java.io.FileWriter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Scanner;

public class UserUtils {
	
	// Defining accountsFile to minimize redefining of same file
	private static File accountsFile = new File("data/accounts.txt");
	
	// Defining a method to check user existence in file
	public static boolean doesUserExists(String wantedUsername) {
		try {
			// Creating scanner to scan every line of file and defining found boolean to stop looping when user name has found
			Scanner scanner = new Scanner(accountsFile);
			boolean found = false;
			
			// Looping through file to find user
			while (scanner.hasNextLine()) {
				// Defining a string variable to read line from file and defining a separator to extract user name from line
				String line = scanner.nextLine();
				int separator = line.indexOf(';');
				
				// Using substring to extract string
				String username = line.substring(0, separator);
				
				// Checking if this line contains the user name
				if (username.equalsIgnoreCase(wantedUsername)) {
					// When user name found change found to true and break while loop to stop further searching
					found = true;
					break;
				}
			}
			
			// Closing scanner and returning the found value
			scanner.close();
			return found;
		} catch (Exception e) {
			// Catching possible errors and logging them to console
			System.out.println("An error occured while creating a new account");
			e.printStackTrace();
			return false;
		}
	}
	
	// Defining a method to create new user easily from everywhere
	public static boolean createNewUser(String username, String password) {
		try {
			// Creating FileWriter in append mode to not erase old data
			FileWriter writer = new FileWriter(accountsFile, true);
			// Generating salt and hashing provided password
			String salt = generateSalt();
			System.out.println("Salt generated successfully! Generated Salt: " + salt);
			String hashedPassword = hashPassword(password, salt);
			System.out.println("Password hashed successfully! Hash: " + hashedPassword);
			
			// Adding new user data to file and closing writer after it's job is done
			writer.write(username + ";" + hashedPassword + ";" + salt + "\n");
			writer.close();
			
			// Logging interactions
			System.out.println("Account of " + username + " has been successfully created!");
			return true;
		} catch (Exception e) {
			// Catching possible errors and logging them to console
			System.out.println("An error occured while creating a new account");
			e.printStackTrace();
			return false;
		}	
	}

	// Defining a method to compare provided credentials with file's content
	public static boolean confirmUserCredentials(String username, String password) {
		try {
			// Creating scanner to scan every line of file and creating boolean to track result
			Scanner scanner = new Scanner(accountsFile);
			boolean result = false;
			
			// Defining user and pass strings to set file content to them later
			String storedUsername = null;
			String storedPassword = null;
			String storedSalt = null;
			
			// Looping through file to find user
			while (scanner.hasNextLine()) {
				// Defining a string variable to read line from file and defining a separator to extract user name from line
				String line = scanner.nextLine();
				int separator = line.indexOf(';');
				int lastSeperator = line.lastIndexOf(';'); 
				
				// Using substring to extract string
				storedUsername = line.substring(0, separator);
				
				// Checking if this line contains the user name
				if (storedUsername.equalsIgnoreCase(username)) {
					// Set password to pass variable and break loop
					storedPassword = line.substring(separator + 1, lastSeperator);
					storedSalt = line.substring(lastSeperator + 1, line.length());
					break;
				}
			}
			
			System.out.println("Stored Password: " + storedPassword);
			System.out.println("Stored Salt: " + storedSalt);
			// Checking if passwords are equal
			if (verifyPassword(password, storedPassword, storedSalt)) {
				result = true;
			}
			
			// Closing scanner and returning the found value
			scanner.close();
			return result;
		} catch (Exception e) {
			// Catching possible errors and logging them to console
			System.out.println("An error occured while creating a new account");
			e.printStackTrace();
			return false;
		}	
	}
	
	// Generating random salt and encoding it with base64
	private static String generateSalt() {
		SecureRandom random = new SecureRandom();
		byte[] salt = new byte[16];
		random.nextBytes(salt);
		return Base64.getEncoder().encodeToString(salt);
	}
	
	// Hashing password to secure data
	private static String hashPassword(String password, String salt) {		
		// Defining hashed password variable
		byte[] hashedPassword = null;
		byte[] decodedSalt = Base64.getDecoder().decode(salt);
		
		try {
			// Using SHA-512 Algorithm
			MessageDigest md = MessageDigest.getInstance("SHA-512");
			// Appending Randomly Generated Salt
			md.update(decodedSalt);
			// Hashing Provided Password
			hashedPassword = md.digest(password.getBytes(StandardCharsets.UTF_8));
		} catch (NoSuchAlgorithmException e) {
			System.out.println("Something went wrong while hashing password!");
			e.printStackTrace();
		}
		
		// Returning hash as base64 by encoding it as base64
		return Base64.getEncoder().encodeToString(hashedPassword);
	}
	
	// Verifying password by hashing
	private static boolean verifyPassword(String inputPassword, String storedHash, String salt) {
		String inputHash = hashPassword(inputPassword, salt);
	    return storedHash.equals(inputHash);
    }
}
