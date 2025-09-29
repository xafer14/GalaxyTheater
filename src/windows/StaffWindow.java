package windows;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.EtchedBorder;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

import enums.SeatSection;
import enums.ShowTime;
import utils.SaleUtils;
import utils.WindowUtils;

public class StaffWindow extends JFrame {

	// Declaring the variables, and will use them later
	final String appTitle = "Galaxy Theater - Staff Screen";
	
	// Defining sold ticket count variables
	int mainLowerEarlyShowSoldCount = 0;
	int mainUpperEarlyShowSoldCount = 0;
	int mezzanineEarlyShowSoldCount = 0;
	
	int mainLowerLateShowSoldCount = 0;
	int mainUpperLateShowSoldCount = 0;
	int mezzanineLateShowSoldCount = 0;
	
	File ticketDataOfToday = new File("data/sales/" + LocalDate.now() + ".txt");

	// Defining main frame and panels to add items later
	JPanel dashboardPanel;
	JPanel contentPane;
    JPanel infoPanel;
	JPanel graphPanel;
	JPanel earlyInfoPanel;
	JPanel lateInfoPanel;
	JPanel graphEarlyPanel;
	JPanel graphLatePanel;
	JPanel controlPanel;
	JPanel summaryPanel;
    JPanel salesPanel;
	
	// Defining buttons
	JButton btnImport;
	JButton btnExport;
    JButton btnGoBack;
	
	// Defining labels
    JLabel lblTitle;
    JLabel lblSubtitle;
	JLabel lblSeatingOpen;
	JLabel lblEarlyShow;
	JLabel lblMezzanineEarlyTitle;
	JLabel lblMainLowerEarlyData;
	JLabel lblMainLowerEarlyTitle;
	JLabel lblMainUpperEarlyData;
	JLabel lblMainUpperEarlyTitle;
	JLabel lblMezzanineEarlyData;
	JLabel lblLateShow;
	JLabel lblMainUpperLateTitle;
	JLabel lblMainLowerLateData;
	JLabel lblMezzanineLateTitle;
	JLabel lblMainUpperLateData;
	JLabel lblMainLowerLateTitle;
	JLabel lblMezzanineLateData;
    JLabel lblEarlySalesTotalTitle;
    JLabel lblEarlySalesTotalValue;
    JLabel lblLateSalesTotalTitle;
    JLabel lblLateSalesTotalValue;
    JLabel lblSalesTotal;
	
	// Defining progress bars
    JProgressBar pgBarMainLowerEarly;
    JProgressBar pgBarMainUpperEarly;
    JProgressBar pgBarMezzanineEarly;
	JProgressBar pgBarMainLowerLate;
    JProgressBar pgBarMainUpperLate;
    JProgressBar pgBarMezzanineLate;
    
    // Defining a method to load stored ticket sale data from related file
    private void loadStoredTicketData(File file) {
		// Reading related file and extracting data as HashMap
		HashMap<ShowTime, HashMap<SeatSection, Integer>> storedTicketData = SaleUtils.getSaleDataFromFile(file);
		
		// Separating HashMap by ShowTime 
		HashMap<SeatSection, Integer> earlyData = storedTicketData.get(ShowTime.EARLY_SHOW);
		HashMap<SeatSection, Integer> lateData = storedTicketData.get(ShowTime.LATE_SHOW);
		
		// Reassigning seat count variables with stored data
		mainLowerEarlyShowSoldCount = SaleUtils.defaultMainLowerSeatCountEarlyShow - earlyData.get(SeatSection.MAIN_LOWER);
		mainUpperEarlyShowSoldCount = SaleUtils.defaultMainUpperSeatCountEarlyShow - earlyData.get(SeatSection.MAIN_UPPER);
		mezzanineEarlyShowSoldCount = SaleUtils.defaultMezzanineSeatCountEarlyShow - earlyData.get(SeatSection.MEZZANINE);
		
		mainLowerLateShowSoldCount = SaleUtils.defaultMainLowerSeatCountLateShow - lateData.get(SeatSection.MAIN_LOWER);
		mainUpperLateShowSoldCount = SaleUtils.defaultMainUpperSeatCountLateShow - lateData.get(SeatSection.MAIN_UPPER);
		mezzanineLateShowSoldCount = SaleUtils.defaultMezzanineSeatCountLateShow - lateData.get(SeatSection.MEZZANINE);
		
		// Changing subtitle based on file name
		lblSubtitle.setText("Staff Seating Update - File: " + file.getName().substring(0, file.getName().indexOf(".txt")));
		System.out.println("Ticket data loaded successfully!");
	}
    
