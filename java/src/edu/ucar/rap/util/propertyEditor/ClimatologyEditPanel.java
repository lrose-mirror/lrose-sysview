// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:22 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.propertyEditor;

import java.beans.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.text.*;
import java.lang.reflect.Method;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.border.Border;
import edu.ucar.rap.util.log.*;
import edu.ucar.rap.util.time.ClimatologySpecification;
import edu.ucar.rap.util.time.ClimatologyCalendarWrapper;
import edu.ucar.rap.util.time.CalendarWrapper;
import edu.ucar.rap.util.propertyEditor.*;

public class ClimatologyEditPanel extends PropertyEditPanel
{
  private JRadioButton             allRadio = null;
  private JComboBox                breakDownCombo = null;
  private JRadioButton             brokenDownRadio = null;
  private ClimatologySpecification climo = null;
  private JCheckBox                diurnalCB = null;
  private JLabel                   endDateLabel = null;
  private JRadioButton             entirePeriodRadio = null;
  private UpDownTextPanel          fromYearPanel = null;
  private JComboBox                periodIncrementCombo = null;
  private JRadioButton             someRadio = null;
  private PropertyEditorWithDialog startDateEditor = null;
  private JLabel                   theSentence = null;
  private UpDownTextPanel          toYearPanel = null;
  private int                      upDownArrowSize = 6;

