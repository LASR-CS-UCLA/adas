import java.io.*;
import java.awt.*;


class ParsecSimulation {
  static int COLORCOUNTER = 0;
 static boolean isbatch = false;
  final public static int IROUTER=0, BROUTER=1;
  
  int MAXHOSTS;
  int NUM_GROUPS;
  final static int NO = 0;
  final static int FROM = 1;
  final static int TO   = 2;
  final static int BOTH = 3;

  static GraphPanel panel; /* there's a one to one association with the panel
					 * and we need to know which one is ours
					 */
  static Graph graph;		/* same here */

  public ParsecSimulation(Graph g, GraphPanel p, int serverPort, String debugArgs[]) {
		MAXHOSTS = 200;
		NUM_GROUPS = 2;
		panel = p;
		graph = g;
		if(debugArgs.length == 3)
			isbatch=true;
		//simData = new SimulationData(MAXHOSTS, NUM_GROUPS);
		NativeInitialize(serverPort, debugArgs);
  }

	public int simulAddTracer(int node, int src, int dst, int proto) {
		return(NativeAddTracer(node, src, dst, proto));
	}
	
  public int AddBind(long sender, long receiver)
  {
	return NativeAddBind(sender,receiver);
  }
  public int AddSender(int domain, double t[], int stype, int straffic, int start, int stop, long address) {
		return NativeAddSender(domain, t[0],t[1],t[2],t[3], t[4],t[5], t[6], t[7], stype, straffic, start, stop, address);
}

public int AddDomain(long address, int mask)
{
	return NativeAddDomain(address,mask);
}

	public int AddTCPSender(int domain, int dest_addr[], double srate, int recnum, int stype,
							int straffic, int data, int sleep, int start) {
	  // System.out.println("AddTCPSender Called");
		
		return NativeAddTCPSender(domain, dest_addr[0], dest_addr[1], dest_addr[2],
								  dest_addr[3], dest_addr[4], srate,
								  recnum, stype, straffic, data, sleep, start);
	}
	
  public int AddBB(int domain) {
		return NativeAddBB(domain);
  }

  public int RemoveBB(int BB_ID) {
		return NativeRemoveBB(BB_ID);
  }

  public int RemoveSender(int senderID) {
		// System.out.println("RemoveSender Called");
		return NativeRemoveSender(senderID);
  }

  public int AddReceiver(int domain, int a, boolean b, long address) {
		if (b == false)
			return NativeAddReceiver(domain, a, 0, address);
		/* else */
		return NativeAddReceiver(domain, a, 1, address);
  }

	public int AddTCPReceiver(int domain) {
	  // System.out.println("AddTCPReceiver Called");
		return NativeAddTCPReceiver(domain);
	}

  public int RemoveReceiver(int routerID) {
		System.out.println("RemoveReceiver Called");
		return NativeRemoveReceiver(routerID);
  }


  public int AddRouter(int router_type, int domain, int domaintype, long address) {
		return NativeAddRouter(router_type, domain, domaintype, address);
  }

  public int RemoveRouter(int routerID) {
		System.out.println("RemoveRouter Called");
		return NativeRemoveRouter(routerID);
  }

  public int AddDirectedEdge(int sourceID, int destID, int cost,
														 long delay, long bw, int type,
														 int min_thres, int max_thres, int quesize,
														 int pquesize,int which) {
		// System.out.println("AddDirected EdgeCalled");
		return NativeAddDirectedEdge(sourceID, destID, cost, delay, bw, type,
																 min_thres, max_thres, quesize, pquesize,
																 which);
  }

  public int RemoveDirectedEdge(int sourceID, int destID) {
		System.out.println("RemoveDirectedEdge Called");
		return NativeRemoveDirectedEdge(sourceID, destID);
  }

  public int SimulateNSteps(int delay, int nSteps, boolean nogui) {
		int status;
		status = NativeSimulateNSteps(delay, nSteps, (nogui == false)? 0 : 1);
		return status;
  }

  public void readTimeUpdate() {
		NativeReadTimeUpdate();
  }

  public void Handoff(int rec, int ha, int oa, int fa) {
		System.out.println("HandOff Called");
		NativeHandoff(rec, ha, oa, fa);
  }

  public int QuitSimulation() {
		System.out.println("QuitSimulation Called");
		return NativeQuitSimulation();
  }