	// Defining a method to write stored to targeted file
	private void updateFile(File file) {
		// Defining HashMaps to store all data
		HashMap<ShowTime, HashMap<SeatSection, Integer>> data = new HashMap<ShowTime, HashMap<SeatSection, Integer>>();
		
		HashMap<SeatSection, Integer> earlyShowData = new HashMap<SeatSection, Integer>();
		HashMap<SeatSection, Integer> lateShowData = new HashMap<SeatSection, Integer>();
		
		// Storing data in HashMaps
		earlyShowData.put(SeatSection.MAIN_LOWER, SaleUtils.defaultMainLowerSeatCountEarlyShow - mainLowerEarlyShowSoldCount);
		earlyShowData.put(SeatSection.MAIN_UPPER, SaleUtils.defaultMainUpperSeatCountEarlyShow - mainUpperEarlyShowSoldCount);
		earlyShowData.put(SeatSection.MEZZANINE, SaleUtils.defaultMezzanineSeatCountEarlyShow - mezzanineEarlyShowSoldCount);
		
		lateShowData.put(SeatSection.MAIN_LOWER, SaleUtils.defaultMainLowerSeatCountLateShow - mainLowerLateShowSoldCount);
		lateShowData.put(SeatSection.MAIN_UPPER, SaleUtils.defaultMainUpperSeatCountEarlyShow - mainUpperLateShowSoldCount);
		lateShowData.put(SeatSection.MEZZANINE, SaleUtils.defaultMezzanineSeatCountEarlyShow - mezzanineLateShowSoldCount);
		
		data.put(ShowTime.EARLY_SHOW, earlyShowData);
		data.put(ShowTime.LATE_SHOW, lateShowData);
		
		// Running this method to update target file with new data
		SaleUtils.updateTargetFile(file, data);
	}
    
    // Defining a method to calculate early show total revenue
    private float calculateEarlyShowTotal() {
    	float result = 0f;
    	result += SaleUtils.calculatePrice(ShowTime.EARLY_SHOW, SeatSection.MAIN_LOWER, mainLowerEarlyShowSoldCount);
    	result += SaleUtils.calculatePrice(ShowTime.EARLY_SHOW, SeatSection.MAIN_UPPER, mainUpperEarlyShowSoldCount);
    	result += SaleUtils.calculatePrice(ShowTime.EARLY_SHOW, SeatSection.MEZZANINE, mezzanineEarlyShowSoldCount);
    	return result;
    }
    
    // Defining a method to calculate late show total revenue
    private float calculateLateShowTotal() {
    	float result = 0f;
    	result += SaleUtils.calculatePrice(ShowTime.LATE_SHOW, SeatSection.MAIN_LOWER, mainLowerLateShowSoldCount);
    	result += SaleUtils.calculatePrice(ShowTime.LATE_SHOW, SeatSection.MAIN_UPPER, mainUpperLateShowSoldCount);
    	result += SaleUtils.calculatePrice(ShowTime.LATE_SHOW, SeatSection.MEZZANINE, mezzanineLateShowSoldCount);
    	return result;
    }
    
