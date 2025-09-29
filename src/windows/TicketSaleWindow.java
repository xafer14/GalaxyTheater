package windows;

import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;

import javax.imageio.ImageIO;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingConstants;

import enums.SeatSection;
import enums.ShowTime;
import utils.SaleUtils;
import utils.WindowUtils;

public class TicketSaleWindow extends JFrame {

	// Defining the variables, and will use them later
	final String appTitle = "Galaxy Theater";
	final String imagePath = "/theater_seating_chart.jpg";
	
	// Defining combo box values to use them later
	ShowTime selectedShowTime = null;
	SeatSection selectedSeatSection = null;
	
	// Defining seat counts of each section
	int mainLowerSeatCountEarlyShow = 110;
	int mainUpperSeatCountEarlyShow = 280;
	int mezzanineSeatCountEarlyShow = 250;
	
	int mainLowerSeatCountLateShow = 110;
	int mainUpperSeatCountLateShow = 280;
	int mezzanineSeatCountLateShow = 250;
	
	File ticketDataOfToday = new File("data/sales/" + LocalDate.now() + ".txt");
	
	// Defining show time combo box values
	String[] cbxShowTimeOptions = new String[] {
			"Select a Show Time",
			ShowTime.EARLY_SHOW.getDisplayName(),
			ShowTime.LATE_SHOW.getDisplayName()
	};

	// Defining main frame and panels to add items later
	JFrame mainFrame;
	JPanel interfacePanel;
	JPanel selectionPanel;
	JPanel ticketNumberPanel;
	
	// Defining another frame to use later
	StaffWindow staffWindow;
	
	// Defining labels
	JLabel lblTitle;
	JLabel lblImage;
	JLabel lblShowTime;
	JLabel lblSelectSection;
	JLabel lblPricingMainLower;
	JLabel lblPricingMainUpper;
	JLabel lblPricingMezzanine;
	JLabel lblMainLowerSoldOut;
	JLabel lblMainUpperSoldOut;
	JLabel lblMezzanineSoldOut;
	JLabel lblTicketNumber;
	
	// Defining combo boxes
	JComboBox<String> cbxShowTime;
	JComboBox<String> cbxTicketNumber;
	
	// Defining all types of buttons and button groups
	JButton btnPurchase;
	JButton btnStaff;
	JRadioButton btnMainLowerSection;
	JRadioButton btnMainUpperSection;
	JRadioButton btnMezzanineSection;
	ButtonGroup btnGroup;
	
	// Defining a method to calculate ticket number options based on seat section selection
	private String[] calcTicketNumOpts() {
		int maxTicketNumber;
		String[] opts;
		String[] defaultNumOpts = new String[] {"1", "2", "3", "4", "5", "6", "7", "8", "9", "10"};
		
		// Calculating max ticket numbers based on selected seat section to sold at once, it can't be over 10
		if (selectedSeatSection == SeatSection.MAIN_LOWER && selectedShowTime == ShowTime.EARLY_SHOW) {
			maxTicketNumber = Math.min(mainLowerSeatCountEarlyShow, 10);
		} else if (selectedSeatSection == SeatSection.MAIN_LOWER && selectedShowTime == ShowTime.LATE_SHOW) {
			maxTicketNumber = Math.min(mainLowerSeatCountLateShow, 10);
		} else if (selectedSeatSection == SeatSection.MAIN_UPPER && selectedShowTime == ShowTime.EARLY_SHOW) {
			maxTicketNumber = Math.min(mainUpperSeatCountEarlyShow, 10);
		} else if (selectedSeatSection == SeatSection.MAIN_UPPER && selectedShowTime == ShowTime.LATE_SHOW) {
			maxTicketNumber = Math.min(mainUpperSeatCountLateShow, 10);
		} else if (selectedSeatSection == SeatSection.MEZZANINE && selectedShowTime == ShowTime.EARLY_SHOW) {
			maxTicketNumber = Math.min(mezzanineSeatCountEarlyShow, 10);
		} else if (selectedSeatSection == SeatSection.MEZZANINE && selectedShowTime == ShowTime.LATE_SHOW) {
			maxTicketNumber = Math.min(mezzanineSeatCountLateShow, 10);
		} 
		else {
			// Returning default values if none of seatSections are selected
			return defaultNumOpts;
		}
		
		opts = new String[maxTicketNumber]; 		
		// Loop until that maxTicketNumber and add all numbers to opts
		for (int i = 1; i <= maxTicketNumber; i++) {
			opts[i - 1] = String.valueOf(i);
		}
		return opts;
	}
	
