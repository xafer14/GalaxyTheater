package windows;

import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import application.Main;
import utils.WindowUtils;

public class MainWindow extends JFrame {

	// Declaring the variables, and will use them later
	final String appTitle = "Galaxy Theater";
	final String imagePath = "/main_background.jpg";

	// Defining main frame to add items later
	JFrame mainFrame;

	// Defining other frames to use them later
	CreateAccountWindow createAccountWindow;
	LoginWindow loginWindow;
	StaffWindow staffWindow;

	// Defining Panels for grouping components
	JPanel titlePanel;
	JPanel buttonsPanel;

	// Defining labels
	JLabel lblTitle;
	JLabel lblImage;

	// Defining Buttons
	JButton btnCreateAcc;
	JButton btnLogin;
	JButton btnCancel;

	// Constructor
	public MainWindow() {
		// Creating the frame, setting up the frame sizes and title
		mainFrame = new JFrame();
		mainFrame.setLocationRelativeTo(null);
		mainFrame.setResizable(false);
		mainFrame.setTitle(appTitle);
		mainFrame.setBounds(100, 100, 580, 500);
		mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		mainFrame.getContentPane().setLayout(null);
		WindowUtils.centerWindow(mainFrame);

		// Creating titlePanel Object to hold title and theater image
		titlePanel = new JPanel();
		titlePanel.setBounds(20, 20, 520, 360);
		titlePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));

		// Creating title label and centering it
		lblTitle = new JLabel(appTitle);
		lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
		lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
		lblTitle.setFont(new Font("Tahoma", Font.PLAIN, 26));

		// Creating image label and reading image file in images folder
		try {
			ImageIcon image = new ImageIcon(ImageIO.read(getClass().getResource(imagePath)));
			lblImage = new JLabel(image);
		} catch (IOException e) {
			e.printStackTrace();
		}

		// Adding labels to titlePanel
		titlePanel.add(lblTitle);
		titlePanel.add(lblImage);

		// Creating buttonsPanel Object to hold all 3 of the buttons
		buttonsPanel = new JPanel();
		buttonsPanel.setBounds(20, 410, 520, 32);
		buttonsPanel.setLayout(new GridLayout(0, 3, 6, 0));

		// Creating Buttons
		btnCancel = new JButton("Cancel");
		btnCreateAcc = new JButton("Create Account");
		btnLogin = new JButton("Login");

		// Adding click function to btnCancel
		btnCancel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				System.out.println("Cancel button clicked!");
				mainFrame.dispose();
				System.exit(0);
			}
		});

		// Adding click function to btnCreateAcc
		btnCreateAcc.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				System.out.println("Create account button clicked!");

				// Disabling mainFrame to close further actions until window closes
				mainFrame.setEnabled(false);
				createAccountWindow = new CreateAccountWindow();
				// Setting location of createAccountWindow to center of the screen
				WindowUtils.centerWindow(createAccountWindow);

				// Adding Window Closed Listener to newly created window to track when its
				// closed and activate mainFrame back again
				createAccountWindow.addWindowListener(new WindowAdapter() {
					// We have to override current windowClosing method to change it otherwise it
					// wont work
					@Override
					public void windowClosed(WindowEvent e) {
						// Enabling it back again
						mainFrame.setEnabled(true);
						// Using toFront method for preventing it to go back in to background
						mainFrame.toFront();
					}
				});
			}
		});

		// Adding click function to btnLogin
		btnLogin.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				System.out.println("Login button clicked!");

				// Disabling mainFrame to close further actions until window closes
				mainFrame.setEnabled(false);
				loginWindow = new LoginWindow();
				// Setting location of loginWindow to center of the screen
				WindowUtils.centerWindow(loginWindow);

				// Adding Window Closed Listener to newly created window to track when its
				// closed and activate the mainFrame back again
				loginWindow.addWindowListener(new WindowAdapter() {
					// We have to override current windowClosing method to change it otherwise it
					// wont work
					@Override
					public void windowClosed(WindowEvent e) {
						// Checking loggedIn status of user to determine rather the application should close the window or enable it and bring to front
						if (Main.loggedIn) {
							dispose();
							mainFrame.dispose();
						} else {
							// Enabling it back again
							mainFrame.setEnabled(true);
							// Preventing it to go back (alt tab)
							mainFrame.toFront();
						}
					}
				});
			}
		});

		// Adding Buttons to buttonsPanel
		buttonsPanel.add(btnCancel);
		buttonsPanel.add(btnCreateAcc);
		buttonsPanel.add(btnLogin);

		// Adding panels to the frame
		mainFrame.getContentPane().add(titlePanel);
		mainFrame.getContentPane().add(buttonsPanel);
		
		JButton btnStaff = new JButton("Staff Window");
		btnStaff.setBounds(219, 0, 125, 23);
		btnStaff.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				System.out.println("Staff window account button clicked!");

				// Disabling mainFrame to close further actions until window closes
				mainFrame.setEnabled(false);
				staffWindow = new StaffWindow();
				// Setting location of createAccountWindow to center of the screen
				WindowUtils.centerWindow(staffWindow);

				// Adding Window Closed Listener to newly created window to track when its
				// closed and activate mainFrame back again
				staffWindow.addWindowListener(new WindowAdapter() {
					// We have to override current windowClosing method to change it otherwise it
					// wont work
					@Override
					public void windowClosed(WindowEvent e) {
						// Enabling it back again
						mainFrame.setEnabled(true);
						// Using toFront method for preventing it to go back in to background
						mainFrame.toFront();
					}
				});
			}
		});
		mainFrame.getContentPane().add(btnStaff);

		// Making the frame visible
		mainFrame.setVisible(true);
	}
}