    // Defining a method to update all UI elements based on stored data
    private void updateUI() {
    	// Updating info panel
    	lblMainLowerEarlyData.setText(String.format("(%s) / %s", SaleUtils.defaultMainLowerSeatCountEarlyShow, mainLowerEarlyShowSoldCount));
    	lblMainUpperEarlyData.setText(String.format("(%s) / %s", SaleUtils.defaultMainUpperSeatCountEarlyShow, mainUpperEarlyShowSoldCount));
    	lblMezzanineEarlyData.setText(String.format("(%s) / %s", SaleUtils.defaultMezzanineSeatCountEarlyShow, mezzanineEarlyShowSoldCount));
    	
    	lblMainLowerLateData.setText(String.format("(%s) / %s", SaleUtils.defaultMainLowerSeatCountLateShow, mainLowerLateShowSoldCount));
    	lblMainUpperLateData.setText(String.format("(%s) / %s", SaleUtils.defaultMainUpperSeatCountLateShow, mainUpperLateShowSoldCount));
    	lblMezzanineLateData.setText(String.format("(%s) / %s", SaleUtils.defaultMezzanineSeatCountLateShow, mezzanineLateShowSoldCount));
    	
    	// Updating graphs
    	pgBarMainLowerEarly.setValue(mainLowerEarlyShowSoldCount);
    	pgBarMainUpperEarly.setValue(mainUpperEarlyShowSoldCount);
    	pgBarMezzanineEarly.setValue(mezzanineEarlyShowSoldCount);
    	
    	pgBarMainLowerLate.setValue(mainLowerLateShowSoldCount);
    	pgBarMainUpperLate.setValue(mainUpperLateShowSoldCount);
    	pgBarMezzanineLate.setValue(mezzanineLateShowSoldCount);
    	
    	// Updating summary
    	float earlyShowTotal = calculateEarlyShowTotal();
    	float lateShowTotal = calculateLateShowTotal();
    	float total = earlyShowTotal + lateShowTotal;
    	
    	lblEarlySalesTotalValue.setText(String.format("$%.2f", earlyShowTotal));
    	lblLateSalesTotalValue.setText(String.format("$%.2f", lateShowTotal));
    	
    	lblSalesTotal.setText(String.format("Combined: $%.2f", total));
	}

	// Constructor
	public StaffWindow() {
		// Creating the frame, setting up the frame sizes and title
		setResizable(false);
		setTitle(appTitle);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setBounds(100, 100, 654, 532);
		
		// Creating contentPane variable and setting the layout
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(null);
		
		// Creating a title label, setting it's font and alignment  
		lblTitle = new JLabel("Ticket Sales Status");
		lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
		lblTitle.setFont(new Font("Tahoma", Font.BOLD, 24));
		lblTitle.setBounds(195, 19, 248, 75);
		
		// Creating a subtitle label, setting it's font
		lblSubtitle = new JLabel("Staff Seating Update");
		lblSubtitle.setFont(new Font("Tahoma", Font.BOLD, 13));
		lblSubtitle.setBounds(20, 80, 440, 14);

		// Creating dashboardPanel to hold info and graphs
		dashboardPanel = new JPanel();
		dashboardPanel.setBounds(20, 105, 440, 242);
		dashboardPanel.setLayout(new GridLayout(0, 2, 20, 0));
		
		// Creating interfacePanel and setting up it's GridBagLayout
		infoPanel = new JPanel();
		GridBagLayout gbl_infoPanel = new GridBagLayout();
		gbl_infoPanel.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0};
		gbl_infoPanel.columnWidths = new int[] {200};
		gbl_infoPanel.rowHeights = new int[] {30, 30, 76, 30, 76};
		infoPanel.setLayout(gbl_infoPanel);
		
		// Creating lblEarlyShow setting up font and it's GridBagConstraints 
		lblEarlyShow = new JLabel("Early Show");
		lblEarlyShow.setFont(new Font("Tahoma", Font.BOLD, 13));
		GridBagConstraints gbc_lblEarlyShow = new GridBagConstraints();
		gbc_lblEarlyShow.insets = new Insets(0, 0, 5, 5);
		gbc_lblEarlyShow.anchor = GridBagConstraints.SOUTHWEST;
		gbc_lblEarlyShow.gridx = 0;
		gbc_lblEarlyShow.gridy = 0;
		
		// Creating lblSeatingOpen setting up font and it's GridBagConstraints
		lblSeatingOpen = new JLabel("Seating Open");
		lblSeatingOpen.setFont(new Font("Tahoma", Font.BOLD, 13));
		lblSeatingOpen.setHorizontalAlignment(SwingConstants.RIGHT);
		GridBagConstraints gbc_lblSeatingOpen = new GridBagConstraints();
		gbc_lblSeatingOpen.insets = new Insets(0, 0, 5, 5);
		gbc_lblSeatingOpen.anchor = GridBagConstraints.SOUTHEAST;
		gbc_lblSeatingOpen.gridx = 0;
		gbc_lblSeatingOpen.gridy = 1;
		