  public ClimatologyEditPanel( String theValue, int rowNumber )
  {
    super();
    try
    {
      climo = new ClimatologySpecification( theValue );
      theSentence = new JLabel( "  " + theValue + "  " );
      endDateLabel = new JLabel( " " );
      Font font = getFont();

      setLayout( new BorderLayout( 4, 4 ) );
      JPanel mainPanel = new JPanel();
      add( mainPanel, BorderLayout.CENTER );
      GridBagLayout gbl = new GridBagLayout();
      mainPanel.setLayout( gbl );
      GridBagConstraints gbc = new GridBagConstraints();

      JPanel topPanel = new JPanel();
      topPanel.setLayout( new GridLayout( 3, 1, 4, 2 ) );
      Border topBorder = BorderFactory.createEtchedBorder();
      topPanel.setBorder( topBorder );
      mainPanel.add( topPanel );
      gbc.gridx = 0;
      int y_position = 0;
      gbc.gridy = y_position++;
      y_position++;
      y_position++;
      gbc.anchor = GridBagConstraints.WEST;
      gbl.setConstraints( topPanel, gbc );

      JPanel row1 = new JPanel();
      row1.setLayout( new FlowLayout( FlowLayout.LEFT, 4, 4 ) );
      topPanel.add( row1 );
      JLabel climoForLabel = new JLabel( "Climatology for" );
      row1.add( climoForLabel );

      UpDownTextPanel periodNumPanel = null;
      Method setPeriodNumber = getClass().getDeclaredMethod( "setPeriodNumber",
          new Class[] { Integer.class } );
      periodNumPanel = new UpDownTextPanel( setPeriodNumber, this, font, 1, 999, 3, upDownArrowSize, true );
      periodNumPanel.setTextAsInt( climo.getPeriodNumber() );
      row1.add( periodNumPanel );

      periodIncrementCombo = new JComboBox( ClimatologySpecification.INCREMENT_LIST );
      periodIncrementCombo.setSelectedItem( climo.getPeriodIncrement() );
      row1.add( periodIncrementCombo );
      row1.add( new JLabel( "period" ) );

      JPanel row2 = new JPanel();
      row2.setLayout( new FlowLayout( FlowLayout.LEFT, 4, 4 ) );
      topPanel.add( row2 );

      row2.add( new JLabel( "Starting at" ) );
      CalendarWrapper startDate = climo.getStartDate();
      startDateEditor = getPropertyEditorWithDialog( startDate, rowNumber );
      row2.add( startDateEditor );
      String endDateText = climo.getEndDate().toString();
      endDateLabel.setText( endDateText );

      JPanel row3 = new JPanel();
      row3.setLayout( new FlowLayout( FlowLayout.LEFT, 4, 4 ) );
      topPanel.add( row3 );
      row3.add( new JLabel( "Ending at" ) );
      row3.add( endDateLabel );

      JPanel breakDownPanel = new JPanel();
      breakDownPanel.setLayout( new GridLayout( 3, 1, 4, 2 ) );
      Border breakDownBorder = BorderFactory.createEtchedBorder();
      breakDownPanel.setBorder( breakDownBorder );
      mainPanel.add( breakDownPanel );
      gbc.gridy = y_position++;
      y_position++;
      y_position++;
      gbl.setConstraints( breakDownPanel, gbc );

      ButtonGroup breakDownGroup = new ButtonGroup();
      entirePeriodRadio = new JRadioButton( "Average over the entire period", ( ! climo.getBrokenDown() ) );
      brokenDownRadio = new JRadioButton( "Broken down by", climo.getBrokenDown() );
      breakDownGroup.add( entirePeriodRadio );
      breakDownGroup.add( brokenDownRadio );

      JPanel row4 = new JPanel();
      row4.setLayout( new FlowLayout( FlowLayout.LEFT, 4, 4 ) );
      breakDownPanel.add( row4 );
      row4.add( entirePeriodRadio );

      JPanel row5 = new JPanel();
      row5.setLayout( new FlowLayout( FlowLayout.LEFT, 4, 4 ) );
      breakDownPanel.add( row5 );
      row5.add( brokenDownRadio );
      breakDownCombo = new JComboBox( ClimatologySpecification.INCREMENT_LIST );
      breakDownCombo.setSelectedItem( climo.getBreakDownIncrement() );
      row5.add( breakDownCombo );

      JPanel row6 = new JPanel();
      row6.setLayout( new FlowLayout( FlowLayout.LEFT, 4, 4 ) );
      breakDownPanel.add( row6 );
      diurnalCB = new JCheckBox( ClimatologySpecification.DIURNAL_OPTION );
      diurnalCB.setSelected( climo.getDiurnal() );
      row6.add( diurnalCB );

      JPanel yearsPanel = new JPanel();
      yearsPanel.setLayout( new GridLayout( 2, 1, 4, 2 ) );
      Border yearsBorder = BorderFactory.createEtchedBorder();
      yearsPanel.setBorder( yearsBorder );
      mainPanel.add( yearsPanel );
      gbc.gridy = y_position++;
      y_position++;
      gbl.setConstraints( yearsPanel, gbc );

      ButtonGroup yearsGroup = new ButtonGroup();
      allRadio = new JRadioButton( "For all years in the database", climo.getAllYears() );
      someRadio = new JRadioButton( "For the years from", ( ! climo.getAllYears() ) );
      yearsGroup.add( allRadio );
      yearsGroup.add( someRadio );

      JPanel row7 = new JPanel();
      row7.setLayout( new FlowLayout( FlowLayout.LEFT, 4, 4 ) );
      yearsPanel.add( row7 );
      row7.add( allRadio );

      JPanel row8 = new JPanel();
      row8.setLayout( new FlowLayout( FlowLayout.LEFT, 4, 4 ) );
      yearsPanel.add( row8 );
      row8.add( someRadio );
      int currentYear = CalendarWrapper.now().getYear();
      Method setFromYear = getClass().getDeclaredMethod( "setFromYear",
          new Class[] { Integer.class } );
      fromYearPanel = new UpDownTextPanel( setFromYear, this, font, 1970, currentYear + 1, 5, upDownArrowSize, true );
      fromYearPanel.setTextAsInt( climo.getFromYear() );
      row8.add( fromYearPanel );
      row8.add( new JLabel( " to " ) );
      Method setToYear = getClass().getDeclaredMethod( "setToYear",
          new Class[] { Integer.class } );
      toYearPanel = new UpDownTextPanel( setToYear, this, font, 1970, currentYear + 1, 5, upDownArrowSize, true );
      toYearPanel.setTextAsInt( climo.getToYear() );
      row8.add( toYearPanel );

      JPanel row9 = new JPanel();
      row9.setLayout( new FlowLayout( FlowLayout.LEFT, 4, 4 ) );
      mainPanel.add( row9 );
      gbc.gridy = y_position++;
      gbl.setConstraints( row9, gbc );
      JSeparator horizontalBar = new JSeparator( JSeparator.HORIZONTAL );
      row9.add( horizontalBar );

      // The sentence
      JPanel southPanel = new JPanel();
      Border southBorder = BorderFactory.createEtchedBorder();
      southPanel.setBorder( southBorder );
      southPanel.setLayout( new FlowLayout( FlowLayout.LEFT, 4, 4 ) );
      southPanel.add( theSentence );
      gbc.gridy = y_position++;
      gbl.setConstraints( southPanel, gbc );
      mainPanel.add( southPanel );

      // event listeners
      allRadio.addItemListener( new OurItemListener() );
      someRadio.addItemListener( new OurItemListener() );
      entirePeriodRadio.addItemListener( new OurItemListener() );
      brokenDownRadio.addItemListener( new OurItemListener() );
      startDateEditor.addListener( new StartDateListener() );
      periodIncrementCombo.addItemListener( new OurItemListener() );
      breakDownCombo.addItemListener( new OurItemListener() );
      diurnalCB.addItemListener( new OurItemListener() );

      recalculateValue();
      // Force a re-layout after all pending events have cleared the AWT queue.
      revalidateLayout();
      try
      {
        Runnable runner = new Runnable() {
          public void run()
          {
            try
            {
              revalidateLayout();
            }
            catch( Throwable t ) {}
          }
        };
        Thread.sleep( 100 );
        SwingUtilities.invokeLater( runner );
      }
      catch( Throwable t )
      {
        Log.error( "ClimatologyEditPanel.OurItemListener", t );
      }
    }
    catch( Throwable t )
    {
      Log.error( "ClimatologyEditPanel ", t );
    }
  }

