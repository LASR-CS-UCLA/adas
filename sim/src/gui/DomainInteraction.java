import java.util.*;
import java.awt.*;
import java.awt.event.*;

class DomainInteraction extends Dialog implements ActionListener {

  TextField daddress[] = new TextField[4];	// Domain IP prefix
  TextField dmask;	// Domain mask
  Button done;		// OK Button
  long prefix;
  int mask;
  Label l;
  GridBagConstraints c = new GridBagConstraints();

  public DomainInteraction(Graph g)
  {
  	super(g, "New Domain");
  	setModal(true);

	GridBagLayout gr = new GridBagLayout();
	setLayout(gr);

  	daddress = new TextField[4];		
	dmask = new TextField(2);

	for(int i = 0; i < 4; i++)
	{
	  	daddress[i] = new TextField(3);
	}
        
        c.gridwidth = 1;
	Label lab = new Label("IP Prefix");
        gr.setConstraints(lab,c);
	add(lab);
	//Graph.constrain(this, new Label("IP Prefix"), 0, 0, 1, 1);
 
        int off = 1;

	for(int i = 0; i < 4; i++) {
		if (i==3)
			c.gridwidth = GridBagConstraints.REMAINDER;
		//Graph.constrain(this, daddress[i], off++, 0, 1, 1);
		gr.setConstraints(daddress[i],c);
		add(daddress[i]);
		if (i<3)
		{	
		  lab = new Label("."); 
		  gr.setConstraints(lab, c);
		  add(lab);

		}
		  //Graph.constrain(this, new Label("."), off++, 0, 1, 1);
	}
	lab = new Label(" Mask");
        c.gridwidth = 1;
	gr.setConstraints(lab,c);
	add(lab);

	//c.gridwidth = GridBagConstraints.REMAINDER;
	gr.setConstraints(dmask,c);
	add(dmask);

	lab = new Label("                                                ");
	c.gridwidth = GridBagConstraints.REMAINDER;
        //c.gridwidth = 1;
	gr.setConstraints(lab,c);
	add(lab);

	//Graph.constrain(this, new Label("Mask"), 0, 1, 1, 1);
	//Graph.constrain(this, dmask, 1, 1, 1, 1);
	
	done = new Button("Done!");
	gr.setConstraints(done,c);
	add(done);
	//Graph.constrain(this, done, 0, 2, 2, 1);
	done.addActionListener(this);
	
	l = new Label("                                                        ");	
        l.setForeground(Color.red);
	gr.setConstraints(l,c);
	add(l);
	//Graph.constrain(this, l, 0, 3, 2, 1);
	pack();
	//setSize(300,200);
	show();
  }

  long getPrefix() 
  {
     long val=0;
     for (int i=0;i<4;i++)
     {
     	try
     	{
		int v = (new Integer(daddress[i].getText())).intValue();
		if (v<0 || v>127)
		{
			l.setText("Invalid value in address field (0..127)"+(i+1));
			return -1;
		}
		else
			val = val*256 + v;
     	}
     	catch (Exception E)
     	{
		l.setText("Nonnumeric value in address field "+(i+1));
		return -1;
     	}
     }
     return val;
  }

  int getMask() 
  {
     try
     {
     int v = (new Integer(dmask.getText())).intValue();
     if (v<=0 != v>31)
     {
		l.setText("Invalid value in mask field");
		return -1;
     }
     return v;
     }
     catch (Exception E)
     {
	l.setText("Nonnumeric value in mask field");
	return -1;
     }
  }

  public void actionPerformed(ActionEvent evt) {
	int i;
	
	if (evt.getSource() instanceof Button) {
	  if (evt.getSource() == done) 
	  {
		prefix = getPrefix();
		mask = getMask();
		System.out.println("Prefix "+prefix+" mask "+mask);
		if (mask!=-1 && prefix != -1)
		{
			setVisible(false);
			dispose();
		}
	 }
    } // if
  } // actionPerformed
}
	

