package simple.tree;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToolBar;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

import simple.MainWindow;
import simple.connector.DBConnector;
import simple.connector.DBConnectorDialog;
import simple.query.DBQuery;
import simple.table.DBTable;

@SuppressWarnings("serial")
public class DBTree extends JPanel {
	
	
	private MainWindow mainWindow;
	private DBConnector dbConnector;
	private DBQuery dbQuery;
	private DBTable dbTable;
	
	
	private JButton refreshBtn;
	private JButton disconnectBtn;
	
	private JTree tree;
    private DefaultTreeModel treeModel;
    private CustomTreeNode rootNode;
	
	
	public void init(MainWindow mainWindow, DBConnector dbConnector, DBQuery dbQuery, DBTable dbTable) {
		this.mainWindow = mainWindow;
		this.dbConnector = dbConnector;
		this.dbQuery = dbQuery;
		this.dbTable = dbTable;
	}
	
	
	public void buildGUI() {
		
		this.setLayout(new BorderLayout());
		this.setPreferredSize(new Dimension(280, 0));
		
		
		refreshBtn = new JButton("Refresh");
		refreshBtn.setEnabled(false);
		refreshBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				SwingUtilities.invokeLater(()->{
					if( dbConnector.getDBType().equalsIgnoreCase("PostgreSQL")) {
                		loadPostgreSQLDatabaseMetadata();
                	}
                	else if( dbConnector.getDBType().equalsIgnoreCase("MySQL") || dbConnector.getDBType().equalsIgnoreCase("MariaDB") ) {
                		loadMariaDBDatabaseMetadata();
                	}
				});
			}
		});
		
		disconnectBtn = new JButton("Disconnect");
		disconnectBtn.setEnabled(false);
		disconnectBtn.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				disconnectDatabase();
			}
		});
		
		JToolBar toolBar = new JToolBar();
		toolBar.add(refreshBtn);
		toolBar.add(disconnectBtn);
		this.add(toolBar, BorderLayout.NORTH);
		
		
		rootNode = new CustomTreeNode( "Not Connected", "root");
        treeModel = new DefaultTreeModel(rootNode);
        tree = new JTree(treeModel);
        tree.setEnabled(false);
        tree.setCellRenderer(new CustomTreeCellRenderer());
        javax.swing.ToolTipManager.sharedInstance().registerComponent(tree);
        tree.addMouseListener(new MouseListener() {

			@Override
			public void mouseClicked(MouseEvent e) {
				if (e.getClickCount() == 1) {
					TreePath path = tree.getPathForLocation(e.getX(), e.getY());
					if( path != null ) {
						Object pathObj = path.getLastPathComponent();
						if( pathObj != null ) {
							if( pathObj instanceof CustomTreeNode ) {
								CustomTreeNode customTreeNode = (CustomTreeNode)pathObj;
								if( customTreeNode.getType().equalsIgnoreCase("table")) {
									String sql = "select * from " + customTreeNode.getLabel() + " limit 500;";
									dbQuery.getSqlInput().setText(sql);
									dbQuery.executeSQL();
								}
							}
						}
					}
				}
			}
			// mouse clicked

			@Override
			public void mousePressed(MouseEvent e) {
				
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				
			}

			@Override
			public void mouseEntered(MouseEvent e) {
				
			}

			@Override
			public void mouseExited(MouseEvent e) {
				// TODO Auto-generated method stub
				
			}
			
			
			
		});
		// mouse listener
        
        
        JScrollPane scrollPane = new JScrollPane();
        scrollPane.getViewport().add(tree);
        this.add(scrollPane, BorderLayout.CENTER);
        
	}
	// build GUI
	
	
	
	public void enableComponents() {
		
		rootNode.setUserObject("Not Connected");
        rootNode.removeAllChildren();
        treeModel.reload();
		
		this.refreshBtn.setEnabled(true);
		this.disconnectBtn.setEnabled(true);
		this.tree.setEnabled(true);
		
	}
	
	public void disableComponents() {
		
		rootNode.setUserObject("Not Connected");
        rootNode.removeAllChildren();
        treeModel.reload();
        
        this.refreshBtn.setEnabled(false);
        this.disconnectBtn.setEnabled(false);
		this.tree.setEnabled(false);
	}
	
	
	
    public void loadMariaDBDatabaseMetadata() {
    	
    	
    	
		rootNode.setLabel(dbConnector.getDBName() + " (" + dbConnector.getDBType() + ")");
		rootNode.removeAllChildren();
        
        
        try {
            DatabaseMetaData metaData = dbConnector.getActiveConnection().getMetaData();
            
            ResultSet tablesRs = metaData.getTables(
            		dbConnector.getDBName(), null, "%", new String[]{"TABLE", "VIEW"});

            while (tablesRs.next()) {
            	
            	
                String tableName = tablesRs.getString("TABLE_NAME");
                CustomTreeNode tableNode = new CustomTreeNode(tableName, "table");
                
                
                // -----------------------------------------------------------------------
                // columns
                
                
                CustomTreeNode columnsNode = new CustomTreeNode("Columns", "");

                // Fetch Columns for each table
                ResultSet columnsRs = metaData.getColumns(
                		dbConnector.getDBName(), null, tableName, "%");
                while (columnsRs.next()) {
                	
                    String columnName = columnsRs.getString("COLUMN_NAME");
                    String columnType = columnsRs.getString("TYPE_NAME");
                    int columnSize = columnsRs.getInt("COLUMN_SIZE");
                    
                    String isAutoInc = "";
                    try {
                        isAutoInc = columnsRs.getString("IS_AUTOINCREMENT"); // "YES" or "NO"
                    } catch (SQLException e) {
                        // Some older JDBC drivers might not support IS_AUTOINCREMENT
                        isAutoInc = "NO";
                    }
                    
                    StringBuilder colInfo = new StringBuilder(
                    		columnName + " ( " + columnType + " [" + columnSize + "] )" );
                    if ("YES".equals(isAutoInc)) colInfo.append(" AUTO_INCREMENT");
                    
                    columnsNode.add(new CustomTreeNode(colInfo.toString(), "column"));
                }
                columnsRs.close();
                tableNode.add(columnsNode);
                
                // columns
                // -------------------------------------------------------------------
                // indexes
                
                
                
                List<CustomIndex> indexes = new ArrayList<CustomIndex>();
                ResultSet indexRs = metaData.getIndexInfo(
                		dbConnector.getDBName(), null, tableName, false, false);
                while(indexRs.next()) {
                	
                	String indexName = indexRs.getString("INDEX_NAME");
                	if (indexName == null) continue;
                	
                	CustomIndex customIndex = getCustomIndex(indexes, indexName);
                	if(customIndex == null ) {
                		customIndex = new CustomIndex(indexName);
                		indexes.add(customIndex);
                	}
                	
                	String column = indexRs.getString("COLUMN_NAME");
                	customIndex.addColumn(column);
                	
                    boolean nonUnique = indexRs.getBoolean("NON_UNIQUE");
                    String indexType = nonUnique ? "INDEX" : "UNIQUE INDEX";
                    customIndex.setIndexType(indexType);
                    
                }
                indexRs.close();
                // end loop
                
                
                CustomTreeNode indexesNode = new CustomTreeNode("Indexes", "");
                Iterator<CustomIndex> indexIt = indexes.iterator();
                while( indexIt.hasNext() ) {
                	
                	CustomIndex customIndex = indexIt.next();
                	
                	
                	String indexInfo = customIndex.getIndexName() + " [" + customIndex.getIndexType() + "]";
                	CustomTreeNode indexNode = new CustomTreeNode( indexInfo, "index");
                	Iterator<String> indexColumnIt = customIndex.getColumns().iterator();
                	while(indexColumnIt.hasNext()) {
                		CustomTreeNode columnNode = new CustomTreeNode( indexColumnIt.next(), "");
                		indexNode.add(columnNode);
                	}
                	// loop
                	indexesNode.add(indexNode);
                	
                }
                tableNode.add(indexesNode);
                // loop
                
                
                
                // indexes
                // -------------------------------------------------------------------
                

                rootNode.add(tableNode);
            }
            tablesRs.close();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
            		this.mainWindow, "Error fetching metadata: " + ex.getMessage(),
            		"Metadata Error", JOptionPane.ERROR_MESSAGE);
        }

        treeModel.reload();
        // Expand root node
        tree.expandRow(0);
    	
        

        
    }
	// load mariaDB database metadata
    
    
    
    
    
    
    
    
    
    public void loadPostgreSQLDatabaseMetadata() {
        rootNode.setLabel(dbConnector.getDBName() + " (" + dbConnector.getDBType() + ")");
        rootNode.removeAllChildren();

        try {
            DatabaseMetaData metaData = dbConnector.getActiveConnection().getMetaData();
            String escape = metaData.getSearchStringEscape(); // "\" in PostgreSQL

            // -----------------------------------------------------------------------
            // schemas (PostgreSQL: catalog = database, so we pass null as catalog)

            ResultSet schemasRs = metaData.getSchemas();
            List<String> schemaNames = new ArrayList<String>();
            while (schemasRs.next()) {
                String schemaName = schemasRs.getString("TABLE_SCHEM");
                // skip system schemas
                //if (schemaName.equals("information_schema") || schemaName.startsWith("pg_")) continue;
                schemaNames.add(schemaName);
            }
            schemasRs.close();

            for (String schemaName : schemaNames) {

                CustomTreeNode schemaNode = new CustomTreeNode(schemaName, "schema");

                // -------------------------------------------------------------------
                // tables

                ResultSet tablesRs = metaData.getTables(
                        null, schemaName, "%",
                        new String[]{"TABLE", "PARTITIONED TABLE", "VIEW", "MATERIALIZED VIEW", "FOREIGN TABLE"});

                while (tablesRs.next()) {

                    String tableName = tablesRs.getString("TABLE_NAME");
                    CustomTreeNode tableNode = new CustomTreeNode(tableName, "table");

                    // getColumns/getIndexInfo treat '_' and '%' in names as wildcards
                    // for some arguments, so escape them to match exactly this table.
                    String tablePattern = tableName
                            .replace(escape, escape + escape)
                            .replace("_", escape + "_")
                            .replace("%", escape + "%");

                    // ---------------------------------------------------------------
                    // columns

                    CustomTreeNode columnsNode = new CustomTreeNode("Columns", "");

                    ResultSet columnsRs = metaData.getColumns(null, schemaName, tablePattern, "%");
                    while (columnsRs.next()) {

                        String columnName = columnsRs.getString("COLUMN_NAME");
                        String columnType = columnsRs.getString("TYPE_NAME");
                        int columnSize = columnsRs.getInt("COLUMN_SIZE");

                        String isAutoInc = "";
                        try {
                            isAutoInc = columnsRs.getString("IS_AUTOINCREMENT"); // "YES" or "NO" (serial / identity)
                        } catch (SQLException e) {
                            isAutoInc = "NO";
                        }

                        StringBuilder colInfo = new StringBuilder(
                                columnName + " ( " + columnType + " [" + columnSize + "] )");
                        if ("YES".equals(isAutoInc)) colInfo.append(" AUTO_INCREMENT");

                        columnsNode.add(new CustomTreeNode(colInfo.toString(), "column"));
                    }
                    columnsRs.close();
                    tableNode.add(columnsNode);

                    // columns
                    // ---------------------------------------------------------------
                    // indexes (views have none; PostgreSQL returns an empty set for them)

                    List<CustomIndex> indexes = new ArrayList<CustomIndex>();
                    ResultSet indexRs = metaData.getIndexInfo(
                            null, schemaName, tableName, false, true);
                    while (indexRs.next()) {

                        String indexName = indexRs.getString("INDEX_NAME");
                        if (indexName == null) continue;

                        CustomIndex customIndex = getCustomIndex(indexes, indexName);
                        if (customIndex == null) {
                            customIndex = new CustomIndex(indexName);
                            indexes.add(customIndex);
                        }

                        String column = indexRs.getString("COLUMN_NAME");
                        // expression indexes have no column name in PostgreSQL
                        if (column == null) {
                            //String filter = indexRs.getString("FILTER_CONDITION");
                            column = "(expression)";
                        }
                        customIndex.addColumn(column);

                        boolean nonUnique = indexRs.getBoolean("NON_UNIQUE");
                        String indexType = nonUnique ? "INDEX" : "UNIQUE INDEX";
                        customIndex.setIndexType(indexType);
                    }
                    indexRs.close();

                    CustomTreeNode indexesNode = new CustomTreeNode("Indexes", "");
                    Iterator<CustomIndex> indexIt = indexes.iterator();
                    while (indexIt.hasNext()) {

                        CustomIndex customIndex = indexIt.next();

                        String indexInfo = customIndex.getIndexName() + " [" + customIndex.getIndexType() + "]";
                        CustomTreeNode indexNode = new CustomTreeNode(indexInfo, "index");
                        Iterator<String> indexColumnIt = customIndex.getColumns().iterator();
                        while (indexColumnIt.hasNext()) {
                            CustomTreeNode columnNode = new CustomTreeNode(indexColumnIt.next(), "");
                            indexNode.add(columnNode);
                        }
                        indexesNode.add(indexNode);
                    }
                    tableNode.add(indexesNode);

                    // indexes
                    // ---------------------------------------------------------------

                    schemaNode.add(tableNode);
                }
                tablesRs.close();

                // tables
                // -------------------------------------------------------------------

                rootNode.add(schemaNode);
            }
            // schemas
            // -----------------------------------------------------------------------

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this.mainWindow, "Error fetching metadata: " + ex.getMessage(),
                    "Metadata Error", JOptionPane.ERROR_MESSAGE);
        }

        treeModel.reload();
        // Expand root node
        tree.expandRow(0);
    }
    // load postgresql database metadata
    
    
    
	
    
    private CustomIndex getCustomIndex( List<CustomIndex> indexes, String indexName ) {
    	
    	CustomIndex customIndex = null;
    	
    	Iterator<CustomIndex> it = indexes.iterator();
    	while(it.hasNext()) {
    		CustomIndex c = it.next();
    		if(c.getIndexName().equals(indexName)) {
    			customIndex = c;
    			break;
    		}
    	}
    	
    	return customIndex;
    }
    
    
    
	private void disconnectDatabase() {
		DBTree dbTree = this;
		
		dbConnector.close();

        disableComponents();
    	dbQuery.disableComponents();
    	dbTable.disableComponents();
        
        SwingUtilities.invokeLater(new Runnable() {
        	public void run() {
        		
        		mainWindow.setStatus(" Status: Disconnected");
                
                new DBConnectorDialog(
        				mainWindow, dbConnector, dbTree,
        				dbQuery, dbTable).setVisible(true);
                
        	}
        });
    }
	// disconnect database
	
}