		// Creating earlyInfoPanel and setting up it's GridBagConstraints
		earlyInfoPanel = new JPanel();
		earlyInfoPanel.setLayout(new GridLayout(0, 2, 0, 0));
		GridBagConstraints gbc_earlyInfoPanel = new GridBagConstraints();
		gbc_earlyInfoPanel.insets = new Insets(0, 0, 5, 5);
		gbc_earlyInfoPanel.fill = GridBagConstraints.BOTH;
		gbc_earlyInfoPanel.gridx = 0;
		gbc_earlyInfoPanel.gridy = 2;
		
		// Creating lblMainLowerEarlyTitle setting up font
		lblMainLowerEarlyTitle = new JLabel("Main Lower");
		lblMainLowerEarlyTitle.setFont(new Font("Tahoma", Font.PLAIN, 13));
		
		// Creating lblMainLowerEarlyData setting up font
		lblMainLowerEarlyData = new JLabel(String.format("(%s) / %s", SaleUtils.defaultMainLowerSeatCountEarlyShow, mainLowerEarlyShowSoldCount));
		lblMainLowerEarlyData.setFont(new Font("Tahoma", Font.PLAIN, 13));
		lblMainLowerEarlyData.setHorizontalAlignment(SwingConstants.RIGHT);
		
		// Creating lblMainUpperEarlyTitle setting up font
		lblMainUpperEarlyTitle = new JLabel("Main Upper");
		lblMainUpperEarlyTitle.setFont(new Font("Tahoma", Font.PLAIN, 13));
		
		
		// Creating lblMainUpperEarlyData setting up font
		lblMainUpperEarlyData = new JLabel(String.format("(%s) / %s", SaleUtils.defaultMainUpperSeatCountEarlyShow, mainUpperEarlyShowSoldCount));
		lblMainUpperEarlyData.setFont(new Font("Tahoma", Font.PLAIN, 13));
		lblMainUpperEarlyData.setHorizontalAlignment(SwingConstants.RIGHT);
		
		// Creating lblMezzanineEarlyTitle setting up font
		lblMezzanineEarlyTitle = new JLabel("Mezzanine");
		lblMezzanineEarlyTitle.setFont(new Font("Tahoma", Font.PLAIN, 13));
		
		// Creating lblMezzanineEarlyData setting up font
		lblMezzanineEarlyData = new JLabel(String.format("(%s) / %s", SaleUtils.defaultMezzanineSeatCountEarlyShow, mezzanineEarlyShowSoldCount));
		lblMezzanineEarlyData.setFont(new Font("Tahoma", Font.PLAIN, 13));
		lblMezzanineEarlyData.setHorizontalAlignment(SwingConstants.RIGHT);
		
		// Adding labels to earlyInfoPanel
		earlyInfoPanel.add(lblMainLowerEarlyTitle);
		earlyInfoPanel.add(lblMainLowerEarlyData);
		earlyInfoPanel.add(lblMainUpperEarlyTitle);
		earlyInfoPanel.add(lblMainUpperEarlyData);
		earlyInfoPanel.add(lblMezzanineEarlyTitle);
		earlyInfoPanel.add(lblMezzanineEarlyData);
		
		// Creating lblLateShow setting up font and it's GridBagConstraints
		lblLateShow = new JLabel("Late Show");
		lblLateShow.setFont(new Font("Tahoma", Font.BOLD, 13));
		GridBagConstraints gbc_lblLateShow = new GridBagConstraints();
		gbc_lblLateShow.insets = new Insets(0, 0, 5, 5);
		gbc_lblLateShow.anchor = GridBagConstraints.SOUTHWEST;
		gbc_lblLateShow.gridx = 0;
		gbc_lblLateShow.gridy = 3;
		
		// Creating lateInfoPanel and setting up it's GridBagConstraints
		lateInfoPanel = new JPanel();
		lateInfoPanel.setLayout(new GridLayout(0, 2, 0, 0));
		GridBagConstraints gbc_lateInfoPanel = new GridBagConstraints();
		gbc_lateInfoPanel.insets = new Insets(0, 0, 0, 5);
		gbc_lateInfoPanel.fill = GridBagConstraints.BOTH;
		gbc_lateInfoPanel.gridx = 0;
		gbc_lateInfoPanel.gridy = 4;
		
