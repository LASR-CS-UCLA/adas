

import java.util.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.io.*;

class GraphPanel extends Canvas implements Runnable, FocusListener, AdjustmentListener {
 static Color colors[]={Color.red, Color.blue, Color.cyan, Color.green, Color.gray, Color.magenta, Color.orange,
        Color.pink, Color.white, Color.yellow, Color.black};
   static int taken[]={-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1,-1}; 
		
  final int MAX_NODES = 5000;
  final int MAX_EDGES = 40000;
  final int MAX_TRACERS = 20;
  final int MAX_MCAST_GROUPS = 100;
  final int MAX_DOMAINS = 20;
  final static long DELAY = 1; /* in msec */
  final static long BW = 1000000; /* in bps */
  final String Tspec_defaults[] =
  {"8000", "10", "200", "1.2", "10", "1.1", "1", "0"};
  final int zero_m[] = {0, 0, 0, 0, 0};
  boolean simulate = false;
  boolean auto_address;
  final static int ADD_ROUTER = 0,
    ADD_RECEIVER = 1, ADD_SENDER = 2, ADD_EDGE = 3,
    ADD_BROUTER = 4,  
    REMOVE_EDGE = 6, REMOVE_NODE = 7, RE_ARRANGE = 8,
    NONE = 9, NEW_MCAST_GROUP = 10, ADD_TCP_SENDER = 12,
    ADD_TCP_RECEIVER = 13, CHANGE_NODE_CHAR = 14,BIND_PAIRS=15, DELETE_BIND=16;

  final public static int
  	RSVP_PATH = 1,
	RSVP_RESV = 2,
	RSVP_PATH_ERR = 3,
	RSVP_RESV_ERR = 4,
	RSVP_PATH_TEAR = 5,
	RSVP_RESV_TEAR = 6,
	RSVP_CONFIRM = 7,
	RSVP_REPORT = 8,
	RSVP_DREQ = 9,
	RSVP_DREP = 10,
	DATA = 11,
	TIME = 12,
	FAILED = 10,
	RECOVERED = 15,
	TOPOLOGY = 14,
	RSVP_MAX_MSGTYPE = 13;

  final public static int IROUTER=0, BROUTER=1;

  static Font sans_serif6, sans_serif8;

  static {
	sans_serif6 = new Font("SansSerif", Font.PLAIN, 6);
	sans_serif8 = new Font("SansSerif", Font.PLAIN, 8);
  }
  int how_long = 0;
  int nnodes;
  Node nodes[] = new Node[MAX_NODES];
  Domain domains[] = new Domain[MAX_DOMAINS];
  int index=0;
  
  int nedges;
  Edge edges[] = new Edge[MAX_EDGES];

  int ntracers =0;
  Tracer tracers[] = new Tracer[MAX_TRACERS];

  int nmcastgroups = 0;
	String tracefile;

  static int ndomains = 0;
  int next_domain_num = 1;
  int cur_domain = 0;
  int cur_type = 1;
  private double scale = 1.0;// used for Zooming In/Out
  boolean changed = false;
  Mcast mcast[] = new Mcast[MAX_MCAST_GROUPS];

  Thread relaxer;	// This is the thread? (look start!)
  boolean stress;
  boolean random;

  Node pick, pointone=null;
  boolean pickfixed;
  boolean line = false;
  boolean move = false;
  Point where;
  int createType = ADD_ROUTER;  // num important for first action (add Router)
  
  Image offscreen;      // ??????
  Dimension offscreensize;
  Graphics offgraphics;
  public static ParsecSimulation simulation;
  String infoMessage = new String();
  
  final Color edgeColor = Color.white;
  final Color stressColor = Color.blue;
  /*  final Color arcColor1 = Color.black;
   *final Color arcColor2 = Color.pink;
   *  final Color arcColor3 = Color.blue;
   */
  final int EDGE_WEIGHT = 50;

  int COST = 1;
  int itemCount = 0;

  int next_mcast_addr = 0xE0000000;		
  final Graph parent_graph;
										 

  public GraphPanel(Graph g, int port, String debugArgs[]) {
		parent_graph = g;
		setBackground(Color.white);
		addMouseListener(new MouseAdapter() {
      public void mousePressed(MouseEvent evt) {
				GraphPanel.this.mousePressed(parent_graph, evt);
				// necessary to use full name because names are same
      }

			public void mouseReleased(MouseEvent evt) {
				GraphPanel.this.mouseReleased(evt);
	}
			public void mouseClicked(MouseEvent evt) {
				GraphPanel.this.mouseClicked(evt);
      }
    });

		addMouseMotionListener(new MouseMotionAdapter() {
      public void mouseDragged(MouseEvent evt) {
				GraphPanel.this.mouseDragged(evt);
      }
    });
	addFocusListener(this);
	line = false;
    simulation = new ParsecSimulation(g, this, port, debugArgs);
  } // GraphPanel();

  public void zoom_in(Graphics g) {
		changed=true;
		scale *= 1.25;
		System.out.println("Scale now is" + scale);
  }

  public void zoom_out(Graphics g) {
		changed=true;
		scale *= 0.8;
		System.out.println("Scale now is" + scale);
  }
 
  public Dimension  getRealSize() {
		int i, max_x, max_y;
		Dimension dim;
	
		max_x = max_y = 0;
	
		for (i = 0; i < nnodes; i++) {
			if (nodes[i].x > max_x)
				max_x = (int)nodes[i].x;
			if (nodes[i].y > max_y)
				max_y = (int)nodes[i].y;
		}
	
		max_x += 100;
		max_y += 100;

		dim = new Dimension(max_x, max_y);
		return dim;
  }

/*
  public Dimension getPreferredSize() {
	  Dimension dim;

	  dim = new Dimension(3000, 3000);
    return dim;
  }
*/
  int findNode(String lbl) {
    for (int i = 0 ; i < nnodes ; i++) {
      if (nodes[i].lbl.equals(lbl)) {
				return i;
      }
    }
    return -1;
  }

  public int findNodeWithID(int n) {
	for (int i = 0 ; i < nnodes ; i++) {
      if (nodes[i].externalID == n) {
		return i;
      }
    }
    return -1;
  }	

