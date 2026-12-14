

package simple;

import javax.swing.SwingUtilities;

public class DataJMain{
	public static void main(String[] args) {
		
        SwingUtilities.invokeLater(() -> {
            new MainWindow().setVisible(true);
        });
        
        
		System.out.println("Running DataJ .....");
		
	}
}