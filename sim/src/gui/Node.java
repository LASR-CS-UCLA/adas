
import java.awt.*;

abstract class Node {

 static Color colors[]={ Color.cyan, Color.blue, Color.green, Color.red, Color.magenta, Color.orange,
        Color.pink, Color.white, Color.yellow, Color.black, Color.gray};
  double x;
  double y;

  double dx;
  double dy;

  boolean fixed;
  boolean linked;

  int externalID;    // This is the ID as the simulation sees it!
  int domaintype;    //type of domain--transit or stub domain, only for routers
  int domain_num;	// Number of the domain this node belongs to
  int sender_type;
  int sender_traffic;
  int data;			// Number of bytes sent in each FTP transfer;
  int sleep; 	    // Time that FTP sndrs sleep between FTP transfers (in ms)
	int start;
  int num_of_receivers;
  long address;
  
  public static int disp = -1;
  public static boolean on = true;
  public static boolean stat = false;
  
  String lbl;

  public Color fixedColor;
  Color nodeColor;
  Color selectColor;
  
  Node()
  {
	fixedColor = Color.blue;
	nodeColor = Color.red;
	selectColor = Color.pink;
	linked = false;
	fixed = stat;

  }

  public void paintNode(Graphics g, Node pick, FontMetrics fm, double xscale,
						double yscale, double xoffset, double yoffset, boolean visible)
  {

    int x = (int) ((double) this.x * xscale);
    int y = (int) ((double) this.y * yscale);
	
    g.setColor((this == pick) ? selectColor :
	       (fixed ? fixedColor : nodeColor));
    String str_id = pick.lbl; //new Integer(externalID).toString();

	int w = fm.stringWidth(str_id)+ 2;
    int h = fm.getHeight() + 2;
    if (!visible)
	{
    		g.clearRect(x - w/2, y - h / 2, w, h);
		return;
	}
    g.fillRect(x - w/2, y - h / 2, w, h);
    g.setColor(Color.black);
    g.drawRect(x - w/2, y - h / 2, w-1, h-1);
    g.drawString(str_id, x - (w-2)/2, (y - (h-2)/2) + fm.getAscent());

  }

	public abstract boolean isRouter();
	public abstract boolean isSender();
	public abstract boolean isReceiver();
	public abstract boolean isBRouter();
	public abstract boolean isBB();

	public boolean okAddLink() {
		return (!linked);
	}

	public synchronized void linkAdded() {
		linked = true;
	}

  public synchronized void linkRemoved() {
    linked = false;
  }
}
// END OF class Node