  int addSender(String lbl, int id, int stype, int straffic, int start, int stop, int domain) {
		Node n = new Sender(id, domain);
		n.x = (int)(Math.random()*50)+425;
		n.y = (int)(Math.random()*50)+325;
		n.lbl = lbl;    // why not in constructor
		n.sender_type = stype;
		n.sender_traffic = straffic;
		n.num_of_receivers = 0;
		n.start = start;
		n.domain_num = domain;
		nodes[nnodes] = n;
		parent_graph.repaint();
    		changed=true;
		return nnodes++;
  }

  int addSender(IPAddress add, int x, int y, int id, int stype, int straffic, int start, int stop, int domain) {
		Node n = new Sender(id, domain);
		n.x = x;
		n.y = y;
		n.lbl = add.toString();
		n.sender_type = stype;
		n.sender_traffic = straffic;
		n.num_of_receivers = 0;
		n.start = start;
		n.sleep = stop;
		n.domain_num = domain;
                n.address = add.toLong();
		nodes[nnodes] = n;
    		changed=true;
		return nnodes++;
  }

  int addTCPSender(String lbl, int recnum, int id, int stype, int straffic, int data, int sleep, int start, int domain) {
		Node n = new Sender(id, domain);
		n.x = (int)(Math.random()*50)+425;
		n.y = (int)(Math.random()*50)+325;
		n.lbl = lbl;    // why not in constructor
		n.sender_type = stype;
		n.sender_traffic = straffic;
		n.num_of_receivers = recnum;
		n.data = data;
		n.sleep = sleep;
		n.start = start;
		n.domain_num = domain;
		nodes[nnodes] = n;
    		changed=true;
		return nnodes++;
  }	

  int addTCPSender(String lbl, int recnum, int x, int y, int id, int stype, int straffic, int data, int sleep, int start, int domain) {
		Node n = new Sender(id, domain);
		n.x = x;
		n.y = y;
		n.lbl = lbl;
		n.sender_type = stype;
		n.sender_traffic = straffic;
		n.num_of_receivers = recnum;
		n.data = data;
		n.sleep = sleep;
		n.start = start;
    		n.domain_num=domain;
		nodes[nnodes] = n;
    		changed=true;
		return nnodes++;
  }

	

  int addReceiver(String lbl, int id, int domain) {
    Node n = new Receiver(id, domain);
    n.x = (int)(Math.random()*50)+425;
    n.y = (int)(Math.random()*50)+325;
    n.lbl = lbl;    // why not in constructor
    n.domain_num=domain;
    nodes[nnodes] = n;
    changed=true;
    return nnodes++;
  }

  int addReceiver(IPAddress add, int x, int y, int id, int domain) {
    Node n = new Receiver(id, domain);
    n.x = x;
    n.y = y;
    n.lbl = add.toString();
    n.domain_num=domain;
    n.address = add.toLong();
    nodes[nnodes] = n;
    changed=true;
    return nnodes++;
  }

  int addRouter(String lbl, int id, int domaintype, int domain, int router_type) {
    Node n = new Router(id, domaintype, domain, router_type);
    n.x = (int)(Math.random()*50)+425;
    n.y = (int)(Math.random()*50)+325;
    n.lbl = lbl;
    nodes[nnodes] = n;
    changed=true;
    return nnodes++;
  }

  int addRouter(IPAddress add, int x, int y, int id, int domaintype, int domain,int router_type) {
    Node n = new Router(id, domaintype, domain, router_type);
    n.x = x;
    n.y = y;
    n.lbl = add.toString();
    n.address = add.toLong();
    nodes[nnodes] = n;
    changed=true;
    return nnodes++;
  }

	int addBB(String lbl, int id, int domain) {
		Node n = new BB(id, domain);
		n.x = (int)(Math.random()*50)+425;
		n.y = (int)(Math.random()*50)+325;
		n.lbl = lbl;
		nodes[nnodes] = n;
    		changed=true;
		return nnodes++;
  }

  int addBB(String lbl, int x, int y, int id, int domain) {
	  Node n = new BB(id, domain);
	  n.x = x;
	  n.y = y;
	  n.lbl = lbl;
	  nodes[nnodes] = n;
    	  changed=true;
	  return nnodes++;
  }

	int addTracer(int node, int src, int dst, int proto) {
		Tracer t = new Tracer(node, src, dst, proto);
		tracers[ntracers] = t;
		ntracers++;
    		changed=true;
		return(simulation.simulAddTracer(node, src, dst, proto));
	}
  
  void addEdge(long from, long to, int len, long delay, long bw,
  int quetype, int min_thres, int max_thres, int quesize, int pquesize) 
  {
    //System.out.println("Adding edge "+from+" to "+to);
    Edge e = new Edge();
    e.fromnode = from;
    e.tonode = to;
    e.from = FindAddress((long)from);
    e.to = FindAddress((long)to);
    e.len = len;
    e.delay = delay;
    e.bw = bw;
    e.type = quetype;
    e.min_thres = min_thres;
    e.max_thres = max_thres;
    e.quesize = quesize;
    e.pquesize = pquesize;
    System.out.println("from "+e.from+" to "+e.to);
    if ((e.from == -1) || (e.to == -1))
      return;
		// check to see if edge is already there:
    for (int x = 0; x < nedges; x++) {
      if (((edges[x].from == e.from) && (edges[x].to == e.to)) ||
	  ((edges[x].to == e.from) && (edges[x].from == e.to))) 
          {
				edges[x].len = e.len;
				System.out.println("returning1");
				return;
      }
    }
    
		// at least one end of the edge must be a Router or a Border Router:
		// or both endpoints have to be BBs
	
    if (((!nodes[e.from].isRouter() && !nodes[e.from].isBRouter())
				 && (!nodes[e.to].isRouter() && !nodes[e.to].isBRouter())) && 
				(!nodes[e.from].isBB() && !nodes[e.to].isBB()))
      {
		return;
      }
		// now all is ok; inform the simulation of the addition:
		// To help the construction of the topology on the other side we pass
		// one more argument that describes which of the ends of the edges is/are
		// routers...

		int which = ((nodes[e.from].isRouter() || nodes[e.from].isBRouter()
									|| nodes[e.from].isBB())
								 ? ParsecSimulation.FROM : ParsecSimulation.NO) +
			((nodes[e.to].isRouter() || nodes[e.to].isBRouter() ||
				nodes[e.to].isBB())
			 ? ParsecSimulation.TO : ParsecSimulation.NO);

    if ((nodes[e.from].okAddLink()) && (nodes[e.to].okAddLink())) {
      simulation.AddDirectedEdge(nodes[e.from].externalID, nodes[e.to].externalID, (len-EDGE_WEIGHT)/25, delay, bw, quetype,
      min_thres, max_thres, quesize, pquesize, which);
      nodes[e.from].linkAdded();
      nodes[e.to].linkAdded();
      edges[nedges++] = e;

			// this is necessary only for mobile RSVP: updating the home agent
			// field of a receiver: home agent will be the router to which
			// the receiver is FIRST attached:

			if (nodes[e.from].isReceiver() && ((Receiver)nodes[e.from]).homeagent_undefined) {
				((Receiver)nodes[e.from]).homeagent_undefined = false;
				((Receiver)nodes[e.from]).homeagent = e.to;
			}	
			else if (nodes[e.to].isReceiver() && ((Receiver)nodes[e.to]).homeagent_undefined) {
				((Receiver)nodes[e.to]).homeagent_undefined = false;
				((Receiver)nodes[e.to]).homeagent = e.from;
			}		
    }
    changed=true;
  } 
  
