	
import java.util.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import java.io.*;


///////////////////////////////////////////////////////////////////////

public class Graph extends Frame implements ActionListener, ItemListener,
TextListener, WindowListener, ComponentListener
{
  final public static int IROUTER=0, BROUTER=1;
  final public static int UDP_SENDER = 0;
  final public static int TCP_SENDER = 1;
  final public static int UDP_RECEIVER = 2;
  final public static int TCP_RECEIVER = 3;
  final public static int BB = 4;
  final public static int SENDER = 5;
  final public static int RECEIVER = 6;
	static Font           sans_serif6, sans_serif8;

	static {
		sans_serif6 = new Font("SansSerif", Font.PLAIN, 6);
		sans_serif8 = new Font("SansSerif", Font.PLAIN, 8);
	}	 
  MenuBar my_menubar;
  Button ZoomIn, ZoomOut;
  GraphPanel my_panel;
  TextField domain_number;
  Choice domain_type;
  int domaintype=1;
  static int maxx=0, maxy=0;
  int delay, step;
  boolean simulate=false, nogui=true;
  public static int start = 0;

  // Reinsert the ScrollPane, but now to show multicast groups.
  ScrollPane statuspanel;
  ScrollPane topo_panel;
  ScrollPane s;
  Legend legend;

  Menu file_choices, create_choices, change_choices;
  Checkbox stationaryTopologyCheckbox;
  Checkbox noGUI;
  static TextField step_choice, upcall_choice;
  
  Button StepN;
  Label  message,   	// current action message
	time;			  	// simulation time message
  static int global_clock = 0;
  int cost = 1;
  boolean batch = false;
  int batch_time = 0;

  GridBagLayout gridbag = new GridBagLayout();
  static EventQueue		queue = null;


  public Graph(int port, String debugArgs[]) {
    	super("IRLsim");


		Dimension panel_dim;
		String version;
		Toolkit toolkit = getToolkit ();
    		queue = toolkit.getSystemEventQueue ();
		/* first check to see if we are going to run in batch mode */
		System.out.println("Debug args length "+debugArgs.length);
		for(int i=0;i<debugArgs.length;i++)
			System.out.println(debugArgs[i]);
		if(debugArgs.length == 3) {
			batch = true;
			
			System.out.println("Running in batch mode");
			System.out.println("Loading topology: "+debugArgs[1]);
			my_panel = new GraphPanel(this, port, debugArgs);
			
			my_panel.start();
			try {
				FileInputStream x = new FileInputStream(debugArgs[1]);
				FileOutputStream out = new FileOutputStream("filelog.txt");
				InputStreamReader y = new InputStreamReader(x);
				DataOutputStream output = new DataOutputStream(out);
				BufferedReader input = new BufferedReader(y);
				version = input.readLine();
				output.writeInt(100);
	  			output.writeChars(debugArgs[1]);
				output.flush();
				output.close();
				out.flush();
				out.close();
				if(version.startsWith("V2"))
					LoadTopology_V2(debugArgs[1]);
				else
					LoadTopology_legacy(debugArgs[1]);
				x.close();
				my_panel.changed=true;
				my_panel.repaint();
			}
			catch (java.io.IOException e) {
				System.out.println("Could not open topology file");
			}

			System.out.println("Running simulation for " + debugArgs[2] + " seconds");
			int step = Integer.parseInt(debugArgs[2]);
			
			my_panel.simulation.SimulateNSteps(0, step, true);
			
			while (batch_time < step) {
				my_panel.simulation.readTimeUpdate();
				System.out.println("Time now is: "+batch_time);
			}
			
			my_panel.simulation.QuitSimulation();
			//try{
			//System.in.read();
			//} catch (Exception E) {}
			System.exit(0);
		} // batch mode
    
    setLayout(new BorderLayout());
    //setLayout(gridbag);

    my_menubar = new MenuBar();
    setMenuBar(my_menubar);

	my_panel = new GraphPanel(this, port, debugArgs);
	my_panel.start();
	my_panel.requestFocus();
	s=new ScrollPane(ScrollPane.SCROLLBARS_ALWAYS);
        TextArea t=new TextArea();
	s.add(my_panel);
	s.addComponentListener(this);
	Adjustable ha=s.getHAdjustable();
	Adjustable va=s.getVAdjustable();
	ha.addAdjustmentListener(my_panel);
	va.addAdjustmentListener(my_panel);
	add("Center", s);
	Panel north = new Panel();
    	add("North", north);
    	north.setLayout(gridbag);

    Panel south = new Panel();
    add("South", south);
    south.setLayout(gridbag);
    GridBagConstraints c = new GridBagConstraints();
    statuspanel = new ScrollPane(ScrollPane.SCROLLBARS_AS_NEEDED);
    //statuspanel.setSize(150, 400);
    statuspanel.setSize(150, 300);
    legend = new  Legend(my_panel);
    statuspanel.add(legend);

    //add("East", statuspanel);
	

    //System.out.println("groupInfo WAS here");
    //info = new Info();
    //new Thread(info);
    //statuspanel.add(info);


    my_panel.stress = false;
    
    Checkbox edgeCostCheckbox = new Checkbox("Show link char", false);
    stationaryTopologyCheckbox = new Checkbox("Stationary Topology");

    noGUI = new Checkbox("GUI participation");
    //Step1 = new Button("Step 1");
    StepN = new Button("Step N");
    step_choice = new TextField("100", 8);
    upcall_choice = new TextField("500", 4);
		ZoomIn = new Button("Zoom In");
		ZoomOut = new Button("Zoom Out");

		south.add(noGUI);
    south.add(edgeCostCheckbox);
    south.add(stationaryTopologyCheckbox);
    south.add(StepN);
    south.add(step_choice);
		south.add(new Label("Sec"));
		south.add(ZoomIn);
		south.add(ZoomOut);


    edgeCostCheckbox.addItemListener(this);
    stationaryTopologyCheckbox.addItemListener(this);
    StepN.addActionListener(this);
	ZoomIn.addActionListener(this);
	ZoomOut.addActionListener(this);

    file_choices = makeMenu("File", new Object[] {
	  "Load Topology",
		"Save Topology",
		"Print Topology",
		"-",
		"Quit"
		},
	  this);
    my_menubar.add(file_choices);

    create_choices = makeMenu("Create", new Object[] {
		new MenuItem("Add UDP Sender",
					 new MenuShortcut(KeyEvent.VK_S)),
			new MenuItem("Add TCP Sender",
						 new MenuShortcut(KeyEvent.VK_T)),
			new MenuItem("Add Interior Router",
						 new MenuShortcut(KeyEvent.VK_R)),
			new MenuItem("Add Border Router",
						 new MenuShortcut(KeyEvent.VK_B)), 	
		new MenuItem("Add UDP Receiver",
						 new MenuShortcut(KeyEvent.VK_D)),
			new MenuItem("Add TCP Receiver",
						 new MenuShortcut(KeyEvent.VK_A)),
			new MenuItem("Add BB",
						 new MenuShortcut(KeyEvent.VK_V)),
			new MenuItem("Add Link",
						 new MenuShortcut(KeyEvent.VK_E)),
			new MenuItem("New Multicast Group",
						 new MenuShortcut(KeyEvent.VK_M)),
			new MenuItem("New Domain",
						 new MenuShortcut(KeyEvent.VK_G))}, this);

    my_menubar.add(create_choices);
	change_choices = makeMenu("Change/Delete",new Object[] {					 
		"-",
		"Remove Node",
		"Remove Link",
		"-",
		"Re-arrange Topology",
		"Change node characteristics",
		"Bind senders with receivers",
		"Delete sender/receiver bindings",
		"Reset Topology"
		},
	  this);
    my_menubar.add(change_choices);

        message = new Label("                                     ");
    // this is the longest action string, so put it to do correct pack!
    message.setForeground(Color.red);

    time = new Label("0000000");
    time.setForeground(Color.blue);

    north.add(new Label("Simul Time: "));
    north.add(time);
    north.add(new Label("Cur action: "));
    north.add(message);
    north.add(new Label("  Upcall Delay"));
    north.add(upcall_choice);
    c.gridwidth = GridBagConstraints.REMAINDER;
    Label lab=new Label("Sec");
    gridbag.setConstraints(lab,c);
    north.add(lab);
    domain_type=new Choice();
    domain_type.add("Stub");
    domain_type.add("Transit");
    domain_type.addItemListener(this);
    north.add(domain_type);
    north.add(new Label("Cur Domain:"));
    domain_number=new TextField(" 1 ");
    domain_number.setText(String.valueOf(my_panel.cur_domain));
    domain_number.setForeground(Color.blue);
    north.add(domain_number);
    north.add(new Label("Cur Domain Type:"));
    addWindowListener(this);
    pack(); 			// adjusts to prefered size
	
    setSize(650,700);  // for the WHOLE thing (I think...)
    show();             // without this the frame cannot appear

		edgeCostCheckbox.setState(false);
    message.setText("Add Interior Router");

    domain_number.addTextListener(this);
  } 

  // The following three functions were taken from "Java in a Nutshell"
  
  public static void constrain(Container container, Component component,
			 int grid_x, int grid_y, int grid_width, int grid_height,
			 int fill, int anchor, double weight_x, double weight_y,
			 int top, int left, int bottom, int right)
  {
  	GridBagConstraints c = new GridBagConstraints();
  	c.gridx = grid_x;
  	c.gridy = grid_y;
  	c.gridwidth = grid_width;
  	c.gridheight = grid_height;
  	c.fill = fill;
  	c.anchor = anchor;
  	c.weightx = weight_x;
  	c.weighty = weight_y;
  	if (top+bottom+left+right > 0)
  		c.insets = new Insets(top, left, bottom, right);

	((GridBagLayout)container.getLayout()).setConstraints(component, c);
	container.add(component);
  } // constructor  

  public static void constrain(Container container, Component component,
			 int grid_x, int grid_y, int grid_width, int grid_height)
  {
  	constrain(container, component, grid_x, grid_y, 
  		 grid_width, grid_height, GridBagConstraints.NONE,
  		 GridBagConstraints.NORTHWEST, 0.0, 0.0, 0, 0, 0, 0);
  }


  public static void constrain(Container container, Component component,
			 int grid_x, int grid_y, int grid_width, int grid_height,
			 int top, int left, int bottom, int right)
  {
  	constrain(container, component, grid_x, grid_y, 
  		 grid_width, grid_height, GridBagConstraints.NONE,
  		 GridBagConstraints.NORTHWEST, 0.0, 0.0, top, left, bottom, right);
  }

  public static void status(String s) {
    System.out.println("Graph.status called, why?");
  }

  public static int getEdgeCost() {
    int cost;
    try {
      cost = 1;
    }
    catch (java.lang.NumberFormatException e1) {
      cost = 1;
    }
    if (cost < 0) {
      cost = 1;
    }
    return cost;
  }


  public void start() {
    my_panel.start();
  }
  public void stop() {
    my_panel.stop();
  }
  
  private void AddMcastGroups(int howmany)
	{
	  for (int k = 0; k < howmany; k++) {
			System.out.println("ADDING NEW MCAST GROUP");
			my_panel.mcast[my_panel.nmcastgroups] =
				new Mcast(my_panel.next_mcast_addr);
			my_panel.next_mcast_addr += (int)16;  // arbitrary increment
			my_panel.nmcastgroups++;
	  }
		if(batch == false)
			legend.repaint();
	}

  private void AddDomain(int howmany)
	{
	  int i;
	  if (howmany == 1 && my_panel.ndomains>0)
		my_panel.ndomains++;
	  else
		my_panel.ndomains = howmany;

	  my_panel.cur_domain = my_panel.ndomains-1;
	  my_panel.next_domain_num = my_panel.cur_domain + 1;

		if(batch == false) {
			domain_number.setText(String.valueOf(my_panel.cur_domain));
			my_panel.repaint();
		}
	}


  public void actionPerformed(ActionEvent evt) {

		if (evt.getSource() instanceof MenuItem) {
      MenuItem menuItem = (MenuItem) evt.getSource();
      String menuItemName = menuItem.getLabel();
      
      message.setText(menuItemName.toString());
      
      if (menuItemName.equals("Quit")) {
				my_panel.simulation.QuitSimulation();
				System.exit(0);
      }

			if (menuItemName.equals("Load Topology"))
			{
				LoadTopology();
				my_panel.changed=true;
			}
			if (menuItemName.equals("Save Topology"))
				SaveTopology();
			if(menuItemName.equals("Print Topology"))
				PrintTopology();
			if (menuItemName.equals("Load State"))
				LoadState();
			if (menuItemName.equals("Save State"))
				SaveState();

			if (menuItemName.equals("Add UDP Sender"))
		        {
				System.out.println("Adding udp esnder");
				my_panel.createType = my_panel.ADD_SENDER;
			}
			if (menuItemName.equals("Add TCP Sender"))
				my_panel.createType = my_panel.ADD_TCP_SENDER;
		
			if (menuItemName.equals("Add Interior Router"))
				my_panel.createType = my_panel.ADD_ROUTER;
		
			if (menuItemName.equals("Add Border Router"))
				my_panel.createType = my_panel.ADD_BROUTER;

			if (menuItemName.equals("Add BB"))
				my_panel.createType = my_panel.ADD_BB;

			if (menuItemName.equals("Add UDP Receiver"))
				my_panel.createType = my_panel.ADD_RECEIVER;

			if (menuItemName.equals("Add TCP Receiver"))
				my_panel.createType = my_panel.ADD_TCP_RECEIVER;

			if (menuItemName.equals("Add Link"))
				my_panel.createType = my_panel.ADD_EDGE;

			if (menuItemName.equals("Remove Node"))
				my_panel.createType = my_panel.REMOVE_NODE;

			if (menuItemName.equals("Remove Link"))
				my_panel.createType = my_panel.REMOVE_EDGE;

			if (menuItemName.equals("Re-arrange Topology"))
				my_panel.createType = my_panel.RE_ARRANGE;

			if (menuItemName.equals("Change node characteristics"))
				my_panel.createType = my_panel.CHANGE_NODE_CHAR;
			if(menuItemName.equals("Delete sender/receiver bindings"))
				my_panel.createType =my_panel.DELETE_BIND;
			if (menuItemName.equals("Bind senders with receivers"))
				my_panel.createType = my_panel.BIND_PAIRS;
			if (menuItemName.equals("New Multicast Group")) {
				AddMcastGroups(1);
			}

			if (menuItemName.equals("New Domain")) {
				AddDomain(1);
				// Create a New Domain
			}
		
			if (menuItemName.equals("Reset Topology")) {
				my_panel.nnodes = my_panel.nedges = 0;
				my_panel.createType = my_panel.RE_ARRANGE;
				message.setText("Add Interior Router");
				my_panel.createType = my_panel.ADD_ROUTER;
				create_choices.getItem(0).setEnabled(true);
				create_choices.getItem(1).setEnabled(true);
				create_choices.getItem(2).setEnabled(true);
				create_choices.getItem(3).setEnabled(true);
				create_choices.getItem(4).setEnabled(true);
				create_choices.getItem(6).setEnabled(true);
				create_choices.getItem(7).setEnabled(true);
				create_choices.getItem(9).setEnabled(true);
				my_panel.itemCount = 0;

				System.out.println("Warning: the simulation must be also notified");
				my_panel.simulation.ResetSimulation();
			}
    }
    else if (evt.getSource() instanceof Button) {
      String buttonName = evt.getActionCommand();
			if (buttonName.equals("Step N")) {
				create_choices.getItem(0).setEnabled(false);
				create_choices.getItem(1).setEnabled(false);
				create_choices.getItem(2).setEnabled(false);
				create_choices.getItem(3).setEnabled(false);
				create_choices.getItem(4).setEnabled(false);
				create_choices.getItem(6).setEnabled(false);
				create_choices.getItem(7).setEnabled(false);
				create_choices.getItem(9).setEnabled(false);

				message.setText("Simulating...");
				my_panel.createType = my_panel.NONE;
		
				delay = Integer.parseInt(upcall_choice.getText());
				step = Integer.parseInt(step_choice.getText());
				if(noGUI.getState())
					nogui=false;

				Node.on = true;

				// I NEED TO HAVE ALL fixed set to true with the way I have
				// designed UpdateColors
				for (int l = 0; l < my_panel.nnodes; l++)
					my_panel.nodes[l].fixed = true;
				start = Integer.parseInt(time.getText());
				my_panel.SimulateNSteps(delay, step, nogui);

			} else if(buttonName.equals("Zoom In")) {
				System.out.println("Zooming In");
				my_panel.zoom_in(my_panel.getGraphics());
			}
			else if(buttonName.equals("Zoom Out")) {
				System.out.println("Zooming Out");
				my_panel.zoom_out(my_panel.getGraphics());
			}
    }

    //my_panel.update(my_panel.getGraphics());
    my_panel.repaint(); 
  }



  public void textValueChanged(TextEvent evt) {
    if (evt.getSource() instanceof TextField) {
      try{
             my_panel.cur_domain = Integer.parseInt(domain_number.getText());
	     if (my_panel.cur_domain>my_panel.ndomains)
	     	{
			if (my_panel.cur_domain==my_panel.ndomains+1)
				my_panel.ndomains++;
			else
			{
				my_panel.cur_domain=my_panel.ndomains;
				domain_number.setText(String.valueOf(my_panel.cur_domain));
			}
		}
	}
	catch(Exception E)
	{
	my_panel.cur_domain=my_panel.ndomains;
	domain_number.setText(String.valueOf(my_panel.cur_domain));
	}
    }
  }

 public void itemStateChanged(ItemEvent evt) 
  {
    CheckboxMenuItem checkboxItem;
    Checkbox checkbox;
    String itemName;
    boolean itemState;
    
    if (evt.getSource() instanceof Choice)
    {
	my_panel.cur_type = domain_type.getSelectedIndex()+1;
	domaintype = domain_type.getSelectedIndex()+1; 
    }
    else
    if (evt.getSource() instanceof CheckboxMenuItem) {
     
    }  
    else if  (evt.getSource() instanceof Checkbox) {
      checkbox = (Checkbox) evt.getSource();
      itemName = checkbox.getLabel();
      itemState = checkbox.getState();
      
      if (itemName.equals("Show link char")) {
		my_panel.stress = itemState;
      }
      else if (itemName.equals("Stationary Topology")) {
		for (int i = 0 ; i < my_panel.nnodes ; i++) {
		  my_panel.nodes[i].fixed = itemState;
		}
		Node.stat = itemState;
      }
    }
  }



 private static Menu makeMenu(Object parent, Object[] items, Object target) {
    Menu menu = null;
    
    if (parent instanceof Menu) {
      menu = (Menu) parent;
    }
    else if (parent instanceof String) {
      menu = new Menu((String) parent);
    }
    else {
      return null;
    }
    
    for (int i = 0; i < items.length; i++) {
      if (items[i] instanceof String) {
				MenuItem menuItem = new MenuItem((String) items[i]);
				if (target instanceof ActionListener) {
					menuItem.addActionListener((ActionListener) target);
				}
				menu.add(menuItem);
      }	else if (items[i] instanceof CheckboxMenuItem &&
	       target instanceof ItemListener) {
				CheckboxMenuItem checkMenuItem = (CheckboxMenuItem) items[i];
				checkMenuItem.addItemListener((ItemListener) target);
				menu.add(checkMenuItem);
      }
      else if (items[i] instanceof MenuItem) {
				MenuItem menuItem = (MenuItem) items[i];
				if (target instanceof ActionListener) {
					menuItem.addActionListener((ActionListener) target);
				}
				menu.add(menuItem);
      }
      else if ((items[i] == null) ||
							 ((items[i] instanceof String) && (items[i].equals("-")))) {
				menu.addSeparator();
      }	
    }
    
    return menu;
 } // makeMenu() 

  public void PrintTopology() {

	Toolkit		tk = Toolkit.getDefaultToolkit();
	PrintJob		pj;
	double		xscale, yscale;
	Properties		print_props = new Properties(System.getProperties());
	Font	        pfont = sans_serif6;


	print_props.put("awt.print.destination", "printer");
	
	String		penv = System.getProperty("PRINTER");
	
	if (penv != null)
	  print_props.put("awt.print.printer", penv);

	print_props.put("awt.print.orientation", "landscape");
	print_props.put("awt.print.paperSize", "letter");
	  
	pj = tk.getPrintJob(this, "DRSVPsim Topology",
						print_props);

	if(pj == null)
	  return;

	Graphics page = pj.getGraphics();
	Dimension size = my_panel.getRealSize();
	Dimension pagesize = pj.getPageDimension();

	final int xoffset = 25;
    final int yoffset = 14;

    pagesize.width -= (xoffset * 2);
    pagesize.height -= (yoffset * 2);


	xscale  = ((double) pagesize.width / (double) size.width);
    yscale = ((double) pagesize.height / (double) size.height);

	System.out.println("Xscale: "+xscale);
	System.out.println("Yscale: "+yscale);

	if (xscale >= 1.0)
      pfont = sans_serif8;
    else if (xscale >= 0.75)
      pfont = new Font("SansSerif", Font.PLAIN, 8);
    else if (xscale >= 0.5)
      pfont = new Font("SansSerif", Font.PLAIN, 6);
    else
      pfont = new Font("SansSerif", Font.PLAIN, 4);


	my_panel.drawCanvas(page, Color.white, pfont, pfont, xoffset, yoffset,
						xscale, yscale);

	page.drawRect(xoffset, yoffset, pagesize.width+1, pagesize.height+1);

	page.dispose();
	pj.end();
  } /* printTopology() */	



  private void LoadTopology() {

	  String version;
	
	
	  System.out.println("Graph.LoadTopology was called");
	  FileDialog f;	

	  f = new FileDialog(this, "Load Topology", FileDialog.LOAD);
	  f.addComponentListener(this);
	  f.show();	                        // Display the dialog and block.
	  
	  f.hide();
	  String filename = f.getDirectory();   // Get the user's response
	  f.dispose();
	  if (filename == null)
		  return;

	  filename = filename.concat(f.getFile());

	  if (filename == null)
		  return;
	  System.out.println("filename = " + filename);
	  
	  my_panel.changed=true;
	  try {
		  FileInputStream x = new FileInputStream(filename);
		  InputStreamReader y = new InputStreamReader(x);
		  BufferedReader input = new BufferedReader(y);

		  version = input.readLine();
	  
		  if(version.startsWith("V2"))
			  LoadTopology_V2(filename);
		  else
			  LoadTopology_legacy(filename);
		  my_panel.changed=true;
		  my_panel.repaint();
		  BufferedReader in=new BufferedReader(new InputStreamReader(System.in));
        	  try{
        		//int x1=Integer.parseInt(in.readLine());
		  }
		  catch (Exception e) {}
		  //my_panel.repaint();
	  }
	  catch (java.io.IOException e) {
		System.out.println("FILE I/O Error");
	  }
	} // LoadTopology()


	// This function parses  version 2 of the topology file, which
	// should be alot more user-friendly
		
	private void LoadTopology_V2(String filename) {

		int x_pos, y_pos, domainnum, s;
		InputStreamReader y;
		BufferedReader input;
		String version;
		String newline;
		String command_string;
		String command_args, num_string;
		int command_pos;
		int num_of_links;
		int line = 1;

		try {
			FileInputStream x =  new FileInputStream(filename);
			y = new InputStreamReader(x);
			input = new BufferedReader(y);

			version = input.readLine();
			
			Node.stat = true;
			if (batch == false)
				stationaryTopologyCheckbox.setState(true);
			 
			while(input.ready()) {
				newline = input.readLine();
				
				if(newline.startsWith("#")) {
					line++;
					continue; // comment
				}
				System.out.println(newline);
				command_pos = newline.indexOf(":");
				command_string = newline.substring(0, command_pos);
				command_args = newline.substring(command_pos+1);
				command_args = command_args.toLowerCase();
					 
				if(command_string.equals("groups")) {
					LoadGroup(command_args);
				} else if(command_string.equals("domains")) {
					LoadDomains(command_args);
				} else if(command_string.equals("nodes")) {
					int maxNode =LoadNodes(command_args);
				} else if(command_string.equals("sender")) {
					LoadSender(command_args,my_panel.itemCount);
					my_panel.itemCount++;
				} else if(command_string.equals("irouter")) {
					LoadIRouter(command_args, my_panel.itemCount);
					my_panel.itemCount++;
				} else if(command_string.equals("brouter")) {
					LoadBRouter(command_args, my_panel.itemCount);
					my_panel.itemCount++;
				} else if(command_string.equals("bb")) {
					LoadBB(command_args, my_panel.itemCount);
					my_panel.itemCount++;
				} else if(command_string.equals("receiver")) {
					LoadReceiver(command_args, my_panel.itemCount);
					my_panel.itemCount++;
				} else if(command_string.equals("numlinks")) {
					num_string = command_args.trim();
					num_of_links = (new Integer(num_string)).intValue();
					System.out.println("Total number of links: "+num_of_links);
				} else if(command_string.equals("link")) {
					LoadLink(command_args);
				} else if(command_string.equals("tracefile")) {
					command_args = command_args.trim();
					my_panel.tracefile = command_args;
					System.out.println("tracefile:"+command_args);
				} else if(command_string.equals("trace")) {
					int result = LoadTracer(command_args);
					if(result == -1) {
						System.out.println("Unknown trace syntax at line " + (line+1));
					}
					else if(result == -2)
						System.out.println("Could not add tracer: too many!");
				}
				else 
					System.out.println("Line: "+(line+1) +
									   " Unknown command:" + command_string );
				line ++;
			}
			x.close();
		}
		catch (java.io.IOException e) {
			System.out.println("FILE I/O Error");
		}
		my_panel.setSize(maxx+20, maxy+20);
		my_panel.changed=true;
		my_panel.repaint();
  } // LoadTopology_V2()
	

  private void LoadTopology_legacy(String filename) {

		int x_pos, y_pos, domainnum, s;
		boolean tcp = false ;
		InputStreamReader y;
		BufferedReader input;
		String version;
	  
		try {
			FileInputStream x = new FileInputStream(filename);
			y = new InputStreamReader(x);
			input = new BufferedReader(y);

			//version = input.readLine();
			// first we read the groups (it is important to have written the
			// groups first because the router only keeps information of the
			// index of the group it belongs to not its address
			int nogroups = Integer.parseInt(input.readLine());
			AddMcastGroups(nogroups);
			System.out.println("There are " + nogroups + " multicast groups");
		  
			// Then comes the number of domains
			AddDomain(Integer.parseInt(input.readLine()));
		  
			System.out.println("There are " + my_panel.ndomains + " domains");
			
			// After that the number of nodes
			int maxNode = Integer.parseInt(input.readLine());
			System.out.println("Total number of nodes: " + maxNode);

			Node.stat = true;
			stationaryTopologyCheckbox.setState(true);
			
			for (int i = 0; i < maxNode; i++) {
				int val;
				val = Integer.parseInt(input.readLine());
				if (val == Graph.IROUTER || val == Graph.BROUTER) { /* Routers */
					domainnum = Integer.parseInt(input.readLine());
					x_pos = Integer.parseInt(input.readLine());
					y_pos = Integer.parseInt(input.readLine());
					
					if (val == Graph.IROUTER) {
						my_panel.addRouter("Router "+i, x_pos, y_pos,
								    my_panel.simulation.AddRouter(IROUTER,domainnum,2),
								    domaintype,domainnum, IROUTER);
					} else {
						my_panel.addRouter("Router "+i, x_pos, y_pos,
										   my_panel.simulation.
										   AddRouter(BROUTER, domainnum,1),
										   domaintype,domainnum, BROUTER);
					}
				} /* Routers */
				else if (val == Graph.BB) { /* Bandwidth Brokers */
					domainnum = Integer.parseInt(input.readLine());
					x_pos = Integer.parseInt(input.readLine());
					y_pos = Integer.parseInt(input.readLine());
					my_panel.addBB("BB "+i, x_pos, y_pos,
												 my_panel.simulation.
												 AddBB(domainnum),
												 domainnum);
					//System.out.println("Adding Bandwidth Broker: " + i +
					//									 " at domain: "+ domainnum);
				}
				else if (val == Graph.SENDER) { /* Senders */
					// Get Mcast: GET Tspecs
					double ts[] = new double[Sender.PARAMS];
					int recs[] = new int[Sender.NUM_OF_RECS];
					int num_of_recs=0, k;
		                       
                   			domainnum = Integer.parseInt(input.readLine());
					if (Integer.parseInt(input.readLine()) == Graph.TCP_SENDER) {
						//System.out.println("Loading TCP Sender");
						tcp = true;
					} else
						//System.out.println("Loading UDP Sender");
					
					num_of_recs = Integer.parseInt(input.readLine());

					for(k = 0; k < num_of_recs; k++)
						recs[k] = Integer.parseInt(input.readLine());
					
					
					int sender_type = Integer.parseInt(input.readLine());
					System.out.println("Sender type ------"+sender_type);
					int sender_traffic = Integer.parseInt(input.readLine());
					/* BE/EF */
									
					for (k = 0; k < Sender.PARAMS; k++) {
						ts[k] = Double.valueOf(input.readLine()).doubleValue();
						//if(!tcp)
						//	System.out.println("LOADING TSPECS " + ts[k]);
					}

					if(tcp) {
						s = my_panel.simulation.AddTCPSender(domainnum, recs, ts[0], 
							num_of_recs, sender_type, sender_traffic, -1, -1, -1);

						tcp = false;
						switch(sender_type) {
							case Sender.TCP_TELNET:
								//System.out.println("Telnet sender: " + s);
								break;
							case Sender.TCP_FTP:
								//System.out.println("FTP sender: " + s);
								break;
							default:
								//System.out.println("Unknown TCP sender type!");
						}
					} else {
						s = my_panel.simulation.AddSender(domainnum,recs, ts, num_of_recs,
							sender_type, sender_traffic, -1, -1);
			
						switch(sender_type) {	
							case Sender.EXPO:
								//System.out.println("Exponential sender: " + s);
								break;
							case Sender.CONSTANT:
								//System.out.println("Constant sender: " + s);
							case Sender.PARETO:
								//System.out.println("Pareto sender: " + s);
								break;
							case Sender.FARIMA:
								//System.out.println("fARIMA sender: " + s);
								break;
							default:
								//System.out.println("Unknown UDP sender type!");
						}
					}
					my_panel.addSender("Sender "+i, num_of_recs, Integer.parseInt(input.readLine()), // x
						Integer.parseInt(input.readLine()), // y	
						s, sender_type, sender_traffic, -1, -1, domainnum);
					for (k = 0; k < Sender.PARAMS; k++) {
						((Sender)my_panel.nodes[i]).params[k] = ts[k];
					}
					//System.out.println("Num of Receivers: " + num_of_recs);
					for (k = 0; k < Sender.NUM_OF_RECS; k++) {
						((Sender)my_panel.nodes[i]).dest_addr[k] = recs[k];
						//System.out.println("Destination["+k+"]: "+recs[k]);
					}
					
					((Sender)my_panel.nodes[i]).sender_type = sender_type;
					
					if (recs[0] < (int)0xE0000000) {
					}
					else 
						for (k = 0; k < my_panel.nmcastgroups; k++) 
							if ((int)recs[0] == (int)my_panel.mcast[k].addr) {
								((Sender)my_panel.nodes[i]).groupColor = 
									my_panel.mcast[k].mycolor;
								break;
							}

					// Legacy Format does not support start, sleep and data size
					
					my_panel.nodes[i].start = -1;
					my_panel.nodes[i].sleep = -1;
					my_panel.nodes[i].data = -1;
						
				}
				else if (val == Graph.RECEIVER ) { /* Receivers */
                                        
					domainnum = Integer.parseInt(input.readLine());
					if(Integer.parseInt(input.readLine()) == Graph.TCP_RECEIVER)
						tcp = true;
					
					int groupindex = Integer.parseInt(input.readLine());
					boolean filt = Boolean.valueOf(input.readLine()).
						booleanValue();
					int r;
					if(tcp) {
						r = my_panel.simulation.AddTCPReceiver(domainnum);
						//System.out.println("Adding TCP Receiver: " + r);
					}
					else {
						if (groupindex == -1)
							r = my_panel.simulation.AddReceiver(domainnum,-1, filt);
						else
							r = my_panel.simulation.
								AddReceiver(domainnum,(int)my_panel.mcast[groupindex].addr, filt);
						//System.out.println("Adding UDP Receiver: " + r);
					}
					my_panel.addReceiver("Receiver "+i, Integer.parseInt(input.readLine()),
						 Integer.parseInt(input.readLine()),r,domainnum);

					((Receiver)my_panel.nodes[i]).groupindex = groupindex;
					((Receiver)my_panel.nodes[i]).filter = filt;
					if(tcp) {
						((Receiver)my_panel.nodes[i]).rec_type = Receiver.TCP;
						tcp = false;
					}

					if (groupindex != -1)
						((Receiver)my_panel.nodes[i]).groupColor = 
							my_panel.mcast[groupindex].mycolor;
				} /* receiver */	
				my_panel.itemCount++;
			}
			maxNode = Integer.parseInt(input.readLine());
			// again ?? : now it represents edges...
			System.out.println("Total Number of Edges:" + maxNode);
			for (int i = 0; i < maxNode; i++) {
				int from = Integer.parseInt(input.readLine());
				int to = Integer.parseInt(input.readLine());
				int len = Integer.parseInt(input.readLine());
				long delay = Long.parseLong(input.readLine());
				long bw = Long.parseLong(input.readLine());
				int min_thres, max_thres;

				my_panel.addEdge(from, to, len, delay, bw, 0, 0, 0, Edge.QUESIZE,
												 Edge.PQUESIZE);
				
				//System.out.println("Adding edge " + from + " <-> " + to + " Delay: " + delay + " Bw: " + bw);
			}	
	  
			x.close();
		} // try 
		catch (java.io.IOException e) {
			System.out.println("FILE I/O Error");
		}
		my_panel.changed=true;
		my_panel.repaint();
		//System.out.println("Repaint called");
  } // LoadTopology_Legacy() 
  
  private void LoadState() {
    System.out.println("Graph.LoadState was called");
  }

 private void SaveTopology() {

		 String line;
		 FileDialog f;
		 
		 System.out.println("Graph.SaveTopology was called");
		 f = new FileDialog(this, "Save Topology", FileDialog.SAVE);
		 f.show();                        // Display the dialog and block.
		 try {
				 String filename = f.getDirectory();   // Get the user's response
				 filename = filename.concat(f.getFile());

				 FileOutputStream x = new FileOutputStream(filename);
				 PrintWriter output = new PrintWriter(x);

				 // This is version 2 of the output file;
				 output.println("V2");

				 
				 // first write the number of mcast groups:
				 line = "groups: " + my_panel.nmcastgroups;
				 output.println(line);
				 System.out.println("SAVING " + my_panel.nmcastgroups + " groups");

				 if(output.checkError()) {
						 System.out.println("Error writing to the topology file");
				 }
				 
				 //  write the number of domains
				 line = "domains: " + my_panel.ndomains;
				 output.println(line);
				 System.out.println("SAVING " + my_panel.ndomains + " domains");

				 // Total Number of nodes
				 line = "nodes: " + my_panel.nnodes;
				 output.println(line);

				 // Node Type and Node Number
	  
				 for (int i = 0; i < my_panel.nnodes; i++) {
						 if (my_panel.nodes[i].isRouter()) {
						     if(my_panel.nodes[i].domaintype==1)
								 line = "irouter:"+"T"+","+my_panel.nodes[i].domain_num+",";
						     else
							         line = "irouter:"+"S"+","+my_panel.nodes[i].domain_num+",";
						 }
						 else if (my_panel.nodes[i].isBRouter()) {
						        if(my_panel.nodes[i].domaintype==1)
								 line = "brouter:"+"T"+","+my_panel.nodes[i].domain_num+",";
						     else
								 line = "brouter:"+"S"+","+my_panel.nodes[i].domain_num+",";
						 }
						 else if (my_panel.nodes[i].isBB()) {
								 line = "bb:"+my_panel.nodes[i].domain_num+",";
						 }
						 else if (my_panel.nodes[i].isSender()) {
								 line = "sender:";
								 line+=my_panel.nodes[i].domain_num;
							         line+=",";
								 if(my_panel.nodes[i].sender_type == Sender.TCP_TELNET ||
										my_panel.nodes[i].sender_type == Sender.TCP_FTP)
										 line +="tcp,";
								 else
										 line +="udp,";

								 line += my_panel.nodes[i].num_of_receivers;
								 line += ",";
								 for(int k = 0; k < my_panel.nodes[i].num_of_receivers; k ++) {
										 line += ((Sender)my_panel.nodes[i]).dest_addr[k];
										 line += ",";
								 }


								 switch(((Sender)my_panel.nodes[i]).sender_type) {
								 case Sender.TCP_TELNET:
										 line += "telnet";
										 break;
								 case Sender.TCP_FTP:
										 line += "ftp,";
										 break;
								 case Sender.EXPO:
										 line += "exp,";
										 break;
								 case Sender.CONSTANT:
										 line += "const,";
										 break;
								 case Sender.PARETO:
										 line += "pareto,";
										 break;
								 case Sender.FARIMA:
										 line += "farima,";
										 break;
								 }

								 switch(((Sender)my_panel.nodes[i]).sender_traffic) {
								 case Sender.BE:
										 line += "be,";
										 break;
								 case Sender.EF:
										 line += "ef,";
										 break;
								 }

								 if(my_panel.nodes[i].sender_type == Sender.CONSTANT ||
										my_panel.nodes[i].sender_type == Sender.EXPO ||
										my_panel.nodes[i].sender_type == Sender.PARETO ||
										my_panel.nodes[i].sender_type == Sender.FARIMA) {
										 for (int k = 0; k < Sender.PARAMS; k++) {
												 line += ((Sender)my_panel.nodes[i]).params[k];
												 line += ",";
										//System.out.println("SAVING TSPECS " +((Sender)my_panel.nodes[i]).params[k]);
										 }
								 }
						 } else { // it is a receiver
							 line = "receiver:";
							 line+=my_panel.nodes[i].domain_num;
							 line+=",";

							 if(((Receiver)my_panel.nodes[i]).rec_type == Receiver.TCP)
								 line += "tcp,";
							 else
								 line += "udp,";
		  
							 line += ((Receiver)my_panel.nodes[i]).groupindex;
							 line += ",";
							 line += ((Receiver)my_panel.nodes[i]).filter;
							 line += ",";
						 }
						 line += (int)my_panel.nodes[i].x;
						 line += ",";
						 line += (int)my_panel.nodes[i].y;

						 if(my_panel.nodes[i].isSender()) {
							 line += ",";
							 line += "start:";
							 line += (int)my_panel.nodes[i].start;
							 line += ",";
							 line += (int)my_panel.nodes[i].data;
							 line += ",";
							 line += (int)my_panel.nodes[i].sleep;
						 }
						 
						 output.println(line);
				 }

				 // Write the edges

				 line = "numlinks:" + my_panel.nedges;
				 System.out.println("Total number of edges " + my_panel.nedges);
				 output.println(line);
	  
				 for (int i = 0; i < my_panel.nedges; i++) {
						 line = "link:";
						 line += (int)my_panel.edges[i].from;
						 line += ",";
						 line += (int)my_panel.edges[i].to;
						 line += ",";
						 line += (int)my_panel.edges[i].len;
						 line += ",";
						 line += (long)my_panel.edges[i].delay;
						 line += ",";
						 line += (long)my_panel.edges[i].bw;
						 line += ",";
						 
						 line += "red:";
						 line += new Integer(my_panel.edges[i].type).toString();
						 if(my_panel.edges[i].type == Edge.RED ||
								my_panel.edges[i].type == Edge.NRED) {
							 line += ",";
							 line += new Integer(my_panel.edges[i].min_thres).
								 toString();
							 line +=",";
							 line += new Integer(my_panel.edges[i].max_thres).
								 toString();
						 }
						 line += ",";
						 line += (int)my_panel.edges[i].quesize;
						 line += ",";
						 line += (int)my_panel.edges[i].pquesize;
						 
						 output.println(line);
						 //System.out.println("Link " + my_panel.edges[i].from + "->" +
						//										my_panel.edges[i].to + "delay:" +
						//										my_panel.edges[i].delay + "bw: " +
						//										my_panel.edges[i].bw);
				 } // all edges 

	  if(output.checkError()) {
		  System.out.println("Error occured while writing to the topology file");
	  }
	  output.flush();
	  output.close();
	  x.close();
	}
	catch (java.io.IOException e) {
	  System.out.println("FILE write Error");
	}
  }

  private void SaveState() { 
    System.out.println("Graph.SaveState was called");
  }
	private void LoadGroup(String command_args) {
		 int nogroups;
		 String groupstring;

		 groupstring = command_args.trim();
		 
		 nogroups = (new Integer(groupstring)).intValue();
		 AddMcastGroups(nogroups);
		 System.out.println("There are " + nogroups + " multicast groups");
 }
	
	private void LoadDomains(String command_args) {
			int nodomains;
			String domain_string;

			domain_string = command_args.trim();

			nodomains = (new Integer(domain_string)).intValue();
			
			AddDomain(nodomains);
			System.out.println("There are " + my_panel.ndomains + " domains");
	}

	private int LoadNodes(String command_args) {
			int nonodes;
			String node_string;

			node_string = command_args.trim();

			nonodes = (new Integer(node_string)).intValue();
			System.out.println("There are " + nonodes + " nodes");
			return nonodes;
	}

	private void LoadSender(String command_args, int cur_node) {
		double ts[] = new double[Sender.PARAMS];
		int recs[] = new int[Sender.NUM_OF_RECS];
		int num_of_recs, k,type_pos, rec_pos,s, x_pos, y_pos, data, sleep, start;
		String trans_type, rest, tss,receiver, numrec, stype,
			straffic, param,x_poss, y_poss,	datas, sleeps, starts, tags;
		int sender_type, sender_traffic;
      		int domain, dom_pos;

		// Initialization
		s = 0;

                // read domain
                dom_pos = command_args.indexOf(",");
                domain = (new Integer(command_args.substring(0,dom_pos))).intValue();            
                rest = command_args.substring(dom_pos+1);

		// Transport (TCP/UDP)
		type_pos = rest.indexOf(",");
		trans_type = rest.substring(0,type_pos);
		rest = rest.substring(type_pos+1);
			

		// Read the receivers
		
		// Next find the real number of receivers
		rec_pos = rest.indexOf(",");
		numrec = rest.substring(0,rec_pos);
		num_of_recs = (new Integer(numrec)).intValue();
		rest = rest.substring(rec_pos+1);
		
		for(k= 0; k < num_of_recs; k++) {
			rec_pos = rest.indexOf(",");
			receiver = rest.substring(0,rec_pos);
			recs[k] = (new Integer(receiver)).intValue();
			rest = rest.substring(rec_pos+1);
		}

		// Read Sender type and type of packets it will send
		
		rec_pos = rest.indexOf(",");
		stype = rest.substring(0,rec_pos);
		stype = stype.toLowerCase();
		if(stype.equals("ftp"))
			sender_type = Sender.TCP_FTP;
		else if(stype.equals("telnet"))
			sender_type = Sender.TCP_TELNET;
		else if(stype.equals("const"))
			sender_type = Sender.CONSTANT;
		else if(stype.equals("exp"))
			sender_type = Sender.EXPO;
		else if(stype.equals("pareto"))
			sender_type = Sender.PARETO;
		else if(stype.equals("farima"))
			sender_type = Sender.FARIMA;
		else {
			//System.out.println("Unknown sender type: " + stype);
			sender_type = -1;
		}
			
		System.out.println("stype|"+stype+"|Sender type ++++"+sender_type);
		rest = rest.substring(rec_pos+1);
		
		rec_pos = rest.indexOf(",");
		straffic= rest.substring(0,rec_pos);
		straffic = straffic.toLowerCase();
		if(straffic.equals("ef"))
			sender_traffic = Sender.EF;
		else if(straffic.equals("be"))
			sender_traffic = Sender.BE;
		else {
			//System.out.println("Unknown sender traffic: " + straffic);
			sender_traffic = -1;
		}
				 
		rest = rest.substring(rec_pos+1);
		
		// If this is a UDP sender we need to read the senders Tspec
		// info 
		if(trans_type.equals("udp")) {
			for(k=0; k < Sender.PARAMS; k++) {
				rec_pos = rest.indexOf(",");
				tss = rest.substring(0,rec_pos);
				//System.out.println("ts["+k+"]:" +tss);
				ts[k] = (new Double(tss)).doubleValue();
				rest = rest.substring(rec_pos+1);
			}
		}
															
		rec_pos = rest.indexOf(",");
		x_poss = rest.substring(0, rec_pos);
		
		rest = rest.substring(rec_pos+1);
		rec_pos = rest.indexOf(",");
		
		if(rec_pos > 0) {
			y_poss = rest.substring(0,rec_pos);
			rest = rest.substring(rec_pos+1);

			rec_pos = rest.indexOf(":");
			if(rec_pos > 0) {
				// this sender explicitly specifies start time 
				tags = rest.substring(0,rec_pos);
				if(tags.equals("start")) {
					
					rest = rest.substring(rec_pos+1);
					rec_pos = rest.indexOf(",");
					if(rec_pos == -1) {
						// no data size or sleep time specified 
						starts = rest;
						start = (new Integer(starts)).intValue();
						data = -1;
						sleep = -1;
					} else {
						// data size and sleep time specified 
						starts = rest.substring(0,rec_pos);
						start = (new Integer(starts)).intValue();

						rest = rest.substring(rec_pos+1);

						rec_pos = rest.indexOf(",");
						datas = rest.substring(0,rec_pos);
						rest = rest.substring(rec_pos+1);
						sleeps = rest;
						sleep = (new Integer(sleeps)).intValue();
						data = (new Integer(datas)).intValue();
					}
				} else {
					// We should see the "start" tag
					//System.out.println("Holly crap!");
					start = -1;
					data = -1;
					sleep = -1;
				}
			} else {
				// data size and sleep time specified 
				rec_pos = rest.indexOf(",");
				datas = rest.substring(0,rec_pos);
				rest = rest.substring(rec_pos+1);
				sleeps = rest;

				sleep = (new Integer(sleeps)).intValue();
				data = (new Integer(datas)).intValue();
				start = -1;
			}
		} else {
			y_poss = rest.substring(rec_pos+1);
			sleep = -1;
			data = -1;
			start = -1;
		}
		//System.out.println("x is "+x_poss + " y is "+ y_poss); 	
		x_pos = (new Integer(x_poss)).intValue();
		y_pos = (new Integer(y_poss)).intValue();
		if (x_pos>maxx) maxx=x_pos;
		if (y_pos>maxy) maxy=y_pos;		
		if(trans_type.equals("tcp")) {
			// This is a TCP sender
			//System.out.println("Loading TCP Sender");
			//System.out.println("TCP Sender, data:" + data + " sleep: "+sleep + " start: " + start);
			s = my_panel.simulation.AddTCPSender(domain, recs, 0, num_of_recs, sender_type, sender_traffic,
				data, sleep, start);
			my_panel.addTCPSender("Sender "+cur_node, num_of_recs,x_pos, y_pos, s, sender_type, sender_traffic,
										data, sleep, start, domain);
			switch(sender_type) {
				case Sender.TCP_TELNET:
					//System.out.println("Telnet sender: " + s);
					break;
				case Sender.TCP_FTP:
					//System.out.println("FTP sender: " + s);
					break;
			}
		} else if(trans_type.equals("udp")) {
			// UDP Sender
			s = my_panel.simulation.AddSender(domain, recs, ts, num_of_recs, sender_type, sender_traffic, start, sleep);
			my_panel.addSender("Sender "+cur_node, num_of_recs, x_pos, y_pos, s, sender_type, sender_traffic, start, sleep, domain);
			switch(sender_type) {
				case Sender.EXPO:
					//System.out.println("Exponential sender: " + s);
					break;
				case Sender.CONSTANT:
					//System.out.println("Constant sender: " + s);
				case Sender.PARETO:
					//System.out.println("Pareto sender: " + s);
					break;
				case Sender.FARIMA:
					//System.out.println("fARIMA sender: " + s);
					break;
			}
		} else {
			System.out.println("Unknown sender type:" + sender_type);
		}
		
		for (k = 0; k < Sender.PARAMS; k++) {
			((Sender)my_panel.nodes[cur_node]).params[k] = ts[k];
		}
		for (k = 0; k < Sender.NUM_OF_RECS; k++) {
			((Sender)my_panel.nodes[cur_node]).dest_addr[k] = recs[k];
			//System.out.println("Destination["+k+"]: "+recs[k]);
		}

		((Sender)my_panel.nodes[cur_node]).sender_type = sender_type;
		
		if (recs[0] < (int)0xE0000000) {
		}
		else 
			for (k = 0; k < my_panel.nmcastgroups; k++) 
				if ((int)recs[0] == (int)my_panel.mcast[k].addr) {
					((Sender)my_panel.nodes[cur_node]).groupColor = 
						my_panel.mcast[k].mycolor;
					break;
				}
	} // LoadSender()

	private void LoadIRouter(String command_args, int cur_node) {
			String rest, domain, x_poss, domain_type;
			int domainnum, domaintype, x_pos, y_pos, spos;

			spos = command_args.indexOf(",");
			domain_type = command_args.substring(0, spos);
			if(domain_type.startsWith("T")||domain_type.startsWith("t"))
			    domaintype = 1;
			else
			    domaintype = 2;
			rest = command_args.substring(spos+1);

			spos = rest.indexOf(",");
			domain = rest.substring(0, spos);
			domainnum = (new Integer(domain)).intValue();
			rest = rest.substring(spos+1);
			
			spos = rest.indexOf(",");
			x_poss = rest.substring(0, spos);
			x_pos = (new Integer(x_poss)).intValue();
			rest = rest.substring(spos+1);
			
			y_pos = (new Integer(rest)).intValue();
			if (x_pos>maxx) maxx=x_pos;
			if (y_pos>maxy) maxy=y_pos;

			my_panel.addRouter("Router "+cur_node, x_pos, y_pos, 
					   my_panel.simulation.AddRouter(IROUTER,domainnum, domaintype),
					   domaintype,domainnum, IROUTER);
			

	}

	private void LoadBRouter(String command_args, int cur_node) {
			String rest, domain, x_poss, domain_type;
			int domainnum, domaintype, x_pos, y_pos, spos;

			spos = command_args.indexOf(",");
			domain_type = command_args.substring(0, spos);
			if(domain_type.startsWith("T")||domain_type.startsWith("t"))
			    domaintype = 1;
			else
			    domaintype = 2;
			rest = command_args.substring(spos+1);

			spos = rest.indexOf(",");
			domain = rest.substring(0, spos);
			domainnum = (new Integer(domain)).intValue();
			rest = rest.substring(spos+1);
			
			spos = rest.indexOf(",");
			x_poss = rest.substring(0, spos);
			x_pos = (new Integer(x_poss)).intValue();
			rest = rest.substring(spos+1);
			
			y_pos = (new Integer(rest)).intValue();
			if (x_pos>maxx) maxx=x_pos;
			if (y_pos>maxy) maxy=y_pos;

			my_panel.addRouter("Router "+cur_node, x_pos, y_pos,
					    my_panel.simulation.AddRouter(BROUTER,domainnum, domaintype),
					    domaintype,domainnum, BROUTER);
			

	} // LoadBRouter()

	private void LoadBB(String command_args, int cur_node) {
			String rest, domain, x_poss;
			int domainnum, x_pos, y_pos, spos;

			spos = command_args.indexOf(",");
			domain = command_args.substring(0, spos);
			domainnum = (new Integer(domain)).intValue();
			rest = command_args.substring(spos+1);
			
			spos = rest.indexOf(",");
			x_poss = rest.substring(0, spos);
			x_pos = (new Integer(x_poss)).intValue();
			rest = rest.substring(spos+1);
			
			y_pos = (new Integer(rest)).intValue();
			if (x_pos>maxx) maxx=x_pos;
			if (y_pos>maxy) maxy=y_pos;

			my_panel.addBB("BB "+cur_node, x_pos, y_pos,
												 my_panel.simulation.
												 AddBB(domainnum),
												 domainnum);
			
			//System.out.println("Adding Bandwidth Broker: " + 
			//									 + cur_node + "at domain: "+
			//									 domainnum);
	} // LoadBB()

	private void LoadReceiver(String command_args, int cur_node) {

			String rest, trans_type, indexs, filts, x_poss;
			int type_pos, spos, r, x_pos, y_pos, index;
			boolean filt;
			
                        int domain, dom_pos;

                        dom_pos = command_args.indexOf(",");
                        domain = (new Integer(command_args.substring(0,dom_pos))).intValue();
                        rest = command_args.substring(dom_pos+1);
                               
                        // Transport (TCP/UDP)
			type_pos = rest.indexOf(",");
			trans_type = rest.substring(0,type_pos);
			rest = rest.substring(type_pos+1);

			// Index 
			spos = rest.indexOf(",");
			indexs = rest.substring(0,spos);
			index = (new Integer(indexs)).intValue();
			rest = rest.substring(spos+1);

			// Filter FF/WF

			spos = rest.indexOf(",");
			filts = rest.substring(0,spos);
			filt = Boolean.valueOf(filts).booleanValue();
			rest = rest.substring(spos+1);

			// x,y positions

			spos = rest.indexOf(",");
			x_poss = rest.substring(0, spos);
			x_pos = (new Integer(x_poss)).intValue();
			rest = rest.substring(spos+1);
			
			y_pos = (new Integer(rest)).intValue();
			if (x_pos>maxx) maxx=x_pos;
			if (y_pos>maxy) maxy=y_pos;

			if(trans_type.equals("tcp")) {
					r = my_panel.simulation.AddTCPReceiver(domain);
					//System.out.println("Adding TCP Receiver: " + r);
			} else {
					if (index == -1)
						r = my_panel.simulation.AddReceiver(domain,-1, filt);
					else
						r = my_panel.simulation.
							AddReceiver(domain,(int)my_panel.mcast[index].addr,filt);
					//System.out.println("Adding UDP Receiver: " + r);
			}
		  
			my_panel.addReceiver("Receiver "+cur_node, x_pos, y_pos,r, domain);

				((Receiver)my_panel.nodes[cur_node]).groupindex = index;
				((Receiver)my_panel.nodes[cur_node]).filter = filt;

				if(trans_type.equals("tcp")) {
					((Receiver)my_panel.nodes[cur_node]).rec_type = Receiver.TCP;
				}

				if (index != -1)
					((Receiver)my_panel.nodes[cur_node]).groupColor = 
							my_panel.mcast[index].mycolor;

					
	} // LoadReceiver() 

	private void LoadLink(String command_args) {
		String froms, tos, bws, delays, sizes, rest, quetype_string,
			minthres_string, maxthres_string, ques, pques;
		int from, to, bw, delay, len, spos, start, type_end;
		int red, min_thres, max_thres, quesize, pquesize;
			
		// from node
		
		spos = command_args.indexOf(",");
		froms = command_args.substring(0, spos);
		from = (new Integer(froms)).intValue();
		rest = command_args.substring(spos+1);

		// to node

		spos = rest.indexOf(",");
		tos = rest.substring(0, spos);
		to = (new Integer(tos)).intValue();
		rest = rest.substring(spos+1);

		// len
		
		spos = rest.indexOf(",");
		sizes = rest.substring(0, spos);
		len = (new Integer(sizes)).intValue();
		rest = rest.substring(spos+1);

		// delay

		spos = rest.indexOf(",");
		delays = rest.substring(0, spos);
		delay = (new Integer(delays)).intValue();
		rest = rest.substring(spos+1);

		// bw

		spos = rest.indexOf(",");
		bws = rest.substring(0,spos);
		bw = (new Integer(bws)).intValue();
		rest = rest.substring(spos+1);

		start = rest.indexOf(":");
		type_end = rest.indexOf(",");
		
		if(type_end > 0) {
			quetype_string = rest.substring(start+1, type_end);
		} else
			quetype_string = rest.substring(start+1);
		
		//System.out.println("quetype_string:**"+quetype_string+"**");
		
		red = (new Integer(quetype_string)).intValue();

		if(red == Edge.RED || red == Edge.NRED) {
			/* RED or NRED link */
			rest = rest.substring(type_end+1);
			spos = rest.indexOf(",");
			minthres_string = rest.substring(0, spos);
			//System.out.println("minthres_string: "+minthres_string);
			min_thres = (new Integer(minthres_string)).intValue();

			rest = rest.substring(spos+1);
			spos = rest.indexOf(",");
			if(spos > 0) {
				/* Queue sizes are explicitly specified */
				maxthres_string = rest.substring(0,spos);
				rest = rest.substring(spos+1);
				spos = rest.indexOf(",");
				
				ques = rest.substring(0,spos);
				quesize = (new Integer(ques)).intValue();
				//System.out.println("Quesize: "+quesize);
				
				
				pques = rest.substring(spos+1);
				pquesize = (new Integer(pques)).intValue();
				//System.out.println("PQuesize: " + pquesize);
			} else {
				/* Use default queue sizes */
				maxthres_string = rest.substring(spos+1);
				quesize = Edge.QUESIZE;
				pquesize = Edge.PQUESIZE;
			}
			//System.out.println("maxthres_string: "+maxthres_string);
			max_thres = (new Integer(maxthres_string)).intValue();
		} else {
			/* this is a taildrop link */
			min_thres = max_thres = 0;
			if(type_end > 0) {
				/* queue sizes are explicitly specified */
				rest = rest.substring(type_end+1);
				spos = rest.indexOf(",");

				ques = rest.substring(0,spos);
				quesize = (new Integer(ques)).intValue();
				//System.out.println("Quesize: "+quesize);
				
				
				pques = rest.substring(spos+1);
				pquesize = (new Integer(pques)).intValue();
				//System.out.println("PQuesize: " + pquesize);
				
			} else {
				/* use default queue sizes */
				quesize = Edge.QUESIZE;
				pquesize = Edge.PQUESIZE;
			}
		}

		

		my_panel.addEdge(from, to, len, delay, bw, red, min_thres,
										 max_thres, quesize, pquesize);
		//System.out.println("Adding edge, type:" + red +","+ from + " <-> " + to +
		//									 " Delay: " + delay + " Bw: " + bw);
			
	} //LoadLink()

	int LoadTracer(String command_args) {
		String rest, nodes, froms, tos , protos, srcs, dsts, pns;
		int spos;
		int node, src, dst, proto;

		spos = command_args.indexOf(":");
		nodes = command_args.substring(0,spos);
		nodes = nodes.trim();
		nodes = nodes.toLowerCase();
		
		if(!nodes.equals("node")) {
			return(-1);
		}

		rest = command_args.substring(spos+1);
		spos = rest.indexOf(",");
		nodes = rest.substring(0,spos);
		nodes = nodes.trim();
		nodes = nodes.toLowerCase();
		node = (new Integer(nodes)).intValue();
		rest = rest.substring(spos+1);

		// find src
		
		spos = rest.indexOf(":");
		froms = rest.substring(0, spos);
		froms = froms.trim();
		froms = froms.toLowerCase();
		if(!froms.equals("from"))
			return(-1);
		rest = rest.substring(spos+1);
		spos = rest.indexOf(",");
		srcs = rest.substring(0,spos);
		srcs = srcs.trim();
		srcs = srcs.toLowerCase();
		if(srcs.equals("all"))
			src = -1;
		else {
			src = (new Integer(srcs)).intValue();
		}
		rest = rest.substring(spos+1);

		// find dst
		
		spos = rest.indexOf(":");
		tos = rest.substring(0, spos);
		tos = tos.trim();
		tos = tos.toLowerCase();
		if(!tos.equals("to"))
			return(-1);
		rest = rest.substring(spos+1);
		spos = rest.indexOf(",");
		dsts = rest.substring(0,spos);
		dsts = dsts.trim();
		dsts = dsts.toLowerCase();
		if(dsts.equals("all"))
			dst = -1;
		else {
			dst = (new Integer(dsts)).intValue();
		}
		rest = rest.substring(spos+1);

		//find proto

		spos = rest.indexOf(":");
		protos = rest.substring(0, spos);
		protos = protos.trim();
		protos = protos.toLowerCase();
		if(!protos.equals("proto"))
			return(-1);
		rest = rest.substring(spos+1);
		pns = rest;
		pns = pns.trim();
		pns = pns.toLowerCase();
		if(pns.equals("all"))
			proto = -1;
		else {
			proto = (new Integer(pns)).intValue();
		}

		//System.out.println("Adding tracer at node:"+node+","+src+"->"+dst+" proto:"
		//									 + proto);
		return(my_panel.addTracer(node, src, dst, proto));
	} //LoadTracer()

public void windowClosed(WindowEvent e)
{
	my_panel.simulation.QuitSimulation();
	System.exit(0);
}

public void windowIconified(WindowEvent e)
{
 	//System.out.println("iconified");
}

public void windowActivated(WindowEvent e)
{
 	//System.out.println("activated");
  	my_panel.changed=true;
   	my_panel.repaint();
}

public void windowClosing(WindowEvent e)
{
 	//System.out.println("closing");
	my_panel.simulation.QuitSimulation();
	System.exit(0);
}

public void windowDeactivated(WindowEvent e)
{
 	//System.out.println("deactivated");
  	my_panel.changed=true;
   	my_panel.repaint();
}

public void windowDeiconified(WindowEvent e)
{
 	//System.out.println("deiconified");
  	my_panel.changed=true;
   	my_panel.repaint();
}

public void windowOpened(WindowEvent e)
{
 	//System.out.println("Opened");
  	my_panel.changed=true;
   	my_panel.repaint();
}

public void componentHidden(ComponentEvent e)
{
 	//System.out.println("hidden");
  	my_panel.changed=true;
   	my_panel.repaint();
}

public void componentShown(ComponentEvent e)
{
 	//System.out.println("shown");
	my_panel.changed=true;
	my_panel.repaint();
}

public void componentMoved(ComponentEvent e)
{
 	//System.out.println("moved");
}

public void componentResized(ComponentEvent e)
{
 	//System.out.println("resized");
	my_panel.changed=true;
	my_panel.repaint();
}

} // END OF class Graph



class Main
{
  private static String[] debugArgs;
  
  public static void main(String args[]) {
    //System.out.println("Starting Java Main");
    int serverPort = 0;
    serverPort = ProcessArgs(args);
    Graph it = new Graph(serverPort, debugArgs);
  }
  
  private static int ProcessArgs(String args[]) {
    int serverPort = 0;
    int numDebugArgs = args.length;
    int i, j;
    
    for (i = 0; i < args.length; i++) {
      //System.out.println("Arg "+i+" = "+args[i]);
      if (args[i].compareTo("-port") == 0) {
				i++;
				serverPort = Integer.parseInt(args[i]);
				numDebugArgs = numDebugArgs - 1;
      }
    }
    
    // Add the program name to the front of debugArgs
    debugArgs = new String[numDebugArgs];
    for (i = 1, j = 0; i < numDebugArgs; i++, j++) {
      if (args[j].compareTo("-port") == 0) {
	// Skip "-port" and the next arg
				j = j + 2;
      }
      debugArgs[i] = new String(args[j]);
      System.out.println("debugArgs[" + i + "] = " + debugArgs[i]);
    }
    /* kostas: */
    // System.out.println("Exiting from Process args with port " + serverPort);
    
    return serverPort;
  }
} // class Main
