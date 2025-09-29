package application;

import java.io.File;
import java.io.IOException;

import windows.MainWindow;

public class Main {
	
	public static File dataFolder = new File("data");
	// Defining accountsFile to minimize redefining of same file
	public static File salesFolder = new File("data/sales");
	// Defining accountsFile to minimize redefining of same file
	public static File accountsFile = new File("data/accounts.txt");
	
	// Defining loggedIn boolean to track if user is logged in or not
	public static boolean loggedIn = false;
	
	public static void main(String[] args) {
		
		// Running this to make sure all data storing folders and accounts.txt file exists
		try {
			if (!dataFolder.exists()) {
				dataFolder.mkdir();
			}
			if (!salesFolder.exists()) {
				salesFolder.mkdir();
			}
			
			if (!accountsFile.exists()) {
				if (accountsFile.createNewFile()) {
					System.out.println("accounts.txt created successfully!");
				}
			}
		} catch (IOException e) {
			System.out.println("An error occured while creating accounts.txt");
			e.printStackTrace();
		}
		
		// Creating a window instance
		MainWindow window = new MainWindow();
	}
}