  public int ResetSimulation() {
		System.out.println("ResetSimulation Called");
		return NativeResetSimulation();
  }

  
	public native int NativeInitialize(int serverPort, String debugArgs[]);
	public native int NativeAddTracer(int node, int src, int dst, int proto);
	public native int NativeAddSender(int domain, double t0, double t1, double t2, double t3, double t4, double t5, double t6, double t7, int s, 
	int t, int start, int stop, long address);
	public native int NativeAddTCPSender(int domain, int dest0, int dest1, int dest2, int dest3, int dest4, double srate,
	int r, int s, int t, int data, int sleep, int start);
	public native int NativeRemoveSender(int serverID);
	public native int NativeNone();
	public native int NativeAddBind(long sender, long receiver);
	public native int NativeAddDomain(long address, int mask);
	public native int NativeAddReceiver(int domain, long a, int b, long address);
	public native int NativeAddTCPReceiver(int domain);
	public native int NativeRemoveReceiver(int serverID);
	public native int NativeAddRouter(int router_type, int domain, int domaintype, long address);
	public native int NativeRemoveRouter(int routerID);
	public native int NativeAddBB(int domain);
	public native int NativeRemoveBB(int BB_ID);
	public native int NativeAddDirectedEdge(int sourceID, int destID,
																					int cost, long delay, long bw,
																					int type, int min_thres,
																					int max_thres, int quesize,
																					int pquesize, int which);
	public native int NativeRemoveDirectedEdge(int sourceID, int destID);
	public native int NativeSimulateNSteps(int delay, int nSteps, int nogui);
	public native int NativeQuitSimulation(); 
	public native void NativeHandoff(int rec, int ha, int oa, int fa);
	public native int NativeResetSimulation();
  public native void NativeReadTimeUpdate();
  
 static {
    System.loadLibrary("JavaNativeSocket");
  }
  

  /*  public int SetGroupData(int serverIndex, int groupIndex, int serverID,
			  int groupID, int status, double signalReceived,
			  double zCrossing) {
    return 1;
  }*/

  synchronized public void UpdateColors(int message_type, int srcnode,
			   int fromnode, int tonode,  int time_now, int dest) {
	// first we must locate the edge in question
                //System.out.println("GUI upcall "+fromnode+" to "+tonode);
		int from = panel.FindAddress( fromnode );
		int to = panel.FindAddress( tonode );
		int mode = 0;
		int x;
		
		if (isbatch == false)
			graph.time.setText(""+time_now);
		
		if (message_type == GraphPanel.TIME) {
			
			if(isbatch == false) {
				graph.time.setText(""+time_now);
			        System.out.println("Time now is:" + time_now);
				panel.update();
			} else
				graph.batch_time = time_now;
			return;
		}
		else if (message_type == GraphPanel.DATA || message_type == GraphPanel.FAILED || message_type == GraphPanel.RECOVERED)
		{
                System.out.println("should animate, type "+message_type);
		// compare with edges currently there:
		for (x = 0; x < panel.nedges; x++) {
			System.out.println("Looking for "+from+" and "+to+" now "+panel.edges[x].from+" "+panel.edges[x].to);
			if (( panel.edges[x].from == from && panel.edges[x].to == to) || (panel.edges[x].to == from && panel.edges[x].from == to))
				break;
			}
	
		if ( x == panel.nedges)
			if (message_type!=GraphPanel.RECOVERED)
				return;
			else
			{
				x=panel.nedges++;
				panel.edges[x]=new Edge();
				panel.edges[x].from=from;
				panel.edges[x].to=to;
			}
              	panel.edges[x].fromnode = from;
             	panel.edges[x].tonode = to;
		if (message_type == GraphPanel.DATA)
		{
			System.out.println("DATA");
                	panel.edges[x].has_packet = true;
                	panel.edges[x].srcnode = srcnode;
		}
		else if (message_type == GraphPanel.FAILED)
	        {
			panel.edges[x].edge_color = Color.magenta;
			panel.edges[x].is_visible = false;
			panel.changed=true;
		}
		else
	        {
			panel.edges[x].edge_color = Color.black;
			panel.edges[x].is_visible = true;
			panel.changed=true;
		}
		}
		else if (message_type==GraphPanel.TOPOLOGY)
		{
			System.out.println("TOPOLOGY received");
			System.out.println("from "+from+" to "+to);
		}
		//panel.update();	
  } // UpdateColors()	

  private Color getColor(int message_type)
		{
			Color answer = Color.white;
			switch (message_type) {
				case GraphPanel.RSVP_RESV:
					answer = Color.blue; //new Color(COLORCOUNTER++);
					break;
				case GraphPanel.RSVP_RESV_TEAR:
					answer = Color.magenta;
					break;
				case GraphPanel.RSVP_PATH_TEAR:
					answer = Color.orange;
					break;
				case GraphPanel.RSVP_PATH_ERR:
					answer = Color.yellow;	
					break;
				case GraphPanel.RSVP_RESV_ERR:
					answer = Color.red;	
					break;
				case GraphPanel.RSVP_CONFIRM:
					answer = Color.cyan;
					break;
				case GraphPanel.RSVP_MAX_MSGTYPE:
					answer = Color.black;
					break;
				case GraphPanel.RSVP_PATH:
					answer = Color.green;
				case GraphPanel.DATA:
					answer = Color.white;
					break;
			}
			return answer;
		}

  public void PrintSimData() {
    System.out.println("PrintSimData called");
  }
} // class ParsecSimulation










