/*
 * IRLsim is COPYRIGHTED software.  It is freely available without fee for
 * education, or research, or to non-profit agencies. No cost evaluation
 * licenses are available for commercial users. By obtaining copies of this
 * and other files that comprise IRLsim, you, the Licensee, agree to abide
 * by the following conditions and understandings with respect to the
 * copyrighted software:
 *
 * 1.Permission to use, copy, and modify this software and its documentation
 *   for education, research, and non-profit purposes is hereby granted to
 *   Licensee, provided that the copyright notice, the original author's names
 *   and unit identification, and this permission notice appear on all such
 *   copies, and that no charge be made for such copies. Any entity desiring
 *   permission to incorporate this software into commercial products or to use
 *   it for commercial purposes should contact:
 *
 *   Andreas Terzis
 *   University of California, Los Angeles
 *   Department of Computer Science
 *   4677 Boelter Hall
 *   Los Angeles, CA 90095-1596
 *   terzis@cs.ucla.edu
 *
 * 2.NO REPRESENTATIONS ARE MADE ABOUT THE SUITABILITY OF THE SOFTWARE FOR ANY
 *   PURPOSE. IT IS PROVIDED "AS IS" WITHOUT EXPRESS OR IMPLIED WARRANTY.
 *
 * 3.Neither the software developers, the Internet Research Lab, UCLA, or any
 *   affiliate of the UC system shall be liable for any damages suffered by
 *   Licensee from the use of this software.
 */

import java.util.*;
import java.awt.*;
import java.awt.event.*;

class TCPSenderInteraction extends Dialog implements ActionListener {

  TextField  num_of_recs;				// Number of real receivers
  TextField	 recs[];						// Receivers for this sender
	TextField  datafield;	 				// Amount of data sent per connection
	TextField  sleepfield;	 			// OFF time
	TextField  startfield;				// Start time
  int		     recResults[];	 		// receiver addresses
	int				 data, sleep, start;
  TextField subscribed_rate;
  double			srate;
  Button 			done;
  CheckboxGroup 	sender_traffic;
  CheckboxGroup		sender_type;
  int			recnum, i;

  public TCPSenderInteraction(Graph g, int senderid, int receivers[],
							  int rec_num, int ostype, int ostraffic) {
	super(g, "TCP Sender");

	setModal(true);

	GridBagLayout gr = new GridBagLayout();
	setLayout(gr);

	recs = new TextField[Sender.NUM_OF_RECS];
	recResults = new int[Sender.NUM_OF_RECS];
	num_of_recs = new TextField(new Integer(rec_num).toString(), 1);
	subscribed_rate = new TextField("0", 5);
	datafield = new TextField("-1", 7);
	sleepfield = new TextField("-1",7);
	startfield = new TextField("-1", 7);

	for(i = 0; i < Sender.NUM_OF_RECS; i++)
	  recs[i] = new TextField(new Integer(receivers[i]).toString(), 3);
	
	sender_traffic = new CheckboxGroup();
	sender_type = new CheckboxGroup();

	Graph.constrain(this, new Label("Sender " + senderid),0,0,2,1);
	for(i = 0; i < recs.length; i++) {
	  Graph.constrain(this, recs[i], 0, i+1, 1, 1);
	  Graph.constrain(this, new Label("Destination" + i), 1, i+1, 1, 1);
	}

	Graph.constrain(this, num_of_recs, 0, 7, 1, 1);
	Graph.constrain(this, new Label("Num of Receivers"), 1, 7, 1 ,1);

	Graph.constrain(this, datafield, 0, 8, 1, 1);
	Graph.constrain(this, new Label("File Size (bytes)"), 1, 8, 1 ,1);
	
	Graph.constrain(this, sleepfield, 0, 9, 1, 1);
	Graph.constrain(this, new Label("OFF Time  (ms)"), 1, 9, 1 ,1);

	Graph.constrain(this, startfield, 0, 10, 1, 1);
	Graph.constrain(this, new Label("Start Time  (ms)"), 1, 10, 1 ,1);

	Graph.constrain(this, new Label("Sender Traffic", Label.CENTER),
					0,11,1,1);
	Graph.constrain(this, new Checkbox("Best Effort",sender_traffic,
									   (ostraffic==Sender.BE)),0,12,2,1);
	Graph.constrain(this, new Checkbox("EF",sender_traffic,
									   (ostraffic==Sender.EF)),1,12,2,1);
	Graph.constrain(this, new Label("Sender Type", Label.CENTER),0,13,1,1);
	Graph.constrain(this, new Checkbox("Telnet",sender_type,
									   (ostype==Sender.TCP_TELNET)),0,14,2,1);
	Graph.constrain(this, new Checkbox("FTP",sender_type,
									   (ostype==Sender.TCP_FTP)),1,14,2,1);

	Graph.constrain(this, subscribed_rate, 0, 15, 1, 1);
	Graph.constrain(this, new Label("Subscribed Rate"), 1, 15, 1 ,1);
	
	done = new Button("Done!");
	Graph.constrain(this, done, 1, 16, 2, 1);
	done.addActionListener(this);

	pack();
	show();
  }

	int getData() {
		return data;
	}

	int getSleep() {
		return sleep;
	}

	int getStart() {
		return start;
	}
  int getDestinations(int dests[]) {
	int i;

	for(i = 0; i < Sender.NUM_OF_RECS; i++)
	  dests[i] = recResults[i];

	return recnum;
  }

  int getStraffic() {
		Checkbox straffic;
		String slabel;
		
		straffic = sender_traffic.getSelectedCheckbox();
		slabel = straffic.getLabel();
		
		if (slabel.equals("Best Effort"))
			return Sender.BE;
		else if(slabel.equals("EF"))
			return Sender.EF;
		return (-1);
	}

   double getSrate () {
		return srate;
	}

  int getStype() {

	Checkbox stype;
	String tlabel;

	stype = sender_type.getSelectedCheckbox();
	tlabel = stype.getLabel();
		
	if (tlabel.equals("Telnet"))
	  return Sender.TCP_TELNET;
	else if(tlabel.equals("FTP"))
	  return Sender.TCP_FTP;
	return (-1);
  }
	

	public void actionPerformed(ActionEvent evt) {
	  int i;
	  
	  if (evt.getSource() instanceof Button) {
		try {
		  for(i = 0; i < Sender.NUM_OF_RECS; i++) 
			recResults[i] = (new Double(recs[i].getText())).intValue();

		  recnum = (new Integer(num_of_recs.getText())).intValue();
		  srate = (new Integer(subscribed_rate.getText())).doubleValue();
			sleep = (new Integer(sleepfield.getText())).intValue();
			data = (new Integer(datafield.getText())).intValue();
			start = (new Integer(startfield.getText())).intValue();
		}	
		catch (java.lang.NumberFormatException e) {
		  System.out.println("Exception in TspecInteraction parsing");
		} // try
	  } // if
	  setVisible(false);
	  dispose();
	} // actionPerformed
  
} // TCPSenderInteraction
