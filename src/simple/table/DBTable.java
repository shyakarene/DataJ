package simple.table;

import java.awt.BorderLayout;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import simple.MainWindow;
import simple.query.DBQuery;

@SuppressWarnings("serial")
public class DBTable extends JPanel {

	
	private MainWindow mainWindow;
	
	private JTable resultTable;
	private DefaultTableModel tableModel;
	
	
	public void init( MainWindow mainWindow ) {
		this.mainWindow = mainWindow;
	}
	
	
	public void buildGUI() {
		
		
		this.setLayout(new BorderLayout());
        this.setBorder(BorderFactory.createTitledBorder("Query Result"));

        tableModel = new DefaultTableModel();
        resultTable = new JTable(tableModel);
        resultTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JScrollPane resultScrollPane = new JScrollPane(resultTable);

        add(resultScrollPane, BorderLayout.CENTER);
	}
	// create GUI
	
	
	public void enableComponents() {
		
		tableModel.setRowCount(0);
        tableModel.setColumnCount(0);
        
        this.resultTable.setEnabled(true);
        
	}
	
	public void disableComponents() {
		
		tableModel.setRowCount(0);
        tableModel.setColumnCount(0);
        
        this.resultTable.setEnabled(false);
        
	}
	
	
	public void clearTable() {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            tableModel.setColumnCount(0);
            mainWindow.setStatus("");
        });
	}
	// clear table
	
	public void emptyResult( DBQuery dbQuery, Statement stmt) {
		
		int updateCount = 0;
		try {
			updateCount = stmt.getUpdateCount();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		int count = updateCount;
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            tableModel.setColumnCount(0);
            String infoText = "Status: Query executed successfully. Affected rows: " + count;
            dbQuery.setInfo(infoText);
            mainWindow.setStatus(infoText);
        });
	}
	// empty result
	
	
	public void fillTable( DBQuery dbQuery, Statement stmt ) {
		
		try (ResultSet rs = stmt.getResultSet()) {
			
            ResultSetMetaData rsmd = rs.getMetaData();
            int columnCount = rsmd.getColumnCount();

            // Get column names
            Vector<String> columnNames = new Vector<>();
            for (int i = 1; i <= columnCount; i++) {
                columnNames.add(rsmd.getColumnLabel(i));
            }

            // Get row data
            Vector<Vector<Object>> data = new Vector<>();
            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.add(rs.getObject(i));
                }
                data.add(row);
            }

            // Update JTable on EDT
            SwingUtilities.invokeLater(() -> {
                tableModel.setDataVector(data, columnNames);
                String infoText = "Status: Query executed successfully. Rows returned: " + data.size();
                dbQuery.setInfo(infoText);
                mainWindow.setStatus(infoText);
            });
            
        } catch (SQLException e) {
			// TODO Auto-generated catch block
        	SwingUtilities.invokeLater(() -> {
        		String infoText = "Status: Query Execution Error!";
        		dbQuery.setInfo(infoText);
                mainWindow.setStatus(infoText);
                JOptionPane.showMessageDialog(
                		mainWindow, "SQL Error: " + e.getMessage(), "Query Error", JOptionPane.ERROR_MESSAGE);
            });
		}
		
	}
	// fill table
	
	
}