		// Creating lblMainLowerLateTitle setting up font
		lblMainLowerLateTitle = new JLabel("Main Lower");
		lblMainLowerLateTitle.setFont(new Font("Tahoma", Font.PLAIN, 13));
		
		// Creating lblMainLowerLateData setting up font
		lblMainLowerLateData = new JLabel(String.format("(%s) / %s", SaleUtils.defaultMainLowerSeatCountLateShow, mainLowerLateShowSoldCount));
		lblMainLowerLateData.setHorizontalAlignment(SwingConstants.RIGHT);
		lblMainLowerLateData.setFont(new Font("Tahoma", Font.PLAIN, 13));
		
		// Creating lblMainUpperLateTitle setting up font
		lblMainUpperLateTitle = new JLabel("Main Upper");
		lblMainUpperLateTitle.setFont(new Font("Tahoma", Font.PLAIN, 13));
		
		// Creating lblMainUpperLateData setting up font
		lblMainUpperLateData = new JLabel(String.format("(%s) / %s", SaleUtils.defaultMainUpperSeatCountLateShow, mainUpperLateShowSoldCount));
		lblMainUpperLateData.setHorizontalAlignment(SwingConstants.RIGHT);
		lblMainUpperLateData.setFont(new Font("Tahoma", Font.PLAIN, 13));
		
		// Creating lblMezzanineLateTitle setting up font
		lblMezzanineLateTitle = new JLabel("Mezzanine");
		lblMezzanineLateTitle.setFont(new Font("Tahoma", Font.PLAIN, 13));
		
		// Creating lblMezzanineLateData setting up font
		lblMezzanineLateData = new JLabel(String.format("(%s) / %s", SaleUtils.defaultMezzanineSeatCountLateShow, mezzanineLateShowSoldCount));
		lblMezzanineLateData.setHorizontalAlignment(SwingConstants.RIGHT);
		lblMezzanineLateData.setFont(new Font("Tahoma", Font.PLAIN, 13));
		
		// Adding labels to lateInfoPanel
		lateInfoPanel.add(lblMainLowerLateTitle);
		lateInfoPanel.add(lblMainLowerLateData);
		lateInfoPanel.add(lblMainUpperLateTitle);
		lateInfoPanel.add(lblMainUpperLateData);
		lateInfoPanel.add(lblMezzanineLateTitle);
		lateInfoPanel.add(lblMezzanineLateData);
		
		// Adding panels and labels to infoPanel
		infoPanel.add(lblEarlyShow, gbc_lblEarlyShow);
		infoPanel.add(lblSeatingOpen, gbc_lblSeatingOpen);
		infoPanel.add(earlyInfoPanel, gbc_earlyInfoPanel);
		infoPanel.add(lblLateShow, gbc_lblLateShow);
		infoPanel.add(lateInfoPanel, gbc_lateInfoPanel);
		
		// Creating graphPanel, setting up background color and it's GridBagLayout
		graphPanel = new JPanel();
		graphPanel.setBackground(Color.LIGHT_GRAY);
		GridBagLayout gbl_graphPanel = new GridBagLayout();
		gbl_graphPanel.columnWidths = new int[] {200};
		gbl_graphPanel.rowHeights = new int[] {24, 24, 76, 24, 76};
		gbl_graphPanel.columnWeights = new double[]{1.0};
		gbl_graphPanel.rowWeights = new double[]{0.0, 0.0, 0.0, 0.0, 0.0};
		graphPanel.setLayout(gbl_graphPanel);
		
		// Creating graphEarlyPanel, setting up background color and it's GridBagConstraints
		graphEarlyPanel = new JPanel();
		graphEarlyPanel.setBackground(Color.LIGHT_GRAY);
		graphEarlyPanel.setLayout(new GridLayout(0, 1, 0, 4));
		GridBagConstraints gbc_graphEarlyPanel = new GridBagConstraints();
		gbc_graphEarlyPanel.insets = new Insets(5, 10, 5, 10);
		gbc_graphEarlyPanel.fill = GridBagConstraints.BOTH;
		gbc_graphEarlyPanel.anchor = GridBagConstraints.WEST;
		gbc_graphEarlyPanel.gridx = 0;
		gbc_graphEarlyPanel.gridy = 2;
		
