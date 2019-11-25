// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:59:21 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.awt;

//import java.awt.Dialog;
import java.awt.event.*;
import java.awt.*;
import javax.swing.*;

/**
 * Title:
 * Description:
 * Company:
 * @author
 * @version 1.0
 */

public class NoFrameDialog extends JDialog
{
  private boolean answer = false;
  private JTextArea message = null;

  public NoFrameDialog( String messageText )
  {
    super( new JFrame(), "", true ); // modal
    Font  myFont  =  new Font( "SansSerif", Font.BOLD, 20 );

    message = new JTextArea( messageText );
    message.setFont( myFont );
    JButton yes = new JButton( "Yes" );
    JButton no = new JButton( "Cancel" );

    yes.addActionListener( new YesHandler() );
    no.addActionListener( new NoHandler() );

    this.getContentPane().setLayout( new BorderLayout() );
    this.getContentPane().add( message, BorderLayout.CENTER );
    JPanel buttonPanel = new JPanel();
    buttonPanel.setLayout( new BorderLayout() );
    this.getContentPane().add( buttonPanel, BorderLayout.SOUTH );
    buttonPanel.add( yes, BorderLayout.WEST );
    buttonPanel.add( no, BorderLayout.EAST );
    pack();
  }

  public NoFrameDialog( String[] messageText )
  {
    super( new JFrame(), "Exit?", true ); // modal
    Font  myFont  =  new Font( "SansSerif", Font.BOLD, 20 );

    int rows = messageText.length;
    int columns = 1;
    for( int i = 0; i < rows; i++ )
    {
      int rowSize = messageText[i].length() +1;
      if( rowSize > columns )
      {
        columns = rowSize;
      }
    }
    message = new JTextArea( "", rows, columns );
    message.setLineWrap( true );
    for( int i = 0; i < messageText.length; i++ )
    {
      message.append( messageText[i] );
      message.append( System.getProperty( "line.separator" ) );
    }
    message.setFont( myFont );
    JButton yes = new JButton( "Yes" );
    JButton no = new JButton( "Cancel" );

    yes.addActionListener( new YesHandler() );
    no.addActionListener( new NoHandler() );

    this.getContentPane().setLayout( new BorderLayout() );
    this.getContentPane().add( message, BorderLayout.CENTER );
    JPanel buttonPanel = new JPanel();
    buttonPanel.setLayout( new BorderLayout() );
    this.getContentPane().add( buttonPanel, BorderLayout.SOUTH );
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


