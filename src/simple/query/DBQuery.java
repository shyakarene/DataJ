package simple.query;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;
import javax.swing.JToolBar;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

import simple.MainWindow;
import simple.connector.DBConnector;
import simple.table.DBTable;

@SuppressWarnings("serial")
public class DBQuery extends JPanel {
	
	
	private MainWindow mainWindow;
	private DBConnector dbConnector;
	private DBTable dbTable;
	
	
	private JTextPane sqlInput;
	private JButton clearButton;
    private JButton executeButton;
    private JLabel statusLabel;
    
    
    private static final Set<String> SQL_KEYWORDS = new HashSet<>(Arrays.asList(
    		"SELECT", "FROM", "WHERE", "INSERT", "INTO", "VALUES", "UPDATE", "SET",
    	    "DELETE", "CREATE", "TABLE", "ALTER", "DROP", "JOIN", "INNER", "LEFT",
    	    "RIGHT", "OUTER", "FULL", "ON", "GROUP", "BY", "ORDER", "HAVING", "LIMIT",
    	    "AND", "OR", "NOT", "NULL", "IS", "IN", "LIKE", "AS", "DISTINCT", "UNION",
    	    "ALL", "EXISTS", "BETWEEN", "CASE", "WHEN", "THEN", "ELSE", "END",
    	    "PRIMARY", "KEY", "FOREIGN", "REFERENCES", "DEFAULT", "AUTO_INCREMENT",
    	    "ENGINE", "CHARSET", "INDEX", "UNIQUE", "CONSTRAINT", "DATABASE", "USE",
    	    "SHOW", "DESCRIBE", "EXPLAIN", "INT", "VARCHAR", "TEXT", "DATE",
    	    "DATETIME", "DECIMAL", "FLOAT", "DOUBLE", "BOOLEAN", "CHAR", "BLOB"
    	));
	
    private static final Pattern SQL_TOKEN_PATTERN = Pattern.compile(
    	    "(--.*)"                         // 1: line comment
    	  + "|('(?:[^']|'')*')"              // 2: string literal
    	  + "|(\\b\\d+(?:\\.\\d+)?\\b)"      // 3: number
    	  + "|(\\b[A-Za-z_][A-Za-z0-9_]*\\b)" // 4: word (keyword or identifier)
    	);
	
    
    public void init( MainWindow mainWindow, DBConnector dbConnector, DBTable dbTable ) {
    	this.mainWindow = mainWindow;
    	this.dbConnector = dbConnector;
    	this.dbTable = dbTable;
    }
	
	public void buildGUI() {
		
		
		setLayout(new BorderLayout(5, 5));
		setBorder(BorderFactory.createTitledBorder("SQL Query Editor"));
	        
		//sqlInput = new JTextPane(6, 50);
		sqlInput = new JTextPane();
		sqlInput.setEnabled(false);
		sqlInput.setFont(new Font("Lucida Sans Typewriter", Font.PLAIN, 15));
		
		FontMetrics fm = sqlInput.getFontMetrics(sqlInput.getFont());
	    int charWidth = fm.charWidth('m');
	    int rowHeight = fm.getHeight();
	    Dimension preferredSize = new Dimension(charWidth * 50, rowHeight * 6);
	    sqlInput.setPreferredSize(preferredSize);
	    
	    sqlInput.addKeyListener(new KeyAdapter() {
	        @Override
	        public void keyTyped(KeyEvent e) {
	            char c = e.getKeyChar();
	            if (c == ' ' || c == '\t' || c == '\n') {
	                highlightSQL();
	            }
	        }
	    });
	    
	    sqlInput.getStyledDocument().addDocumentListener(new DocumentListener() {

			@Override
			public void insertUpdate(DocumentEvent e) {
				if(e.getLength() > 1) {
					highlightSQL();
				}
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				highlightSQL();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				// TODO Auto-generated method stub
				
			}
	    	
	    });
	    
	    JScrollPane sqlScrollPane = new JScrollPane(sqlInput);

	    clearButton = new JButton("Clear");
	    clearButton.setEnabled(false);
	    clearButton.addActionListener(e -> clearSQL());
	    
	    executeButton = new JButton("Execute SQL");
	    executeButton.setEnabled(false);
	    executeButton.addActionListener( e -> executeSQL());
	    
	    this.statusLabel = new JLabel();
	    this.statusLabel.setForeground(new Color(34,139,34));
	    this.statusLabel.setFont(this.statusLabel.getFont().deriveFont(Font.BOLD));
	    
	    JToolBar sqlButtonToolBar = new JToolBar();
	    sqlButtonToolBar.add(clearButton);
	    sqlButtonToolBar.add(executeButton);

	    add(sqlButtonToolBar, BorderLayout.NORTH);
	    add(sqlScrollPane, BorderLayout.CENTER);
	    add(statusLabel, BorderLayout.SOUTH);
	}
	// build GUI
	
	
	
