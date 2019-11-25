// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:0:5 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
/////////////////////////////////////
// File: awtExamples\ExitDialog.java

package edu.ucar.rap.util.awt;

import java.awt.event.*;
import java.awt.*;

class ExitDialog extends Dialog
{
  private boolean answer = false;
  public ExitDialog()
  {
    super( new Frame(), "Exit?", true ); // modal
    Label message = new Label( "Do you really want to exit?" );
    Button yes = new Button( "YES" );
    Button no = new Button( "NO" );

    yes.addActionListener( new YesHandler() );
    no.addActionListener( new NoHandler() );

    setLayout( new BorderLayout() );
    add( message, BorderLayout.CENTER );
    Panel buttonPanel = new Panel();
    buttonPanel.setLayout( new BorderLayout() );
    add( buttonPanel, BorderLayout.SOUTH );
    buttonPanel.add( yes, BorderLayout.WEST );
    buttonPanel.add( no, BorderLayout.EAST );
    pack();
  }

  public boolean doExit()
  {
    return answer;
  }

  class YesHandler implements ActionListener
  {
    public void actionPerformed( ActionEvent e )
    {
      answer = true;
      dispose();
    }
  }

  class NoHandler implements ActionListener
  {
    public void actionPerformed( ActionEvent e )
    {
      answer = false;
      dispose();
    }
  }
}


