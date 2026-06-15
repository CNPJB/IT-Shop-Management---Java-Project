package JavaMiniProject;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.JTabbedPane;
import javax.swing.border.BevelBorder;
import javax.swing.ListSelectionModel;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.sql.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.awt.event.ActionEvent;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.Color;
import javax.swing.JTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import javax.swing.JRadioButton;
import javax.swing.JFormattedTextField;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JCheckBox;
import javax.swing.JTextPane;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;

import java.awt.ScrollPane;
import java.awt.Panel;
import java.awt.BorderLayout;
import java.awt.Scrollbar;
import java.awt.Font;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.JTextArea;
import java.awt.SystemColor;

public class JavaMiniProject {

	private JFrame frame;
	private JTable table;
	String url  = "jdbc:mysql://localhost:3306/ihavecpu";
	String user ="root";
	String password ="1234";
	private JTextField txtID;
	private JTextField txtPDN;
	private JTextField txtPRICE;
	private JTextField txtPRICE1;
	private JTextField txtPDN1;
	private JTextField txtID1;
	private JTextField txtSubtotal;
	private JTextField txtVat;
	private JTextField txtTotal;
	private JTextField txtDiscount;
	private JSpinner spn;
	private JTextField txtCash;
	private JTextField txtBalance;
	private JLabel lbLocalDate;
	boolean paymentMade = false;
	private JTable table_1;
	private JTable table_2;
	private JTable table_3;
	private JCheckBox ckbMember;
	
	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					JavaMiniProject window = new JavaMiniProject();
					window.frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the application.
	 */
	public JavaMiniProject() {
		initialize();
		ConDB();
		ConDB1();
		ConDB2();
		cureDateTime();
	}
	
	private void saveDataToDatabase() {
	    try {
	        // Retrieve data from table_2
	        DefaultTableModel model = (DefaultTableModel) table_2.getModel();
	        int rowCount = model.getRowCount();

	        // Connect to the database
	        Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/ihavecpu", "root", "1234");

	        // Prepare SQL INSERT statement
	        String insertQuery = "INSERT INTO report1 (BILL_ID, DATE, PRD_ID, PRD_NAME, QUANTITY, PRICE) VALUES (?, NOW(), ?, ?, 1, ?)";
	        PreparedStatement pstmt = conn.prepareStatement(insertQuery);

	        // Retrieve data from table_2 and insert into the database
	        for (int i = 0; i < rowCount; i++) {
	            int billId = (int) spn.getValue()-1; // Assuming bill ID is stored in the spinner spn
	            int prdId = Integer.parseInt(model.getValueAt(i, 1).toString());
	            String prdName = model.getValueAt(i, 2).toString();
	            double price = Double.parseDouble(model.getValueAt(i, 3).toString());

	            // Set parameters for the PreparedStatement
	            pstmt.setInt(1, billId);
	            pstmt.setInt(2, prdId);
	            pstmt.setString(3, prdName);
	            pstmt.setDouble(4, price);

	            // Execute the INSERT statement
	            pstmt.executeUpdate();
	        }

	        // Close the PreparedStatement and connection
	        pstmt.close();
	        conn.close();

	        // Display success message
	        JOptionPane.showMessageDialog(null, "Data Saved Successfully.");
	        cleardata();

	    } catch (SQLException ex) {
	        ex.printStackTrace();
	        // Handle SQLException
	    } catch (NumberFormatException ex) {
	        ex.printStackTrace();
	        // Handle NumberFormatException
	    }
	}
	
	private boolean checkBillIdExists(int billId) {
	    // SQL query to check if the bill ID exists in the database
	    String query = "SELECT COUNT(*) FROM report1 WHERE BILL_ID = ?";
	    
	    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/ihavecpu", "root", "1234");
	         PreparedStatement pstmt = conn.prepareStatement(query)) {
	        // Set the bill ID parameter
	        pstmt.setInt(1, billId);
	        
	        // Execute the query
	        try (ResultSet rs = pstmt.executeQuery()) {
	            if (rs.next()) {
	                int count = rs.getInt(1);
	                // If count is greater than 0, it means the bill ID exists in the database
	                return count > 0;
	            }
	        }
	    } catch (SQLException ex) {
	        ex.printStackTrace();
	        // Handle SQLException
	    }
	    
