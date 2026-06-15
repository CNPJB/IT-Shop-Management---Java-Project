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
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.awt.event.ActionEvent;
import javax.swing.border.LineBorder;
import java.awt.Color;
import javax.swing.JTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JScrollPane;

import java.awt.*;
import java.awt.ScrollPane;
import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.JTextArea;
import java.awt.SystemColor;
import javax.swing.JList;
import javax.swing.AbstractListModel;
import java.awt.event.ItemListener;
import java.awt.event.ItemEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.ImageIcon;

public class JavaMiniProject {

	private JFrame frmComkubSystem;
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
	private JTextField txtSumOfPd;
	private JComboBox comboBox;
	private JTextField txtipData;
	private JTextField txtQty;
	private JTextArea txtArea;
	private JTextField textSearch3;
	private JTextField textSearch1;
	
	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					JavaMiniProject window = new JavaMiniProject();
					window.frmComkubSystem.setVisible(true);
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
	//                             เมธอด บันทึกข้อมูลจากการกดปุ่ม PAY
	//********************************************************************************
	private void saveDataToDatabase() {
	    try {
	        // นำเข้าคลาส DefaultTableModel เพื่อใช้ในการเข้าถึงข้อมูลใน JTable ชื่อ table_2
	        DefaultTableModel model = (DefaultTableModel) table_2.getModel();
	        //และหาจำนวนแถวทั้งหมดของตารางด้วย getRowCount()
	        int rowCount = model.getRowCount();

	        // เชื่อมต่อกับฐานข้อมูล MySQL โดยใช้ JDBC (Java Database Connectivity) โดยระบุ URL, username, และ password ของฐานข้อมูล
	        Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/ihavecpu", "root", "1234");

	        /* การเตรียมคำสั่ง SQL สำหรับการเพิ่มข้อมูลลงในฐานข้อมูล โดยระบุคอลัมน์ที่ต้องการ 	BILL_ID,
	        												DATE ใช้ฟังก์ชัน NOW() เพื่อให้ MySQL กำหนดค่าวันที่ปัจจุบัน , 
	        							 					PRD_ID,
	        							 					PRD_NAME, 
	        							 					QUANTITY กำหนดเป็น 1 ค่าเริ่มต้น, 
	        							 					PRICE					
	        และใช้เครื่องหมาย "?" เพื่อระบุพารามิเตอร์ที่จะถูกกำหนดค่าใน PreparedStatement ในขั้นตอนถัดไป							 					*/
	        String insertQuery = "INSERT INTO report1 (BILL_ID, DATE, PRD_ID, PRD_NAME, QUANTITY, PRICE) VALUES (?, NOW(), ?, ?, 1, ?)";
	        // ใช้ PreparedStatement เพื่อป้องกันการโจมตี SQL Injection
	        PreparedStatement pstmt = conn.prepareStatement(insertQuery);

	        // ใช้ Loop ดึงข้อมูลจากตาราง table_2
	        for (int i = 0; i < rowCount; i++) {
	            int billId = (int) spn.getValue(); // bil id เก็บค่ามาจาก JSpinner ชื่อspn
	            int prdId = Integer.parseInt(model.getValueAt(i, 1).toString());
	            String prdName = model.getValueAt(i, 2).toString();
	            double price = Double.parseDouble(model.getValueAt(i, 3).toString());

	            // และเพิ่มลงในคำสั่ง SQL ที่เตรียมไว้ใน PreparedStatement
	            pstmt.setInt(1, billId);
	            pstmt.setInt(2, prdId);
	            pstmt.setString(3, prdName);
	            pstmt.setDouble(4, price);

	            // และทำการเรียก executeUpdate() เพื่อทำการ execute คำสั่ง SQL ที่เตรียมไว้
	            pstmt.executeUpdate();
	        }

	        // ปิด PreparedStatement และ Connection เพื่อเป็นการประหยัดทรัพยากร
	        pstmt.close();
	        conn.close();

	        // แสดงข้อความแจ้งเตือนเมื่อข้อมูลถูกบันทึกเรียบร้อย
	        JOptionPane.showMessageDialog(null, "Data Saved Successfully.");
	        //เรียกเมธอด cleardata() เพื่อล้างข้อมูลในตารางหรือทำการเคลียร์ข้อมูลหลังจากบันทึกลงในฐานข้อมูลสำเร็จ
	        cleardata();

	    } catch (SQLException ex) {
			//SQLException เมื่อมีปัญหากับฐานข้อมูล
	        ex.printStackTrace();        
	    } catch (NumberFormatException ex) {
	        // NumberFormatException เมื่อมีข้อผิดพลาดในการแปลงข้อมูลเป็นชนิดที่ถูกต้อง
	        ex.printStackTrace();
	        
	    }
	}
	//********************************************************************************
	
	//								เมธอด ตรวจสอบว่ารหัสบิลที่กำหนดมีอยู่ในฐานข้อมูลหรือไม่
	//********************************************************************************
	// ส่งคำสั่ง SQL ไปที่ฐานข้อมูลเพื่อนับจำนวนบิลที่มีรหัสเดียวกับที่กำหนด หากพบว่ามีบิลรหัสดังกล่าวอยู่ในฐานข้อมูลจะคืนค่า true ในกรณีอื่น ๆ จะคืนค่า false 
	// ผ่านพารามิเตอร์คือ(int billid) ที่เอาค่ามาจาก ค่าใน JSpinner เพื่อมาเปรียบเทียบ
	private boolean checkBillIdExists(int billId) {
	    
	    //เป็นการเตรียมคำสั่ง SQL SELECT ที่ใช้ในการนับจำนวนบิลที่มีรหัสตรงกับที่ระบุ
	    String query = "SELECT COUNT(*) FROM report1 WHERE BILL_ID = ?";
	    
	    // เชื่อมต่อกับฐานข้อมูล MySQL โดยใช้ JDBC (Java Database Connectivity) โดยระบุ URL, username, และ password ของฐานข้อมูล
	    try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/ihavecpu", "root", "1234");
	        // เป็นการเตรียมและประมวลผลคำสั่ง SQL ด้วย PreparedStatement 
	        PreparedStatement pstmt = conn.prepareStatement(query)) {
	         // โดยทำการเซ็ตค่ารหัสบิลลงในพารามิเตอร์ของคำสั่ง SQL
	        pstmt.setInt(1, billId);
	        							
	        // ประมวลผลผลลัพธ์จากคำสั่ง SQL โดยใช้ ResultSetคือ object ที่รอรับค่ามาจากฐานข้อมูล ในการเข้าถึงข้อมูลที่คืนมาจากฐานข้อมูล
	        try (ResultSet rs = pstmt.executeQuery()) {
	            if (rs.next()) {
					//ในกรณีที่มีแถวข้อมูลใน ResultSet ค่าที่อ่านจากคอลัมน์ที่ 1 จะถูกเก็บไว้ในตัวแปร count เนื่องจากใน SQL query 
	                int count = rs.getInt(1);
	                // หากค่า count มากกว่า 0 แสดงว่ามีรหัสบิลนี้อยู่ในฐานข้อมูล จึงจะคืนค่า true มิฉะนั้นจะคืนค่า false
	                return count > 0;
	            }
	        }
	    } catch (SQLException ex) {
	        // จะคืนค่า false ในกรณีที่เกิด SQLException หรืออื่น 
	        ex.printStackTrace();
	    }
	    
