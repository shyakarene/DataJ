package simple.connector;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import simple.MainWindow;
import simple.query.DBQuery;
import simple.table.DBTable;
import simple.tree.DBTree;

@SuppressWarnings("serial")
public class DBConnectorDialog extends JDialog{
	
	
	private MainWindow mainWindow;
	private DBConnector dbConnector;
	private DBTree dbTree;
	private DBQuery dbQuery;
	private DBTable dbTable;
	
	
	private JComboBox<String> dbTypeCombo;
    private JTextField hostField;
    private JTextField portField;
    
    private JTextField userField;
    private JPasswordField passField;
    
    private JButton connectButton;
    
    private JComboBox<String> dbCombo;
    
    
    private String dbType;
	
	
	public DBConnectorDialog( MainWindow mainWindow, DBConnector dbConnector,
			DBTree dbTree, DBQuery dbQuery, DBTable dbTable) {
		
		this.mainWindow = mainWindow;
		this.dbConnector = dbConnector;
		this.dbTree = dbTree;
		this.dbQuery = dbQuery;
		this.dbTable = dbTable;
		
		this.dbType = "";
		
		
    	
		buildGUI();
		
		
		if(dbConnector.getActiveConnection() != null ) {
			try {
				if(!dbConnector.getActiveConnection().isClosed()) {
					dbConnector.getActiveConnection().close();
				}
			} catch (SQLException e) {
				SwingUtilities.invokeLater(() -> {
                    mainWindow.setStatus(" Status: Query Execution Error!");
                    JOptionPane.showMessageDialog(
                    		mainWindow, "SQL Error: " + e.getMessage(), "Query Error", JOptionPane.ERROR_MESSAGE);
                });
			}
			dbConnector.setActiveConnection(null);
		}
		
		dbTree.disableComponents();
    	dbQuery.disableComponents();
    	dbTable.disableComponents();
    	
	}
	
