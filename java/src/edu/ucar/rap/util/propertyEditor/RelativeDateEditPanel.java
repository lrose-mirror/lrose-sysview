// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:53 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.propertyEditor;
import java.beans.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.text.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.*;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.util.time.RelativeDate;

public class RelativeDateEditPanel extends PropertyEditPanel
{
  private static final String USE_EXACT = "Use query execution time exactly.";
  private JTextField   delta = null;
  private JComboBox    units = null;
  private JComboBox    relative = null;
  private JRadioButton useExactRB = null;
  private JRadioButton useRelativeRB = null;
  private JLabel       queryTimeLabel = null;
  private JLabel       readLikeSentenceLabel = null;
  private ButtonGroup  group = null;

  public RelativeDateEditPanel()
  {
    this( RelativeDate.DEFAULT_VALUE );
  }

  public RelativeDateEditPanel( String initialValue )
  {
    super();

    setLayout( new BorderLayout() );
    JPanel mainPanel = new JPanel( new BorderLayout());
    JPanel exactPanel = new JPanel( new FlowLayout( FlowLayout.LEFT ) );
    RelativeDate relDate = new RelativeDate( initialValue );
    boolean useQueryTimeExactly = relDate.getUseQueryTimeExactly();
    useExactRB = new JRadioButton( USE_EXACT, useQueryTimeExactly );
    exactPanel.add( useExactRB );

    JPanel relTopPanel = new JPanel( new FlowLayout( FlowLayout.LEFT ) );
    useRelativeRB = new JRadioButton("Use relative date.");
    relTopPanel.add( useRelativeRB );

    useExactRB.setSelected( useQueryTimeExactly );
    useRelativeRB.setSelected( ! useQueryTimeExactly );

    // Build the Relative section of the dialog
    JPanel relBottomPanel = new JPanel( new FlowLayout( FlowLayout.LEFT ) );
    delta = new JTextField( RelativeDate.INIT_DELTA, 5 );
    delta.setHorizontalAlignment( JTextField.RIGHT );
    units = new JComboBox( RelativeDate.UNITS );
    units.setSelectedItem( RelativeDate.UNITS[1] );
    relative = new JComboBox();
    relative.addItem( RelativeDate.BEFORE );
    relative.addItem( RelativeDate.AFTER );

    JPanel relPanel = new JPanel( new BorderLayout());
    relPanel.add(relTopPanel,BorderLayout.NORTH);
    relPanel.add(relBottomPanel,BorderLayout.SOUTH);

    group = new ButtonGroup();
    group.add(useExactRB);
    group.add(useRelativeRB);

    relBottomPanel.setLayout( new FlowLayout( FlowLayout.LEFT ) );
    relBottomPanel.add( new JLabel("    ") );
    relBottomPanel.add( delta );
    relBottomPanel.add( units );
    relBottomPanel.add( relative );
    queryTimeLabel = new JLabel( " " + RelativeDate.QUERY_EXEC_TIME + " " );
    relBottomPanel.add( queryTimeLabel );

    mainPanel.add( relPanel, BorderLayout.NORTH );
    mainPanel.add( exactPanel, BorderLayout.SOUTH );

    Border mainBorder = BorderFactory.createEtchedBorder();
    mainPanel.setBorder( mainBorder );

    readLikeSentenceLabel = new JLabel(initialValue);

    add( mainPanel, BorderLayout.CENTER );
    add( readLikeSentenceLabel, BorderLayout.SOUTH );

    setValue( initialValue );
    revalidateLayout();

    useExactRB.addItemListener( new OurItemListener() );
    useRelativeRB.addItemListener( new OurItemListener() );
    delta.addActionListener( new GUIListener() );
    delta.addFocusListener( new GUIListener() );
    units.addActionListener( new GUIListener() );
    relative.addActionListener( new GUIListener() );

    maybeDisableWidgets( useQueryTimeExactly );
  }

  public void setValue( Object value )
  {
    RelativeDate newValue = null;
    if( value instanceof RelativeDate )
    {
      newValue = (RelativeDate) value;
    }
    else
    {
      // Must be a string
      if( value.equals( "" ) )
      {
        value = RelativeDate.DEFAULT_VALUE;
      }
      newValue = new RelativeDate( (String) value );
    }

    super.setValue( newValue );
    reInitGUI();
  }

  private void reInitGUI()
  {
    boolean useExact = false;
   if( ( (RelativeDate) getValue() ).getUseQueryTimeExactly() )
   {
      useExact = true;
      if( ! useExactRB.isSelected() )
      {
        useExactRB.setSelected( true );
      }
    }
    else
    {
      if( useExactRB.isSelected() )
      {
        useExactRB.setSelected( false );
      }
    }

    delta.setText( ((RelativeDate) getValue()).getDelta() );
    units.setSelectedItem( ((RelativeDate) getValue()).getUnits() );
    relative.setSelectedItem( ((RelativeDate) getValue()).getRelative() );
    maybeDisableWidgets( useExact );
  }

  private void maybeDisableWidgets( boolean useExact )
  {
    if( useExact )
    {
      delta.setEnabled( false );
      units.setEnabled( false );
      relative.setEnabled( false );
      queryTimeLabel.setEnabled( false );
    }
    else
    {
      delta.setEnabled( true );
      units.setEnabled( true );
      relative.setEnabled( true );
      queryTimeLabel.setEnabled( true );
    }
    setReadLikeSentenceLabel();
  }

  private void setReadLikeSentenceLabel()
  {
    readLikeSentenceLabel.setText( getValue().toString() );
  }

  /**
   * Calls setValue with a new string obtained from the appropriate GUI item
   */
  private void rebuildPartOfValue( JComponent part )
  {
    RelativeDate ourValue = (RelativeDate) getValue();
    if( part == delta )
      ourValue.setDelta( delta.getText() );
    else if( part == units )
      ourValue.setUnits( (String) units.getSelectedItem() );
    else if( part == relative )
      ourValue.setRelative( (String) relative.getSelectedItem() );

    setValue( getValue() );
    reInitGUI();
  }

/////////////////////////////////////////////////////////////////////////
// Inner class
  private class GUIListener implements ActionListener, FocusListener
  {
    public void focusLost( FocusEvent e )
    {
      if( e.getSource() == null || !( e.getSource() instanceof JComponent ) )
        return;

      rebuildPartOfValue( (JComponent) e.getSource() );
    }

    public void focusGained( FocusEvent e )
    {
    }

    public void actionPerformed( ActionEvent e )
    {
      if( e.getSource() == null || !( e.getSource() instanceof JComponent ) )
        return;

      rebuildPartOfValue( (JComponent) e.getSource() );
    }
  }

  /////////////////////////////////////////////////////////////////////////////////
  private class OurItemListener implements ItemListener
  {
    public void itemStateChanged( ItemEvent ie )
    {
      boolean useQueryTimeExactly = useExactRB.isSelected();
      RelativeDate relativeDate = (RelativeDate) getValue();

      if( useQueryTimeExactly )
      {
        relativeDate.setUseQueryTimeExactly( true );
      }
      else
      {
        relativeDate.setUseQueryTimeExactly( false );
      }
      maybeDisableWidgets( useQueryTimeExactly );
    }
  }

}



