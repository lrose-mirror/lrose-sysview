// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:59:56 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.awt;

import java.awt.Dialog;
import java.awt.event.*;
import java.awt.*;

/**
 * Title:
 * Description:
 * Company:
 * @author
 * @version 1.0
 */

public class WindowMessage extends Dialog
{

  public WindowMessage( String messageText )
  {
    super( new Frame(), "", true ); // modal
    Font  myFont  =  new Font( "SansSerif", Font.BOLD, 24 );
    Label message        = new Label( messageText );
    message.setFont( myFont );
    Button closeButton   = new Button( "Close" );

    closeButton.addActionListener( new CloseHandler() );

    setLayout( new BorderLayout() );
    add( message, BorderLayout.CENTER );
    add( closeButton, BorderLayout.SOUTH );
    pack();

  }
  class CloseHandler implements ActionListener
  {
    public void actionPerformed( ActionEvent e )
    {
      dispose();
    }
  }

}