	// Defining a method to update some elements properties of it based on show time and seat section selection  
	private void updateSomePropertiesIfSelectionsValid() {
		// Enable TicketNumber if show time and section are selected
		if (selectedShowTime != null && selectedSeatSection != null) {
			cbxTicketNumber.setEnabled(true);
			btnPurchase.setEnabled(true);
		} else {
			cbxTicketNumber.setEnabled(false);
			btnPurchase.setEnabled(false);
		}
		
		// If tickets are sold out, deactivating sections related labels and buttons and showing sold out banner
		if (selectedShowTime == ShowTime.EARLY_SHOW) {
			if (mainLowerSeatCountEarlyShow < 1 && btnMainLowerSection.isEnabled()) {
				btnMainLowerSection.setEnabled(false);
				lblPricingMainLower.setEnabled(false);
				lblMainLowerSoldOut.setVisible(true);
				
				if (selectedSeatSection == SeatSection.MAIN_LOWER ) {					
					selectedSeatSection = null;
					btnGroup.clearSelection();
					btnPurchase.setEnabled(false);
					cbxTicketNumber.setEnabled(false);
				}
			}
			if (mainUpperSeatCountEarlyShow < 1 && btnMainUpperSection.isEnabled()) {
				btnMainUpperSection.setEnabled(false);
				lblPricingMainUpper.setEnabled(false);
				lblMainUpperSoldOut.setVisible(true);
				
				if (selectedSeatSection == SeatSection.MAIN_UPPER ) {					
					selectedSeatSection = null;
					btnGroup.clearSelection();
					btnPurchase.setEnabled(false);
					cbxTicketNumber.setEnabled(false);
				}
			}
			if (mezzanineSeatCountEarlyShow < 1 && btnMezzanineSection.isEnabled()) {
				btnMezzanineSection.setEnabled(false);
				lblPricingMezzanine.setEnabled(false);
				lblMezzanineSoldOut.setVisible(true);
				
				if (selectedSeatSection == SeatSection.MEZZANINE ) {					
					selectedSeatSection = null;
					btnGroup.clearSelection();
					btnPurchase.setEnabled(false);
					cbxTicketNumber.setEnabled(false);
				}
			}
		} else if (selectedShowTime == ShowTime.LATE_SHOW) {
			if (mainLowerSeatCountLateShow < 1 && btnMainLowerSection.isEnabled()) {
				btnMainLowerSection.setEnabled(false);
				lblPricingMainLower.setEnabled(false);
				lblMainLowerSoldOut.setVisible(true);
				
				if (selectedSeatSection == SeatSection.MAIN_LOWER ) {					
					selectedSeatSection = null;
					btnGroup.clearSelection();
					btnPurchase.setEnabled(false);
					cbxTicketNumber.setEnabled(false);
				}
			}
			if (mainUpperSeatCountLateShow < 1 && btnMainUpperSection.isEnabled()) {
				btnMainUpperSection.setEnabled(false);
				lblPricingMainUpper.setEnabled(false);
				lblMainUpperSoldOut.setVisible(true);
				
				if (selectedSeatSection == SeatSection.MAIN_UPPER ) {					
					selectedSeatSection = null;
					btnGroup.clearSelection();
					btnPurchase.setEnabled(false);
					cbxTicketNumber.setEnabled(false);
				}
			}
			if (mezzanineSeatCountLateShow < 1 && btnMezzanineSection.isEnabled()) {
				btnMezzanineSection.setEnabled(false);
				lblPricingMezzanine.setEnabled(false);
				lblMezzanineSoldOut.setVisible(true);
				
				if (selectedSeatSection == SeatSection.MEZZANINE ) {					
					selectedSeatSection = null;
					btnGroup.clearSelection();
					btnPurchase.setEnabled(false);
					cbxTicketNumber.setEnabled(false);
				}
			}
		}
		
		
		// Defining ticketSelectedIndex and ticketNumOpts to determine what selectedIndex should be later
		int ticketSelectedIndex = cbxTicketNumber.getSelectedIndex();
		String[] ticketNumOpts = calcTicketNumOpts();
		
		// Select first if new array length is smaller than previous selected index
		if (ticketSelectedIndex > ticketNumOpts.length) {
			ticketSelectedIndex = 0;
		}
		
		cbxTicketNumber.setModel(new DefaultComboBoxModel<String>(ticketNumOpts));
		cbxTicketNumber.setSelectedIndex(ticketSelectedIndex);
	}
	