  void renameEdge(int oldE, int newE) {
		for (int x = 0; x < nedges; x++) {
			if (edges[x].from == oldE)
				edges[x].from = newE;
			if (edges[x].to == oldE)
				edges[x].to = newE;
		}
		System.out.println("Warning: update of renameEdge is not reflected in the simulation");
  }

  synchronized void removeEdge(String from, String to) {
		removeEdge(findNode(from), findNode(to));
  }

  synchronized void removeEdge(int efrom, int eto) {
    
		for (int x = 0; x < nedges; x++) {
			if (((edges[x].from == efrom) && (edges[x].to == eto)) ||
					((edges[x].to == efrom) && (edges[x].from == eto))) {
				nodes[efrom].linkRemoved();
				nodes[eto].linkRemoved();
				edges[x] = edges[nedges-1];
				edges[nedges-1] = null;
				nedges--;
				simulation.RemoveDirectedEdge(efrom, eto);
				// in our simulation edges are biderectional... so next line not needed
				//simulation.RemoveDirectedEdge(eto, efrom);
				changed = true;
				return;
			}
		}
  }
  
  synchronized void removeNode() {
	// not very efficient: 
		for (int i = 0 ; i < nnodes ; i++) {
			Node n = nodes[i];
      
			//if ((n == pick) && (!n.isRouter())) {
			if (n == pick) {
				if (n.isRouter())
					simulation.RemoveRouter(pick.externalID);
				else if (n.isReceiver())
					simulation.RemoveReceiver(pick.externalID);
				else
					simulation.RemoveSender(pick.externalID);

				for (int j = 0; j < nnodes; j++)
					removeEdge(nodes[j].lbl, pick.lbl);
		
				nodes[i] = nodes[nnodes-1];
				nnodes--;
				renameEdge(nnodes, i);
			}	
		}
	changed = true;
  }


  public void run() {
    while (true) {
        if (simulate)  {
         	simulation.readTimeUpdate();
		repaint();
		if (Integer.parseInt(parent_graph.time.getText()) == how_long)
		{
			parent_graph.message.setText("Ready");
			repaint();
			//simulation.QuitSimulation();
			break;
		}
        }
	else //if (changed)
	{
		//changed=true;
		repaint();
	}
	try{
		Thread.sleep(100);
		}
	catch(Exception e)
	{}
	}
}

  synchronized void relax() {
    for (int i = 0 ; i < nedges ; i++) {
      Edge e = edges[i];
      double vx = nodes[e.to].x - nodes[e.from].x;
      double vy = nodes[e.to].y - nodes[e.from].y;
      double len = Math.sqrt(vx * vx + vy * vy);
      double f = (edges[i].len - len) / (len * 3) ;
      double dx = f * vx;
      double dy = f * vy;
      
      nodes[e.to].dx += dx;
      nodes[e.to].dy += dy;
      nodes[e.from].dx += -dx;
      nodes[e.from].dy += -dy;
    }
    
    for (int i = 0 ; i < nnodes ; i++) {
      Node n1 = nodes[i];
      double dx = 0;
      double dy = 0;
      
      for (int j = 0 ; j < nnodes ; j++) {
		if (i == j) {
		  continue;
		}
		Node n2 = nodes[j];
		double vx = n1.x - n2.x;
		double vy = n1.y - n2.y;
		double len = vx * vx + vy * vy;
		if (len == 0) {
		  dx += Math.random();
		  dy += Math.random();
		}
		else if (len < 50*50) {
		  dx += vx / len;
		  dy += vy / len;
		}
      }
      double dlen = dx * dx + dy * dy;
      if (dlen > 0) {
		dlen = Math.sqrt(dlen) / 2;
		n1.dx += dx / dlen;
		n1.dy += dy / dlen;
      }
    }
    
    Dimension d = getSize();
    for (int i = 0 ; i < nnodes ; i++) {
      Node n = nodes[i];
      if (!n.fixed) {
		n.x += Math.max(-5, Math.min(5, n.dx));
		n.y += Math.max(-5, Math.min(5, n.dy));
		if (n.x < 0) {
		  n.x = 0;
		}
		else if (n.x > d.width) {
		  n.x = d.width;
		}
		if (n.y < 0) {
		  n.y = 0;
		}
		else if (n.y > d.height) {
		  n.y = d.height;
		}
      }
      n.dx /= 2;
      n.dy /= 2;
    }
    repaint();
  }
  
		public void update() {
			update(getGraphics());
  }