	public JTextPane getSqlInput() {
		return this.sqlInput;
	}
	
	
	private void clearSQL() {
		this.sqlInput.setText("");
		this.statusLabel.setText("");
		this.dbTable.clearTable();
	}
	
	
	
    public void executeSQL() {
    	DBQuery dbQuery = this;
    	
    	
    	dbTable.clearTable();
    	
    	
        String sql = sqlInput.getText().trim();
        if (sql.isEmpty()) {
        	
        	String infoText = "Please enter a SQL statement.";
        	
        	setInfo(infoText);
            JOptionPane.showMessageDialog(
            		this.mainWindow, infoText, "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Statement stmt = null;
        try{
        	stmt = dbConnector.getActiveConnection().createStatement();
            boolean isResultSet = stmt.execute(sql);

            if (isResultSet) {
                dbTable.fillTable( dbQuery, stmt);
            } else {
                dbTable.emptyResult(dbQuery, stmt);
            }

        } catch (SQLException ex) {
            SwingUtilities.invokeLater(() -> {
            	String infoText = " Status: Query Execution Error!";
            	setInfo(infoText);
                mainWindow.setStatus(infoText);
                JOptionPane.showMessageDialog(
                		mainWindow, "SQL Error: " + ex.getMessage(), "Query Error", JOptionPane.ERROR_MESSAGE);
            });
        }
        finally {
        	if(stmt != null ) {
        		try {
					stmt.close();
				} catch (SQLException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
        	}
        }
    }
    // execute SQL
    
    
    
    public void enableComponents() {
    	
    	this.sqlInput.setText("");
    	this.statusLabel.setText("");
    	
    	this.sqlInput.setEnabled(true);
    	this.clearButton.setEnabled(true);
    	this.executeButton.setEnabled(true);
    }
    
    public void disableComponents() {
    	
    	this.sqlInput.setText("");
    	this.statusLabel.setText("");
    	
    	this.sqlInput.setEnabled(false);
    	this.clearButton.setEnabled(false);
    	this.executeButton.setEnabled(false);
    }

    
    public void setInfo( String message ) {
    	this.statusLabel.setText(message);
    }
    
    
    
    private void highlightSQL() {
    	SwingUtilities.invokeLater(new Runnable() {
    		public void run() {
    			
    			
    			StyledDocument doc = sqlInput.getStyledDocument();
    	        String text;
    	        try {
    	            text = doc.getText(0, doc.getLength());
    	        } catch (BadLocationException ex) {
    	            return;
    	        }

    	        // Preserve caret position; setCharacterAttributes doesn't move it,
    	        // but grabbing it defensively avoids surprises if you extend this later.
    	        int caretPos = sqlInput.getCaretPosition();

    	        Style defaultStyle = sqlInput.addStyle("default", null);
    	        StyleConstants.setForeground(defaultStyle, Color.BLACK);
    	        StyleConstants.setBold(defaultStyle, false);

    	        Style keywordStyle = sqlInput.addStyle("keyword", null);
    	        StyleConstants.setForeground(keywordStyle, new Color(0, 0, 200));
    	        StyleConstants.setBold(keywordStyle, true);

    	        Style stringStyle = sqlInput.addStyle("string", null);
    	        StyleConstants.setForeground(stringStyle, new Color(0, 128, 0));

    	        Style numberStyle = sqlInput.addStyle("number", null);
    	        StyleConstants.setForeground(numberStyle, new Color(200, 100, 0));

    	        Style commentStyle = sqlInput.addStyle("comment", null);
    	        StyleConstants.setForeground(commentStyle, Color.GRAY);
    	        StyleConstants.setItalic(commentStyle, true);

    	        // Reset everything to default first, then paint over recognized tokens.
    	        doc.setCharacterAttributes(0, text.length(), defaultStyle, true);

    	        Matcher matcher = SQL_TOKEN_PATTERN.matcher(text);
    	        while (matcher.find()) {
    	            if (matcher.group(1) != null) { // comment
    	                doc.setCharacterAttributes(matcher.start(1), matcher.group(1).length(), commentStyle, true);
    	            } else if (matcher.group(2) != null) { // string
    	                doc.setCharacterAttributes(matcher.start(2), matcher.group(2).length(), stringStyle, true);
    	            } else if (matcher.group(3) != null) { // number
    	                doc.setCharacterAttributes(matcher.start(3), matcher.group(3).length(), numberStyle, true);
    	            } else if (matcher.group(4) != null) { // word
    	                String word = matcher.group(4);
    	                if (SQL_KEYWORDS.contains(word.toUpperCase())) {
    	                    doc.setCharacterAttributes(matcher.start(4), word.length(), keywordStyle, true);
    	                }
    	            }
    	        }

    	        sqlInput.setCaretPosition(caretPos);
    	        
    	        
    		}
    	});
    }
    // highlightSQL
    
}