		// Creating pgBarMainLowerEarly, changing default colors and max value 
		pgBarMainLowerEarly = new JProgressBar();
		pgBarMainLowerEarly.setMaximum(SaleUtils.defaultMainLowerSeatCountEarlyShow);
		pgBarMainLowerEarly.setStringPainted(true);
		pgBarMainLowerEarly.setForeground(Color.BLUE);
		pgBarMainLowerEarly.setBackground(Color.LIGHT_GRAY);
		graphEarlyPanel.add(pgBarMainLowerEarly);
		
		// Creating pgBarMainUpperEarly, changing default colors and max value 
		pgBarMainUpperEarly = new JProgressBar();
		pgBarMainUpperEarly.setMaximum(SaleUtils.defaultMainUpperSeatCountEarlyShow);
		pgBarMainUpperEarly.setStringPainted(true);
		pgBarMainUpperEarly.setForeground(Color.CYAN);
		pgBarMainUpperEarly.setBackground(Color.LIGHT_GRAY);
		graphEarlyPanel.add(pgBarMainUpperEarly);
		
		// Creating pgBarMezzanineEarly, changing default colors and max value 
		pgBarMezzanineEarly = new JProgressBar();
		pgBarMezzanineEarly.setMaximum(SaleUtils.defaultMezzanineSeatCountEarlyShow);
		pgBarMezzanineEarly.setStringPainted(true);
		pgBarMezzanineEarly.setForeground(Color.MAGENTA);
		pgBarMezzanineEarly.setBackground(Color.LIGHT_GRAY);
		
		// Adding progress bars to graphEarlyPanel
		graphEarlyPanel.add(pgBarMezzanineEarly);
		
		// Creating graphLatePanel, setting up background color and it's GridBagConstraints
		graphLatePanel = new JPanel();
		graphLatePanel.setBackground(Color.LIGHT_GRAY);
		graphLatePanel.setLayout(new GridLayout(3, 1, 0, 4));
		GridBagConstraints gbc_graphLatePanel = new GridBagConstraints();
		gbc_graphLatePanel.insets = new Insets(5, 10, 5, 10);
		gbc_graphLatePanel.anchor = GridBagConstraints.WEST;
		gbc_graphLatePanel.fill = GridBagConstraints.BOTH;
		gbc_graphLatePanel.gridx = 0;
		gbc_graphLatePanel.gridy = 4;
		
		// Creating pgBarMainLowerLate, changing default colors and max value
		pgBarMainLowerLate = new JProgressBar();
		pgBarMainLowerLate.setMaximum(SaleUtils.defaultMainLowerSeatCountLateShow);
		pgBarMainLowerLate.setStringPainted(true);
		pgBarMainLowerLate.setForeground(Color.BLUE);
		pgBarMainLowerLate.setBackground(Color.LIGHT_GRAY);
		
		// Creating pgBarMainUpperLate, changing default colors and max value
		pgBarMainUpperLate = new JProgressBar();
		pgBarMainUpperLate.setMaximum(SaleUtils.defaultMainUpperSeatCountLateShow);
		pgBarMainUpperLate.setForeground(Color.CYAN);
		pgBarMainUpperLate.setStringPainted(true);
		pgBarMainUpperLate.setBackground(Color.LIGHT_GRAY);
		
		// Creating pgBarMezzanineLate, changing default colors and max value
		pgBarMezzanineLate = new JProgressBar();
		pgBarMezzanineLate.setMaximum(SaleUtils.defaultMezzanineSeatCountLateShow);
		pgBarMezzanineLate.setForeground(Color.MAGENTA);
		pgBarMezzanineLate.setStringPainted(true);
		pgBarMezzanineLate.setBackground(Color.LIGHT_GRAY);
		
		// Adding progress bars to graphLatePanel
		graphLatePanel.add(pgBarMainLowerLate);
		graphLatePanel.add(pgBarMainUpperLate);
		graphLatePanel.add(pgBarMezzanineLate);
		
		// Adding graph panels to graphPanel with GridBagConstraints
		graphPanel.add(graphEarlyPanel, gbc_graphEarlyPanel);
		graphPanel.add(graphLatePanel, gbc_graphLatePanel);
		
