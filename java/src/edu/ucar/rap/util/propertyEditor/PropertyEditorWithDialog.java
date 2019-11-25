// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:48 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.propertyEditor;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.text.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.text.*;
import edu.ucar.rap.util.log.*;
import java.beans.*;

/**
 * Generic Property Editor (designed to work as a JTable Cell Editor -
 * refer to edu.ucar.rap.cqt.ParamValueCellEditor for a detailed example
 * of code that works with a JTable - also refer to edu.ucar.rap.cqt.DateParameter)
 * This displays the current value to be edited as a String in a TextField
 * and a ... Button.  When the button is clicked, a modal dialog appears
 * which wraps any given PropertyEditPanel, to edit the value.
 * Any change made to the value in the PropertyEditPanel gets immediately
 * sent to any registered IPropertyEditorListeners (observers).
 */
public class PropertyEditorWithDialog extends JPanel
                                      implements IPropertyEditor, PropertyChangeListener
{
  private JTextField text;
  private JButton changeButton;
  private Object theValue;
  private Object originalValue; // for cancel - should be CLONE of operating value object!
  //private PropertyEditPanel widget;
  private DocumentListener docListener;
  private JComponent widget;
  private Vector listenerList = new Vector(); // IPropertyEditorListeners
  private String title;
  private boolean allowsEdits;
  private boolean useScrollBars;
  private int rowNumber;
  private int dialogPosition =-1;
  private Frame frame;
  private static final int MAX_PROPERTY_EDITOR_HEIGHT = 400;

  public PropertyEditorWithDialog( Frame frame, Object value, PropertyEditPanel widget,
                                   String title, Object originalValue, boolean allowsEdits,
                                   int rowNumber, boolean useScrollBars )
  {
    this.frame = frame;
    this.rowNumber = rowNumber;
    this.title = title;
    this.theValue = value;
    this.originalValue = originalValue; // probably a clone of theValue, for cancel
    this.widget = widget;
    this.allowsEdits = allowsEdits;
    this.useScrollBars = useScrollBars;
    try
    {
      setLayout( new BorderLayout( 4, 2 ) );
      text = new JTextField( "" + value );
      text.setEditable( allowsEdits );
      text.addFocusListener( new TextFocusListener() );
      //text.getDocument().addDocumentListener( new PropertyEditorDocumentListener() );
      docListener = new PropertyEditorDocumentListener();
      text.getDocument().addDocumentListener( docListener );
      add( text, BorderLayout.CENTER );

      changeButton = new JButton( "..." );
      changeButton.addActionListener( new ChangeButtonListener() );
      add( changeButton, BorderLayout.EAST );
      text.requestFocus();
    }
    catch( Throwable t )
    {
      Log.error( "PropertyEditorWithDialog: ", t );
    }
  }

  public PropertyEditorWithDialog( Frame frame, Object value, PropertyEditPanel widget,
                                   String title, Object originalValue, boolean allowsEdits,
                                   int rowNumber, boolean useScrollBars, int dialogPosition )
  {
    this.frame = frame;
    this.rowNumber = rowNumber;
    this.title = title;
    this.theValue = value;
    this.originalValue = originalValue; // probably a clone of theValue, for cancel
    this.widget = widget;
    this.allowsEdits = allowsEdits;
    this.useScrollBars = useScrollBars;
    this.dialogPosition = dialogPosition;
    try
    {
      setLayout( new BorderLayout( 4, 2 ) );
      text = new JTextField( "" + value );
      text.setEditable( allowsEdits );
      text.addFocusListener( new TextFocusListener() );
      //text.getDocument().addDocumentListener( new PropertyEditorDocumentListener() );
      docListener = new PropertyEditorDocumentListener();
      text.getDocument().addDocumentListener( docListener );
      add( text, BorderLayout.CENTER );

      changeButton = new JButton( "..." );
      changeButton.addActionListener( new ChangeButtonListener() );
      add( changeButton, BorderLayout.EAST );
      text.requestFocus();
    }
    catch( Throwable t )
    {
      Log.error( "PropertyEditorWithDialog: ", t );
    }
  }

  public PropertyEditorWithDialog( Object value, PropertyEditPanel widget,
                                   String title, Object originalValue, boolean allowsEdits,
                                   int rowNumber )
  {
    this( null, value, widget, title, originalValue, allowsEdits, rowNumber, true );
  }

  public PropertyEditorWithDialog( Object value, PropertyEditPanel widget,
                                   String title, Object originalValue, boolean allowsEdits,
                                   int rowNumber, int position )
  {
    this( null, value, widget, title, originalValue, allowsEdits, rowNumber, true , position );
  }

  // JFileChoosers work differently from our custom property editors......
  public PropertyEditorWithDialog( Object value, JFileChooser widget,
                                   String title, Object originalValue, boolean allowsEdits,
                                   int rowNumber )
  {
    this.rowNumber = rowNumber;
    this.title = title;
    this.theValue = value;
    this.originalValue = originalValue; // probably a clone of theValue, for cancel
    this.widget = widget;
    this.allowsEdits = allowsEdits;
    try
    {
      setLayout( new BorderLayout( 4, 2 ) );
      text = new JTextField( "" + value );
      text.setEditable( allowsEdits );
      text.addFocusListener( new TextFocusListener() );
      text.getDocument().addDocumentListener( new PropertyEditorDocumentListener() );
      add( text, BorderLayout.CENTER );

      changeButton = new JButton( "..." );
      changeButton.addActionListener( new ChangeButtonForFileChooserListener() );
      add( changeButton, BorderLayout.EAST );
      text.requestFocus();
    }
    catch( Throwable t )
    {
      Log.error( "PropertyEditorWithDialog: ", t );
    }
  }

  public void setEnabled( boolean enabled )
  {
    text.setEnabled( enabled );
    changeButton.setEnabled( enabled );
  }

  public void addListener( IPropertyEditorListener l )
  {
    listenerList.addElement( l );
  }

  public Object getValue()
  {
    return theValue;
  }

  public void setValue( Object o )
  {
    theValue = o;
  }

  public JComponent getWidget()
  {
    return widget;
  }

  /**
   * Note: for this to work, the cancelValue should be a CLONE of the working value object.
   * @param cancelValue - should be immutable or untouchable.
   */
  public void setCancelValue( Object cancelValue )
  {
    this.originalValue = cancelValue;
  }

  public void propertyChangeNoNotify( Object newValue )
  {
    try
    {
      setValue( newValue );

      final String newText = newValue.toString();
      if( ! newText.equals( text.getText() ) )
      {
        Runnable r = new Runnable() {
          public void run()
          {
            text.getDocument().removeDocumentListener( docListener );
            text.setText( newText );
            text.getDocument().addDocumentListener( docListener );
          }
        };
        //r.run();
        SwingUtilities.invokeLater( r );
        changeButton.setEnabled( true );
      }

      //changeButton.setEnabled( true );
      //widget.updateUI();
    }
    catch( Throwable t )
    {
      Log.error( "PropertyEditorWithDialog.propertyChange(): ", t );
    }
  }

  public void propertyChange( PropertyChangeEvent pce )
  {
    // Convert from a PropertyChangeEvent (ala the JavaBean interface,
    // PropertyChangeListener) to a simpler interface, IPropertyEditorListener,
    // where we only care about the new value, and not the PropertyChangeEvent.
    // "comittingChange" used to know if the user clicked 'done'. (Sorry about the
    // kludge, using pce.getOldValue() to get at the comittingChange boolean,
    // but I had to since PropertyChangeEvent is a javabean class.)
    boolean committingChange = false;
    if( pce.getOldValue() instanceof Boolean )
    {
      committingChange = ((Boolean)pce.getOldValue()).booleanValue();
    }
    propertyChange( pce.getNewValue(), committingChange );
  }

  public void propertyChange( Object newValue, boolean committingChange )
  {
    // comittingChange used to know if the user clicked 'done' or equivalent finality
    try
    {
      setValue( newValue );

      final String newText = newValue.toString();
      if( ! newText.equals( text.getText() ) )
      {
        Runnable r = new Runnable() {
          public void run()
          {
            text.setText( newText );
          }
        };
        SwingUtilities.invokeLater( r );
      }

      changeButton.setEnabled( true );

      for( int i = listenerList.size() -1; i >= 0; i-- )
      {
        IPropertyEditorListener listener = (IPropertyEditorListener) listenerList.elementAt( i );
        if( !( listener instanceof ParamValueCellEditor ))
        {
          listener.propertyChange( getValue(), committingChange, rowNumber );
        }
        else if( committingChange )
        {
          listener.propertyChange( getValue(), committingChange, rowNumber );
        }
      }
    }
    catch( Throwable t )
    {
      Log.error( "PropertyEditorWithDialog.propertyChange(): ", t );
    }
  }

  public void propertyChange( Object newValue )
  {
    propertyChange( newValue, false );
  }

  private Frame tryToFindOwner()
  {
    Frame frame = null;

    Container parent = getParent();
    while( parent != null )
    {
      if( parent instanceof Frame )
      {
        frame = (Frame)parent;
        break;
      }
      else
      {
        parent = parent.getParent();
      }
    }

    return frame;
  }

  class PropertyEditorDocumentListener implements DocumentListener
  {
    public void changedUpdate( DocumentEvent event )
    {
      propertyChange( text.getText(), false );
    }
    public void removeUpdate( DocumentEvent event )
    {
      propertyChange( text.getText(), false );
    }
    public void insertUpdate( DocumentEvent event )
    {
      propertyChange( text.getText(), false );
    }
  }

  // Inner class to listen for the ... Button's events
  class ChangeButtonListener implements ActionListener
  {
    public void actionPerformed( ActionEvent e )
    {
      // the ... button has been pressed.
      // Bring up a modal Dialog to display the PropertyEditPanel widget
      try
      {
        int x = getLocationOnScreen().x;
        int y = getLocationOnScreen().y;
        ((PropertyEditPanel)widget).addListener( PropertyEditorWithDialog.this );
        if( frame == null )
        {
          //  if there is no owner frame, try to find the owner frame.  If this fails,
          //  it's no big deal, the dialog just won't be modal.
          frame = tryToFindOwner();
        }
        JDialog dialog = new PropertyEditDialog( frame, ((PropertyEditPanel)widget), title, originalValue, useScrollBars );
        ((PropertyEditPanel)widget).setValue( theValue );
        ((PropertyEditPanel)widget).invalidate();
        if( dialogPosition == 1 ){
          dialog.setLocation( x-(dialog.getSize().width -getSize().width) , y - dialog.getSize().height);
        }
        else
        {
          dialog.setLocation( x, y + getSize().height );
        }

        if( dialog.getSize().height > MAX_PROPERTY_EDITOR_HEIGHT )
        {
          dialog.setSize( dialog.getSize().width, MAX_PROPERTY_EDITOR_HEIGHT );
        }
        dialog.setVisible( true );
      }
      catch( Throwable t )
      {
        Log.error( "PropertyEditorWithDialog.ChangeButtonListener: ", t );
      }
    }
  }

  class ChangeButtonForFileChooserListener implements ActionListener
  {
    public void actionPerformed( ActionEvent e )
    {
      // the ... button has been pressed.
      // JFileChoosers work differently from our custom property editors......
      try
      {
        int x = getLocationOnScreen().x;
        int y = getLocationOnScreen().y;
        JFileChooser chooser = (JFileChooser)widget;
        chooser.setLocation( x, y + getSize().height );
        if( frame == null )
        {
          //  if there is no owner frame, try to find the owner frame.  If this fails,
          //  it's no big deal, the dialog just won't be modal.
          frame = tryToFindOwner();
        }
        int state = chooser.showOpenDialog( frame );
        if( state == JFileChooser.APPROVE_OPTION )
        {
          java.io.File file = chooser.getSelectedFile();
          if( file != null )
          {
            String fileName = file.getAbsolutePath();
            propertyChange( fileName, true );
          }
        }
      }
      catch( Throwable t )
      {
        Log.error( "PropertyEditorWithDialog.ChangeButtonListener: ", t );
      }
    }
  }

  /**
   *
   */
  class TextFocusListener extends FocusAdapter
  {
    /**
     * Invoked when a component loses the keyboard focus.
     */
    public void focusLost( FocusEvent e )
    {
      if( e.getOppositeComponent() != changeButton )
      {
        propertyChange( text.getText(), true );
      }
    }
  }
}


