package simple.tree;

import java.awt.Component;

import javax.swing.JTree;
import javax.swing.tree.DefaultTreeCellRenderer;

@SuppressWarnings("serial")
class CustomTreeCellRenderer extends DefaultTreeCellRenderer{
	
	
	@Override
	public Component getTreeCellRendererComponent(JTree tree, Object value, boolean selected, boolean expanded,
			boolean leaf, int row, boolean hasFocus) {
		
		
		super.getTreeCellRendererComponent(tree, value, selected, expanded, leaf, row, hasFocus);
		
		
		CustomTreeNode node = (CustomTreeNode)value;
		
		this.setText(node.getLabel());
		this.setToolTipText(node.getLabel());
		
		return this;
	}
	// get tree component
	
	
	
}
