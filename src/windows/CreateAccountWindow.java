package windows;

import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import utils.UserUtils;
import utils.WindowUtils;

public class CreateAccountWindow extends JFrame {

	// Declaring the variables, and will use them later
	final String appTitle = "Galaxy Theater - Create Account";

	// Defining Panels to hold components
	JPanel panel;
	JPanel contentPane;

	// Defining labels
	JLabel lblUsername;
	JLabel lblPassword;
	JLabel lblPasswordRestrictions;

	// Defining Buttons
	JButton btnCancel;
	JButton btnCreateAcc;

	// Defining TextFields for user input later
	JTextField textUsername;
	JPasswordField textPassword;

	// Constructor
	public CreateAccountWindow() {
		// Setting frame itself
		setResizable(false);
		setTitle(appTitle);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 500, 270);

		// Creating contentPane variable and setting the layout
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(null);

		// Creating panel to hold labels and text fields
		panel = new JPanel();
		panel.setBounds(20, 20, 444, 135);
		panel.setLayout(null);

		// Creating user name label, setting bounds and font
		lblUsername = new JLabel("Enter a User name:");
		lblUsername.setFont(new Font("Tahoma", Font.BOLD, 13));
		lblUsername.setBounds(0, 14, 289, 32);

		// Creating user name text field for user input
		textUsername = new JTextField();
		textUsername.setFont(new Font("Tahoma", Font.PLAIN, 12));
		textUsername.setBounds(299, 21, 145, 20);
		textUsername.setColumns(10);

		// Creating password and restriction labels, setting bounds and font
		lblPassword = new JLabel("Create a password with at least one:");
		lblPassword.setFont(new Font("Tahoma", Font.BOLD, 13));
		lblPassword.setBounds(0, 61, 289, 26);
		lblPasswordRestrictions = new JLabel("upper case letter, lower case letter and digit");
		lblPasswordRestrictions.setFont(new Font("Tahoma", Font.BOLD, 12));
		lblPasswordRestrictions.setBounds(0, 84, 444, 26);

		// Creating password text field for user input
		textPassword = new JPasswordField();
		textPassword.setFont(new Font("Tahoma", Font.PLAIN, 12));
		textPassword.setColumns(10);
		textPassword.setBounds(299, 65, 145, 20);

		// Creating buttons
		btnCancel = new JButton("Cancel");
		btnCreateAcc = new JButton("Create Account");

		// Setting bounds and fonts of the buttons
		btnCancel.setFont(new Font("Tahoma", Font.PLAIN, 16));
		btnCancel.setBounds(49, 180, 112, 29);
		btnCreateAcc.setFont(new Font("Tahoma", Font.PLAIN, 16));
		btnCreateAcc.setBounds(254, 180, 179, 29);

		// Setting click function of btnCancel
		btnCancel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// This method will close the window
				dispose();
			}
		});

		// Setting click function of btnCreateAcc
		btnCreateAcc.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// Defining user prompted username and password to use later
				String username = textUsername.getText();
				String password = textPassword.getText();
				
				// Validating username
				// Trimming user name to delete unnecessary spaces
				username = username.trim();
				
				// Checking if user name is empty
				if (username.length() < 1) {
					WindowUtils.showErrorDialog("User name can't be empty!", "Username Validation");
					return;
				}
				
				// Validating password
				// Trimming password to delete unnecessary spaces
				password = password.trim();
				
				// Checking if password is shorter than 9 characters
				if (password.length() < 9) {
					WindowUtils.showErrorDialog("Password's length must be 9 characters or more!", "Password Validation");
					return;
				}
				
				// Checking if password fits the format
				int digits = 0;
				int lowerCases = 0;
				int upperCases = 0;
				for (int i = 0; i < password.length(); i++) {
					// Getting char of current index
					char currentChar = password.charAt(i);
					
					// Checking if current char is a digit
					if (Character.isDigit(currentChar)) {
						digits++;
					}
					// Checking if current char is upper case
					else if (Character.isUpperCase(currentChar)) {
						upperCases++;
					}
					// Checking if current char is lower case
					else if (Character.isLowerCase(currentChar)) {
						lowerCases++;
					}
				}
				
				// Storing errors to show them together later
				boolean isPasswordValid = true;
				boolean isUsernameValid = true;
				String errorString = "";
				
				// Checking if this user is created before
				if (UserUtils.doesUserExists(username)) {
					isUsernameValid = false;
					errorString += "This user already exists! Please select a different username.\n";
				}
				
				// Checking if all the requirements aren't met
				if (digits < 1 ||  upperCases < 1 || lowerCases < 1) {
					isPasswordValid = false;
					errorString += "Password must contain at least 1 uppercase and lowercase letter, and a digit!";
				}
				
				//
				if (!isPasswordValid || !isUsernameValid) {
					WindowUtils.showErrorDialog(errorString, "Account Creation");
					return;
				}
				
				// Creating a new user if everything is okay
				if (!UserUtils.createNewUser(username, password)) {
					WindowUtils.showErrorDialog("Something went wrong while creating your account please try again.", "Account Creation");
					return;
				}
				
				// Showing success pop-up for information and closing account creation window
				WindowUtils.showInformationDialog("Your account has been successfully created!", "Account Creation");
				dispose();
			}
		});

		// Adding labels and text fields to panel
		panel.add(lblUsername);
		panel.add(lblPassword);
		panel.add(lblPasswordRestrictions);
		panel.add(textUsername);
		panel.add(textPassword);

		// Adding buttons and contentPane to main frame
		contentPane.add(btnCancel);
		contentPane.add(btnCreateAcc);
		contentPane.add(panel);

		// Setting contentPane of frame and making it visible
		setContentPane(contentPane);
		setVisible(true);
	}
}