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

class TCPReceiverInteraction extends Dialog implements ActionListener {

	long			source;
	TextField 		recparms[];
	Button 		done;
	String 		defaults[] = {"1"};

	public TCPReceiverInteraction(int recid) {
		super(new Frame(), "TCP Receiver");

		setModal(true);

		GridBagLayout gr = new GridBagLayout();
		setLayout(gr);

		recparms = new TextField[1];

		for(int i=0; i < recparms.length; i++)
			recparms[i] = new TextField(defaults[i], 9);

		Graph.constrain(this, new Label("Receiver " + recid),0,0,2,1);
		Graph.constrain(this, new Label("Source"), 1,1,1,1);
		Graph.constrain(this, recparms[0], 0, 1, 1, 1);
		done = new Button("Done!");
		Graph.constrain(this, done, 1, 2, 2, 1);
		done.addActionListener(this);

		pack();
		show();
	}

	long getSource() {
		return source;
	}

	public void actionPerformed(ActionEvent evt) {
		if (evt.getSource() instanceof Button) {
			try {
				source = (new Double(recparms[0].getText())).longValue();
			}	
			catch (java.lang.NumberFormatException e) {
				System.out.println("Exception in TspecInteraction parsing");
			} // try
		} // if
		setVisible(false);
		dispose();
   } // actionPerformed
}