	// Defining a method to load stored ticket sale data from related file
	private void loadStoredTicketData() {
		try {
			// Checking if relating file exists and create if not
			if (!ticketDataOfToday.exists()) {
				if (ticketDataOfToday.createNewFile()) {
					System.out.println("Ticket data of today created successfully!");
				}
			}
			
			// Reading related file and extracting data as HashMap
			HashMap<ShowTime, HashMap<SeatSection, Integer>> storedTicketData = SaleUtils.getSaleDataFromFile(ticketDataOfToday);
			
			// Separating HashMap by ShowTime 
			HashMap<SeatSection, Integer> earlyData = storedTicketData.get(ShowTime.EARLY_SHOW);
			HashMap<SeatSection, Integer> lateData = storedTicketData.get(ShowTime.LATE_SHOW);
			
			// Reassigning seat count variables with stored data
			mainLowerSeatCountEarlyShow = earlyData.get(SeatSection.MAIN_LOWER);
			mainUpperSeatCountEarlyShow = earlyData.get(SeatSection.MAIN_UPPER);
			mezzanineSeatCountEarlyShow = earlyData.get(SeatSection.MEZZANINE);
			
			mainLowerSeatCountLateShow = lateData.get(SeatSection.MAIN_LOWER);
			mainUpperSeatCountLateShow = lateData.get(SeatSection.MAIN_UPPER);
			mezzanineSeatCountLateShow = lateData.get(SeatSection.MEZZANINE);
			System.out.println("Ticket data of today loaded successfully!");
		} catch (IOException e) {
			System.out.println("An error occured while loading ticket data of today");
			e.printStackTrace();
		}
	}
	
	// Defining a method to update stored ticket sale data
	private void updateStoredData() {
		// Defining HashMaps to store all data
		HashMap<ShowTime, HashMap<SeatSection, Integer>> data = new HashMap<ShowTime, HashMap<SeatSection, Integer>>();
		
		HashMap<SeatSection, Integer> earlyShowData = new HashMap<SeatSection, Integer>();
		HashMap<SeatSection, Integer> lateShowData = new HashMap<SeatSection, Integer>();
		
		// Storing data in HashMaps
		earlyShowData.put(SeatSection.MAIN_LOWER, mainLowerSeatCountEarlyShow);
		earlyShowData.put(SeatSection.MAIN_UPPER, mainUpperSeatCountEarlyShow);
		earlyShowData.put(SeatSection.MEZZANINE, mezzanineSeatCountEarlyShow);
		
		lateShowData.put(SeatSection.MAIN_LOWER, mainLowerSeatCountLateShow);
		lateShowData.put(SeatSection.MAIN_UPPER, mainUpperSeatCountLateShow);
		lateShowData.put(SeatSection.MEZZANINE, mezzanineSeatCountLateShow);
		
		data.put(ShowTime.EARLY_SHOW, earlyShowData);
		data.put(ShowTime.LATE_SHOW, lateShowData);
		
		// Running this method to update target file with new data
		SaleUtils.updateTargetFile(ticketDataOfToday, data);
	}
	
