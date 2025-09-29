package utils;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.Window;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.UIManager;

public class WindowUtils {
	
	// Gets current size of screen divides it by 2 and frame width & height gets the X & Y location for frame to center
	public static void centerWindow(Window frame) {
	    Dimension dimension = Toolkit.getDefaultToolkit().getScreenSize();
	    int x = (int) ((dimension.getWidth() - frame.getWidth()) / 2);
	    int y = (int) ((dimension.getHeight() - frame.getHeight()) / 2);
	    frame.setLocation(x, y);
	}
	
	// Defining show...Dialog methods here to prevent defining them in each class that I have to use
	public static void showErrorDialog(String message, String title) {
		// Defining button texts as options object[]
		Object[] options = {"OK"};
		
		// Surrounding message with <html> to make adding new lines possible and replacing \n string with <br> to turn \n into new line
		message = "<html>" + message + "</html>";
		message = message.replace("\n", "<br>");
		
		// Defining a label rather using message directly to be able to format it
		JLabel label = new JLabel(message);
		label.setForeground(Color.red);

        // Creating JOptionPane dialog box as error dialog
        JOptionPane.showOptionDialog(null,
            label,
            title,
            JOptionPane.OK_OPTION,
            JOptionPane.ERROR_MESSAGE,
            // Getting default icon from java.awx
            UIManager.getIcon("OptionPane.errorIcon"),
            options,
            options[0] // Initial focus on "OK"
		);
	}
	
	public static void showInformationDialog(String message, String title) {
		// Defining button texts as options object[]
		Object[] options = {"OK"};
		
        // Creating JOptionPane dialog box as information dialog
        JOptionPane.showOptionDialog(null,
            message,
            title,
            JOptionPane.OK_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            // Getting default icon from java.awx
            UIManager.getIcon("OptionPane.informationIcon"),
            options,
            options[0] // Initial focus on "OK"
		);
	}
	
	// Defining a method to create a confirmation dialog easily
	public static boolean showConfirmationDialog(String message, String title) {
        // Creating JOptionPane dialog box as information dialog
        return JOptionPane.showConfirmDialog(null,
            message,
            title,
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            // Getting default icon from java.awx
            UIManager.getIcon("OptionPane.questionIcon")
		) == 0;
	}
}