	private void buildGUI() {
		
		this.setModalityType(ModalityType.TOOLKIT_MODAL);
		
		JPanel p = new JPanel(new GridBagLayout());
		p.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createTitledBorder("Database Connection"),
				BorderFactory.createEmptyBorder(5, 5, 5, 5)));

		dbTypeCombo = new JComboBox<>(new String[] { "PostgreSQL", "MariaDB" });
		dbTypeCombo.addActionListener(e -> updateDefaultPort());

		hostField = new JTextField("localhost", 15);
		portField = new JTextField("5432", 15); // Default PostgreSQL port

		userField = new JTextField("postgres", 15);
		passField = new JPasswordField(15);

		connectButton = new JButton("Connect");
		connectButton.addActionListener(e -> connectDatabaseServer());
		
		
		dbCombo = new JComboBox<String>();
		dbCombo.addActionListener( e -> connectDatabase());
		

		int row = 0;
		addRow(p, row++, "DB : ", dbTypeCombo);
		addRow(p, row++, "Host : ", hostField);
		addRow(p, row++, "Port : ", portField);
		addRow(p, row++, "User : ", userField);
		addRow(p, row++, "Password : ", passField);

		// Button row, placed in the right-hand column
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 1;
		gbc.gridy = row++;
		gbc.anchor = GridBagConstraints.EAST;
		gbc.insets = new Insets(10, 5, 5, 5);
		p.add(connectButton, gbc);
		
		addRow(p, row++, "Databases : ", dbCombo);

		this.add(p);
		this.pack();
		this.setLocationRelativeTo(mainWindow);
	    
		
		
	}
	// build GUI
	
	
	
	private void addRow(JPanel panel, int row, String labelText, JComponent field) {

		GridBagConstraints gbc = new GridBagConstraints();
		
		gbc.gridy = row;
		gbc.insets = new Insets(4, 5, 4, 5);

		// Column 0: label
		gbc.gridx = 0;
		gbc.anchor = GridBagConstraints.WEST;
		gbc.weightx = 0;
		gbc.fill = GridBagConstraints.NONE;
		
		panel.add(new JLabel(labelText), gbc);

		// Column 1: input, stretches to fill the width
		gbc.gridx = 1;
		gbc.weightx = 1.0;
		gbc.fill = GridBagConstraints.HORIZONTAL;
		
		panel.add(field, gbc);
	}
	
	
	
	private void updateDefaultPort() {
		
        String selectedDb = (String) dbTypeCombo.getSelectedItem();
        
        if ("PostgreSQL".equalsIgnoreCase(selectedDb)) {
        	
            portField.setText("5432");
            if (userField.getText().equalsIgnoreCase("root")) {
            	userField.setText("postgres");
            }
        }
        else if ("MySQL".equalsIgnoreCase(selectedDb) || "MariaDB".equalsIgnoreCase(selectedDb)) {
            
        	portField.setText("3306");
            if (userField.getText().equalsIgnoreCase("postgres")) {
            	userField.setText("root");
            }
        }
    }
	// udate default port
	
	
	
	
	private void connectDatabaseServer() {
		DBConnectorDialog dialog = this;
		
		
	    dbType = (String) dbTypeCombo.getSelectedItem();
	    String host = hostField.getText().trim();
	    String port = portField.getText().trim();
	    String user = userField.getText().trim();
	    String password = new String(passField.getPassword());
	
	    String jdbcUrl = "";
	
	    switch (dbType) {
	        case "PostgreSQL":
	            jdbcUrl = "jdbc:postgresql://" + host + ":" + port + "/postgres";
	            break;
	        case "MySQL":
	            jdbcUrl = "jdbc:mysql://" + host + ":" + port
	            + "?useSSL=false&allowPublicKeyRetrieval=true";
	            break;
	        case "MariaDB":
	            jdbcUrl = "jdbc:mariadb://" + host + ":" + port;
	            break;
	    }
	
	    
	    Connection conn = null;
		try {
            conn = DriverManager.getConnection(jdbcUrl, user, password);
            connectButton.setEnabled(false);

            if(dbType.equalsIgnoreCase("PostgreSQL")) {
            	loadMySqlDatabases(conn);
            }
            else {
            	loadMySqlDatabases(conn);
            }
            
            
        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> {
            	JOptionPane.showMessageDialog(
                		dialog, "Connection Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            });
        }
		finally {
			if(conn != null ) {
				try {
					conn.close();
				} catch (SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
		}
	    
	}
	// connect database server
	
	
	private void loadMySqlDatabases( Connection conn) {
		
		dbCombo.removeAllItems();
		dbCombo.addItem("--- Select Database ---");
		
		try {
			DatabaseMetaData metaData = conn.getMetaData();
			ResultSet catalogs = metaData.getCatalogs();
			while(catalogs.next()) {
				
				String dName = catalogs.getString("TABLE_CAT");
				if( dName != null && !dName.isEmpty() ) {
					dbCombo.addItem(dName);
				}
				
			}
			catalogs.close();
			
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}
	// load databases
	
	
	private void connectDatabase() {
		DBConnectorDialog dialog = this;
		String dbName = (String)dbCombo.getSelectedItem();
		if(!dbName.equalsIgnoreCase("--- Select Database ---")) {
			
			
			String host = hostField.getText().trim();
	        String port = portField.getText().trim();
	        String user = userField.getText().trim();
	        String password = new String(passField.getPassword());

	        String jdbcUrl = "";

	        switch (dbType) {
	            case "PostgreSQL":
	                jdbcUrl = "jdbc:postgresql://" + host + ":" + port + "/" + dbName;
	                break;
	            case "MySQL":
	                jdbcUrl = "jdbc:mysql://" + host + ":" + port + "/" + dbName
	                + "?useSSL=false&allowPublicKeyRetrieval=true&allowMultiQueries=true";
	                break;
	            case "MariaDB":
	                jdbcUrl = "jdbc:mariadb://" + host + ":" + port + "/" + dbName + "?allowMultiQueries=true";
	                break;
	        }

	        
	        try {
                mainWindow.setStatus(" Status: Connecting to " + dbType + "...");
                dbConnector.setActiveConnection(DriverManager.getConnection(jdbcUrl, user, password));
                dbConnector.setDBName(dbName);
    			dbConnector.setDBType(dbType);

                SwingUtilities.invokeLater(() -> {
                	
                	mainWindow.setStatus(" Status: Connected to " + dbName + " (" + dbType + ")");
                	
                	dbTree.enableComponents();
                	dbQuery.enableComponents();
                	dbTable.enableComponents();

                	dialog.dispose();
                	if( dbType.equalsIgnoreCase("PostgreSQL")) {
                		dbTree.loadPostgreSQLDatabaseMetadata();
                	}
                	else if( dbType.equalsIgnoreCase("MySQL") || dbType.equalsIgnoreCase("MariaDB") ) {
                		dbTree.loadMariaDBDatabaseMetadata();
                	}
                    
                });
                
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                	mainWindow.setStatus(" Status: Connection Failed!");
                    JOptionPane.showMessageDialog(
                    		dialog, "Connection Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
			
		}
	}
	// connect database
	
	
	

}