	// Constructor
	public TicketSaleWindow() {
		// Running this method to load stored ticket data
		loadStoredTicketData();
		
		// Creating the frame, setting up the frame sizes and title
		mainFrame = new JFrame();
		mainFrame.setResizable(false);
		mainFrame.setTitle(appTitle + " - Ticket Sales");
		mainFrame.setBounds(100, 100, 1020, 620);
		mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		mainFrame.getContentPane().setLayout(null);
		WindowUtils.centerWindow(mainFrame);
		
		// Creating title label and centering it
		lblTitle = new JLabel(appTitle + " Ticket Sales");
		lblTitle.setBounds(292, 20, 320, 32);
		lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
		lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
		lblTitle.setFont(new Font("Tahoma", Font.PLAIN, 26));
		
		// Creating interfacePanel and setting up it's GridBagLayout
		interfacePanel = new JPanel();
		interfacePanel.setBounds(20, 72, 964, 448);
		GridBagLayout gbl_interfacePanel = new GridBagLayout();
		gbl_interfacePanel.columnWidths = new int[] {584, 20, 360};
		gbl_interfacePanel.rowHeights = new int[] {448};
		gbl_interfacePanel.columnWeights = new double[]{1.0, 0.0};
		gbl_interfacePanel.rowWeights = new double[]{1.0};
		interfacePanel.setLayout(gbl_interfacePanel);

		// Creating image label and scaling it to look better 
		try {
			// Reading image from given file path
			ImageIcon image = new ImageIcon(ImageIO.read(getClass().getResource(imagePath)));
			
			// Scaling image same as GridBag 
			Image scaledImage = image.getImage().getScaledInstance(584, 448, Image.SCALE_DEFAULT);
			
			// Creating new ImageIcon to put scaled image in it
			lblImage = new JLabel(new ImageIcon(scaledImage));
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		// Creating GridBagConstraints of image
		GridBagConstraints gbc_lblImage = new GridBagConstraints();
		gbc_lblImage.fill = GridBagConstraints.VERTICAL;
		gbc_lblImage.anchor = GridBagConstraints.WEST;
		gbc_lblImage.gridx = 0;
		gbc_lblImage.gridy = 0;
		
		// Creating selectionPanel and setting up it's GridBagLayout
		selectionPanel = new JPanel();
		GridBagConstraints gbc_selectionPanel = new GridBagConstraints();
		gbc_selectionPanel.insets = new Insets(0, 0, 5, 0);
		gbc_selectionPanel.anchor = GridBagConstraints.SOUTH;
		gbc_selectionPanel.fill = GridBagConstraints.HORIZONTAL;
		gbc_selectionPanel.gridx = 2;
		gbc_selectionPanel.gridy = 0;
		GridBagLayout gbl_selectionPanel = new GridBagLayout();
		gbl_selectionPanel.columnWidths = new int[] {360, 0};
		gbl_selectionPanel.rowHeights = new int[] {19, 23, 23, 23, 30, 0, 0, 0, 0, 0, 0, 0};
		gbl_selectionPanel.columnWeights = new double[]{1.0, Double.MIN_VALUE};
		gbl_selectionPanel.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0};
		selectionPanel.setLayout(gbl_selectionPanel);
		
		// Creating label of show time leading to left and adding spaces to Y axis for better appearance
		lblShowTime = new JLabel("Select the Show Time.");
		lblShowTime.setHorizontalAlignment(SwingConstants.LEFT);
		lblShowTime.setFont(new Font("Tahoma", Font.BOLD, 15));
		
		// Creating GridBagConstraints of show time label
		GridBagConstraints gbc_lblShowTime = new GridBagConstraints();
		gbc_lblShowTime.fill = GridBagConstraints.HORIZONTAL;
		gbc_lblShowTime.insets = new Insets(10, 0, 10, 0);
		gbc_lblShowTime.gridx = 0;
		gbc_lblShowTime.gridy = 1;
		
		// Creating combo box of show time and adding options and action
		cbxShowTime = new JComboBox<String>();
		cbxShowTime.setFont(new Font("Tahoma", Font.PLAIN, 13));
		cbxShowTime.setModel(new DefaultComboBoxModel<String>(cbxShowTimeOptions));
		
		// Adding action listener to cbxShowTime to make changes when selected option is changed 
		cbxShowTime.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// Runs when Early Show Time is selected
				if (cbxShowTime.getSelectedIndex() == 1) {
					selectedShowTime = ShowTime.EARLY_SHOW;
					btnMainLowerSection.setEnabled(true);
					lblPricingMainLower.setEnabled(true);
					lblMainLowerSoldOut.setVisible(false);
					
					btnMainUpperSection.setEnabled(true);
					lblPricingMainUpper.setEnabled(true);
					lblMainUpperSoldOut.setVisible(false);
					
					btnMezzanineSection.setEnabled(true);
					lblPricingMezzanine.setEnabled(true);
					lblMezzanineSoldOut.setVisible(false);
				}
				// Runs when Late Show Time is selected
				else if (cbxShowTime.getSelectedIndex() == 2) {
					selectedShowTime = ShowTime.LATE_SHOW;
					btnMainLowerSection.setEnabled(true);
					lblPricingMainLower.setEnabled(true);
					lblMainLowerSoldOut.setVisible(false);
					
					btnMainUpperSection.setEnabled(true);
					lblPricingMainUpper.setEnabled(true);
					lblMainUpperSoldOut.setVisible(false);
					
					btnMezzanineSection.setEnabled(true);
					lblPricingMezzanine.setEnabled(true);
					lblMezzanineSoldOut.setVisible(false);
				}
				// Runs when neither of Show Time options are selected
				else {
					selectedShowTime = null;
					btnMainLowerSection.setEnabled(false);
					lblPricingMainLower.setEnabled(false);
					lblMainLowerSoldOut.setVisible(false);
					
					btnMainUpperSection.setEnabled(false);
					lblPricingMainUpper.setEnabled(false);
					lblMainUpperSoldOut.setVisible(false);
					
					btnMezzanineSection.setEnabled(false);
					lblPricingMezzanine.setEnabled(false);
					lblMezzanineSoldOut.setVisible(false);
				}
				
				// Running a method when all changes are made
				btnPurchase.setEnabled(true);
				cbxTicketNumber.setEnabled(true);
				updateSomePropertiesIfSelectionsValid();
			}
		});
		
		// Creating GridBagConstraints of show time combo box
		GridBagConstraints gbc_cbxShowTime = new GridBagConstraints();
		gbc_cbxShowTime.anchor = GridBagConstraints.WEST;
		gbc_cbxShowTime.insets = new Insets(5, 0, 5, 0);
		gbc_cbxShowTime.gridx = 0;
		gbc_cbxShowTime.gridy = 2;
		
		// Creating label of section selection, leading to left and adding spaces to Y axis for better appearance
		lblSelectSection = new JLabel("Select a Theater Section");
		lblSelectSection.setHorizontalAlignment(SwingConstants.LEFT);
		lblSelectSection.setFont(new Font("Tahoma", Font.BOLD, 15));
		
		// Creating GridBagConstraints of section selection label
		GridBagConstraints gbc_lblSelectSection = new GridBagConstraints();
		gbc_lblSelectSection.anchor = GridBagConstraints.WEST;
		gbc_lblSelectSection.insets = new Insets(10, 0, 10, 0);
		gbc_lblSelectSection.gridx = 0;
		gbc_lblSelectSection.gridy = 3;
		
		// Creating btnMainLowerSection and adding a function to update selectedSeatSection
		btnMainLowerSection = new JRadioButton("Main Lower");
		btnMainLowerSection.setEnabled(false);
		btnMainLowerSection.setFont(new Font("Tahoma", Font.PLAIN, 13));
		btnMainLowerSection.setHorizontalAlignment(SwingConstants.LEFT);
		btnMainLowerSection.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				selectedSeatSection = SeatSection.MAIN_LOWER;
				updateSomePropertiesIfSelectionsValid();
			}
		});
		
		// Creating GridBagConstraints of main lower section button
		GridBagConstraints gbc_btnMainLowerSection = new GridBagConstraints();
		gbc_btnMainLowerSection.anchor = GridBagConstraints.WEST;
		gbc_btnMainLowerSection.insets = new Insets(5, 0, 5, 0);
		gbc_btnMainLowerSection.gridx = 0;
		gbc_btnMainLowerSection.gridy = 4;
		
		// Creating label of sold out text for main lower section and styling it
		lblMainLowerSoldOut = new JLabel("SOLD OUT");
		lblMainLowerSoldOut.setFont(new Font("Tahoma", Font.BOLD, 11));
		lblMainLowerSoldOut.setHorizontalAlignment(SwingConstants.LEFT);
		lblMainLowerSoldOut.setForeground(Color.RED);
		lblMainLowerSoldOut.setVisible(false);
		
		// Creating GridBagConstraints of sold out text for main lower section
		GridBagConstraints gbc_lblMainLowerSoldOut = new GridBagConstraints();
		gbc_lblMainLowerSoldOut.insets = new Insets(0, 0, 5, 0);
		gbc_lblMainLowerSoldOut.anchor = GridBagConstraints.WEST;
		gbc_lblMainLowerSoldOut.gridx = 0;
		gbc_lblMainLowerSoldOut.gridy = 5;
		
		// Creating label of main lower section pricing
		lblPricingMainLower = new JLabel(String.format("Early Show - $%.2f - Late Show $%.2f", SaleUtils.earlyTimeLowerSeatPrice, SaleUtils.lateTimeLowerSeatPrice));
		lblPricingMainLower.setHorizontalAlignment(SwingConstants.LEFT);
		lblPricingMainLower.setFont(new Font("Tahoma", Font.BOLD, 15));
		
		// Creating GridBagConstraints of main lower section pricing label
		GridBagConstraints gbc_lblPricingMainLower = new GridBagConstraints();
		gbc_lblPricingMainLower.anchor = GridBagConstraints.WEST;
		gbc_lblPricingMainLower.insets = new Insets(10, 0, 10, 0);
		gbc_lblPricingMainLower.gridx = 0;
		gbc_lblPricingMainLower.gridy = 6;
		
		// Creating btnMainUpperSection and adding a function to update selectedSeatSection  
		btnMainUpperSection = new JRadioButton("Main Upper");
		btnMainUpperSection.setEnabled(false);
		btnMainUpperSection.setFont(new Font("Tahoma", Font.PLAIN, 13));
		btnMainUpperSection.setHorizontalAlignment(SwingConstants.LEFT);
		btnMainUpperSection.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				selectedSeatSection = SeatSection.MAIN_UPPER;
				updateSomePropertiesIfSelectionsValid();
			}
		});
		
		// Creating GridBagConstraints of main upper section button
		GridBagConstraints gbc_btnMainUpperSection = new GridBagConstraints();
		gbc_btnMainUpperSection.anchor = GridBagConstraints.WEST;
		gbc_btnMainUpperSection.insets = new Insets(5, 0, 5, 0);
		gbc_btnMainUpperSection.gridx = 0;
		gbc_btnMainUpperSection.gridy = 7;
		
		// Creating label of sold out text for main upper section and styling it
		lblMainUpperSoldOut = new JLabel("SOLD OUT");
		lblMainUpperSoldOut.setFont(new Font("Tahoma", Font.BOLD, 11));
		lblMainUpperSoldOut.setHorizontalAlignment(SwingConstants.LEFT);
		lblMainUpperSoldOut.setForeground(Color.RED);
		lblMainUpperSoldOut.setVisible(false);
		
		// Creating GridBagConstraints of sold out text for main upper section
		GridBagConstraints gbc_lblMainUpperSoldOut = new GridBagConstraints();
		gbc_lblMainUpperSoldOut.anchor = GridBagConstraints.WEST;
		gbc_lblMainUpperSoldOut.gridx = 0;
		gbc_lblMainUpperSoldOut.gridy = 8;
		
		// Creating label of main upper section pricing
		lblPricingMainUpper = new JLabel(String.format("Early Show - $%.2f - Late Show $%.2f", SaleUtils.earlyTimeUpperSeatPrice, SaleUtils.lateTimeUpperSeatPrice));
		lblPricingMainUpper.setHorizontalAlignment(SwingConstants.LEFT);
		lblPricingMainUpper.setFont(new Font("Tahoma", Font.BOLD, 15));
		
		// Creating GridBagConstraints of main upper section button
		GridBagConstraints gbc_lblPricingMainUpper = new GridBagConstraints();
		gbc_lblPricingMainUpper.anchor = GridBagConstraints.WEST;
		gbc_lblPricingMainUpper.insets = new Insets(10, 0, 10, 0);
		gbc_lblPricingMainUpper.gridx = 0;
		gbc_lblPricingMainUpper.gridy = 9;
		
		// Creating btnMezzanineSection and adding a function to update selectedSeatSection  
		btnMezzanineSection = new JRadioButton("Mezzanine");
		btnMezzanineSection.setEnabled(false);
		btnMezzanineSection.setFont(new Font("Tahoma", Font.PLAIN, 13));
		btnMezzanineSection.setHorizontalAlignment(SwingConstants.LEFT);
		btnMezzanineSection.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				selectedSeatSection = SeatSection.MEZZANINE;
				updateSomePropertiesIfSelectionsValid();
			}
		});
		
		// Creating GridBagConstraints of mezzanine section button
		GridBagConstraints gbc_btnMezzanineSection = new GridBagConstraints();
		gbc_btnMezzanineSection.anchor = GridBagConstraints.WEST;
		gbc_btnMezzanineSection.insets = new Insets(5, 0, 5, 0);
		gbc_btnMezzanineSection.gridx = 0;
		gbc_btnMezzanineSection.gridy = 10;
		
		// Creating label of sold out text for mezzanine section and styling it
		lblMezzanineSoldOut = new JLabel("SOLD OUT");
		lblMezzanineSoldOut.setFont(new Font("Tahoma", Font.BOLD, 11));
		lblMezzanineSoldOut.setHorizontalAlignment(SwingConstants.LEFT);
		lblMezzanineSoldOut.setForeground(Color.RED);
		lblMezzanineSoldOut.setVisible(false);
		
		// Creating GridBagConstraints of sold out text for mezzanine section
		GridBagConstraints gbc_lblMezzanineSoldOut = new GridBagConstraints();
		gbc_lblMezzanineSoldOut.anchor = GridBagConstraints.WEST;
		gbc_lblMezzanineSoldOut.gridx = 0;
		gbc_lblMezzanineSoldOut.gridy = 11;
		
        // Creating label of mezzanine section pricing
		lblPricingMezzanine = new JLabel(String.format("Early Show - $%.2f - Late Show $%.2f", SaleUtils.earlyTimeMezzanineSeatPrice, SaleUtils.lateTimeMezzanineSeatPrice));
		lblPricingMezzanine.setHorizontalAlignment(SwingConstants.LEFT);
		lblPricingMezzanine.setFont(new Font("Tahoma", Font.BOLD, 15));
		
		// Creating GridBagConstraints of mezzanine section pricing label
		GridBagConstraints gbc_lblPricingMezzanine = new GridBagConstraints();
		gbc_lblPricingMezzanine.anchor = GridBagConstraints.WEST;
		gbc_lblPricingMezzanine.insets = new Insets(10, 0, 10, 0);
		gbc_lblPricingMezzanine.gridx = 0;
		gbc_lblPricingMezzanine.gridy = 12;
		
		// Creating button group and adding all radio buttons to group
		// This is necessary for radio buttons to force only one of them to be selected at a time
		btnGroup = new ButtonGroup();
		btnGroup.add(btnMainLowerSection);
		btnGroup.add(btnMainUpperSection);
		btnGroup.add(btnMezzanineSection);
		
		// Creating ticketNumberPanel to be able to store ticketNumber elements in one row
		ticketNumberPanel = new JPanel();
		ticketNumberPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
		
		// Creating GridBagConstraints of ticket number panel
		GridBagConstraints gbc_ticketNumberPanel = new GridBagConstraints();
		gbc_ticketNumberPanel.anchor = GridBagConstraints.WEST;
		gbc_ticketNumberPanel.fill = GridBagConstraints.VERTICAL;
		gbc_ticketNumberPanel.insets = new Insets(10, 0, 0, 0);
		gbc_ticketNumberPanel.gridx = 0;
		gbc_ticketNumberPanel.gridy = 13;
		
		// Creating label of ticket number and adding extra spaces to extend its width
		lblTicketNumber = new JLabel("Number of Tickets                             ");
		lblTicketNumber.setHorizontalAlignment(SwingConstants.LEFT);
		lblTicketNumber.setFont(new Font("Tahoma", Font.BOLD, 15));
		
		// Creating combo box of ticket number and adding numbers of ticket to be sold at once
		cbxTicketNumber = new JComboBox<String>();
		cbxTicketNumber.setEnabled(false);
		cbxTicketNumber.setFont(new Font("Tahoma", Font.PLAIN, 13));
		cbxTicketNumber.setModel(new DefaultComboBoxModel<String>(calcTicketNumOpts()));
		
		// Adding ticket number elements to ticketNumberPanel
		ticketNumberPanel.add(lblTicketNumber);
		ticketNumberPanel.add(cbxTicketNumber);
		
		// Adding all combo boxes and labels to selectionPanel
		selectionPanel.add(lblShowTime, gbc_lblShowTime);
		selectionPanel.add(cbxShowTime, gbc_cbxShowTime);
		selectionPanel.add(lblSelectSection, gbc_lblSelectSection);
		selectionPanel.add(btnMainLowerSection, gbc_btnMainLowerSection);
		selectionPanel.add(lblMainLowerSoldOut, gbc_lblMainLowerSoldOut);
		selectionPanel.add(lblPricingMainLower, gbc_lblPricingMainLower);
		selectionPanel.add(btnMainUpperSection, gbc_btnMainUpperSection);
		selectionPanel.add(lblMainUpperSoldOut, gbc_lblMainUpperSoldOut);
		selectionPanel.add(lblPricingMainUpper, gbc_lblPricingMainUpper);
		selectionPanel.add(btnMezzanineSection, gbc_btnMezzanineSection);
		selectionPanel.add(lblMezzanineSoldOut, gbc_lblMezzanineSoldOut);
		selectionPanel.add(lblPricingMezzanine, gbc_lblPricingMezzanine);
		selectionPanel.add(ticketNumberPanel, gbc_ticketNumberPanel);
		
		// Adding image and buttonsPanel to interfacePanel
		interfacePanel.add(lblImage, gbc_lblImage);
		interfacePanel.add(selectionPanel, gbc_selectionPanel);
		
		// Creating btnPurchase at the bottom of the page
		btnPurchase = new JButton("Purchase Ticket(s)");
		btnPurchase.setEnabled(false);
		btnPurchase.setBounds(422, 532, 160, 34);
		btnPurchase.setFont(new Font("Tahoma", Font.PLAIN, 14));
		
		// Adding click function to btnPurchase for further use
		btnPurchase.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// Asking user to confirm the action
				float price = SaleUtils.calculatePrice(selectedShowTime, selectedSeatSection, Integer.parseInt((String) cbxTicketNumber.getSelectedItem()));
				boolean confirm = WindowUtils.showConfirmationDialog(
					String.format("This action will cost you $%.2f will you continue?", price),
					"Purchase Confirmation"
				);
				
				// Stops purchasing process if user chooses option 'NO'
				if (!confirm) return;
				
				if (selectedSeatSection == SeatSection.MAIN_LOWER && selectedShowTime == ShowTime.EARLY_SHOW) {
					mainLowerSeatCountEarlyShow -= Integer.parseInt((String) cbxTicketNumber.getSelectedItem());
				} else if (selectedSeatSection == SeatSection.MAIN_LOWER && selectedShowTime == ShowTime.LATE_SHOW) {
					mainLowerSeatCountLateShow -= Integer.parseInt((String) cbxTicketNumber.getSelectedItem());
				} else if (selectedSeatSection == SeatSection.MAIN_UPPER && selectedShowTime == ShowTime.EARLY_SHOW) {
					mainUpperSeatCountEarlyShow -= Integer.parseInt((String) cbxTicketNumber.getSelectedItem());
				} else if (selectedSeatSection == SeatSection.MAIN_UPPER && selectedShowTime == ShowTime.LATE_SHOW) {
					mainUpperSeatCountLateShow -= Integer.parseInt((String) cbxTicketNumber.getSelectedItem());
				} else if (selectedSeatSection == SeatSection.MEZZANINE && selectedShowTime == ShowTime.EARLY_SHOW) {
					mezzanineSeatCountEarlyShow -= Integer.parseInt((String) cbxTicketNumber.getSelectedItem());
				}  else if (selectedSeatSection == SeatSection.MEZZANINE && selectedShowTime == ShowTime.LATE_SHOW) {
					mezzanineSeatCountLateShow -= Integer.parseInt((String) cbxTicketNumber.getSelectedItem());
				}
				
				// Creating a text representing the time of purchase
				LocalDateTime timeNow = LocalDateTime.now();
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy, hh:mm a", Locale.US);
				String formattedTimeNow = timeNow.format(formatter);
				
				// Notifying the user with an information window that shows details about the purchase
				WindowUtils.showInformationDialog(
					String.format("Confirmation - %s \n\n", formattedTimeNow) +
					String.format("Thank you for purchasing %s tickets on the %s section for the %s. \n\n", cbxTicketNumber.getSelectedItem(), selectedSeatSection.getDisplayName(), selectedShowTime.getDisplayName()) + 
					String.format("The price is $%.2f. \n\n", price)  +
					"We hope you enjoy the show.\n\n" +
					"Cancellations must be made by calling (800) GalaxyTheater1.",
					"Ticket Purchase Confirmed - " + formattedTimeNow 
				);
				
				// Logging interactions
				System.out.println("Show Time: " + selectedShowTime.getDisplayName());
				System.out.println("Chosen Section: " + selectedSeatSection.getDisplayName());
				System.out.println("Number of Tickets: " + cbxTicketNumber.getSelectedItem());
				System.out.println("Price: $" + SaleUtils.calculatePrice(selectedShowTime, selectedSeatSection, Integer.parseInt((String) cbxTicketNumber.getSelectedItem())));
				
				updateStoredData();
				updateSomePropertiesIfSelectionsValid();
			}
		});
		
		// Creating btnStaff at the bottom of the page
		btnStaff = new JButton("Staff Window");
		btnStaff.setBounds(20, 20, 120, 23);
		btnStaff.setFont(new Font("Tahoma", Font.PLAIN, 14));
		
		// Adding click function to btnStaff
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
		
		// Adding panel, title label and purchase button to the frame
		mainFrame.getContentPane().add(lblTitle);
		mainFrame.getContentPane().add(interfacePanel);
		mainFrame.getContentPane().add(btnPurchase);
		mainFrame.getContentPane().add(btnStaff);

		// Making the frame visible
		mainFrame.setVisible(true);
	}
}
