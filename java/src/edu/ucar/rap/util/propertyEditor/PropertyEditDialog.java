// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:38 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.propertyEditor;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.text.*;
import javax.swing.*;
import edu.ucar.rap.util.log.*;
import java.beans.*;

/**
 * Wrap a PropertyEditPanel with a modal dialog, with Cancel and Done buttons.
 * This may be further wrapped by a PropertyEditorWithDialog, which provides
 * a small JPanel with a button to launch this dialog.
 */
public class PropertyEditDialog extends JDialog
{
  private PropertyEditPanel editorPanel;
  private Object originalValue = null; // for cancel
  public static final int MAX_HEIGHT = 400;

  public PropertyEditDialog( Frame owner, PropertyEditPanel editorPanel, String title, Object originalValue )
  {
    this( owner, editorPanel, title, originalValue, true );
  }

  public PropertyEditDialog( Frame owner, PropertyEditPanel editorPanel, String title, Object originalValue, boolean useScrollBars )
  {
    super( owner, title, true );
    this.editorPanel = editorPanel;
    this.originalValue = originalValue; // for cancel ----- NOTE: Should be CLONE of value
    setModal( true );
//DL    setResizable( false );
    //setTitle( title );

    getContentPane().setLayout( new BorderLayout( 4, 4 ));

    if( useScrollBars )
    {
      JScrollPane scrollPane = new JScrollPane( editorPanel, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED );
      getContentPane().add( scrollPane, BorderLayout.CENTER );
    }
    else
    {
      getContentPane().add( editorPanel, BorderLayout.CENTER );
    }

    JPanel southPanel = new JPanel();
    getContentPane().add( southPanel, BorderLayout.SOUTH );
    southPanel.setLayout( new BorderLayout( 4, 4 ) );

    JButton done = new JButton( "Done" );
    southPanel.add( done, BorderLayout.WEST );
    done.addActionListener( new DoneListener() );
    JButton cancel = new JButton( "Cancel" );
    southPanel.add( cancel, BorderLayout.EAST );
    cancel.addActionListener( new CancelListener() );
    addWindowListener( new CancelListener() );
    pack();
  }

  public PropertyEditDialog( PropertyEditPanel editorPanel, String title, Object originalValue )
  {
    this( null, editorPanel, title, originalValue );
  }

  class CancelListener extends WindowAdapter implements ActionListener
  {
    public void actionPerformed( ActionEvent e )
    {
      cancel();
    }

    public void windowClosing( WindowEvent e )
    {
      cancel();
    }

    private void cancel()
    {
      editorPanel.cancel();
      editorPanel.setValue( originalValue, true );//false );
      PropertyEditDialog.this.setVisible( false );
    }
  }

  class DoneListener implements ActionListener
  {
    public void actionPerformed( ActionEvent e )
    {
      editorPanel.setValue( editorPanel.getValue(), true ); // Done = commit change
      PropertyEditDialog.this.setVisible( false );
    }
  }
}