	public void drawCanvas(Graphics g, Color bg, Font largef, Font smallf,
												 int xoffset, int yoffset,
												 double xscale, double yscale) {

		Toolkit			tk = Toolkit.getDefaultToolkit();
		FontMetrics		lfm = tk.getFontMetrics(largef);
		FontMetrics		sfm = tk.getFontMetrics(smallf);
		Dimension 		d = getSize();
		double 		display_bw;
		
		g.setColor(bg);
		g.fillRect(0, 0, d.width, d.height);
		g.setFont(smallf);
    
		for (int i = 0 ; i < nedges ; i++) {
			Edge e = edges[i];
			
			int x1 = (int)(nodes[e.from].x * xscale + xoffset);
			int y1 = (int)(nodes[e.from].y *yscale + yoffset);
			int x2 = (int)(nodes[e.to].x * xscale + xoffset);
			int y2 = (int)(nodes[e.to].y * yscale + yoffset);
			
			int len = (int)Math.abs(Math.sqrt((x1-x2)*(x1-x2) +
																				(y1-y2)*(y1-y2)) - e.len);

			if(nodes[e.from].isBB() || nodes[e.to].isBB() ) {
				g.setColor(new Color(170,170,170));
			}	else
				g.setColor(e.edge_color);
			
			g.drawLine(x1, y1, x2, y2);

			Color oldColor = g.getColor();
			g.setColor(e.from_color);
			g.setColor(e.to_color);
			g.setColor(oldColor);
			
			if (stress) {
				String lbl = new Long(e.delay).toString();
				
				lbl += "ms,";
				if(e.bw >= 1000000) {
					display_bw = ((double)e.bw)/ 1000000.0;
					lbl += display_bw;
					lbl += "Mbps";
				}
				else {
					display_bw = ((double)e.bw)/ 1000.0;
					lbl += display_bw;
					lbl += "Kbps";
				}

				if(e.type == Edge.RED)
					lbl += " R";
				else if (e.type == Edge.NRED)
					lbl += " NR";
				else
					lbl += " T";
				
				g.setColor(stressColor);
				g.drawString(lbl, x1 + (x2-x1)/2, y1 + (y2-y1)/2);
				g.setColor(edgeColor);
			}

		} /* do all the edges first */
    
		for (int i = 0 ; i < nnodes ; i++) {
			nodes[i].paintNode(g, pick, sfm, xscale, yscale, xoffset, yoffset, true);
		}
		
		g.setColor(Color.black);
		
		if (line)
			g.drawLine((int)pick.x, (int)pick.y, where.x, where.y);
		
		g.drawString(infoMessage, 10, 10);			
	} // drawCanvas()	

  // Update:
  public void update(Graphics g) {
	
    Dimension d = getSize();
		double display_bw;
		Polygon domain;
		int cur_domain;
	 
    if (true) //(offscreen == null)|| (d.width != offscreensize.width) || (d.height != offscreensize.height)) 
   {
      //offscreen = createImage(d.width, d.height);
      offscreensize = d;
      offgraphics = getGraphics();
      offgraphics.setFont(getFont());
    }

		if (scale >= 1.0)
      offgraphics.setFont(sans_serif8);
    else if (scale >= 0.75)
      offgraphics.setFont(new Font("SansSerif", Font.PLAIN, 8));
    else if (scale >= 0.5)
      offgraphics.setFont(new Font("SansSerif", Font.PLAIN, 6));
    else
      offgraphics.setFont(new Font("SansSerif", Font.PLAIN, 4));
	
    offgraphics.setColor(getBackground());
    if (changed)
    {
    	offgraphics.fillRect(0, 0, d.width, d.height);
    }

    for (int i = 0 ; i < nedges ; i++) {
      Edge e = edges[i];

      int x1 = (int)(nodes[e.from].x * scale);
      int y1 = (int)(nodes[e.from].y * scale);
      int x2 = (int)(nodes[e.to].x * scale);
      int y2 = (int)(nodes[e.to].y * scale);
      int x3, y3, x20=0, x10=0, y20=0, y10=0, x0, y0;
      double ad=0;
      int len = (int)Math.abs(Math.sqrt((x1-x2)*(x1-x2) +
                              (y1-y2)*(y1-y2)) - e.len);

      int midpoint_x = (x2-x1)/4;
      int midpoint_y = (y2-y1)/4;
 
			if(nodes[e.from].isBB() || nodes[e.to].isBB())
				offgraphics.setColor(new Color(170,170,170));
			else
				offgraphics.setColor(e.edge_color);
      if(changed)
      {
      	offgraphics.drawLine(x1, y1, x2, y2);
      if (!e.is_visible)		
	offgraphics.drawString("Failed link", x1+midpoint_x*2, y1+midpoint_y*2);
      }
      x10 = (int)(nodes[e.from].x * scale);
      y10 = (int)(nodes[e.from].y * scale);
      x20 = (int)(nodes[e.to].x * scale);
      y20 = (int)(nodes[e.to].y * scale);
      if (x10>x20)
      {
       	int temp=x10;
       	int temp2=y10;
       	x10=x20;y10=y20;
       	x20=temp;y20=temp2;
      }
      int xd=x20-x10;
      int yd=y10-y20;
      int d1=10, d2=5;
      double alpha=Math.atan((double)yd/xd);
      ad=(alpha/3.14)*180;

      Color oldColor = offgraphics.getColor();
			if(!nodes[e.from].isBB() && !nodes[e.to].isBB()) {
			if (e.had_packet)
			{
				int xarray[]={e.oldx0, e.oldx1, e.oldx2, e.oldx3};
				int yarray[]={e.oldy0, e.oldy1, e.oldy2, e.oldy3};
				offgraphics.setColor(Color.white);
				//offgraphics.drawPolygon(xarray, yarray, 4);
				//offgraphics.fillPolygon(xarray, yarray, 4);
				offgraphics.fillOval(e.oldx0, e.oldy0,(int)(10*scale),(int)(10*scale));
				e.had_packet=false;
				offgraphics.setColor(Color.black);
				//offgraphics.drawLine(e.oldx0, e.oldy0, e.oldx1, e.oldy1);
				//for(int ij=0;ij<1000;ij++);
			}

				if (e.has_packet)
				{
					Color packColor;
					int j=FindColor(e.srcnode);
					if (j==-1)
					{
						int k=FindFreeColor();
						if (k==-1)
							packColor=Color.red;
						else
						{
							packColor=colors[k];
							taken[k]=e.srcnode;
						}
					}
					else
						packColor=colors[j];
					offgraphics.setColor(packColor);
      					midpoint_x = (int)Math.round((x20-x10)/4.0);
      					midpoint_y = (int)Math.round((y20-y10)/4.0);
      					x0=x10+e.pos*midpoint_x;
      					y0=y10+e.pos*midpoint_y;
					x1=x0+(int)Math.round(d1*scale*Math.cos(alpha));
					y1=y0-(int)Math.round(d1*scale*Math.sin(alpha));
					x2=x1-(int)Math.round(d2*scale*Math.sin(alpha));
					y2=y1-(int)Math.round(d2*scale*Math.cos(alpha));
					x3=x0-(int)Math.round(d2*scale*Math.sin(alpha));
					y3=y0-(int)Math.round(d2*scale*Math.cos(alpha));
					int xarray[]={x0, x1, x2, x3};
					int yarray[]={y0, y1, y2, y3};
					//offgraphics.drawPolygon(xarray, yarray, 4);
					//offgraphics.fillPolygon(xarray, yarray, 4);
					offgraphics.fillOval(x0, y0,(int)(10*scale),(int)(10*scale));
					e.oldx0=x0;
					e.oldy0=y0;
					e.oldx1=x1;
					e.oldy1=y1;	
					e.oldx2=x2;
					e.oldy2=y2;	
					e.oldx3=x3;
					e.oldy3=y3;
					e.had_packet=true;	
					e.pos++;
					if (e.pos==4)
					{
					    e.has_packet=false;
					    e.pos=1;
					}
				}
			}
	  
			offgraphics.setColor(oldColor);

			if (stress && changed) {
				String lbl = new Long(e.delay).toString();
				lbl += "ms,";
				if(e.bw >= 1000000) {
					display_bw = ((double)e.bw)/ 1000000.0;
					lbl += display_bw;
					lbl += "Mbps";
				}
				else {
					display_bw = ((double)e.bw)/ 1000.0;
					lbl += display_bw;
					lbl += "Kbps";
				}

				if(e.type == Edge.RED)
					lbl += " R";
				else if (e.type == Edge.NRED)
					lbl += "NR";
				else
					lbl += " T";
				lbl="";
				lbl+=x10;
				lbl+=", ";
				lbl+=y10;
				lbl+="  ";
				lbl+=x20;
				lbl+=", ";
				lbl+=y20;
				lbl+=" d ";
				lbl+=(int)ad;
				offgraphics.setColor(stressColor);
				offgraphics.drawString(lbl, x1 + (x2-x1)/2, y1 + (y2-y1)/2);
				offgraphics.setColor(edgeColor);
			}
    }

    FontMetrics fm = offgraphics.getFontMetrics();

    if (changed)
    for (int i = 0 ; i < nnodes ; i++) {

      //nodes[i].paintNode(offgraphics, pick, fm, scale, scale, 0, 0, true);

     //binding connections with receivers
      
      if (nodes[i].isSender())
	{
	    	offgraphics.setColor(Color.red);
		for(int j=0;j<nodes[i].num_of_receivers;j++)
		{
		int k=FindAddress(((Sender)nodes[i]).dest_addr[j]);
		if (k<nnodes)	
		{
		int x1 = (int)(nodes[i].x * scale);
		int y1 = (int)(nodes[i].y * scale);
		int x2 = (int)(nodes[k].x * scale);
		int y2 = (int)(nodes[k].y * scale);

		offgraphics.drawLine(x1, y1, x2, y2);
		simulation.AddBind(nodes[i].address,nodes[k].address);
		}
		}
	}
    }
    offgraphics.setColor(Color.black);

    if (line)
      offgraphics.drawLine((int)pick.x, (int)pick.y, where.x, where.y);

		offgraphics.setFont(sans_serif8);
    		offgraphics.drawString(infoMessage, 10, 10);

		// Now Draw a Polygon around each domain

    if (changed)
    {
    for (int i = 0 ; i < nnodes ; i++) 
      nodes[i].paintNode(offgraphics, pick, fm, scale, scale, 0, 0, true);
    }

    //setVisible(true);
    changed = false;
  } // update()

