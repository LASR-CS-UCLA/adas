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

class LinkInteraction extends Dialog implements ActionListener {

	long		delay;
	long		bw;
	int min_thres;
	int max_thres;
	int quesize;
	int pquesize;
	Button 		done;
	TextField 	lparams[];
	CheckboxGroup   que_type;
	public static final int TAILDROP = 0;
	public static final int RED = 1;
	public static final int NRED = 2;

	String 	defaults[] = {"1", "1000000", "5", "20", "20", "20"};

	public LinkInteraction() {
		super(new Frame(), "Link Characteristics");

		setModal(true);

		GridBagLayout gr = new GridBagLayout();
		setLayout(gr);

		lparams = new TextField[6];
		que_type = new CheckboxGroup();

		for(int i=0; i < lparams.length; i++)
			lparams[i] = new TextField(defaults[i], 9);

		Graph.constrain(this, new Label("Delay (msec)"), 1,1,1,1);
		Graph.constrain(this, lparams[0], 0, 1, 1, 1);

		Graph.constrain(this, new Label("Bw (bps)"), 1, 3, 1, 1);
		Graph.constrain(this, lparams[1], 0,  3, 1, 1);

		Graph.constrain(this, new Label("Queue Type", Label.CENTER),
					0,4,1,1);
		Graph.constrain(this, new Checkbox("Tail Drop", que_type,
									   (1==1)),0,5,2,1);
		Graph.constrain(this, new Checkbox("RED",que_type,
									   (0==1)),1,5,2,1);
		Graph.constrain(this, new Checkbox("NRED",que_type,
									   (0==1)),2,5,2,1);
		
		Graph.constrain(this, new Label("Min Thres"), 1,6,1,1);
		Graph.constrain(this, lparams[2], 0, 6, 1, 1);

		Graph.constrain(this, new Label("Max Thres"), 1, 7, 1, 1);
		Graph.constrain(this, lparams[3], 0,  7, 1, 1);

		Graph.constrain(this, new Label("BE Que Size"), 1,8,1,1);
		Graph.constrain(this, lparams[4], 0, 8, 1, 1);

		Graph.constrain(this, new Label("EF Que Size"), 1,9,1,1);
		Graph.constrain(this, lparams[5], 0, 9, 1, 1);
		
		done = new Button("Done!");
		Graph.constrain(this, done, 1, 10, 2, 1);
		done.addActionListener(this);

		pack();
		show();
	}

	long getDelay() {
		return delay;
	}

	long getBw() {
		return bw;
	}

	int getquesize() {
		return quesize;
	}

	int getpquesize() {
		return pquesize;
	}

	int getminthres() {
		return min_thres;
	}

	int getmaxthres() {
		return max_thres;
	}

	int getquetype() {
		Checkbox qtype;
		String qlabel;

		qtype = que_type.getSelectedCheckbox();
		qlabel = qtype.getLabel();
		if (qlabel.equals("Tail Drop"))
			return Edge.TAILDROP;
		else if(qlabel.equals("RED"))
			return Edge.RED;
		else if (qlabel.equals("NRED"))
			return Edge.NRED;
		return(-1);
	}

	public void actionPerformed(ActionEvent evt) {
		if (evt.getSource() instanceof Button) {
			try {
				delay =(new Double(lparams[0].getText())).longValue();
				bw =(new Double(lparams[1].getText())).longValue();
				min_thres =(new Integer(lparams[2].getText())).intValue();
				max_thres =(new Integer(lparams[3].getText())).intValue();

				quesize = (new Integer(lparams[4].getText())).intValue();
				pquesize = (new Integer(lparams[5].getText())).intValue();

				System.out.println("Delay: " + delay);
				System.out.println("Bw: " + bw);
				System.out.println("Min Thres: "+min_thres);
				System.out.println("Max Thres: "+max_thres);
				System.out.println("BE Que size: "+quesize);
				System.out.println("EF Que size: "+pquesize);
			}	
			catch (java.lang.NumberFormatException e) {
				System.out.println("Exception in LinkInteraction parsing");
			} // try
		} // if
		setVisible(false);
		dispose();
	} // actionPerformed 
}