	    // If there's any error or the bill ID doesn't exist, return false
	    return false;
	}
	
	public int getLatestBillId() {
        // Connect to your database
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/ihavecpu", "root", "1234");
            Statement stmt = conn.createStatement();
            
            // Execute query to get the latest bill ID from your table
            ResultSet rs = stmt.executeQuery("SELECT MAX(BILL_ID) AS LatestBillId FROM report1");
            
            // Get the latest bill ID from the result set
            if (rs.next()) {
                int latestBillId = rs.getInt("LatestBillId");
                return latestBillId;
            }
            
            // Close the connection and statement
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        
        // Return a default value if an error occurs or if no bill ID is found
        return 0;
    }
	
	public void cleardata() {
    	DefaultTableModel model = (DefaultTableModel) table_2.getModel();
    	txtPDN1.setText(null);
    	txtID1.setText(null);
    	txtPRICE1.setText(null);
    	txtSubtotal.setText(null);
    	txtVat.setText(null);
    	txtTotal.setText(null);
    	txtDiscount.setText(null);
    	txtCash.setText(null);
    	txtBalance.setText(null);
    	model.setRowCount(0);
    	ckbMember.setSelected(false);
	}
	public void ConDB(){    
	    Connection conn = null;
	    try {
	        // create a connection to the database
	        conn = (Connection) DriverManager.getConnection(url, user, password);
	        // more processing here
	        System.out.println("connect..page1");
	           //view data
	           java.sql.Statement stmt = conn.createStatement();
	           String sql = "SELECT * FROM ihavecpu";
	           ResultSet res= stmt.executeQuery(sql);
	           DefaultTableModel model ;
	             
	            model = (DefaultTableModel) table.getModel();
	           
	            model.setRowCount(0);
	             ResultSetMetaData meta = res.getMetaData();
	             int numberOfColumns = meta.getColumnCount();
	            
	             while(res.next()){
	             Object [] colData = new Object[numberOfColumns];
	                 for (int i = 0; i < colData.length; ++i)
	                 {
	                	 colData[i] = res.getObject(i+1);
	                 }
	                 model.addRow(colData);     
	             } 
	    } catch(SQLException e) {
	       System.out.println(e.getMessage());
	    } 
	      }
	
	public void ConDB1(){    
	    Connection conn = null;
	    try {
	        // create a connection to the database
	        conn = (Connection) DriverManager.getConnection(url, user, password);
	        // more processing here
	        System.out.println("connect..page2");
	           //view data
	           java.sql.Statement stmt = conn.createStatement();
	           String sql = "SELECT * FROM ihavecpu";
	           ResultSet res= stmt.executeQuery(sql);
	           DefaultTableModel model ;
	             
	            model = (DefaultTableModel) table_1.getModel();
	           
	            model.setRowCount(0);
	             ResultSetMetaData meta = res.getMetaData();
	             int numberOfColumns = meta.getColumnCount();
	            
	             while(res.next()){
	             Object [] colData = new Object[numberOfColumns];
	                 for (int i = 0; i < colData.length; ++i)
	                 {
	                	 colData[i] = res.getObject(i+1);
	                 }
	                 model.addRow(colData);     
	             } 
	    } catch(SQLException e) {
	       System.out.println(e.getMessage());
	    } 
	      }
	
	public void ConDB2(){    
	    Connection conn = null;
	    try {
	        // create a connection to the database
	        conn = (Connection) DriverManager.getConnection(url, user, password);
	        // more processing here
	        System.out.println("connect..page3");
	           //view data
	           java.sql.Statement stmt = conn.createStatement();
	           String sql = "SELECT * FROM report1";
	           ResultSet res= stmt.executeQuery(sql);
	           DefaultTableModel model ;
	           
	           model = (DefaultTableModel) table_3.getModel();
	           
	            model.setRowCount(0);
	             ResultSetMetaData meta = res.getMetaData();
	             int numberOfColumns = meta.getColumnCount();
	            
	             while(res.next()){
	             Object [] colData = new Object[numberOfColumns];
	                 for (int i = 0; i < colData.length; ++i)
	                 {
	                	 colData[i] = res.getObject(i+1);
	                 }
	                 model.addRow(colData);     
	             } 
	    } catch(SQLException e) {
	       System.out.println(e.getMessage());
	    } 
	      } 
	public void cureDateTime() {
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
		LocalDateTime now = LocalDateTime.now();
		lbLocalDate.setText(dtf.format(now));
	}
	/**
	 * Initialize the contents of the frame.
	 */
	
	private void initialize() {
		frame = new JFrame();
		frame.getContentPane().setBackground(new Color(192, 192, 192));
		frame.setBounds(100, 100, 1420, 780);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.getContentPane().setLayout(null);
		
		JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
		tabbedPane.setBounds(10, 53, 1384, 677);
		frame.getContentPane().add(tabbedPane);
		
				JPanel panel_1 = new JPanel();
				panel_1.setBorder(new LineBorder(new Color(0, 0, 0)));
				tabbedPane.addTab("SHOP", null, panel_1, null);
				panel_1.setLayout(null);
				
				txtPRICE1 = new JTextField();
				txtPRICE1.setBackground(Color.WHITE);
				txtPRICE1.setEditable(false);
				txtPRICE1.setBounds(508, 212, 103, 20);
				panel_1.add(txtPRICE1);
				txtPRICE1.setColumns(10);
				
				JLabel lbprice = new JLabel("PRICE");
				lbprice.setBounds(508, 187, 46, 14);
				panel_1.add(lbprice);
				
				txtPDN1 = new JTextField();
				txtPDN1.setBackground(Color.WHITE);
				txtPDN1.setEditable(false);
				txtPDN1.setColumns(10);
				txtPDN1.setBounds(508, 156, 432, 20);
				panel_1.add(txtPDN1);
				
				txtID1 = new JTextField();
				txtID1.setBackground(Color.WHITE);
				txtID1.setEditable(false);
				txtID1.setColumns(10);
				txtID1.setBounds(508, 97, 103, 20);
				panel_1.add(txtID1);
				
				JLabel lblProductName = new JLabel("PRODUCT NAME");
				lblProductName.setBounds(508, 130, 94, 14);
				panel_1.add(lblProductName);
				
				JLabel lbprice_1_1 = new JLabel("ID");
				lbprice_1_1.setBounds(508, 72, 46, 14);
				panel_1.add(lbprice_1_1);
				
				txtSubtotal = new JTextField();
				txtSubtotal.setBackground(Color.WHITE);
				txtSubtotal.setEditable(false);
				txtSubtotal.setBounds(508, 270, 172, 20);
				panel_1.add(txtSubtotal);
				txtSubtotal.setColumns(10);
				
				txtVat = new JTextField();
				txtVat.setBackground(Color.WHITE);
				txtVat.setEditable(false);
				txtVat.setColumns(10);
				txtVat.setBounds(508, 327, 172, 20);
				panel_1.add(txtVat);
				
				txtTotal = new JTextField();
				txtTotal.setBackground(Color.WHITE);
				txtTotal.setEditable(false);
				txtTotal.setColumns(10);
				txtTotal.setBounds(768, 212, 172, 20);
				panel_1.add(txtTotal);
				
				JLabel lbSub = new JLabel("Subtotal:");
				lbSub.setBounds(508, 245, 148, 14);
				panel_1.add(lbSub);
				
				JLabel lblVat = new JLabel("VAT7% :");
				lblVat.setBounds(518, 301, 148, 14);
				panel_1.add(lblVat);
				
				JLabel lblTotal = new JLabel("Total:");
				lblTotal.setBounds(768, 187, 172, 14);
				panel_1.add(lblTotal);
				
				spn = new JSpinner();
				spn.setFont(new Font("Tahoma", Font.PLAIN, 20));
				spn.setModel(new SpinnerNumberModel(Integer.valueOf(1), Integer.valueOf(1), null, Integer.valueOf(1)));
				spn.setBounds(946, 63, 46, 23);
				panel_1.add(spn);
				
				
				JButton btnEnter = new JButton("Enter");
				btnEnter.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						if (txtPDN1.getText().isEmpty()) {
							JOptionPane.showMessageDialog(null, "No Item Is Selected");
						}
						else { 
						try {
							int billId = (int) spn.getValue();
							String id = txtID1.getText();
				            String pdn = txtPDN1.getText();
				            double price1 = Double.parseDouble(txtPRICE1.getText());
				            DefaultTableModel model = (DefaultTableModel) table_2.getModel();
				            model.addRow(new Object[]{billId, id, pdn, price1});
				            
						    final double VAT_RATE = 0.07;
						    double vat;
						    double total;
						    double subtotal;
						    DecimalFormat decimalFormat = new DecimalFormat("0.00");
						    double price = Double.parseDouble(txtPRICE1.getText());
						    // Get current subtotal or set it to 0 if it's empty
						    if (txtSubtotal.getText().isEmpty()) {
						        subtotal = 0;
						    } else {
						        subtotal = Double.parseDouble(txtSubtotal.getText());
						    }
						    subtotal += price; // Add new price to subtotal
						    vat = subtotal * VAT_RATE;
						    total = subtotal + vat;
						    txtSubtotal.setText(decimalFormat.format(subtotal));
						    txtVat.setText(decimalFormat.format(vat));
						    txtTotal.setText(decimalFormat.format(total));
						} catch (NumberFormatException ex) {
						    JOptionPane.showMessageDialog(null, "Please enter a valid numeric price.");
						    ex.printStackTrace();
							}
						
						}
			
					}
				});
				
				btnEnter.setBounds(508, 396, 89, 52);
				panel_1.add(btnEnter);
				
				JButton btnSearch1 = new JButton("Search");
				btnSearch1.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						String searchText = JOptionPane.showInputDialog(frame, "Enter search keyword:");
				        searchDatabase(searchText);
				}
				private void searchDatabase(String searchText) {
				    Connection conn = null;
				    try {
				        conn = DriverManager.getConnection(url, user, password);
				        Statement stmt = conn.createStatement();
				        String sql = "SELECT * FROM ihavecpu WHERE PRD_ID LIKE '%" + searchText + "%'" + "OR TYPE LIKE '%" + searchText + "%'" + "OR PRODUCTNAME LIKE '%" + searchText + "%'"  ;
				        ResultSet rs = stmt.executeQuery(sql);

				        DefaultTableModel model = (DefaultTableModel) table_1.getModel();
				        model.setRowCount(0); // Clear table

				        while (rs.next()) {
				            Object[] rowData = {
				                rs.getString("PRD_ID"),
				                rs.getString("TYPE"),
				                rs.getString("PRODUCTNAME"),
				                rs.getString("PRICE")
				            };
				            model.addRow(rowData);
				        }
				    } catch (SQLException ex) {
				        ex.printStackTrace();
				    } finally {
				        try {
				            if (conn != null) {
				                conn.close();
				            }
				        } catch (SQLException ex) {
				            ex.printStackTrace();
				        }
				    }
						
					}
				});
				btnSearch1.setBounds(10, 11, 103, 20);
				panel_1.add(btnSearch1);
				
				JScrollPane scrollPane_1 = new JScrollPane();
				scrollPane_1.setBounds(10, 38, 488, 600);
				panel_1.add(scrollPane_1);
				
				table_1 = new JTable();
				scrollPane_1.setViewportView(table_1);
				table_1.addMouseListener(new MouseAdapter() {
					@Override
					public void mouseClicked(MouseEvent e) {
						int row1 = table_1.getSelectedRow();
				        
				        if (row1 >= 0 && row1 < table_1.getRowCount()) {
				            txtID1.setText(String.valueOf(table_1.getValueAt(row1, 0)));
				            txtPDN1.setText(String.valueOf(table_1.getValueAt(row1, 2)));
				            txtPRICE1.setText(String.valueOf(table_1.getValueAt(row1, 3)));
				        } else {
				       
				        }
					}
				});
				table_1.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
				table_1.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
				table_1.setModel(new DefaultTableModel(
					new Object[][] {
						{null, null, null, null},
					},
					new String[] {
						"ID", "Type", "Name", "Price"
					}
				) {
					boolean[] columnEditables = new boolean[] {
						false, false, false, false
					};
					public boolean isCellEditable(int row, int column) {
						return columnEditables[column];
					}
				});
				table_1.getColumnModel().getColumn(0).setPreferredWidth(48);
				table_1.getColumnModel().getColumn(1).setPreferredWidth(112);
				table_1.getColumnModel().getColumn(2).setPreferredWidth(471);
				table_1.getColumnModel().getColumn(3).setPreferredWidth(105);
				table_1.setForeground(new Color(0, 0, 0));
				
				
				ckbMember = new JCheckBox(" Member - 10%");
				ckbMember.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						 try {
						        double member;
						        double discount;
						        double getDiscount = 0;
						        DecimalFormat decimalFormat = new DecimalFormat("0.00");
						        
						        if (ckbMember.isSelected()) {
						            member = Double.parseDouble(txtTotal.getText());
						            discount = member * 0.1;
						            getDiscount = member - discount;
						            txtDiscount.setText(decimalFormat.format(discount));
						            txtTotal.setText(decimalFormat.format(getDiscount));
						        }else {
						        	txtSubtotal.setText(null);
									txtVat.setText(null);
									txtTotal.setText(null);
									txtDiscount.setText(null);
									
						        	
						        }
						    } catch (NumberFormatException ex) {
						        JOptionPane.showMessageDialog(null, "Please Select this Checkbox After Selecting The Product ");
						        ckbMember.setSelected(false);
						        
						    }
						
					}
				});
				ckbMember.setBounds(768, 366, 111, 23);
				panel_1.add(ckbMember);
				
				
				JButton btnClear = new JButton("Clear");
				btnClear.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						
						cleardata();
					}
				});
				btnClear.setBounds(607, 396, 94, 52);
				panel_1.add(btnClear);
				
				txtDiscount = new JTextField();
				txtDiscount.setBackground(Color.WHITE);
				txtDiscount.setEditable(false);
				txtDiscount.setBounds(768, 97, 172, 20);
				panel_1.add(txtDiscount);
				txtDiscount.setColumns(10);
				
				JLabel lbDiscount = new JLabel("Discount");
				lbDiscount.setBounds(768, 72, 94, 14);
				panel_1.add(lbDiscount);
				
				txtCash = new JTextField();
				txtCash.setBackground(Color.YELLOW);
				txtCash.setBounds(768, 270, 172, 20);
				panel_1.add(txtCash);
				txtCash.setColumns(10);
				
				JLabel lblNewLabel = new JLabel("Cash");
				lblNewLabel.setBounds(768, 245, 46, 14);
				panel_1.add(lblNewLabel);
				
				txtBalance = new JTextField();
				txtBalance.setBackground(Color.WHITE);
				txtBalance.setEditable(false);
				txtBalance.setBounds(768, 327, 172, 20);
				panel_1.add(txtBalance);
				txtBalance.setColumns(10);
				
				JLabel lblNewLabel_1 = new JLabel("Balance");
				lblNewLabel_1.setBounds(768, 301, 46, 14);
				panel_1.add(lblNewLabel_1);
				
				JPanel panel_3 = new JPanel();
				panel_3.setBounds(1015, 38, 354, 540);
				panel_1.add(panel_3);
				panel_3.setLayout(new BorderLayout(0, 0));
				
				JScrollPane scrollPane_3 = new JScrollPane();
				panel_3.add(scrollPane_3, BorderLayout.CENTER);
				
				JTextArea txtArea = new JTextArea();
				txtArea.setEditable(false);
				scrollPane_3.setViewportView(txtArea);
				
				// Set Lasred Bill ID Value
				int latestBillId = getLatestBillId() + 1 ;
			    spn.setValue(latestBillId);
				
				JButton btnPAY = new JButton("PAY");
				btnPAY.addActionListener(new ActionListener() {
				    public void actionPerformed(ActionEvent e) {
				        if (txtCash.getText().isEmpty()) {
				            JOptionPane.showMessageDialog(null, "Please key your cash");
				        } else if (table_2.getRowCount() == 0) {
				            JOptionPane.showMessageDialog(null, "No Product is Select");
				        } else {
				            try {
				            	// Increment the value of spinner by 1
				                int currentValue = (int) spn.getValue(); // Get current value
				                spn.setValue(currentValue + 1); // Increment value by 1
				                // Convert the total price and cash amount to double
				                double totalPrice = Double.parseDouble(txtTotal.getText());
				                double cashAmount = Double.parseDouble(txtCash.getText());

				                // Calculate the balance
				                double balance = cashAmount - totalPrice;

				                // Check if the balance is negative
				                if (balance >= 0) {
				                    // Format the balance to display with 2 decimal places
				                    DecimalFormat decimalFormat = new DecimalFormat("0.00");
				                    String formattedBalance = decimalFormat.format(balance);
				                    
				                    // Display the formatted balance
				                    txtBalance.setText(formattedBalance);   

				                    paymentMade = true;

				                    // Retrieve data from table_2
				                    DefaultTableModel model = (DefaultTableModel) table_2.getModel();
				                    int rowCount = model.getRowCount();
				                    StringBuilder receiptText = new StringBuilder();
				                    
				                 // Append data to text pane
				                    String getBill = String.valueOf(model.getValueAt(0, 0));;
			                        receiptText.append("BILL ID: ").append(getBill).append("\n");
				                    // Loop through each row in the table
				                    for (int i = 0; i < rowCount; i++) {
				                        String getPrdid = String.valueOf(model.getValueAt(i, 1));
				                        String getPdn = (String) model.getValueAt(i, 2);
				                        Double getPrice = (Double) model.getValueAt(i, 3);
				                     // Append data to text pane
				                        receiptText.append(" ID: ").append(getPrdid).append(getPdn).append(getPrice).append("\n");
				                    }

				                    // Retrieve other necessary data
				                    String getDis = String.valueOf(txtDiscount.getText());
				                    String getCash = String.valueOf(txtCash.getText());
				                    String getTotal = String.valueOf(txtTotal.getText());
				                    receiptText.append(" Discount: \t\t").append(getDis).append("\n");
				                    receiptText.append(" Cash: \t\t").append(getCash).append("\n");
				                    receiptText.append(" Total: \t\t").append(getTotal).append("\n");

				                    // Set text of text panel
				                    txtArea.setText(receiptText.toString());

				                    // Check if the bill ID already exists in the database
				                    int billId = (int) spn.getValue(); // Assuming bill ID is stored in the spinner spn
				                    boolean billExists = checkBillIdExists(billId); // Your method to check if the bill ID exists in the database

				                    // If the bill ID already exists, prompt the user to edit it
				                    if (billExists) {
				                        int option = JOptionPane.showConfirmDialog(null, "This bill ID already exists. Do you want to edit the bill ID?", "Warning", JOptionPane.YES_NO_OPTION);
				                        if (option == JOptionPane.YES_OPTION) {
				                            // Handle user's choice to edit the bill ID
				                            // You can call a method here to allow the user to edit the bill ID
				                        }
				                    } else {
				                        // Proceed with saving data to the database since the bill ID doesn't exist
				                        saveDataToDatabase();
				                    }

				                } else {
				                	spn.setValue(latestBillId);
				                    // Display an error message if the balance is negative
				                    JOptionPane.showMessageDialog(null, "Your Cash is Insufficient.");
				                }
				            } catch (NumberFormatException ex) {
				                // Handle the case when the user enters a non-numeric value
				                JOptionPane.showMessageDialog(null, "NumberFormatException");
				            }
				        }
				    }
				});
				btnPAY.setBackground(new Color(191, 255, 191));
				btnPAY.setFont(new Font("Tahoma", Font.PLAIN, 25));
				btnPAY.setBounds(768, 396, 224, 52);
				panel_1.add(btnPAY);

				
				this.lbLocalDate = new JLabel();
				lbLocalDate.setBackground(Color.WHITE);
				lbLocalDate.setFont(new Font("Tahoma", Font.PLAIN, 15));
				lbLocalDate.setBounds(508, 38, 191, 23);
				panel_1.add(lbLocalDate);
				
				JButton btnEpRcp = new JButton("Export Recipt");
				btnEpRcp.setBackground(Color.CYAN);
				btnEpRcp.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						if (paymentMade) {
				            // ข้อมูลที่จะบันทึกลงในไฟล์
				            String receiptData = txtArea.getText();
				            
				            // สร้างตัวเลือกเพื่อบันทึกไฟล์
				            JFileChooser fileChooser = new JFileChooser();
				            fileChooser.setDialogTitle("Save Receipt File");
				            
				            // กำหนดชนิดของไฟล์เป็น txt
				            FileNameExtensionFilter filter = new FileNameExtensionFilter("Text files (*.txt)", "txt");
				            fileChooser.setFileFilter(filter);
				            
				            // แสดงกล่องเลือกเพื่อบันทึกไฟล์
				            int userSelection = fileChooser.showSaveDialog(null);
				            if (userSelection == JFileChooser.APPROVE_OPTION) {
				                // ไดเรกทอรีที่ผู้ใช้เลือก
				                File fileToSave = fileChooser.getSelectedFile();
				                
				                try {
				                    // สร้าง FileWriter เพื่อเขียนข้อมูลลงในไฟล์
				                    FileWriter writer = new FileWriter(fileToSave.getAbsolutePath());
				                    
				                    // เขียนข้อมูลใน txtArea ลงในไฟล์
				                    writer.write(receiptData);
				                    
				                    // ปิด FileWriter
				                    writer.close();
				                    
				                    // แจ้งเตือนว่าบันทึกไฟล์เรียบร้อย
				                    JOptionPane.showMessageDialog(null, "Receipt exported successfully.");
				                } catch (IOException ex) {
				                    ex.printStackTrace();
				                    JOptionPane.showMessageDialog(null, "Error exporting receipt.");
				                }
				            }
				        } else {
				            JOptionPane.showMessageDialog(null, "Please Complete Order First.");
				        }
					}
				});
				btnEpRcp.setBounds(1015, 589, 299, 45);
				panel_1.add(btnEpRcp);
				
				JScrollPane scrollPane_2 = new JScrollPane();
				scrollPane_2.setBounds(510, 459, 482, 179);
				panel_1.add(scrollPane_2);
				
				table_2 = new JTable();
				scrollPane_2.setViewportView(table_2);
				table_2.setModel(new DefaultTableModel(
					new Object[][] {
					},
					new String[] {
						"BILL ID", "PRD_ID", "PRODUCT NAME", "PRICE"
					}
				) {
					boolean[] columnEditables = new boolean[] {
						true, false, false, false
					};
					public boolean isCellEditable(int row, int column) {
						return columnEditables[column];
					}
				});
				table_2.getColumnModel().getColumn(0).setPreferredWidth(84);
				table_2.getColumnModel().getColumn(1).setPreferredWidth(96);
				table_2.getColumnModel().getColumn(2).setPreferredWidth(296);
				table_2.getColumnModel().getColumn(3).setPreferredWidth(97);
				
				
				JLabel lbbillID = new JLabel("BILL ID");
				lbbillID.setBounds(946, 45, 46, 14);
				panel_1.add(lbbillID);
				
		
		JPanel panel = new JPanel();
		tabbedPane.addTab("STORAGE", null, panel, null);
		panel.setLayout(null);
		
		JComboBox cbTYPE = new JComboBox();
		cbTYPE.setFont(new Font("Tw Cen MT Condensed", Font.BOLD, 20));
		cbTYPE.setBounds(1062, 321, 127, 49);
		cbTYPE.setModel(new DefaultComboBoxModel(new String[] {"CPU", "MAINBOARD", "GPU", "POWERSUPPLY", "MONITOR", "RAM", "SSD M.2"}));
		panel.add(cbTYPE);
		
		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setBounds(10, 38, 886, 577);
		panel.add(scrollPane);

		table = new JTable();
		table.addMouseListener(new MouseAdapter() {
		    @Override
		    public void mouseClicked(MouseEvent e) {
		        int row = table.getSelectedRow();

		        if (row >= 0 && row < table.getRowCount()) {
		            txtID.setText(String.valueOf(table.getValueAt(row, 0)));
		            String type = (String)  table.getValueAt(row,1);
		            cbTYPE.setSelectedItem(type);
		            txtPDN.setText(String.valueOf(table.getValueAt(row, 2)));
		            txtPRICE.setText(String.valueOf(table.getValueAt(row, 3)));

		        } else {

		        }
		    }
		});
		table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table.setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
		table.setModel(new DefaultTableModel(
		    new Object[][] {
		        {null, null, null, null},
		    },
		    new String[] {
		        "ID", "Type", "Name", "Price"
		    }
		) {
		    boolean[] columnEditables = new boolean[] {
		        false, false, false, false
		    };
		    public boolean isCellEditable(int row, int column) {
		        return columnEditables[column];
		    }
		});
		table.getColumnModel().getColumn(0).setPreferredWidth(29);
		table.getColumnModel().getColumn(1).setPreferredWidth(88);
		table.getColumnModel().getColumn(2).setPreferredWidth(560);
		scrollPane.setViewportView(table);
		
		
		JButton btnDelete = new JButton("Delete Data");
		btnDelete.setBounds(958, 171, 161, 49);
		btnDelete.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					Connection conn ;
					conn = (Connection) DriverManager.getConnection(url, user, password);
					java.sql.Statement stmt = conn.createStatement();
					System.out.println("DELETE  DATA-->");

					String sql = "DELETE FROM ihavecpu WHERE PRD_ID = "+txtID.getText();
					stmt.execute(sql) ;
					JOptionPane.showMessageDialog(null, "DELETE  PRODUCT ID :"+txtID.getText());
					ConDB() ;
					System.out.print(sql);

					} catch (SQLException ex) {               
						 System.out.println(ex.getMessage());
						 }
			
				}
		});
		panel.add(btnDelete);
		
		JButton btnAdddata = new JButton("Add Data");
		btnAdddata.setBounds(958, 47, 161, 50);
		btnAdddata.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					Connection conn = DriverManager.getConnection(url, user, password);
					java.sql.Statement stmt = conn.createStatement();
					System.out.print("Connection");   

					 String sql = "INSERT INTO ihavecpu (PRD_ID, TYPE, PRODUCTNAME, PRICE) VALUES (?, ?, ?, ?)";
					    PreparedStatement pstmt = conn.prepareStatement(sql);
					    pstmt.setString(1, txtID.getText());
					    pstmt.setString(2, cbTYPE.getSelectedItem().toString());
					    pstmt.setString(3, txtPDN.getText());
					    pstmt.setString(4, txtPRICE.getText());
					    pstmt.executeUpdate();

							System.out.println("ADD  DATA-->");
							System.out.println(sql);
							
							
						JOptionPane.showMessageDialog(null, "Add PRODUCT");
						txtID.setText("");
						txtPDN.setText("");
						txtPRICE.setText("");
						cbTYPE.setSelectedIndex(0);
							 
							  ConDB(); 
					    
							 } catch (SQLException ex) {
							        System.out.println(ex.getMessage());
						}
			}
		});
		panel.add(btnAdddata);
		
		txtID = new JTextField();
		txtID.setBounds(1061, 256, 86, 42);
		panel.add(txtID);
		txtID.setColumns(10);
		
		txtPDN = new JTextField();
		txtPDN.setBounds(1062, 406, 307, 42);
		txtPDN.setColumns(10);
		panel.add(txtPDN);
		
		txtPRICE = new JTextField();
		txtPRICE.setBounds(1062, 502, 175, 42);
		txtPRICE.setColumns(10);
		panel.add(txtPRICE);
		
		JLabel ID = new JLabel("ID");
		ID.setFont(new Font("Tw Cen MT Condensed", Font.BOLD, 20));
		ID.setBounds(906, 256, 86, 39);
		panel.add(ID);
		
		JLabel lblProductname = new JLabel("PRODUCT NAME");
		lblProductname.setFont(new Font("Tw Cen MT Condensed", Font.BOLD, 20));
		lblProductname.setBounds(908, 411, 203, 39);
		panel.add(lblProductname);
		
		JButton btnUpdate = new JButton("Update Data");
		btnUpdate.setBounds(958, 108, 161, 49);
		btnUpdate.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
				    Connection conn = DriverManager.getConnection(url, user, password);
				    String sql = "UPDATE ihavecpu SET TYPE = ?, PRODUCTNAME = ?, PRICE = ? WHERE PRD_ID = ?";
				    PreparedStatement pstmt = conn.prepareStatement(sql);
				    pstmt.setString(1, cbTYPE.getSelectedItem().toString());
				    pstmt.setString(2, txtPDN.getText());
				    pstmt.setString(3, txtPRICE.getText());
				    pstmt.setString(4, txtID.getText());

				    int rowsAffected = pstmt.executeUpdate();

				    if (rowsAffected > 0) {
				        System.out.println("Update successful");
				        JOptionPane.showMessageDialog(null, "Updated Profile ID: " + txtID.getText());
				        ConDB();
				    } else {
				        System.out.println("No rows updated");
				        JOptionPane.showMessageDialog(null, "No rows updated");
				    }
				} catch (SQLException ex) {
				    System.out.println(ex.getMessage());
				} catch (NumberFormatException ex) {
			        System.out.println(ex.getMessage());
			    }
			
			}
		});
		panel.add(btnUpdate);
		
		
		JLabel lblType = new JLabel("TYPE");
		lblType.setFont(new Font("Tw Cen MT Condensed", Font.BOLD, 20));
		lblType.setBounds(906, 322, 74, 49);
		panel.add(lblType);
		
		
		JButton btnSearch = new JButton("Search");
		btnSearch.setBounds(10, 11, 119, 23);
		btnSearch.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				 String searchText = JOptionPane.showInputDialog(frame, "Enter search keyword:");
			        searchDatabase(searchText);
			}
			private void searchDatabase(String searchText) {
			    Connection conn = null;
			    try {
			        conn = DriverManager.getConnection(url, user, password);
			        Statement stmt = conn.createStatement();
			        String sql = "SELECT * FROM ihavecpu WHERE PRD_ID LIKE '%" + searchText + "%'" + "OR TYPE LIKE '%" + searchText + "%'" + "OR PRODUCTNAME LIKE '%" + searchText + "%'"  ;
			        ResultSet rs = stmt.executeQuery(sql);

			        DefaultTableModel model = (DefaultTableModel) table.getModel();
			        model.setRowCount(0); // Clear table

			        while (rs.next()) {
			            Object[] rowData = {
			                rs.getString("PRD_ID"),
			                rs.getString("TYPE"),
			                rs.getString("PRODUCTNAME"),
			                rs.getString("PRICE")
			            };
			            model.addRow(rowData);
			        }
			    } catch (SQLException ex) {
			        ex.printStackTrace();
			    } finally {
			        try {
			            if (conn != null) {
			                conn.close();
			            }
			        } catch (SQLException ex) {
			            ex.printStackTrace();
			        }
			        
			    }
			}
		});
		panel.add(btnSearch);
		
		JLabel lbPrice = new JLabel("PRICE");
		lbPrice.setFont(new Font("Tw Cen MT Condensed", Font.BOLD, 20));
		lbPrice.setBounds(906, 505, 86, 39);
		panel.add(lbPrice);
		
		JPanel panel_2 = new JPanel();
		tabbedPane.addTab("REPORT", null, panel_2, null);
		panel_2.setLayout(null);
		
		JScrollPane scrollPane_4 = new JScrollPane();
		scrollPane_4.setBounds(10, 55, 1195, 523);
		panel_2.add(scrollPane_4);
		
		table_3 = new JTable();
		table_3.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		table_3.setModel(new DefaultTableModel(
			new Object[][] {
				{null, null, null, null, null, null},
			},
			new String[] {
				"BILL_ID", "DATE", "PRD_ID", "PRD_NAME", "QUANTITY", "PRICE"
			}
		) {
			boolean[] columnEditables = new boolean[] {
				false, false, false, false, false, false
			};
			public boolean isCellEditable(int row, int column) {
				return columnEditables[column];
			}
		});
		table_3.getColumnModel().getColumn(0).setPreferredWidth(30);
		table_3.getColumnModel().getColumn(1).setPreferredWidth(55);
		table_3.getColumnModel().getColumn(2).setPreferredWidth(30);
		table_3.getColumnModel().getColumn(3).setPreferredWidth(561);
		scrollPane_4.setViewportView(table_3);
		
		JButton btnSearch_1 = new JButton("Search");
		btnSearch_1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String searchText = JOptionPane.showInputDialog(frame, "Enter search keyword:");
		        searchDatabase(searchText);
		}
		private void searchDatabase(String searchText) {
		    Connection conn = null;
		    try {
		        conn = DriverManager.getConnection(url, user, password);
		        Statement stmt = conn.createStatement();
		        String sql = "SELECT * FROM report1 WHERE BILL_ID LIKE '%" 
		        + searchText + "%' OR DATE LIKE '%" 
		        + searchText + "%' OR PRD_ID LIKE '%" 
		        + searchText + "%' OR PRD_NAME LIKE '%" 
		        + searchText + "%' OR PRICE LIKE '%" 
		        + searchText + "%'";

		        ResultSet rs = stmt.executeQuery(sql);

		        DefaultTableModel model3 = (DefaultTableModel) table_3.getModel();
		        model3.setRowCount(0); // Clear table

		        while (rs.next()) {
		            Object[] rowData = {
		            	rs.getInt("BILL_ID"),
		                rs.getString("DATE"),
		                rs.getInt("PRD_ID"),
		                rs.getString("PRD_NAME"),
		                rs.getString("QUANTITY"),
		                rs.getDouble("PRICE")
		            };
		            model3.addRow(rowData);
		        }
		    } catch (SQLException ex) {
		        ex.printStackTrace();
		    } finally {
		        try {
		            if (conn != null) {
		                conn.close();
		            }
		        } catch (SQLException ex) {
		            ex.printStackTrace();
		        }
		        
		    }
			}
		});
		btnSearch_1.setBounds(10, 21, 119, 23);
		panel_2.add(btnSearch_1);
		
	}
}