  private void updateInfoMessage(Node pick) {
	  if (pick != null) {
      
		  String info = new String("");	
		  // when I don't do casting tings get screwed up
		  if (pick.isRouter() || pick.isBRouter())
			  info += pick.lbl + "/" + pick.externalID;
		  else if (pick.isSender()) {
			  info += pick.lbl + "/" + ((Sender)pick).externalID;
			  if (((Sender)pick).dest_addr[0] < 0xE000000) {
				  info += " DEST (unicast): " + ((Sender)pick).dest_addr[0];
			  }
			  else
				  info += " DEST (mcast): "
					  + ReceiverInteraction.toIP( ((Sender)pick).dest_addr[0]);
			  info += " Params: (";
			  for (int k = 0; k < 7; k++)
				  info += ((Sender)pick).params[k] + ", ";
			  info += ((Sender)pick).params[7] + ")";

			  info += " Sender Type: ";
		
			  switch(((Sender)pick).sender_type) {
					case(Sender.EXPO):
						info += "E";
						break;
					case(Sender.CONSTANT):
						info += "C";
						break;
					case(Sender.PARETO):
						info += "P";
						break;
					case(Sender.FARIMA):
						info += "f";
						break;
					case(Sender.TCP_FTP):
						info += "TF";
						break;
					case(Sender.TCP_TELNET):
						info += "TT";
						break;
					default:
						info += "u";
			  } // switch

			  info += " Traffic: ";

			  switch(((Sender)pick).sender_traffic) {
					case(Sender.BE):
						info +="BE";
						break;
					case(Sender.EF):
						info +="EF";
						break;
					default:
						info +="T?";
			  } /* sender traffic switch */
													  
		  }
		  else {  // it is receiver
			  if (((Receiver)pick).rec_type == Receiver.UDP) {
				  info += pick.lbl + "/" + ((Receiver)pick).externalID;
				  if (((Receiver)pick).groupindex == -1)
					  info += " Unicast";
				  else
					  info += " Mcast Group: " +
						  ReceiverInteraction.toIP(mcast[((Receiver)pick).groupindex].addr);
				  info += ", Filter type: " + ((((Receiver)pick).filter) ?
										   "WF" : "FF");
				  info += ", Home Agent: " + ((Receiver)pick).homeagent;
			  }
			  else {
				  info += pick.lbl + " TCP ";
			  }
		  }
		  infoMessage = info;
	  }
  } // UpdateInfoMessage()

