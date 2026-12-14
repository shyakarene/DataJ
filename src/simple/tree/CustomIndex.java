package simple.tree;

import java.util.ArrayList;
import java.util.List;

public class CustomIndex {
	
	
	private String indexName;
	private String indexType;
	private List<String> columns;
	
	
	public CustomIndex( String indexName ) {
		
		this.indexName = indexName;
		this.indexType = "";
		this.columns = new ArrayList<String>();
		
	}
	
	
	
	public String getIndexName() {
		return indexName;
	}
	
	
	
	public String getIndexType() {
		return this.indexType;
	}
	public void setIndexType( String indexType) {
		this.indexType = indexType;
	}
	
	
	public void addColumn( String column ) {
		if(column != null ) {
			if(!column.isBlank()) {
				this.columns.add(column);
			}
		}
	}
	
	public List<String> getColumns(){
		return this.columns;
	}
	
}