	    // เป็นการคืนค่า false เพื่อระบุว่ารหัสบิลไม่ซ้ำกับที่มีอยู่ในฐานข้อมูลหรือเกิดข้อผิด พลาดในระหว่างการดำเนินการ
	    return false;
	}
	//********************************************************************************
	
	//       เมธอด เซตค่าให้ JSpinner เป็นเลข Bil ID +1 ของค่า Bil ID ล่าสุดที่ถูกเพิ่มเข้าไปในฐานข้อมูล
	//********************************************************************************
	public int getLatestBillId() {
        //เชื่อมต่อกับฐานข้อมูล MySQL โดยใช้ URL
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/ihavecpu", "root", "1234");
            // สร้างอ็อบเจกต์ Statement ที่ใช้ในการ execute คำสั่ง SQL. และเก็บการเชื่อมต่อนี้ในตัวแปร conn.
            Statement stmt = conn.createStatement();
            
            // execute คำสั่ง SQL เพื่อหาค่ารหัสบิลล่าสุด และเก็บผลลัพธ์ใน ResultSet ชื่อ rs.
            
            /* ดึงค่าที่มีค่าสูง โดยใช้ฟังก์ชัน MAX() และกำหนดให้ผลลัพธ์ของการดึงค่านั้นมีชื่อว่า "LatestBillId"
               ซึ่งจะได้เป็นรหัสบิลล่าสุดที่มีในตาราง "report1" ในรูปแบบของ ResultSet */
            ResultSet rs = stmt.executeQuery("SELECT MAX(BILL_ID) AS LatestBillId FROM report1");
            
            /* ตรวจสอบว่ามีแถวข้อมูลใน ResultSet หรือไม่ ถ้ามีให้ทำการอ่านค่าในแถวแรกด้วย rs.getInt("LatestBillId") เพื่อดึงค่ารหัสบิลล่าสุด */
            if (rs.next()) {
                int latestBillId = rs.getInt("LatestBillId"); // อ่านค่ารหัสบิลล่าสุดจาก ResultSet และเก็บไว้ในตัวแปร latestBillId
                return latestBillId; //คืนค่ารหัสบิลล่าสุดที่ได้จากฐานข้อมูล
            }
            
            // ปิดการเชื่อมต่อ
            rs.close();
            stmt.close();
            conn.close();
        } catch (SQLException ex) { //ดักจับข้อผิดพลาดในการเชื่อมต่อฐานข้อมูล หรือการExecute ใดๆ
            ex.printStackTrace();
        }
        
        // คืนค่า 0 หากเกิดข้อผิดพลาดหรือไม่พบรหัสบิลใด ๆ ในฐานข้อมูล
        return 0;
    }
	//********************************************************************************
	
	//                             เมธอด Clear ค่าในช่องที่กำหนด
	//********************************************************************************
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
	//********************************************************************************
	
	//						เมธอด เขียนไฟล์เพื่อสร้างใบเสร็จ และเซฟลงFolder ที่กำหนด 
	//********************************************************************************
	/*	โดยมี Parameter ที่รอรับค่าได้แก่ File directory (ไดเรกทอรีที่ต้องการบันทึกไฟล์ลงไป), 
								String fileName (ชื่อของไฟล์ที่ต้องการบันทึก),
								String content (ข้อมูลที่ต้องการจะบันทึกลงในไฟล์) */
	// สร้างอ็อบเจกต์ File ซึ่งเป็นไฟล์ที่ต้องการบันทึกข้อมูล โดยระบุไดเรกทอรี directory และชื่อไฟล์ fileName
	private void saveReceiptToFile(File directory, String fileName, String content) {
	    File file = new File(directory, fileName);
   		try (FileWriter writer = new FileWriter(file)) { //ใช้ FileWriter เพื่อเปิดไฟล์เพื่อเขียนข้อมูล
        	writer.write(content); //เขียนข้อมูลลงในไฟล์
        	JOptionPane.showMessageDialog(null,file.getName() +  " Exported successfully."); //แสดงข้อความแจ้งเตือน
    	} catch (IOException ex) {
			//ถ้ามีข้อผิดพลาดในการสร้างหรือเขียนข้อมูลลงในไฟล์ จะแสดงข้อความแจ้งเตือน
        	JOptionPane.showMessageDialog(null, "Error exporting receipt: " + ex.getMessage());
        	ex.printStackTrace();
    	}
	}
	//********************************************************************************
	
	//			เมธอด เชื่อต่อฐานข้อมูล ihavecpu กับหน้า Storage และแสดงผลลใน JTable ชื่อtable
	//********************************************************************************
	public void ConDB(){    
	    Connection conn = null;
	    try {
			// การสร้างเชื่อมต่อกับฐานข้อมูล MySQL
	        conn = (Connection) DriverManager.getConnection(url, user, password);
	        // แสดงข้อความใน Console เมื่อมีการเชื่อต่อสำเร็จ
	        System.out.println("connect..page1");
	        
	        //สร้าง statement ที่สามารถใช้ในการส่งคำสั่ง SQL ไปยังฐานข้อมูล
	        java.sql.Statement stmt = conn.createStatement();
	           
	        //ดึงข้อมูลทั้งหมดจากตาราง และเก็บผลลัพธ์ใน ResultSet
	        String sql = "SELECT * FROM ihavecpu";
	        ResultSet res= stmt.executeQuery(sql);
	        DefaultTableModel model ;
	             
	        model = (DefaultTableModel) table.getModel();
	           
	        model.setRowCount(0);
	        //ดึงข้อมูลเกี่ยวกับโครงสร้างของข้อมูลที่ถูกส่งกลับมาจากฐานข้อมูล
	        ResultSetMetaData meta = res.getMetaData();
	        int numberOfColumns = meta.getColumnCount();
	            
	        //ลูปผ่านข้อมูลใน ResultSet และนำข้อมูลไปแสดงผลใน JTable โดยสร้าง Object ของข้อมูลแต่ละคอลัมน์
	        while(res.next()){
	       		Object [] colData = new Object[numberOfColumns];
	            for (int i = 0; i < colData.length; ++i){
	                colData[i] = res.getObject(i+1);
	            }
	            //แล้วเพิ่มแถวใหม่ลงใน DefaultTableModel ของ JTable
	            model.addRow(colData);     
	        }
	        
	        conn.close(); 
	    } catch(SQLException e) {
			System.out.println(e.getMessage()); //ดักจับข้อผิดพลาดจากการเชื่อมต่อฐานข้อมูล หรือ Execute ต่างๆ
	    } 
	}
	//********************************************************************************
	
	//		     เมธอด เชื่อต่อฐานข้อมูล ihavecpu กับหน้า Shop และแสดงผลลใน JTable ชื่อtable_1
	//********************************************************************************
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
	            for (int i = 0; i < colData.length; ++i){
					colData[i] = res.getObject(i+1);
				}
	            model.addRow(colData);     
	        }
	        
	        conn.close(); 
	    } catch(SQLException e) {
			System.out.println(e.getMessage());
	    } 
	}
	//********************************************************************************
	
	//		     เมธอด เชื่อต่อมฐานข้อมูล report1 และแสดงผลลใน JTable ชื่อtable_3 ในหน้า Report 
	//********************************************************************************
	public void ConDB2(){    
	    Connection conn = null;
	    try {
	        // เชื่อมต่อกับฐานข้อมูล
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
	            for (int i = 0; i < colData.length; ++i){
					colData[i] = res.getObject(i+1);
	            }
	            model.addRow(colData);     
	    	}
	    	conn.close(); 
	    } catch(SQLException e) {
			System.out.println(e.getMessage());
	    } 
	}
	//********************************************************************************  
	
	//		                  เมธอด กำหนดเวลาปัจจุบันและแสดงในรูปแบบของวันที่และเวลา  
	//********************************************************************************     
	public void cureDateTime() {
		//สร้างอ็อบเจกต์ของ DateTimeFormatter ซึ่งระบุรูปแบบของวันที่และเวลาตามลำดับ
		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
		//สร้างอ็อบเจกต์ของ LocalDateTime โดยใช้เมธอด now() เพื่อรับวันที่และเวลาปัจจุบัน
		LocalDateTime now = LocalDateTime.now();
		//เซตให้ข้อความของ JLabel ชื่อlbLocalDate โดยอ้างอิงจากรูปแบบที่กำหนดไว้ใน DateTimeFormatter
		lbLocalDate.setText(dtf.format(now));
	}
	//********************************************************************************
	
	//			       เป็นเมธอด searchDatabase เมื่อเรียกใช้งานมี พารามิเอตร์เป็น searchText
	//********************************************************************************
	//     พารามิเตอร์ searchText มาจากข้อมูล JTextField ชื่อtextSearch 
	private void searchDatabasepagereport(String searchText) {
		    Connection conn = null;
		    try {
		        conn = DriverManager.getConnection(url, user, password);
		        Statement stmt = conn.createStatement();
		        
		      //การใช้เคร่องหมาย % ในการบอกให้ SQL ทราบว่า ต้องการหาข้อมูลและไม่ต้องจำเป็นต้องตรงกับทังคำ ใน Java โดยการใช้ + เพื่อเชื่อมสตริงนั้นๆ  
		      // จะเอาข้อมูลมาจากตาราง report1 
		        String sql = "SELECT * FROM report1 WHERE BILL_ID LIKE '%" 
		        + searchText + "%' OR DATE LIKE '%" 					   
		        + searchText + "%' OR PRD_ID LIKE '%" 					   
		        + searchText + "%' OR PRD_NAME LIKE '%" 				   
		        + searchText + "%' OR PRICE LIKE '%" 					   
		        + searchText + "%'";
		        
		        //ดำเนินการค้นหาข้อมูลโดยใช้ stmt.executeQuery(sql) และได้ผลลัพธ์เก็บไว้ใน ResultSet rs
		        ResultSet rs = stmt.executeQuery(sql);

		        DefaultTableModel model3 = (DefaultTableModel) table_3.getModel();
		        model3.setRowCount(0); // เคลียร์ข้อมูลเพื่อรอเซ็ทค่า

		        while (rs.next()) {
		            Object[] rowData = {
		            	rs.getInt("BILL_ID"),
		                rs.getString("DATE"),
		                rs.getInt("PRD_ID"),
		                rs.getString("PRD_NAME"),
		                rs.getInt("QUANTITY"),
		                rs.getString("PRICE")
		            };
		            
		            //: ทำการเพิ่มแถวใหม่ใน JTable โดยใช้ข้อมูลที่ดึงมาจาก ResultSet และจัดเก็บใน Object array rowData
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
		//********************************************************************************
			
		//			       เป็นเมดตอด searchDatabase1 เมื่อเรียกใช้งานมี พารามิเอตร์เป็น searchText1
		//********************************************************************************
		//     พารามิเตอร์ searchText มาจากข้อมูล textSearch1 
		 private void searchDatabasepageshop(String searchText1) {
			Connection conn = null;
				try {
					conn = DriverManager.getConnection(url, user, password);
				    Statement stmt = conn.createStatement();
				    
				    // จะเอาข้อมูลมาจากตาราง ihavecpu
				    String sql = "SELECT * FROM ihavecpu WHERE PRD_ID LIKE '%" 
				        + searchText1 + "%'" + "OR TYPE LIKE '%" 
				        + searchText1 + "%'" + "OR PRODUCTNAME LIKE '%" 
				        + searchText1 + "%'"  ;
				    ResultSet rs = stmt.executeQuery(sql);

				    DefaultTableModel model = (DefaultTableModel) table_1.getModel();
				    model.setRowCount(0); // เคลียร์ข้อมูลเพื่อรอเซ็ทค่า

				    while (rs.next()) {
				    	Object[] rowData = {
				        rs.getInt("PRD_ID"),
				        rs.getString("TYPE"),
				        rs.getString("PRODUCTNAME"),
				        rs.getInt("PRICE")
				    	};
				     //: ทำการเพิ่มแถวใหม่ใน JTable โดยใช้ข้อมูลที่ดึงมาจาก ResultSet และจัดเก็บใน Object array rowData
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
	/**
	 * Initialize the contents of the frame.
	 */
	
	private void initialize() {
		frmComkubSystem = new JFrame();
		frmComkubSystem.setTitle("IT Shop System ");
		frmComkubSystem.addWindowListener(new WindowAdapter() {                               
		// 							Event - WindowEvent
		//********************************************************************************
			@Override
			public void windowClosing(WindowEvent e) {
				// โชว์ ConfirmDialog โดยเมื่อผู้ใช้ เลือก Yes หน้าต่างที่ทำงานอยู่จะปิดลง
				int confirmed = JOptionPane.showConfirmDialog(null, "Are you sure you want to exit?", "Confirm Exit", JOptionPane.YES_NO_OPTION);
                if (confirmed == JOptionPane.YES_OPTION) {
                    frmComkubSystem.dispose();
                }
			}
		});
		//********************************************************************************
        frmComkubSystem.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frmComkubSystem.getContentPane().setBackground(Color.WHITE);
		frmComkubSystem.setBounds(100, 100, 1422, 780);
		frmComkubSystem.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		frmComkubSystem.getContentPane().setLayout(null);
		
		JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
		tabbedPane.setBounds(10, 50, 1384, 680);
		frmComkubSystem.getContentPane().add(tabbedPane);
		
				JPanel panel_1 = new JPanel();
				panel_1.setBackground(SystemColor.inactiveCaptionBorder);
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
				
				//				กดปุ่ม Enter เพื่อ Add สินค้าจาก JTextField ลง Jtable ชื่อ table_2
				//********************************************************************************
				JButton btnEnter = new JButton("Enter");
				btnEnter.setBackground(Color.YELLOW);
				btnEnter.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						if (txtPDN1.getText().isEmpty()) {
							// หากไม่มีข้อมูลจะแสดงกล่องข้อความเตือน
							JOptionPane.showMessageDialog(null, "No Item Is Selected");
						}
						else { 
							try {
								int billId =  (int) spn.getValue();
								String id = txtID1.getText();
				            	String pdn = txtPDN1.getText();
				            	double price1 = Double.parseDouble(txtPRICE1.getText());
				            
				            	//ถูกใช้เพื่อระบุข้อมูลที่จะเพิ่มในแถว โดยเรียงตามลำดับของคอลัมน์ในตาราง ตามลำดับที่กำหนดใน Object array ที่ถูกส่งเข้าไปในเมธอด addRow() ของ DefaultTableModel 
				            	DefaultTableModel model = (DefaultTableModel) table_2.getModel();
				            	model.addRow(new Object[]{billId, id, pdn, price1});
				            
				            	//คำนวณหา Subtotal, VAT, และ Total จากข้อมูลที่รับเข้ามา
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
						    	subtotal += price;
						    	vat = subtotal * VAT_RATE;
						    	total = subtotal + vat;
						    
						    	//แสดงผลลัพธ์ทั้งหมดในช่องข้อมูลที่กำหนดไว้ (txtSubtotal, txtVat, txtTotal)
						    	txtSubtotal.setText(decimalFormat.format(subtotal));
						    	txtVat.setText(decimalFormat.format(vat));
						    	txtTotal.setText(decimalFormat.format(total));
							}catch (NumberFormatException ex) {
								JOptionPane.showMessageDialog(null, "Please enter a valid numeric price.");
						    	ex.printStackTrace();
						    }
						}
					}
				});
				
				btnEnter.setBounds(508, 396, 89, 52);
				panel_1.add(btnEnter);
				//********************************************************************************
				
				//                             การค้นหาข้อมูลในหน้า Shop
				//********************************************************************************
				textSearch1 = new JTextField();
				textSearch1.addKeyListener(new KeyAdapter() {
					@Override
					public void keyReleased(KeyEvent e) {
						if (e.getKeyCode() == KeyEvent.VK_ENTER) {
							// ดึงข้อความที่ป้อนใน textSearch1 และเก็บไว้ในตัวแปร searchText
           				 	String searchText = textSearch1.getText();
           				 	//searchDatabase(searchText); เรียกใช้เมทอด searchDatabase() เพื่อค้นหาข้อมูลในฐานข้อมูล
            				searchDatabasepageshop(searchText);
            			
        				}
					}
				});
				textSearch1.setColumns(10);
				textSearch1.setBounds(10, 11, 338, 20);
				panel_1.add(textSearch1);
				
				// ปุ่มsearch1 มีการเรียกใช้เมดตอดจากsearchDatabase1
				JButton btnSearch1 = new JButton("Search");
				btnSearch1.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						//ดึงข้อความที่ป้อนใน JTextField textSearch1 และเก็บไว้ในตัวแปร searchText1
						String searchText1 = textSearch1.getText();
						//เรียกใช้เมทอด searchDatabase1() โดยส่งข้อความที่ได้จาก textSearch1 ไปเพื่อใช้ในการค้นหาข้อมูลในฐานข้อมูล
        				searchDatabasepageshop(searchText1);
					}
				});
				btnSearch1.setBounds(361, 11, 103, 20);
				panel_1.add(btnSearch1);
				//********************************************************************************
				
				JScrollPane scrollPane_1 = new JScrollPane();
				scrollPane_1.setBounds(10, 38, 488, 600);
				panel_1.add(scrollPane_1);
				
				//        				JTable table_1 - ตารางแสดงข้อมูล สินค้าในหน้า Shop
				//********************************************************************************
				table_1 = new JTable();
				scrollPane_1.setViewportView(table_1);
				table_1.addMouseListener(new MouseAdapter() {
					@Override
					public void mouseClicked(MouseEvent e) {
						//รับแถวที่ถูกเลือกของ JTable ด้วยเมทอด getSelectedRow()
						int row1 = table_1.getSelectedRow();
				        // ตรวจสอบว่ามีการเลือกแถวที่ถูกต้องหรือไม่
				        if (row1 >= 0 && row1 < table_1.getRowCount()) {
				        	//กำหนดค่าของ JTextField txtID1 ด้วยข้อมูลในคอลัมน์ที่ 0 ของแถวที่ถูกเลือกใน JTable
				            txtID1.setText(String.valueOf(table_1.getValueAt(row1, 0)));
				            //กำหนดค่าของ JTextField txtPDN1 ด้วยข้อมูลในคอลัมน์ที่ 2 ของแถวที่ถูกเลือกใน JTable
				            txtPDN1.setText(String.valueOf(table_1.getValueAt(row1, 2)));
				            //กำหนดค่าของ JTextField txtPRICE1 ด้วยข้อมูลในคอลัมน์ที่ 3 ของแถวที่ถูกเลือกใน JTable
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
				//********************************************************************************
				
				//            JCheckBox ckbMember - โดยจะได้ส่วนลด 10% หากมีการเลือก checkbox นี้         
				//********************************************************************************
				ckbMember = new JCheckBox(" Member - 10%");
				ckbMember.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						try {
							double member;
							double discount;
						    double getDiscount = 0;
						    DecimalFormat decimalFormat = new DecimalFormat("0.00");
						    
						    //หาก checkbox ถูกเลือกจะทำตามเงื่อนไข
						    if (ckbMember.isSelected()){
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
								DefaultTableModel model = (DefaultTableModel) table_2.getModel();
								model.setRowCount(0);
							}
						} catch (NumberFormatException ex) {
							JOptionPane.showMessageDialog(null, "Please Select this Checkbox After Selecting The Product ");
						    ckbMember.setSelected(false);
						}
					}
				});
				ckbMember.setBounds(768, 366, 111, 23);
				panel_1.add(ckbMember);
				//********************************************************************************
				
				//				         JButton btnClear - ล้างข้อมูลในช่องที่กำหนด
				//********************************************************************************
				JButton btnClear = new JButton("Clear");
				btnClear.setBackground(new Color(255, 70, 74));
				btnClear.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						//เชตtxtArea เป็นค่าว่าง
						txtArea.setText(null);
						//มีการเรียกใช้เมธอด cleardata()
						cleardata();
						//การซื้อขายโดนรีเฟรช
						paymentMade = false;
					}
				});
				btnClear.setBounds(607, 396, 94, 52);
				panel_1.add(btnClear);
				//********************************************************************************
				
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
				
				txtArea = new JTextArea();
				txtArea.setEditable(false);
				scrollPane_3.setViewportView(txtArea);
				
				// นำข้อมูล Bill ID ที่ได้จากเมธอด getLatestBillId() ที่สร้างไว้ และเซตค่า spinner ให้เป็นค่า +1 ของ Bill ID ที่มีอยู่อัตโนมัติ
				int latestBillId = getLatestBillId() + 1 ; 
			    spn.setValue(latestBillId);
				
				//						   JButton btnPAY - และมำตามคำสั่งเมื่อมีการกดปุ่ม
				//********************************************************************************
				JButton btnPAY = new JButton("PAY");
				btnPAY.addActionListener(new ActionListener() {
				    public void actionPerformed(ActionEvent e) {
				    	//
				        if (txtCash.getText().isEmpty()) {
				            JOptionPane.showMessageDialog(null, "Please key your cash");
				        } else if (table_2.getRowCount() == 0) {
				            JOptionPane.showMessageDialog(null, "No Product is Select");
				        } else {
							try {
								//ดึงค่าราคารวม และจำนวนเงินที่ผู้ใช้ป้อนเข้ามา
				                double totalPrice = Double.parseDouble(txtTotal.getText());
				                double cashAmount = Double.parseDouble(txtCash.getText());

				                // คำนวณหาค่าเงินทอน
				                double balance = cashAmount - totalPrice;

				                // ตรวจสอบว่าค่าเงินทอนมีการกรอกข้อมูลเข้ามาหรือไม่
				                if (balance >= 0) {
				                    // กำหนดรูปแบบในการแสดงเลขทศนิยม
				                    DecimalFormat decimalFormat = new DecimalFormat("0.00");
				                    String formattedBalance = decimalFormat.format(balance);
				                    
				                    // แสดงผลเงินทอน
				                    txtBalance.setText(formattedBalance);   
									
				                    paymentMade = true; // ตัวแปรที่เก็บค่า boolean หากมีการชำระเงินสำเร็จจะมีค่าเป็น true แล้วจึงนำตัวแปรไปใช้ในขั้นตอนอื่นๆได้
									
				                    // สร้างอ็อบเจกต์ของ DefaultTableModel เพื่อดึงข้อมูลจากตาราง table_2
				                    DefaultTableModel model = (DefaultTableModel) table_2.getModel();
				                    int rowCount = model.getRowCount();
				                    // สร้างข้อความในใบเสร็จ
				                    StringBuilder receiptText = new StringBuilder();
				                    
				                 	// ดึงค่า Bill ID และวันที่จาก Spinner 
				                    String getBill = String.valueOf(model.getValueAt(0, 0));
				                    String getDate = String.valueOf(lbLocalDate.getText());
				                    // สร้างข้อความใบเสร็จ 
			                        receiptText.append("**********************************************************************\n")
			                        		   .append("\t                      :: RECEIPT ::\n")
			                        		   .append("\t                         Bill ID ").append(getBill)        .append("\n")
			                        		   .append("\t                ").append(getDate)						 .append("\n")
			                        		   .append("**********************************************************************\n");
			                        		   
			                        
				                    // Loop เพื่อเก็บข้อมูลแต่ละแถวจากตาราง table_2
				                    for (int i = 0; i < rowCount; i++) {
				                    	String getPrdid = String.valueOf(model.getValueAt(i, 1));
				                        String getPdn = (String) model.getValueAt(i, 2);
				                        Double getPrice = (Double) model.getValueAt(i, 3);
				                     	// ต่อข้อความของข้อมูลใน StringBuilder
				                        receiptText.append(" ID : ").append(getPrdid)
				                        		   .append("  ").append(getPdn)
				                        		   .append("   ฿").append(getPrice).append("\n");
				                    }
									receiptText.append("**********************************************************************\n");
				                    // นำข้อมูลที่จำเป็นมาต่อใน StringBuilder
				                    String getDis = String.valueOf(txtDiscount.getText());
				                    String getCash = String.valueOf(txtCash.getText());
				                    String getTotal = String.valueOf(txtTotal.getText());
				                    String getBalance = String.valueOf(txtBalance.getText());
				                    receiptText.append(" Discount: \t\t\t\t฿").append(getDis).append("\n\n")
				                    		   .append(" Total:    \t\t\t\t฿").append(getTotal).append("\n\n")
				                   			   .append(" Cash:     \t\t\t\t฿").append(getCash).append("\n\n")
				                    		   .append(" Balance:     \t\t\t\t฿").append(getBalance).append("\n\n")
				                    		   .append("**********************************************************************\n")
				                   	  		   .append("\t                      :: THANK YOU ::\n");
				                   	  		   
				                    // กำหนดข้อความใบเสร็จใน JTextArea ที่ชื่อ txtArea เพื่อแสดงให้ผู้ใช้เห็น
				                    txtArea.setText(receiptText.toString());

				                    // ตรวจสอบว่า Bill ID ที่เพิ่มล่าสุดมีอยู่ในฐานข้อมูลหรือไม่
				                    int billId = (int) spn.getValue(); // โดนเก็บค่ามาจาก JSpinner spn ที่มีหน้าที่เก็บ Bill ID
				                    boolean billExists = checkBillIdExists(billId); // โดยเรียกใช้เมทอด checkBillIdExists เพื่อตรวจสอบ
				                    
									int currentValue = (int) spn.getValue();
				                    // ตรวจสอบว่า Bill ID ที่ใช้ในการจ่ายสินค้านั้นมีอยู่ในฐานข้อมูลแล้วหรือไม่
				                    if (billExists) {
										// แสดงข้อความแจ้งผู้ใช้
										JOptionPane.showMessageDialog(null, "This bill ID already exists. Please select another bill ID.");
										
				                		cleardata();
										txtArea.setText(null);
										spn.setValue(currentValue + 1);
									} else {
										// ถ้า Bill ID ไม่ซ้ำกันให้ทำการบันทึกข้อมูลลงในฐานข้อมูล
										saveDataToDatabase();
										
										//เพิ่มค่าของ Spinner ขึ้นอีก 1 เพื่อกำหนดค่าใหม่ให้กับ Bill ID ถัดไป
				                		spn.setValue(currentValue + 1);
									}
								 	
								} else {
				                	spn.setValue(latestBillId);
				                    //แจ้งผู้ใช้ในกรณีเงินทอนไม่ได้มากกว่า 0 นั่นเป็นเพราะว่ามีการกรอกเงินที่น้อยกว่าราคาสินค้าเข้ามา
				                    JOptionPane.showMessageDialog(null, "Your Cash is Insufficient.");
				                }
				             	} catch (NumberFormatException ex) {
				                // มีการดักจับข้อผิดพลาดเกี่ยวกับรูปแบบของข้อมูล
				                JOptionPane.showMessageDialog(null, "Please Key only Number");
				            }
				        }
				    }
				});
				btnPAY.setBackground(new Color(191, 255, 191));
				btnPAY.setFont(new Font("Tahoma", Font.PLAIN, 25));
				btnPAY.setBounds(768, 396, 224, 52);
				panel_1.add(btnPAY);
				
				//						JButton btnEpRcp - สั่ง Export File (ใบเสร็จ)
				//********************************************************************************
				JButton btnEpRcp = new JButton("Export Recipt");
				btnEpRcp.setBackground(Color.CYAN);
				btnEpRcp.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						// เมื่อตัวแปร paymentMade มีค่าเป็น true หรือก็คือการชำระเงินเสร็จสิ้นผ่านทุกเงื่อนไข ก็จะทำเงื่อนไขคำสั่งด้านล่างนี้
						 if (paymentMade != false) {
							 if(txtArea != null) {
								 // สร้างตัวแปร String มาเพื่อเก็บค่าของ JTextArea ชื่อtxtArea
					            String receiptContent = txtArea.getText();
					            int billId = (int) spn.getValue()-1;
								
								//กำหนดไดเรกทอรีที่ต้องการให้เก็บไฟล์ใบเสร็จ
					            File directory = new File("C:\\Users\\USER\\Documents\\Receipt");
					            // ตั้งชื่อไฟล์เป็น Receipt_<billId>.txt
					            String fileName = "Receipt_" + billId + ".txt";
					            // เรียกใช้เมทอดเพื่อบันทึกข้อมูล
					            saveReceiptToFile(directory, fileName, receiptContent); 
					           }else{
								   JOptionPane.showMessageDialog(null, "Please Complete Order First.");
							   }
					        } else {
								// หากการชำระเงินยังไม่สำเร็จจะโชว์ MessageDialog แจ้งเตือนผู้ใช้
					            JOptionPane.showMessageDialog(null, "Please Complete Order First.");
					        }
					      // หลังExport Bill เสร็จจะตั้งค่า txtArea เป็นค่าว่าง และ paymentMade = false
					      txtArea.setText(null);
					      paymentMade = false;  	
					    }
				});
				btnEpRcp.setBounds(1015, 589, 354, 45);
				panel_1.add(btnEpRcp);
				//********************************************************************************
				
				JScrollPane scrollPane_2 = new JScrollPane();
				scrollPane_2.setBounds(510, 459, 482, 179);
				panel_1.add(scrollPane_2);
				
				//        		     JTable table_2 - ตารางแสดงข้อมูลสินค้าที่ถูกเลือก ในหน้า Shop
				//********************************************************************************
				table_2 = new JTable();
				table_2.setBackground(new Color(255, 248, 220));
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
				//********************************************************************************
				
				JLabel lbbillID = new JLabel("BILL ID");
				lbbillID.setBounds(946, 45, 46, 14);
				panel_1.add(lbbillID);
				//********************************************************************************
				
				//				JLabel lblRefresh - Refresh ตารางเมื่อมีการ Click เมาส์ที่ Label นี้
				//********************************************************************************
				JLabel lblRefresh = new JLabel("Refresh");
				lblRefresh.addMouseListener(new MouseAdapter() {
					@Override
					public void mouseClicked(MouseEvent e) {
						
				    	Connection conn = null;
				    	try {
				    		//เชื่อมต่อกับฐานข้อมูล
				        	conn = DriverManager.getConnection(url, user, password);
				        	Statement stmt = conn.createStatement();
				        	String sql = "SELECT * FROM ihavecpu";
				        	
				        	//เมื่อได้ ResultSet จาก executeQuery เราจะดึงข้อมูลไปแสดงบน table_1.getModel();
				        	ResultSet rs = stmt.executeQuery(sql);
				        	
				        	//DefaultTableModel object จาก table_1.getModel() และใช้ method setRowCount(0) เพื่อล้างข้อมูลใน JTable
				        	DefaultTableModel model = (DefaultTableModel) table_1.getModel();
				        	model.setRowCount(0); // เคลียร์ข้อมูลในตาราง
				        	
				        	//จะลูป ผ่านResultSet เพื่อดึงข้อมูลแต่ละแถว แล้วนำข้อมูลดังกล่าวไปเพิ่มเป็นแถวใน JTable ด้วย method addRow()
				        	while (rs.next()) {
				            	Object[] rowData = {
				                	rs.getInt("PRD_ID"),
				                	rs.getString("TYPE"),
				                	rs.getString("PRODUCTNAME"),
				                	rs.getInt("PRICE")
				            	};
				            	model.addRow(rowData);
				        	}
				    	} catch (SQLException ex) {
				        	ex.printStackTrace();
				        	//finally โดยตรวจสอบก่อนว่า conn ไม่เท่ากับ null ก่อนที่จะปิดการเชื่อมต่อ เพื่อป้องกันการเกิด NullPointerException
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
				lblRefresh.setIcon(new ImageIcon(JavaMiniProject.class.getResource("/JavaMiniProject/img/Refresh (2).png")));
				lblRefresh.setBounds(474, 11, 24, 20);
				panel_1.add(lblRefresh);
				
				JPanel panel_4 = new JPanel();
				panel_4.setBackground(Color.DARK_GRAY);
				panel_4.setBounds(508, 11, 193, 29);
				panel_1.add(panel_4);
				//********************************************************************************
				
				this.lbLocalDate = new JLabel();
				panel_4.add(lbLocalDate);
				lbLocalDate.setForeground(Color.WHITE);
				lbLocalDate.setBackground(Color.WHITE);
				lbLocalDate.setFont(new Font("Tahoma", Font.PLAIN, 15));
				
		JPanel panel = new JPanel();
		panel.setBorder(new LineBorder(new Color(0, 0, 0)));
		panel.setBackground(SystemColor.inactiveCaptionBorder);
		tabbedPane.addTab("STORAGE", null, panel, null);
		panel.setLayout(null);
		
		JComboBox cbTYPE = new JComboBox();
		cbTYPE.setFont(new Font("Tw Cen MT Condensed", Font.BOLD, 20));
		cbTYPE.setBounds(1062, 148, 307, 49);
		cbTYPE.setModel(new DefaultComboBoxModel(new String[] {"CPU", "MAINBOARD", "GPU", "POWERSUPPLY", "MONITOR", "RAM", "SSD M.2", "MOUSE", "KEYBOARD", "COOLING SYSTEM"}));
		panel.add(cbTYPE);
		
		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setBounds(10, 38, 886, 577);
		panel.add(scrollPane);
		//********************************************************************************
		
		//						JTable table - ตารางแสดงรายการสินค้าในหน้า Storage
		//********************************************************************************
		table = new JTable();
		table.addMouseListener(new MouseAdapter() {
		    @Override
		    public void mouseClicked(MouseEvent e) {
		    	int row = table.getSelectedRow();
		        //หากมีการคลิกบนแถวที่ถูกเลือก  โค้ดจะดึงข้อมูลจาก table และแสดงในฟอร์ม
		        if (row >= 0 && row < table.getRowCount()) {
		            txtID.setText(String.valueOf(table.getValueAt(row, 0)));
		            String type = (String)  table.getValueAt(row,1);
		            cbTYPE.setSelectedItem(type);
		            txtPDN.setText(String.valueOf(table.getValueAt(row, 2)));
		            txtPRICE.setText(String.valueOf(table.getValueAt(row, 3)));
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
		//********************************************************************************
									
		//					   JButton btnDelete - ปุ่มลบข้อมูลจากตารางในฐานข้อมูล
		//********************************************************************************
		JButton btnDelete = new JButton("Delete Data");
		btnDelete.setBackground(new Color(255, 79, 83));
		btnDelete.setBounds(906, 536, 161, 49);
		btnDelete.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					Connection conn ;
					conn = (Connection) DriverManager.getConnection(url, user, password);
					java.sql.Statement stmt = conn.createStatement();
					System.out.println("DELETE  DATA-->");
					
					//สร้างคำสั่ง SQL สำหรับการลบข้อมูลจากตาราง ihavecpu โดยใช้ค่า PRD_ID ที่รับจาก TextField txtID.
					String sql = "DELETE FROM ihavecpu WHERE PRD_ID = " + txtID.getText();
					//ทำการ execute คำสั่ง SQL เพื่อลบข้อมูล.
					stmt.execute(sql) ;
					JOptionPane.showMessageDialog(null, "DELETE  PRODUCT ID :" + txtID.getText());
					txtPDN.setText(null);
					txtPRICE.setText(null);
					//รีเฟรชข้อมูล
					ConDB() ;
					System.out.print(sql);

				} catch (SQLException ex) {               
					System.out.println(ex.getMessage());
					JOptionPane.showMessageDialog(null, "No Row is Selected");
				}
			
			}
		});
		panel.add(btnDelete);
		
		//****************************************************************************
		
		//                    JButton btnAdddata - ปุ่มเพิ่มข้อมูลลงฐานข้อมูล
		//****************************************************************************
		JButton btnAdddata = new JButton("Add Data");
		btnAdddata.setBackground(new Color(140, 168, 240));
		btnAdddata.setBounds(906, 412, 161, 50);
		btnAdddata.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					//เชื่อมต่อกับฐานข้อมูล MySQL โดยใช้ JDBC โดยจะใช้ URL, username และ password ที่ได้รับเพื่อเชื่อมต่อกับฐานข้อมูล.
					Connection conn = DriverManager.getConnection(url, user, password);
					java.sql.Statement stmt = conn.createStatement();
					System.out.print("Connection");   
					
					//สร้างคำสั่ง SQL สำหรับการเพิ่มข้อมูลลงในตาราง ihavecpu โดยใช้ค่าที่ได้รับจาก TextFields และ ComboBox.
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
					JOptionPane.showMessageDialog(null, "Please Key in The Box ");//แสดง JOptionPane เพื่อแจ้งให้ผู้ใช้ทราบว่าข้อมูลถูกเพิ่มลงในฐานข้อมูล.
				}
			}
		});
		panel.add(btnAdddata);
		//****************************************************************************
		
		txtID = new JTextField();
		txtID.setBounds(1061, 83, 86, 42);
		panel.add(txtID);
		txtID.setColumns(10);
		
		txtPDN = new JTextField();
		txtPDN.setBounds(1062, 233, 307, 42);
		txtPDN.setColumns(10);
		panel.add(txtPDN);
		
		txtPRICE = new JTextField();
		txtPRICE.setBounds(1062, 329, 175, 42);
		txtPRICE.setColumns(10);
		panel.add(txtPRICE);
		
		JLabel ID = new JLabel("ID");
		ID.setFont(new Font("Tw Cen MT Condensed", Font.BOLD, 20));
		ID.setBounds(906, 83, 86, 39);
		panel.add(ID);
		
		JLabel lblProductname = new JLabel("PRODUCT NAME");
		lblProductname.setFont(new Font("Tw Cen MT Condensed", Font.BOLD, 20));
		lblProductname.setBounds(908, 238, 203, 39);
		panel.add(lblProductname);
		
		//      			JButton btnUpdate - ปุ่มแก้ไขข้อมูลในตาราง
		//****************************************************************************
		JButton btnUpdate = new JButton("Update Data");
		btnUpdate.setBackground(new Color(237, 225, 139));
		btnUpdate.setBounds(906, 473, 161, 49);
		btnUpdate.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				try {
					//เชื่อมต่อกับฐานข้อมูล MySQL โดยใช้ JDBC โดยจะใช้ URL, username และ password ที่ได้รับเพื่อเชื่อมต่อกับฐานข้อมูล.
				    Connection conn = DriverManager.getConnection(url, user, password);
				    String sql = "UPDATE ihavecpu SET TYPE = ?, PRODUCTNAME = ?, PRICE = ? WHERE PRD_ID = ?";
				    PreparedStatement pstmt = conn.prepareStatement(sql);
				    pstmt.setString(1, cbTYPE.getSelectedItem().toString());
				    pstmt.setString(2, txtPDN.getText());
				    pstmt.setString(3, txtPRICE.getText());
				    pstmt.setString(4, txtID.getText());

				    int rowsAffected = pstmt.executeUpdate();
				    //ตรวจสอบว่ามีแถวใดๆ ถูกอัปเดตหรือไม่ และแสดง JOptionPane ที่แตกต่างกันตามผลลัพธ์
				    if (rowsAffected > 0) {
				        System.out.println("Update successful");
				        JOptionPane.showMessageDialog(null, "Updated Profile ID: " + txtID.getText());
				        txtID.setText(null);
						txtPDN.setText(null);
						txtPRICE.setText(null);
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
		lblType.setBounds(906, 149, 74, 49);
		panel.add(lblType);
		//****************************************************************************
		
		//          JButton btnSearch2 - ปุ่มค้นหาข้อมูลจากฐานข้อมูล แล้วแสดงผลลงในตารางหน้า Storage
		//****************************************************************************
		JButton btnSearch2 = new JButton("Search");
		btnSearch2.setBounds(10, 11, 119, 23);
		btnSearch2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				 String searchText = JOptionPane.showInputDialog(frmComkubSystem, "Enter search keyword:");
			        searchDatabase(searchText);
			}
			private void searchDatabase(String searchText) {
			    Connection conn = null;
			    try {
			    	// เชื่อมต่อกับฐานข้อมูลผ่าน(url, user, password)
			        conn = DriverManager.getConnection(url, user, password);
			        Statement stmt = conn.createStatement();
			        //กำหนดค่า sql ให้ไปค้นหาข้อมูลจาตาราง ihavecpu
			        String sql = "SELECT * FROM ihavecpu WHERE PRD_ID LIKE '%" 
			        					+ searchText + "%'" + "OR TYPE LIKE '%" 
			        					+ searchText + "%'" + "OR PRODUCTNAME LIKE '%" 
			        					+ searchText + "%'"  ;
			        ResultSet rs = stmt.executeQuery(sql);

			        DefaultTableModel model = (DefaultTableModel) table.getModel();
			        model.setRowCount(0); // เคลียร์ข้อมูลในตารางเพื่อรอเซตข้อมูลใหม่

			        while (rs.next()) {
			            Object[] rowData = {
			                rs.getString("PRD_ID"),
			                rs.getString("TYPE"),
			                rs.getString("PRODUCTNAME"),
			                rs.getString("PRICE")
			            };
			            model.addRow(rowData);//เพิ่มข้อมูลใหม่ลงตาราง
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
		panel.add(btnSearch2);
		//****************************************************************************
		
		JLabel lbPrice = new JLabel("PRICE");
		lbPrice.setFont(new Font("Tw Cen MT Condensed", Font.BOLD, 20));
		lbPrice.setBounds(906, 332, 86, 39);
		panel.add(lbPrice);
		
		JPanel panel_2 = new JPanel();
		panel_2.setBackground(SystemColor.inactiveCaptionBorder);
		tabbedPane.addTab("REPORT", null, panel_2, null);
		panel_2.setLayout(null);
		
		JScrollPane scrollPane_4 = new JScrollPane();
		scrollPane_4.setBounds(10, 55, 1045, 523);
		panel_2.add(scrollPane_4);
		
		// 						JTable table_3 - ตารางสินค้าที่ขายได้ในหน้า Report
		//****************************************************************************
		table_3 = new JTable();
		table_3.setBackground(new Color(255, 255, 204));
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
		//****************************************************************************
		
		//            JTextField textSearch3 - textField สำหรับให้ผู้ใช้ค้นหาสินค้า
		//****************************************************************************
		textSearch3 = new JTextField();
		textSearch3.setToolTipText("");
		textSearch3.addKeyListener(new KeyAdapter() {
			@Override
			public void keyReleased(KeyEvent e) { // โดยใช้ KeyEvent
				if (e.getKeyCode() == KeyEvent.VK_ENTER) { // เมื่อมีกดปุ่มEnter
            		String searchText = textSearch3.getText(); //สร้างตัวแปรมารอรับค่าจาก textFeild
            		searchDatabasepagereport(searchText); // เรียกใช้เมธอด และส่งค่าตัวแปรเข้าไป
        		}
			}
		});
		textSearch3.setBounds(10, 24, 506, 20);
		panel_2.add(textSearch3);
		textSearch3.setColumns(10);
		//****************************************************************************
		
		//          JButton btnSearch3 - ปุ่มค้นหาจากข้อความใน textField
		//****************************************************************************
		JButton btnSearch3 = new JButton("Search");
		btnSearch3.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String searchText = textSearch3.getText();
        		searchDatabasepagereport(searchText);
			}
		});  
		//****************************************************************************
		
		JLabel lblTotalOfSales = new JLabel("Total Of Sales");
		lblTotalOfSales.setFont(new Font("Tw Cen MT Condensed", Font.PLAIN, 20));
		lblTotalOfSales.setBounds(1065, 241, 100, 28);
		panel_2.add(lblTotalOfSales);
		
		JLabel lblPleseselect = new JLabel("PleaseSelect ");
		lblPleseselect.setFont(new Font("Tw Cen MT", Font.PLAIN, 20));
		lblPleseselect.setBounds(1065, 62, 200, 31);
		panel_2.add(lblPleseselect);
		
		JLabel lbinput = new JLabel("Your Data");
		lbinput.setFont(new Font("Tw Cen MT Condensed", Font.PLAIN, 20));
		lbinput.setBounds(1065, 154, 100, 31);
		panel_2.add(lbinput);
		
		btnSearch3.setBounds(526, 24, 116, 20);
		panel_2.add(btnSearch3);
		//**************************************************************************************************
		
		//				JComboBox comboBox - ComboBox ในการเลือกการสรุปยอดรายการสินค้า(สินค้าต่อชิ้น, สินค้ารายวัน)
		//**************************************************************************************************
		comboBox = new JComboBox();
		comboBox.addItemListener(new ItemListener() {
			public void itemStateChanged(ItemEvent e) {
				
				DecimalFormat formatter = new DecimalFormat("#,##0.00");
				if (e.getStateChange() == ItemEvent.SELECTED) {
					//ถ้าเลือกในอินเดกที่1 จะทำคำสั่งข้างล่าง
				    if (comboBox.getSelectedIndex() == 1) {
				        try {
				            String productId = JOptionPane.showInputDialog(null, "Enter Product ID:");
				            if (productId == null || productId.isEmpty()) {
				                JOptionPane.showMessageDialog(null, "Please enter a valid product ID.");
				                return; // ออกจากเมธอดถ้าไม่มีค่าหรือว่างเปล่า
				            }
				            txtipData.setText(String.valueOf(productId));
				            
				            // ทำการค้นหาสินค้าในตาราง table_3 และสรุปยอดขาย
				            int totalQty = 0;
				            double totSum = 0;
							
				            // loop หาสินค้าที่ตรงกับไอดีที่กรอก
				            for (int i = 0; i < table_3.getRowCount(); i++) {
				                Object productIdInTable = table_3.getValueAt(i, 2); // ในแต่ละรอบของลูป โค้ดจะเข้าถึงค่าของ Product ID ที่อยู่ในคอลัมน์ที่ 2 ของตารางและเปรียบเทียบกับค่า Product ID ที่ผู้ใช้ป้อนเข้ามา
				                if (productId.equals(productIdInTable.toString())) { //หากค่า Product ID ในตารางตรงกับค่าที่ผู้ใช้ป้อน จะเป็นจริง โดยโค้ดในบล็อกเงื่อนไขจะถูกทำงาน
									int quantitySold = (int) table_3.getValueAt(i, 4); //ดึงข้อมูล quantity 
				                    totalQty += quantitySold; //ลูปไปเจอตรงกับผลลัพท์ที่กรอก 
				                    Double price = Double.valueOf(table_3.getValueAt(i, 5).toString()); // ดึงข้อมูล price ถ้าข้อมูลที่อินพุตตรงกับข้อมูลในตาราง totSum = price;
				                    totSum = price; 
				                }
				            }
				            // เอาจำนวนสินค้าที่ขายได้*ราคาสินค้า
				            double lastTotal = totSum * totalQty;
				            // ให้โชว์ค่าในช่องข้อมูลต่างๆๆ
				            txtQty.setText(String.valueOf(totalQty));
				            txtSumOfPd.setText(formatter.format(lastTotal));
				            comboBox.setSelectedItem("");
				            
				            if (totalQty == 0) {
    							JOptionPane.showMessageDialog(null, "Product ID " + productId + " Not found!");
    							txtipData.setText("");
    							comboBox.setSelectedItem("");
    							txtSumOfPd.setText("");
    							txtQty.setText("");
    							return; // ออกจากคำสั่งถ้าไม่พบ Product ID ในตาราง
							}
							
						} catch (NumberFormatException ex) {
				            ex.printStackTrace();
				            JOptionPane.showMessageDialog(null, "Invalid input. Please enter a valid product ID.");
				            txtipData.setText("");
				        }
				        //ถ้าเลือกในอินเดกที่2 จะทำคำสั่งข้างล่าง
				    } else if (comboBox.getSelectedIndex() == 2) {
				        try {
				            String selectedDateStr = JOptionPane.showInputDialog(null, "Enter Sale Date (yyyy-MM-dd):");
				            
				            if (selectedDateStr == null || selectedDateStr.isEmpty()) {
				                JOptionPane.showMessageDialog(null, "Please enter a valid date.");
				                return; // ออกจากคำสั่งถ้าไม่มีค่าหรือว่างเปล่า
				            }
				            
				            txtipData.setText(String.valueOf(selectedDateStr));//เก็บวันที่จากยูเซอร์ที่กรอกเข้ามา

				            // ทำการค้นหาสินค้าในตาราง table_3 และสรุปยอดขาย
				            int totalQty = 0;
				            double totSum = 0;

				            // loop หาสินค้าที่ตรงกับวันที่ที่กรอก
				            for (int i = 0; i < table_3.getRowCount(); i++) {
				                Object dateInTable = table_3.getValueAt(i, 1); //// ในแต่ละรอบของลูป โค้ดจะเข้าถึงค่าของ DATE ที่อยู่ในคอลัมน์ที่ 1 ของตารางและเปรียบเทียบกับค่า DATE ที่ผู้ใช้ป้อนเข้ามา
				                if (selectedDateStr.equals(dateInTable.toString())) {
				                    int quantitySold = (int) table_3.getValueAt(i, 4); // 
				                    totalQty += quantitySold;
				                    Double price = Double.valueOf(table_3.getValueAt(i, 5).toString()); //ในแต่ละรอบของลูป โค้ดจะเข้าถึงค่าของ DATE ที่อยู่ในคอลัมน์ที่ 5 ของตารางและ+ราคาที่ตรงกับวันที่นี้ไปเรื่อยๆๆ
				                    totSum += price;
				                }
				            }
				            // ราคาของสินค้าที่ขายได้ในวันที่นั้น
				            double lastTotal = totSum;
				            
							// ให้แสดงผลในช่องต่างๆๆ
							txtQty.setText(String.valueOf(totalQty));
							txtSumOfPd.setText(formatter.format(lastTotal));
				            comboBox.setSelectedItem("");
				            
				            //ถ้าไม่เจอวันที่ ที่ตรงกับตารางให้ทำตามข้างล่าง
							if (totalQty == 0) {
    							JOptionPane.showMessageDialog(null, "Date " + selectedDateStr + " Not found!");
    							txtipData.setText("");
    							comboBox.setSelectedItem("");
    							txtSumOfPd.setText("");
    							txtQty.setText("");
    							return; // ออกจากคำสั่ง
							}
						} catch (NumberFormatException ex) {
				            ex.printStackTrace();
				            JOptionPane.showMessageDialog(null, "Invalid input. Please enter a valid date.");
				            txtipData.setText("");
				        }
				    } else {
				    	comboBox.setSelectedItem("");
				    }
				}				
			}
		});
		comboBox.setModel(new DefaultComboBoxModel(new String[] {"", "Summary Of Each Product", "Daily Sales"}));
		comboBox.setBounds(1065, 104, 200, 25);
		panel_2.add(comboBox);
		//**************************************************************************************************
		
		txtSumOfPd = new JTextField();
		txtSumOfPd.setEditable(false);
		txtSumOfPd.setBounds(1189, 242, 180, 31);
		panel_2.add(txtSumOfPd);
		txtSumOfPd.setColumns(10);
		//**************************************************************************************************
		
		//									JButton btncnRct - ปุ่มยกเลิกใบเสร็จ
		//**************************************************************************************************
		JButton btncnRct = new JButton("Cancel Receipt");
		btncnRct.setBackground(new Color(255, 128, 128));
		btncnRct.setFont(new Font("Tw Cen MT Condensed", Font.PLAIN, 20));
		btncnRct.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String inputBillId = JOptionPane.showInputDialog(null, "Enter Bill ID:"); //สร้างตัวแปรมารับค่า Input Bill ID ที่ต้องการลบจากผู้ใช้
        
        		// ตรวจสอบว่าผู้ใช้มีการป้อน Input หรือช่อง Input ไม่เป็นค่าว่าง
        		if (inputBillId != null && !inputBillId.isEmpty()) {
            		try {
                		// แปลง inputBillId เป็น integer
                		int billId = Integer.parseInt(inputBillId);

                		// ทำการเชื่อมต่อฐานข้อมูล
                		Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/ihavecpu", "root", "1234");

                		// สร้างคำสั่ง SQL เพื่อลบข้อมูลที่มี bill id ที่ตรงกับ inputBillId
                		String deleteQuery = "DELETE FROM report1 WHERE BILL_ID = ?";
                		PreparedStatement pstmt = conn.prepareStatement(deleteQuery);
                		pstmt.setInt(1, billId);

                		// ทำการลบข้อมูล
                		int rowsAffected = pstmt.executeUpdate();
                
                		// ตรวจสอบว่ามีการลบข้อมูลหรือไม่
                		if (rowsAffected > 0) {
                    		JOptionPane.showMessageDialog(null, "Receipt with Bill ID " + billId + " has been canceled successfully.");
                		} else {
                    	JOptionPane.showMessageDialog(null, "No receipt found with Bill ID " + billId + ".");
                		}

                		// ปิดการเชื่อมต่อและคำสั่ง PreparedStatement
                		pstmt.close();
                		conn.close();
            		} catch (NumberFormatException ex) {
               	 		JOptionPane.showMessageDialog(null, "Invalid Bill ID. Please enter a valid integer value.");
            		} catch (SQLException ex) {
                		ex.printStackTrace();
                		
            		}
        		}
			}
		});
		btncnRct.setBounds(846, 591, 209, 47);
		panel_2.add(btncnRct);
		
		txtipData = new JTextField();
		txtipData.setEditable(false);
		txtipData.setColumns(10);
		txtipData.setBounds(1189, 154, 180, 31);
		panel_2.add(txtipData);
		
		JLabel lblTotalOfQuantity = new JLabel("Total Of Quantity");
		lblTotalOfQuantity.setFont(new Font("Tw Cen MT Condensed", Font.PLAIN, 20));
		lblTotalOfQuantity.setBounds(1065, 198, 114, 28);
		panel_2.add(lblTotalOfQuantity);
		
		txtQty = new JTextField();
		txtQty.setEditable(false);
		txtQty.setColumns(10);
		txtQty.setBounds(1189, 199, 180, 31);
		panel_2.add(txtQty);
		//**************************************************************************************************
		
		// 						JLabel lblRefresh3 - Refresh ตารางเมื่อมีการ Click เมาส์ที่ Label นี้
		//**************************************************************************************************
		JLabel lblRefresh3 = new JLabel("");
		lblRefresh3.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				Connection conn = null;
		    	try {
		    		// เราจะทำการเชื่อมต่อกับฐานข้อมูลก่อน โดยใช้ DriverManager.getConnection(url, user, password) เมื่อเชื่อมต่อสำเร็จจะได้ Connection object ที่ชื่อ conn
		        	conn = DriverManager.getConnection(url, user, password);
		        	Statement stmt = conn.createStatement();
		        	String sql = "SELECT * FROM report1"; 
		        	
		        	//เมื่อได้ ResultSet จาก executeQuery() แล้ว เราจะดึงข้อมูลที่ได้ไปแสดงบน table_3 โดยการสร้าง
		        	ResultSet rs = stmt.executeQuery(sql);
		        	
		        	//DefaultTableModel object จาก table_3.getModel() และใช้ method setRowCount(0) เพื่อล้างข้อมูลใน JTable
		        	DefaultTableModel model = (DefaultTableModel) table_3.getModel();
		        	model.setRowCount(0); // Clear table
		        	
		        	//จะลูป ผ่านResultSet เพื่อดึงข้อมูลแต่ละแถว แล้วนำข้อมูลดังกล่าวไปเพิ่มเป็นแถวใน JTable ด้วย method addRow()
		        	while (rs.next()) {
		            	Object[] rowData = {
		            		rs.getInt("BILL_ID"),
				            rs.getString("DATE"),
				            rs.getInt("PRD_ID"),
				            rs.getString("PRD_NAME"),
				            rs.getInt("QUANTITY"),
				            rs.getString("PRICE")
		            	};
		            	model.addRow(rowData);
		        	}
		    	} catch (SQLException ex) {
		        	ex.printStackTrace();
		        	//finally โดยตรวจสอบก่อนว่า conn ไม่เท่ากับ null ก่อนที่จะปิดการเชื่อมต่อ เพื่อป้องกันการเกิด NullPointerException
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
		lblRefresh3.setIcon(new ImageIcon(JavaMiniProject.class.getResource("/JavaMiniProject/img/Refresh (2).png")));
		lblRefresh3.setBounds(1031, 25, 24, 20);
		panel_2.add(lblRefresh3);
		//**************************************************************************************************
		
		JLabel lblINTEL = new JLabel("");
		lblINTEL.setBounds(524, 11, 100, 50);
		frmComkubSystem.getContentPane().add(lblINTEL);
		lblINTEL.setIcon(new ImageIcon(JavaMiniProject.class.getResource("/JavaMiniProject/img/INTEL.png")));
		
		JLabel lblNewLabel_3 = new JLabel("J&P HAVE GPU");
		lblNewLabel_3.setForeground(Color.RED);
		lblNewLabel_3.setFont(new Font("Tw Cen MT Condensed", Font.PLAIN, 40));
		lblNewLabel_3.setBounds(43, 11, 257, 28);
		frmComkubSystem.getContentPane().add(lblNewLabel_3);
		
		JLabel lblINTEL_1 = new JLabel("");
		lblINTEL_1.setBounds(639, 11, 100, 50);
		frmComkubSystem.getContentPane().add(lblINTEL_1);
		lblINTEL_1.setIcon(new ImageIcon(JavaMiniProject.class.getResource("/JavaMiniProject/img/AMD.png")));
		
		JLabel lblINTEL_2 = new JLabel("");
		lblINTEL_2.setBounds(758, 11, 100, 50);
		frmComkubSystem.getContentPane().add(lblINTEL_2);
		lblINTEL_2.setIcon(new ImageIcon(JavaMiniProject.class.getResource("/JavaMiniProject/img/ASUS.png")));
		
		JLabel lblINTEL_3 = new JLabel("");
		lblINTEL_3.setBounds(891, 11, 100, 50);
		frmComkubSystem.getContentPane().add(lblINTEL_3);
		lblINTEL_3.setIcon(new ImageIcon(JavaMiniProject.class.getResource("/JavaMiniProject/img/CORSAIR.png")));
		
		JLabel lblINTEL_4 = new JLabel("");
		lblINTEL_4.setBounds(1019, 11, 100, 50);
		frmComkubSystem.getContentPane().add(lblINTEL_4);
		lblINTEL_4.setIcon(new ImageIcon(JavaMiniProject.class.getResource("/JavaMiniProject/img/GIGABITE.png")));
		
		JLabel lblINTEL_4_1 = new JLabel("");
		lblINTEL_4_1.setBounds(1143, 11, 100, 50);
		frmComkubSystem.getContentPane().add(lblINTEL_4_1);
		lblINTEL_4_1.setIcon(new ImageIcon(JavaMiniProject.class.getResource("/JavaMiniProject/img/MSI.png")));
		
		JLabel lblINTEL_4_2 = new JLabel("");
		lblINTEL_4_2.setBounds(1265, 11, 100, 50);	
		frmComkubSystem.getContentPane().add(lblINTEL_4_2);
		lblINTEL_4_2.setIcon(new ImageIcon(JavaMiniProject.class.getResource("/JavaMiniProject/img/KING.png")));
		
	}
}