	public void mousePressed(Graph g, MouseEvent evt) {
		move = false;
		line = false;
		WarnDialog warn_diag;
		int x = evt.getX();
		int y = evt.getY();
		int k;
		int scaled_x, scaled_y;
		boolean changed = false;
		long address;
		
		scaled_x = (new Double(x * (1/scale))).intValue();
		scaled_y = (new Double(y * (1/scale))).intValue();

		double bestdist = Double.MAX_VALUE;

		// this for loop tries to find the target node based on shortest distance
		for (int i = 0 ; i < nnodes ; i++) {
			Node n = nodes[i];
			double dist = (n.x - scaled_x) * (n.x - scaled_x) +
				(n.y - scaled_y) * (n.y - scaled_y);
			if (dist < bestdist) {
				pick = n;
				index=i;
				bestdist = dist;
			}
		}


		if(createType == CHANGE_NODE_CHAR) {
			if (pick !=null) {
				if(pick.isSender()) {
					// Update Sender Characteristics
					int sender_type;
					int sender_traffic;
					int senderid;
					int ostype, ostraffic;
					senderid = pick.externalID;

					ostype =((Sender)pick).sender_type;
					ostraffic = ((Sender)pick).sender_traffic;
		  			/*
					if(pick.sender_type == Sender.TCP_TELNET ||
						 pick.sender_type == Sender.TCP_FTP) {
						TCPSenderInteraction tcpsi = new TCPSenderInteraction(g,senderid,orig_m, pick.num_of_receivers, ostype, ostraffic);

						pick = nodes[findNode("Sender "+senderid)];
						sender_type = tcpsi.getStype();
						sender_traffic = tcpsi.getStraffic();

						((Sender)pick).sender_type = sender_type;
					}
					else {	
					*/
						// UDP Sender
						double tmp[] = new double[Sender.PARAMS];
						int orig_m[] = new int[Sender.PARAMS];
						String orig_tspec_parms[] = new String[Sender.PARAMS];

						senderid = pick.externalID;
						for(k = 0; k < Sender.PARAMS; k ++) {
							orig_tspec_parms[k]=new Double(((Sender)pick).params[k]).toString();
						}

						sender_type = ((Sender)pick).sender_type;
						sender_traffic = ((Sender)pick).sender_traffic;

						TspecInteraction p = new TspecInteraction(g, senderid,
						orig_tspec_parms,orig_m,pick.num_of_receivers,sender_type,sender_traffic);

						pick = nodes[findNode("Sender "+senderid)];
						sender_type = p.getParams(tmp);
						sender_traffic = p.getStraffic();
						for (k = 0; k < Sender.PARAMS; k++)
							((Sender)pick).params[k] = tmp[k];

						((Sender)pick).sender_type = sender_type;
					//}
					changed = true;
				} // Sender
			} // !null
	  
			if (changed) {
				warn_diag = new WarnDialog(g, "Warning!");
				warn_diag.show();
				changed = false;
			}
		} // CHANGE_NODE_CHAR 
    
    else if ((evt.getModifiers() == InputEvent.BUTTON2_MASK) || //middle button
						 (evt.getModifiers() == InputEvent.BUTTON3_MASK)) {
			if (pick != null) {
				updateInfoMessage(pick);

				if ((pick.isRouter() || pick.isBRouter()) && createType != RE_ARRANGE
						&& evt.getModifiers() == InputEvent.BUTTON3_MASK)
					// only with right button we view file...

					new StatusViewer("/var/tmp/rsvpd.log."+ ((Router)pick).externalID);

				// For Mobile RSVP: pressing right button on receiver 
				// opens prompt to choose new Foreign agent
				if (pick.isReceiver() && 
						evt.getModifiers() == InputEvent.BUTTON3_MASK) {
					MoveReceiver mr = new MoveReceiver(g, pick.externalID);
					int n[] = new int[1];
					int o[] = new int[1];
			  
					mr.getData(n);
					if (n[0] >= 0 && n[0] < nnodes)
						handoff(pick.externalID, n[0]);
				}
			}
    } else {
      switch (createType) {
				case GraphPanel.ADD_SENDER:
					double tmp[] = new double[Sender.PARAMS];
					int sender_type;
					int sender_traffic;
					int start, stop;
					TspecInteraction p = new TspecInteraction(g, itemCount,
					Tspec_defaults, zero_m,	0, Sender.PARETO, Sender.EF);

					sender_type = p.getParams(tmp);
					sender_traffic = p.getStraffic();

					start = p.getStartTime();
					if (start<0) start=0;
					stop = p.getStopTime();
			                address = domains[this.cur_domain].generateAddress();
					IPAddress add=new IPAddress(address); 
					System.out.println("Added sender with address "+add.toString());
					int s = simulation.AddSender(this.cur_domain, tmp, sender_type,
						sender_traffic, start, stop, add.Address);
					addSender(add, x,y,s, sender_type,sender_traffic, start,stop, cur_domain);
					pick = nodes[FindAddress(add.toLong())];

					for (k = 0; k < Sender.PARAMS; k++)
						((Sender)pick).params[k] = tmp[k];

					((Sender)pick).sender_type = sender_type;
					itemCount++;
					changed=true;
					break;
				case GraphPanel.ADD_TCP_SENDER:
					int straffic;
					int stype;
					int destinations[] = new int[Sender.NUM_OF_RECS];
					int rec_num;
					double srate;
					int data;
					int sleep;
			
					TCPSenderInteraction tcpsi =
						new TCPSenderInteraction(g,itemCount,zero_m, 0,
																		 Sender.TCP_FTP, Sender.BE);

					straffic = tcpsi.getStraffic();
					stype = tcpsi.getStype();
					rec_num = tcpsi.getDestinations(destinations);
					srate = tcpsi.getSrate();
					data = tcpsi.getData();
					sleep = tcpsi.getSleep();
					start = tcpsi.getStart();
			
					int t =simulation.AddTCPSender(this.cur_domain, destinations,srate,rec_num,stype,
						straffic, data, sleep, start);
					addTCPSender("Sender "+itemCount, rec_num, x, y, t, stype,
											 straffic, data, sleep, start, cur_domain);
					pick = nodes[findNode("Sender "+itemCount)];

					for(k = 0; k < rec_num; k++)
						((Sender)pick).dest_addr[k] = destinations[k];

					((Sender)pick).params[0] = srate;
			
					((Sender)pick).sender_type = stype;
					itemCount++;
					changed=true;
					break;
				case GraphPanel.ADD_ROUTER:
			                address = domains[this.cur_domain].generateAddress();
					add=new IPAddress(address); 
					System.out.println("Added router with address "+add.toString());
					addRouter(add, x, y,
						   simulation.AddRouter(IROUTER, this.cur_domain, 2,add.Address),
						   this.cur_type, this.cur_domain, IROUTER);
					pick = nodes[FindAddress(add.toLong())];
					itemCount++;
					break;
				case GraphPanel.ADD_BROUTER:
			                address = domains[this.cur_domain].generateAddress();
					add=new IPAddress(); 
					System.out.println("Added brouter with address "+add.toString());
					addRouter(add, x, y,
						   simulation.AddRouter(BROUTER, this.cur_domain, 2,add.Address),
						   this.cur_type, this.cur_domain, BROUTER);
					pick =nodes[FindAddress(add.toLong())];
					itemCount++;
					changed=true;
					break;
				case GraphPanel.ADD_RECEIVER:
					ReceiverInteraction r =
						new ReceiverInteraction(g, mcast, nmcastgroups, itemCount);
					boolean b[] = new boolean[1];	
					int answer = r.getAddr(b);
			                address = domains[this.cur_domain].generateAddress();
					add=new IPAddress(address); 
					System.out.println("Added receiver with address "+add.toString());
					if (answer == -1)
						addReceiver(add, x, y, simulation.AddReceiver(this.cur_domain,-1, b[0], add.Address), cur_domain);
					else
						addReceiver(add, x, y, simulation.AddReceiver(this.cur_domain,(int)mcast[answer].addr,b[0],add.Address), cur_domain);
					pick = nodes[FindAddress(add.toLong())];
		
					if (answer != -1)
						((Receiver)pick).groupColor = mcast[answer].mycolor;

					((Receiver)pick).groupindex = answer;
					((Receiver)pick).filter = b[0];
					((Receiver)pick).rec_type = Receiver.UDP;
					itemCount++;
					changed=true;
					break;
				case GraphPanel.ADD_TCP_RECEIVER:
					add=new IPAddress(); 	//fix this
					addReceiver(add, x, y, simulation.AddTCPReceiver(this.cur_domain), cur_domain);
					pick = nodes[findNode("Receiver "+itemCount)];
					((Receiver)pick).groupindex = -1;
					((Receiver)pick).filter = false;
					((Receiver)pick).rec_type = Receiver.TCP;
					itemCount++;
					changed=true;
					break;
				case GraphPanel.ADD_EDGE:
					if (pick != null) {
						COST = Graph.getEdgeCost();
						where = new Point(x, y);
						line = true;
					}
					changed=true;
					break;
				case GraphPanel.BIND_PAIRS:
					line = false;
					break;
				case GraphPanel.DELETE_BIND:
					if (pick != null) {
						line = false;
					}
					break;		
				case GraphPanel.REMOVE_EDGE:
					where = new Point(x, y);
					line = true;
					break;
				case GraphPanel.REMOVE_NODE:
					if (bestdist < 400)   // ??
						removeNode();
					pick = null;
					break;
				case GraphPanel.NONE:
					pick = null;
					break;
				case GraphPanel.RE_ARRANGE:
					move = true;
					break;
				default:
					System.out.println("ERROR: GraphPanel.mousePressed: unknown command for switch statement");
					break;
      }
      updateInfoMessage(pick);
    }

    if (pick == null)
      return;
    
    pickfixed = pick.fixed;
    pick.fixed = true;


		if (!line) {
      pick.x = scaled_x;
      pick.y = scaled_y;
    }

    repaint();

  } /* mousePressed() */ 

