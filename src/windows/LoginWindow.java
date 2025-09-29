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

import application.Main;
import utils.UserUtils;
import utils.WindowUtils;

public class LoginWindow extends JFrame {

	// Declaring the variables, and will use them later
	final String appTitle = "Galaxy Theater - Login";

	// Defining Panels to hold components
	JPanel panel;
	JPanel contentPane;

	// Defining labels
	JLabel lblUsername;
	JLabel lblPassword;

	// Defining Buttons
	JButton btnCancel;
	JButton btnLogin;

	// Defining TextFields for user input later
	JTextField textUsername;
	JPasswordField textPassword;

	// Constructor
	public LoginWindow() {
		// Setting frame itself
		setResizable(false);
		setTitle(appTitle);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 500, 270);

		// Creating contentPane variable and setting layout
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(null);

		// Creating panel to hold labels and text fields
		panel = new JPanel();
		panel.setBounds(20, 20, 444, 135);
		panel.setLayout(null);

		// Creating user name label, settings bounds and setting font
		lblUsername = new JLabel("Enter your User name:");
		lblUsername.setFont(new Font("Tahoma", Font.BOLD, 13));
		lblUsername.setBounds(0, 14, 289, 32);

		// Creating user name text field for user input
		textUsername = new JTextField();
		textUsername.setFont(new Font("Tahoma", Font.PLAIN, 12));
		textUsername.setBounds(299, 21, 145, 20);
		textUsername.setColumns(10);

		// Creating a password label, setting bounds and font
		lblPassword = new JLabel("Enter your password:");
		lblPassword.setFont(new Font("Tahoma", Font.BOLD, 13));
		lblPassword.setBounds(0, 61, 289, 26);

		// Creating password text field for user input
		textPassword = new JPasswordField();
		textPassword.setFont(new Font("Tahoma", Font.PLAIN, 12));
		textPassword.setColumns(10);
		textPassword.setBounds(299, 65, 145, 20);

		// Creating buttons
		btnCancel = new JButton("Cancel");
		btnLogin = new JButton("Login");

		// Setting bounds and fonts of the buttons
		btnCancel.setFont(new Font("Tahoma", Font.PLAIN, 16));
		btnCancel.setBounds(49, 180, 112, 29);
		btnLogin.setFont(new Font("Tahoma", Font.PLAIN, 16));
		btnLogin.setBounds(254, 180, 179, 29);

		// Setting click function of btnCancel
		btnCancel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// This method will close the window
				dispose();
			}
		});

		// Setting click function of btnLogin
		btnLogin.addActionListener(new ActionListener() {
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
				
				// Checking if password is empty
				if (password.length() < 1) {
					WindowUtils.showErrorDialog("Password can't be empty!", "Password Validation");
					return;
				}
				
				// Checking does this user exist
				if (!UserUtils.doesUserExists(username)) {
					WindowUtils.showErrorDialog("This user does not exist!", "Login");
					return;
				}
				
				// Checking user credentials
				if (!UserUtils.confirmUserCredentials(username, password)) {
					WindowUtils.showErrorDialog("Your username or password is wrong!", "Login");
					return;
				}
				
				// Showing success pop-up for information, creating ticket sales window and closing login window
				WindowUtils.showInformationDialog("You have been successfully logged in!", "Login");
				Main.loggedIn = true;
				new TicketSaleWindow();
				dispose();
			}
		});

		// Adding labels and text fields to panel
		panel.add(lblUsername);
		panel.add(lblPassword);
		panel.add(textUsername);
		panel.add(textPassword);

		// Adding buttons and contentPane to main frame
		contentPane.add(btnCancel);
		contentPane.add(btnLogin);
		contentPane.add(panel);

		// Setting contentPane of frame and making it visible
		setContentPane(contentPane);
		setVisible(true);
	}
}
