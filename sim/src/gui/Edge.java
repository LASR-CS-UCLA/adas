import java.awt.*;

class Edge {
	/* XXX have to be the same as the constants defined in channel.h */
	public static final int TAILDROP = 0;
	public static final int RED = 1;
	public static final int NRED = 2;
	public static final int MIN_THRES = 5;
	public static final int MAX_THRES = 15;
	public static final int QUESIZE = 20;
	public static final int PQUESIZE = 20;

	int from, to;
	long fromnode, tonode;
	int type;
	long delay, bw;
	int min_thres, max_thres; /* for RED links */
	int quesize, pquesize;
	int srcnode;
	boolean is_visible = true;  
	final static Color default_color = Color.black;
	double len;
	Color edge_color = Color.black; 
	Color from_color = Color.gray;
	Color to_color =  Color.gray;
	boolean has_packet = false, had_packet=false;
	int pos = 1;
	boolean has_color = false;  // variable to show if edge should be treated
			   // differently as far as coloring is concerned
	int oldx0, oldy0, oldx1, oldy1, oldx2, oldy2, oldx3, oldy3;
	double alpha;

	public boolean hasColor() {
		return has_color;
	}
}
// END OF class Edge