  public void mouseDragged(MouseEvent evt) {

    		int x = evt.getX();
		int y = evt.getY();

		int scaled_x, scaled_y;
		
		scaled_x = (new Double(x * (1/scale))).intValue();
		scaled_y = (new Double(y * (1/scale))).intValue();

		if (pick == null)
			return;

		if (line) {
			where.x = scaled_x;
			where.y = scaled_y;
		}
		else if (move){
			pick.x = scaled_x;
			pick.y = scaled_y;
		}
		changed=true;
		repaint();
  }

  public void mouseClicked(MouseEvent evt) {
	if ((createType == BIND_PAIRS) || (createType==DELETE_BIND))
	{
	    	int x = evt.getX();
    		int y = evt.getY();
		int scaled_x, scaled_y;

		scaled_x = (new Double(x * (1/scale))).intValue();
		scaled_y = (new Double(y * (1/scale))).intValue();

		double bestdist = Double.MAX_VALUE;
	
		Node newPick=null;
	
		// this for loop tries to find the target node based on shortest distance
		for (int i = 0 ; i < nnodes ; i++) {
			Node n = nodes[i];
			double dist = (n.x - scaled_x) * (n.x - scaled_x) +
				(n.y - scaled_y) * (n.y - scaled_y);
			if (dist < bestdist) {
				newPick = n;
				index = i;
				bestdist = dist;
			}
		}
		if (newPick!=null)
		{
			if (newPick.isSender())
			{
                        	pointone=newPick;
                        	return;
			}
			else if ((newPick != pointone) && (pointone!=null) && (newPick.isReceiver())) 
			{
			int found=-1;
			for(int i=0;i<pointone.num_of_receivers;i++)
			{
				if(((Sender)pointone).dest_addr[i]==index)
				{
					if (createType==BIND_PAIRS)
					{
					return;
					}
					else
					{
						found=i;
						break;
					}
				}
			}
			if (createType==DELETE_BIND)
			{
				 if(found!=-1)
				{
					for(int i=found;i<pointone.num_of_receivers-1;i++)
					{
						((Sender)pointone).dest_addr[i]=((Sender)pointone).dest_addr[i+1];
					}
					pointone.num_of_receivers--;
					System.out.println("Deleted binding between "+pointone.lbl+" and "+newPick.lbl);			
					changed = true;		
				}
			else
				System.out.println("No such binding");
			}
			else
			{
			//System.out.println("Adding link between "+pointone.lbl+" and "+newPick.lbl);
                        ((Sender)pointone).dest_addr[pointone.num_of_receivers] = newPick.address;
			pointone.num_of_receivers++;
			changed = true;
			}
		}
		}
	}
	else
		pointone = null;
	}