  public boolean getAllYears()
  {
    return allRadio.isSelected();
  }

  public String getBreakDownIncrement()
  {
    return breakDownCombo.getSelectedItem().toString();
  }

  public boolean getBrokenDown()
  {
    return brokenDownRadio.isSelected();
  }

  public boolean getDiurnalOption()
  {
    return ( diurnalCB.isEnabled() && diurnalCB.isSelected() );
  }

  public String getPeriodIncrement()
  {
    return periodIncrementCombo.getSelectedItem().toString();
  }

  private PropertyEditorWithDialog getPropertyEditorWithDialog( CalendarWrapper theDate, int rowNumber )
  {
    boolean showTime = ( climo.getBreakDownIncrement().equals( climo.HOUR ) );
    ClimatologyCalendarWrapper climoDate = new ClimatologyCalendarWrapper( theDate );
    ClimatologyCalendarEditPanel widget = new ClimatologyCalendarEditPanel( climoDate, showTime, "" );
    Object cancelValue = theDate;
    PropertyEditorWithDialog editor = new PropertyEditorWithDialog(
                                      theDate, widget, "Climatology Start Date", cancelValue, true, rowNumber );
    return editor;
  }

  public CalendarWrapper getStartDate()
  {
    Object o = startDateEditor.getValue();
    if( o instanceof String )
    {
      return ClimatologyCalendarWrapper.makeClimatologyCalendarWrapper( (String)o );
    }
    return (CalendarWrapper)o;
  }

  protected void recalculateValue()
  {
    // Something has changes.
    // Recalculate "the sentence" and possibly the break-down list and/or end-date
    // The ints edited by the UpDownTextPanel have already updated the climo object
    climo.setAllYears( getAllYears() );
    climo.setBrokenDown( getBrokenDown() );
    climo.setStartDate( getStartDate() );
    climo.setBreakDownIncrement( getBreakDownIncrement() );
    climo.setPeriodIncrement( getPeriodIncrement() );
    climo.setDiurnal( getDiurnalOption() );
    super.setValue( climo );
    updateWidgets();
  }

  /**
   * Used by UpDownTextPanel ala reflection
   */
  protected void setFromYear( Integer year )
  {
    int oldYear = climo.getFromYear();
    climo.setFromYear( year.intValue() );
//    if( climo.getFromYear() >= climo.getToYear() )
//    {
//      if( oldYear >= climo.getToYear() )
    if( climo.getFromYear() > climo.getToYear() )
    {
      if( oldYear > climo.getToYear() )
      {
        oldYear = climo.getToYear() - 1;
      }
      climo.setFromYear( oldYear );
      fromYearPanel.setTextAsInt( oldYear );
    }
    recalculateValue();
  }

