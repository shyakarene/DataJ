package simple.connector;

import java.sql.Connection;
import java.sql.SQLException;

import javax.swing.JPanel;

@SuppressWarnings("serial")
public class DBConnector extends JPanel {
	
	
    private Connection activeConnection;
    private String dbType = "";
    private String dbName = "";
    
	
	
	
	public Connection getActiveConnection() {
    	return this.activeConnection;
    }
    
    public void setActiveConnection(Connection connection) {
    	this.activeConnection = connection;
    }
	
    
    
	
	public String getDBName() {
		return this.dbName;
	}
	
	public void setDBName(String name) {
		this.dbName = name;
	}
	
	public String getDBType() {
		return this.dbType;
	}
	
	public void setDBType( String type) {
		this.dbType = type;
	}
	
	
	
	public void close() {
		
		if(activeConnection != null ) {
			try {
				if(!activeConnection.isClosed()) {
					activeConnection.close();
				}
			} catch (SQLException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
			activeConnection = null;
		}
		
	}
	
    
}