  public void mouseReleased(MouseEvent evt) {
    int x = evt.getX();
    int y = evt.getY();

		int scaled_x, scaled_y;

		scaled_x = (new Double(x * (1/scale))).intValue();
		scaled_y = (new Double(y * (1/scale))).intValue();

    // GroupList.Update();
    if (pick == null)
      return;
    Node newPick=pick;
   double bestdist = Double.MAX_VALUE;
   for (int i = 0 ; i < nnodes ; i++) {
	Node n = nodes[i];
	double dist = (n.x - scaled_x) * (n.x - scaled_x) +
	(n.y - scaled_y) * (n.y - scaled_y);
	if (dist < bestdist) {
		newPick = n;
		bestdist = dist;
	}
}
    if ((newPick != pick) && (createType == BIND_PAIRS)) {
	if (pick.isSender() && newPick.isReceiver())
	System.out.println("Adding link between "+pick.lbl+" and "+newPick.lbl);
	}
    if (line) {

			if ((newPick != pick) && (createType == ADD_EDGE)) {
				LinkInteraction l = new LinkInteraction();
				long delay = l.getDelay();
				long bw = l.getBw();
				int type = l.getquetype();
				int min_thres = l.getminthres();
				int max_thres = l.getmaxthres();
				int quesize = l.getquesize();
				int pquesize = l.getpquesize();
			        // Fix this
				addEdge(newPick.address, pick.address,EDGE_WEIGHT+25*COST, delay,bw, type, min_thres, max_thres, quesize, pquesize);
			}
			else if (createType == REMOVE_EDGE) {
				removeEdge(newPick.lbl, pick.lbl);
			}
      
			updateInfoMessage(newPick);
    }
    else  if (move) {
			pick.x = scaled_x;
			pick.y = scaled_y;
			changed=true;
    }
    pick.fixed = pickfixed;
    pick = null;
    line = false;
    
    repaint();
  } /* mouseReleased() */

  public void start() {
    relaxer = new Thread(this);
    relaxer.start();
  }

  public void stop() {
    relaxer.stop();
  }

  private void handoff(int id, int n) {
	int o;

	// handoff is impossible if destination is not a router
	if (!nodes[n].isRouter()) {	
	  System.out.println("Cannot move receiver to not-Router agent...");
	  return;
	}

	// let's find the currently attached one ourselves:
	o = -1;
	for (int i = 0; i < nedges; i++) {
	  if (edges[i].from == id) {
		o = edges[i].to;
		break;
	  }
	  if (edges[i].to == id) {
		o = edges[i].from;
		break;
	  }
	}	

	removeEdge(id, o);
        // Fix this
	//addEdge(n, id, EDGE_WEIGHT+25*COST, GraphPanel.DELAY, GraphPanel.BW,
	//		Edge.TAILDROP, Edge.MIN_THRES, Edge.MAX_THRES,
	//				Edge.QUESIZE, Edge.PQUESIZE);
	boolean prevstate[] = new boolean[nnodes];
	for (int i = 0 ; i < nnodes ; i++) {
	  prevstate[i] = nodes[i].fixed;
	  nodes[i].fixed = false;
	}

	relax();
	for (int i = 0 ; i < nnodes ; i++) {
	  nodes[i].fixed = prevstate[i];
	}
	
	simulation.Handoff(id, ((Receiver)nodes[id]).homeagent, o, n);
  }

 int FindColor(int id)
	{
	for(int i=0;i<taken.length;i++)
		if(taken[i]==id)
			return i;
	return -1;
	}

 int FindFreeColor()
	{
	for(int i=0;i<taken.length;i++)
		if(taken[i]==-1)
			return i;
	return -1;
	}
void SimulateNSteps(int delay, int step, boolean nogui)
{
	how_long = how_long+step;
 	simulation.SimulateNSteps(delay, step, nogui);
        simulate = true;
}

public void focusGained(FocusEvent e)
{
	changed=true;
	//repaint();
}
public void focusLost(FocusEvent e)
{
	changed=true;
	//repaint();
}

public void adjustmentValueChanged(AdjustmentEvent e)
{
        changed=true;
        repaint();
}

  public long FindNode(int index)
  {
	if (index>nnodes)
		return -1;
	else
		return nodes[index].address;

  } 

  public int FindAddress(long address)
  {
	for (int i=0;i<nnodes;i++)
	{
		if (nodes[i].address==address)
			return i;
	}
	return -1;
  }
  
 public void AddDomain()
 {
   domains[ndomains] = new Domain();
   System.out.println("AA "+auto_address);
   if (auto_address)
   {
     int address[] = new int[4];
     long val=0;
     for (int i=0;i<4;i++)
     {	
        if (i>0)
          address[i] = (int)(Math.random()*255);
        else
          address[i] = (int)(Math.random()*127);
	System.out.println("Add "+i+" "+address[i]);
        val = val*256 + (long)address[i];
     	System.out.println("val "+val);
     }
     System.out.println("val "+val);
     domains[ndomains].setPrefix(val);
     int mask = 1 + (int)(Math.random()*30);
     domains[ndomains].setMask(mask);
   }
   else
   {
     DomainInteraction d = new DomainInteraction(parent_graph); 
     System.out.println("PRef "+d.prefix);
     domains[ndomains].setPrefix(d.prefix);
     domains[ndomains].setMask(d.mask);
   }
   ndomains++;
   cur_domain = ndomains-1;
   //System.out.println("Adding new domain "+ cur_domain);
 }

}

class WarnDialog extends Dialog implements ActionListener {
  TextField field;
  Button b;

  WarnDialog(Frame dw, String title) {
	super(dw, title, false);
	this.setModal(true);

	Panel p1 = new Panel();
	Label label = new Label("Warning!");
	p1.add(label);
	add("North", p1);

	Panel p2 = new Panel();
	Label label2 = new Label("You have to save and quit for the changes to take effect");
	p2.add(label2);
	add("Center", p2);

	Panel p3 = new Panel();
    b = new Button("OK");
	p3.add(b);
	add("South", p3);
	b.addActionListener(this);
	pack();
  }

  public void actionPerformed(ActionEvent event) {
	setVisible(false);
  }
 
}

  
