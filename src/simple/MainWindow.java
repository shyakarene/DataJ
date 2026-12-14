package simple;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JSplitPane;

import simple.connector.DBConnector;
import simple.connector.DBConnectorDialog;
import simple.query.DBQuery;
import simple.table.DBTable;
import simple.tree.DBTree;

@SuppressWarnings("serial")
public class MainWindow extends JFrame {
	
	
	private DBConnector dbConnector;
	private DBTree dbTree;
	private DBQuery dbQuery;
	private DBTable dbTable;

    
    private JLabel statusLabel;

    
    public MainWindow() {
    	
    	this.addWindowListener(new WindowListener() {

			@Override
			public void windowOpened(WindowEvent e) {
				
			}

			@Override
			public void windowClosing(WindowEvent e) {
				close();
			}

			@Override
			public void windowClosed(WindowEvent e) {
				// TODO Auto-generated method stub
				
			}

			@Override
			public void windowIconified(WindowEvent e) {
				// TODO Auto-generated method stub
				
			}

			@Override
			public void windowDeiconified(WindowEvent e) {
				// TODO Auto-generated method stub
				
			}

			@Override
			public void windowActivated(WindowEvent e) {
				// TODO Auto-generated method stub
				
			}

			@Override
			public void windowDeactivated(WindowEvent e) {
				// TODO Auto-generated method stub
				
			}
    		
    	});
    	
        setTitle("DataJ - a simple database manager");
        setSize(1100, 700);
        
        setLocationRelativeTo(null);
        
        
        this.dbConnector = new DBConnector();
        this.dbTree = new DBTree();
        this.dbQuery = new DBQuery();
        this.dbTable = new DBTable();
        
        this.dbTree.init(this, this.dbConnector, this.dbQuery, this.dbTable);
        this.dbQuery.init(this, this.dbConnector, this.dbTable);
        this.dbTable.init(this);
        
        this.dbTree.buildGUI();
        this.dbQuery.buildGUI();
        this.dbTable.buildGUI();
        

        buildGUI();
    }

    private void buildGUI() {
    	MainWindow mainWindow = this;
    	
    	
    	JMenuBar menuBar = new JMenuBar();
    	JMenu connectionMenu = new JMenu("Connection");
    	
    	JMenuItem newConnectionMenuItem = new JMenuItem("New Connection");
    	newConnectionMenuItem.addActionListener(new ActionListener() {
    		public void actionPerformed(ActionEvent e) {
    			new DBConnectorDialog(
    					mainWindow, mainWindow.dbConnector, mainWindow.dbTree,
    					mainWindow.dbQuery, mainWindow.dbTable).setVisible(true);
    		}
    	});
    	
    	JMenuItem exitMenuItem = new JMenuItem("Exit");
    	exitMenuItem.addActionListener( e -> close());
    	
    	connectionMenu.add(newConnectionMenuItem);
    	connectionMenu.add(exitMenuItem);
    	menuBar.add(connectionMenu);
        
    	
    	
        JSplitPane rightSplitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, this.dbQuery, this.dbTable);
        rightSplitPane.setResizeWeight(0.30);

        
        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, this.dbTree, rightSplitPane);
        mainSplitPane.setResizeWeight(0.01);

        
        statusLabel = new JLabel(" Status: Disconnected");
        statusLabel.setBorder(BorderFactory.createEtchedBorder());

        
        getContentPane().setLayout(new BorderLayout());
        this.setJMenuBar(menuBar);
        getContentPane().add(mainSplitPane, BorderLayout.CENTER);
        getContentPane().add(statusLabel, BorderLayout.SOUTH);
    }
    // build GUI

  
    
    public void setStatus( String message ) {
    	this.statusLabel.setText(message);
    }
    // set status
    
    
    
    private void close() {
    	
    	dbConnector.close();
		System.exit(0);
		
    }

}