		// Adding infoPanel and graphPanel to dashboardPanel
		dashboardPanel.add(infoPanel);
		dashboardPanel.add(graphPanel);
		
		// Creating controlPanel, setting bounds, borders and layout
		controlPanel = new JPanel();
		controlPanel.setBorder(new TitledBorder(new EtchedBorder(EtchedBorder.LOWERED, new Color(255, 255, 255), new Color(160, 160, 160)), "Controls", TitledBorder.LEADING, TitledBorder.TOP, null, new Color(0, 0, 0)));
		controlPanel.setBounds(470, 105, 157, 87);
		controlPanel.setLayout(new GridLayout(0, 1, 0, 4));
		
		// Creating btnImport and adding a function to import data from a .txt file
		btnImport = new JButton("Import");
		btnImport.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// Defining a JFileChooser object and setting it's filter to accept only text files
				JFileChooser fileChooser = new JFileChooser();
				FileNameExtensionFilter filter = new FileNameExtensionFilter("TEXT FILES", "txt", "text");
				fileChooser.setFileFilter(filter);
				fileChooser.setCurrentDirectory(new File("."));
				
				// Showing dialog and getting response when file is selected
				int response = fileChooser.showOpenDialog(null);
				if (response == JFileChooser.APPROVE_OPTION) {
					// Getting selected file
					File file = new File(fileChooser.getSelectedFile().getAbsolutePath());
					
					// Loading data from selected file and updating UI
					loadStoredTicketData(file);
					updateUI();
					System.out.println("Selected file ("+ file.getName() +") successfully imported!");
					WindowUtils.showInformationDialog("File imported successfully.", "Import Status");
				}
			}
		});
		
		// Creating btnExport and adding a function to export data to a .txt file
		btnExport = new JButton("Export");
		btnExport.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					// Defining a JFileChooser object and setting it's current directory
					JFileChooser fileChooser = new JFileChooser();
					fileChooser.setCurrentDirectory(new File("."));
					
					// Showing a dialog and receiving a response after the path is determined
					int response = fileChooser.showSaveDialog(null);
					if (response == JFileChooser.APPROVE_OPTION) {
						// Getting selected file path
						File file = new File(fileChooser.getSelectedFile().getAbsolutePath());
						
						// If file doesn't end with .txt add
						if (file.getName().indexOf(".txt") < 0) {
							file = new File(file.getAbsolutePath() + ".txt");
						}
						
						// Stopping the process if file already exists
						if (file.exists()) {
							System.out.println("File already exists!");
							WindowUtils.showErrorDialog("This file already exists in given path!", "Wrong Action");
							return;
						}
						
						// Creating the file
						if (file.createNewFile()) {
							System.out.println("File created successfully!");
						}
						
						// Updating file content with new data
						updateFile(file);
						System.out.println("File exported successfully.");
						WindowUtils.showInformationDialog("File exported successfully.", "Export Status");
					}
				}
				catch (Exception ex) {
					String errorMessage = "An error occured while trying to export data!";
					System.out.println(errorMessage);
					ex.printStackTrace();
					WindowUtils.showErrorDialog(errorMessage, "Error");
					return;
				}
			}
		});
		
		// Adding buttons to controlPanel
		controlPanel.add(btnImport);
		controlPanel.add(btnExport);
		
		// Creating controlPanel, setting bounds, borders and layout
		summaryPanel = new JPanel();
		summaryPanel.setBorder(new TitledBorder(new EtchedBorder(EtchedBorder.LOWERED, new Color(255, 255, 255), new Color(160, 160, 160)), "Summary", TitledBorder.LEADING, TitledBorder.ABOVE_TOP, null, new Color(0, 0, 0)));
		summaryPanel.setBounds(213, 369, 211, 101);
		GridBagLayout gbl_summaryPanel = new GridBagLayout();
		gbl_summaryPanel.columnWidths = new int[] {170};
		gbl_summaryPanel.rowHeights = new int[] {48, 20};
		gbl_summaryPanel.columnWeights = new double[]{0.0};
		gbl_summaryPanel.rowWeights = new double[]{0.0, 0.0};
		summaryPanel.setLayout(gbl_summaryPanel);
		
		// Creating salesPanel, setting bounds, borders and layout
        salesPanel = new JPanel();
        salesPanel.setLayout(new GridLayout(2, 2, 20, 8));
		GridBagConstraints gbc_salesPanel = new GridBagConstraints();
		gbc_salesPanel.anchor = GridBagConstraints.NORTHWEST;
		gbc_salesPanel.insets = new Insets(5, 10, 10, 10);
		gbc_salesPanel.gridx = 0;
		gbc_salesPanel.gridy = 0;
		
		// Creating lblEarlySalesTotalTitle and setting up font
		lblEarlySalesTotalTitle = new JLabel("Early Sales:");
		lblEarlySalesTotalTitle.setFont(new Font("Tahoma", Font.BOLD, 13));
		
		// Creating lblEarlySalesTotalValue and setting up font, alignment
		lblEarlySalesTotalValue = new JLabel("$0,000.00");
		lblEarlySalesTotalValue.setHorizontalAlignment(SwingConstants.RIGHT);
		lblEarlySalesTotalValue.setFont(new Font("Tahoma", Font.BOLD, 13));
		
		// Creating lblLateSalesTotalTitle and setting up font
		lblLateSalesTotalTitle = new JLabel("Late Sales:");
		lblLateSalesTotalTitle.setFont(new Font("Tahoma", Font.BOLD, 13));
		
		// Creating lblLateSalesTotalValue and setting up font, alignment
		lblLateSalesTotalValue = new JLabel("$0,000.00");
		lblLateSalesTotalValue.setHorizontalAlignment(SwingConstants.RIGHT);
		lblLateSalesTotalValue.setFont(new Font("Tahoma", Font.BOLD, 13));
		
		// Adding labels to salesPanel
		salesPanel.add(lblEarlySalesTotalTitle);
		salesPanel.add(lblEarlySalesTotalValue);
		salesPanel.add(lblLateSalesTotalTitle);
		salesPanel.add(lblLateSalesTotalValue);
		
		// Creating lblSalesTotal and setting up font, alignment and it's GridBagConstraints
		lblSalesTotal = new JLabel("Combined: $0,000.00");
		lblSalesTotal.setFont(new Font("Tahoma", Font.BOLD, 13));
		lblSalesTotal.setVerticalAlignment(SwingConstants.BOTTOM);
		GridBagConstraints gbc_lblSalesTotal = new GridBagConstraints();
		gbc_lblSalesTotal.insets = new Insets(10, 10, 5, 10);
		gbc_lblSalesTotal.anchor = GridBagConstraints.NORTHWEST;
		gbc_lblSalesTotal.gridx = 0;
		gbc_lblSalesTotal.gridy = 1;
		
		// Adding salesPanel and lblSalesTotal to summaryPanel
		summaryPanel.add(salesPanel, gbc_salesPanel); 
		summaryPanel.add(lblSalesTotal, gbc_lblSalesTotal);
		
		// Creating go back button
		btnGoBack = new JButton("Go Back");
		// Setting bounds and fonts of the buttons
		btnGoBack.setFont(new Font("Tahoma", Font.PLAIN, 14));
		btnGoBack.setBounds(20, 11, 112, 25);
		btnGoBack.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// This method will close the window
				dispose();
			}
		});
		
		// Adding title labels, panels and go back button to contentPane
		contentPane.add(lblTitle);
		contentPane.add(lblSubtitle);
		contentPane.add(dashboardPanel);
		contentPane.add(controlPanel);
		contentPane.add(summaryPanel);
		contentPane.add(btnGoBack);
		
		// Running these to load stored ticket data from today and update UI based on loaded data
		try {
			// Checking if relating file exists and create if not
			if (!ticketDataOfToday.exists()) {
				if (ticketDataOfToday.createNewFile()) {
					System.out.println("Ticket data of today created successfully!");
				}
			}
			loadStoredTicketData(ticketDataOfToday);
			updateUI();
		} catch (IOException e) {
			String errorMessage = "An error occured while trying to display data of today!";
			System.out.println(errorMessage);
			e.printStackTrace();
			WindowUtils.showErrorDialog(errorMessage, "Error");
			return;
		}
		
		// Setting contentPane of frame and making it visible
		setContentPane(contentPane);
		setVisible(true);
	}
}
