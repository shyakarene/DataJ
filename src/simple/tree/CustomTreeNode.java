package simple.tree;

import javax.swing.tree.DefaultMutableTreeNode;

@SuppressWarnings("serial")
public class CustomTreeNode extends DefaultMutableTreeNode {
	
	
	private String label;
	// schema - table - column - index
	private String type;
	
	
	public CustomTreeNode( String label, String type ) {
		this.label = label;
		this.type = type;
	}


	public String getLabel() {
		return label;
	}
	public void setLabel(String label) {
		this.label = label;
	}


	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	
	

}