  /**
   * Used by UpDownTextPanel ala reflection
   */
  protected void setPeriodNumber( Integer periodNum )
  {
    climo.setPeriodNumber( periodNum.intValue() );
    recalculateValue();
  }

  /**
   * Used by UpDownTextPanel ala reflection
   */
  protected void setToYear( Integer year )
  {
    int oldYear = climo.getToYear();
    climo.setToYear( year.intValue() );
//    if( climo.getFromYear() >= climo.getToYear() )
//    {
//      if( oldYear <= climo.getFromYear() )
    if( climo.getFromYear() > climo.getToYear() )
    {
      if( oldYear < climo.getFromYear() )
      {
        oldYear = climo.getFromYear() + 1;
      }
      climo.setToYear( oldYear );
      toYearPanel.setTextAsInt( oldYear );
    }
    recalculateValue();
  }

  private void updateWidgets()
  {
    // Break down
    String selectedBreakDown = getBreakDownIncrement();
    String[] breakDownList = climo.getBreakDownList();
    ItemListener[] listeners = breakDownCombo.getItemListeners();
    for( int i = 0; i < listeners.length; i++ )
    {
      breakDownCombo.removeItemListener( listeners[ i ] );
    }
    ((DefaultComboBoxModel)breakDownCombo.getModel()).removeAllElements();
    boolean currentlySelectedIncrementStillExists = false;
    for( int i = 0; i < breakDownList.length; i++ )
    {
      ((DefaultComboBoxModel)breakDownCombo.getModel()).addElement( breakDownList[ i ] );
      if( selectedBreakDown.equals( breakDownList[ i ] ))
      {
        currentlySelectedIncrementStillExists = true;
      }
    }
    if( ! currentlySelectedIncrementStillExists )
    {
      climo.setBreakDownIncrement();
    }
    ((DefaultComboBoxModel)breakDownCombo.getModel()).setSelectedItem( climo.getBreakDownIncrement() );
    breakDownCombo.addItemListener( new OurItemListener() );
    breakDownCombo.setEnabled( climo.getBrokenDown() );

    // diurnal chckebox
    diurnalCB.setEnabled( climo.diurnalIsViableOption() );
    if( diurnalCB.isSelected() && diurnalCB.isEnabled() )
    {
      climo.setDiurnal( true );
    }

    // maybe disable years
    fromYearPanel.setEnabled( ! climo.getAllYears() );
    toYearPanel.setEnabled( ! climo.getAllYears() );

    // The sentence
    theSentence.setText( "" + climo );

    // Start date
    startDateEditor.setValue( climo.getStartDate());
    startDateEditor.propertyChangeNoNotify( climo.getStartDate());
    ClimatologyCalendarEditPanel widget = (ClimatologyCalendarEditPanel)startDateEditor.getWidget();
    boolean showTime = ( climo.getBreakDownIncrement().equals( climo.HOUR ) );
    widget.setShowTime( showTime );
    endDateLabel.setText( climo.getEndDate().toString() );

    try
    {
      Runnable runner = new Runnable() {
        public void run()
        {
          revalidateLayout();
        }
      };
      SwingUtilities.invokeLater( runner );
    }
    catch( Throwable t )
    {
      Log.error( "ClimatologyEditPanel.OurItemListener", t );
    }
  }

  //////////////////////////////////////////////////////////////////////////////
  private class OurItemListener implements ItemListener
  {
    public void itemStateChanged( ItemEvent ie )
    {
      try
      {
        Runnable runner = new Runnable() {
          public void run()
          {
            recalculateValue();
          }
        };
        SwingUtilities.invokeLater( runner );
      }
      catch( Throwable t )
      {
        Log.error( "ClimatologyEditPanel.OurItemListener", t );
      }
    }
  }

  /////////////////////////////////////////////////////////////////////////////////
  private class StartDateListener implements IPropertyEditorListener
  {
    public void propertyChange( Object newValue )
    {
      recalculateValue();
    }

    public void propertyChange( Object newValue, boolean comittingChange, int rowNumber )
    {
      if( comittingChange )
      {
        recalculateValue();
      }
    }
  }
}



