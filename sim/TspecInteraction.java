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

class TspecInteraction extends Dialog implements ActionListener {

  TextField 	sparams[];			// Traffic Params
  TextField 	num_of_recs;		// Number of real receivers
  double 		sparamsResult[];	// stores traffic results
  TextField		recs[];				// Receivers of this sender
  int			recResults[];		// receiver addresses
  Button 		done;				// OK Button
  CheckboxGroup sender_type;		// Expo/Pareto/Constant/fARIMA
  CheckboxGroup sender_traffic;		// BE/EF
  int			i, off, recnum;

  public TspecInteraction(Graph g, int senderid,
						  String defaults[],
						  int receivers[],int rec_num, int ostype,
						  int ostraffic)
  {
  	super(g, "Sender Characteristics");

  	setModal(true);

	GridBagLayout gr = new GridBagLayout();
	setLayout(gr);

  	sparams = new TextField[Sender.PARAMS];		
  	sparamsResult = new double[Sender.PARAMS];

	recs = new TextField[Sender.NUM_OF_RECS];
	recResults = new int[Sender.NUM_OF_RECS];

	num_of_recs = new TextField(new Integer(rec_num).toString(), 1);
	
	sender_type = new CheckboxGroup();
	sender_traffic = new CheckboxGroup();

        int realrecs;
	if (rec_num<=0) 
		realrecs=10;
	else
		realrecs=rec_num;
        System.out.println("Receivers "+realrecs+" number "+rec_num);

	for(i = 0; i < realrecs; i++)
	if(rec_num>0)
	  recs[i] = new TextField(new Integer(receivers[i]).toString(), 3);
	else
	  recs[i] = new TextField("0", 3);
	
	for (i = 0; i < sparams.length; i++)
	  sparams[i] = new TextField(defaults[i], 9);

	Graph.constrain(this, new Label("Sender " + senderid),0,0,2,1);

	for(i = 0; i < realrecs; i++) {
	  Graph.constrain(this, recs[i], 0, i+1, 1, 1);
	  Graph.constrain(this, new Label("Destination" + i), 1, i+1, 1, 1);
	}

	Graph.constrain(this, num_of_recs, 0, realrecs+1, 1, 1);
	Graph.constrain(this, new Label("Num of Receivers"), 1, 7, 1 ,1);
	
	off = realrecs+2;
	
	Graph.constrain(this, sparams[0], 0, off, 1, 1);
	Graph.constrain(this, new Label("Peak Rate (bytes/s)"), 1, off, 1, 1);
	
	Graph.constrain(this, sparams[1], 0, off+1, 1, 1);
	Graph.constrain(this, new Label("Avg ON Period (ms)"), 1, off+1, 1, 1);
	
	Graph.constrain(this, sparams[2], 0, off+2, 1, 1);
	Graph.constrain(this, new Label("Packet Size (bytes)"), 1, off+2, 1, 1);
	
	Graph.constrain(this, sparams[3], 0, off+3, 1, 1);
	Graph.constrain(this, new Label("Shape Param beta"),1,off+3,1,1);
	
	Graph.constrain(this, sparams[4], 0, off+4, 1, 1);
	Graph.constrain(this, new Label("Avg OFF Period (ms)"),1,off+4,1,1);

	Graph.constrain(this, sparams[5], 0, off+5, 1, 1);
	Graph.constrain(this, new Label("Shape Param gamma"),1,off+5,1,1);

	Graph.constrain(this, sparams[6], 0, off+6, 1, 1);
	Graph.constrain(this, new Label("Next Destination"),1,off+6,1,1);

	Graph.constrain(this, sparams[7], 0, off+7, 1, 1);
	Graph.constrain(this, new Label("Time"),1,off+7,1,1);

	Graph.constrain(this, new Label("Sender Type", Label.CENTER),0, off+8,1,1);

	Graph.constrain(this, new Checkbox("Expo",sender_type,
									   (ostype==Sender.EXPO)),0, off+9,2,1);

	Graph.constrain(this,new Checkbox("Constant",sender_type,
									  (ostype==Sender.CONSTANT)),0,off+10,2,1);

	Graph.constrain(this, new Checkbox("Pareto",sender_type,
									   (ostype==Sender.PARETO)),1,off+10,2,1);

	Graph.constrain(this, new Checkbox("fARIMA",sender_type,
									   (ostype==Sender.FARIMA)), 1, off+9,2,1);
	
	Graph.constrain(this, new Label("Sender Type", Label.CENTER),0,off+11,1,1);

	Graph.constrain(this, new Checkbox("Best Effort",sender_traffic,
									   (ostraffic==Sender.BE)),0,
					off+12,2,1);
	Graph.constrain(this, new Checkbox("EF",sender_traffic,
									   (ostraffic==Sender.EF)),1,
					off+12,2,1);

	done = new Button("Done!");
	Graph.constrain(this, done, 1, off+13, 2, 1);
	done.addActionListener(this);

	pack();
	show();
  }

  int getRecnum() {
		return recnum;
  }

	int getStartTime() {
		return -1;
	}

	int getStopTime() {
		return 0;
	}

  int getStraffic() {
	Checkbox straffic;
	String tlabel;
	
	straffic = sender_traffic.getSelectedCheckbox();
	
	tlabel = straffic.getLabel();
	
	if (tlabel.equals("Best Effort"))
	  return 0;
	else if(tlabel.equals("EF"))
	  return 1;
	return (-1);
  }
	
  int getParams(int mc[], double a[]) {
	Checkbox 	stype;
	String 		clabel;
	int			i;

	for(i = 0; i < Sender.NUM_OF_RECS; i++)
	  mc[i] = recResults[i];
	 
	for (i = 0; i < sparams.length; i++)
	  a[i] = sparamsResult[i];

	stype = sender_type.getSelectedCheckbox();
	clabel = stype.getLabel();

	if(clabel.equals("Expo"))
	  return 0;
	if(clabel.equals("Constant"))
	  return 1;
	if(clabel.equals("Pareto"))
	  return 2;
	if(clabel.equals("fARIMA"))
	  return 3;

	return -1;
  }
 
   public void MMM(MouseEvent evt)
   {
   	System.out.println("MMM called");
   }	

  public void actionPerformed(ActionEvent evt) {
	int i;
	
	if (evt.getSource() instanceof Button) {
	  try {

		recnum = (new Integer(num_of_recs.getText())).intValue();

		for (i = 0; i < recnum; i++)
		  recResults[i] = (new Integer(recs[i].getText())).intValue();
	  
		for (i = 0; i < sparams.length; i++)
		  sparamsResult[i]=(new Double(sparams[i].getText())).doubleValue();

		char chararray[] = recs[0].getText().toCharArray();
		int tmp = 0;
		int cur = 0;
		System.out.println("LENGTH: " + chararray.length);
		for (i = 0; i < chararray.length; i++) {
		  if (chararray[i] == '.') {
			tmp = (tmp+cur)*256;
			cur = 0;
		  }
		  else {
			cur = cur*10 + (chararray[i] - '0');	
			System.out.println("Cur: " + (chararray[i] - '0'));
		  }
		}
		recResults[0] = tmp + cur;
		System.out.println("The value for the sender is " + recResults[0]);
	  }	
	  catch (java.lang.NumberFormatException e) {
		System.out.println("Exception in TspecInteraction parsing");
	  } // try
	} // if
	setVisible(false);
	dispose();
  } // actionPerformed
}
	
