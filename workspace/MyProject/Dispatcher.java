package MyProject;
import java.awt.*;
import java.awt.event.*;
public class Dispatcher extends Frame {
public Dispatcher (String title) {
       super(title);
       addWindowListener(new WindowAdapter() {
	public void windowClosing(WindowEvent ev) {
			System.exit(0);
		}
	});
	setSize(800, 500);
	setVisible(true);
	


       

    }
    public static void main(String[] args) {
        System.out.println("test");
        new Dispatcher("Test");
    }
}
