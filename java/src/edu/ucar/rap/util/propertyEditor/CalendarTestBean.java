// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:39 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 

package edu.ucar.rap.util.propertyEditor;

import edu.ucar.rap.util.time.CalendarWrapper;
import java.beans.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * JavaBean for testing the CalendarEditPanel.
 * To run this inside the Bean Box, download the BDK,
 * and jar up the util package into CalendarBean.jar.
 * (util is needed because CalendarWrapper uses Logging)
 * Put that jar file in the bean box's jars directory.
 * Use the following as the manifest file contents, for the jar command:
 * Manifest-Version: 1.0
 * Name: edu/ucar/rap/util/propertyEditor/CalendarEditPanel.class
 * Java-Bean: true
 */
public class CalendarTestBean implements PropertyChangeListener
{
  private CalendarWrapper time = new CalendarWrapper(); // Beanified property

  public CalendarTestBean()
  {
  }

  public void setTime( CalendarWrapper cw )
  {
    time = cw;
  }

  public CalendarWrapper getTime()
  {
    return time;
  }

  public void propertyChange( PropertyChangeEvent pce )
  {
    PropertyEditor ed = (PropertyEditor) pce.getSource();
    time = (CalendarWrapper) ed.getValue();
    System.out.println( "Time property changed : " + time );
  }

  public static void main( String[] args )
  {
    try
    {
      // Unrelated to beans - just another test driver main())
      final CalendarTestBean test = new CalendarTestBean();
      CalendarWrapperEditor ed = new CalendarWrapperEditor();
      ed.addPropertyChangeListener( test );
      Component cused = ed.getCustomEditor();
      JPanel edpanel = (JPanel)cused;

      JFrame applicationFrame = new JFrame( "Calendar Bean" );
      applicationFrame.setName( "Calendar Bean" );
      applicationFrame.setContentPane( edpanel );
      applicationFrame.setLocation( 10, 10 );
      applicationFrame.setBounds( 0, 0, 100, 100 );
      applicationFrame.setDefaultCloseOperation( WindowConstants.DISPOSE_ON_CLOSE );

      applicationFrame.addWindowListener(
        new WindowAdapter()
        {
          public void windowClosing( WindowEvent event )
          {
            System.out.println( event );
            event.getWindow().dispose();
            test.exit();
            System.exit( 0 );
          } }
       );
      applicationFrame.pack();
      applicationFrame.setVisible( true );
    }
    catch( Throwable t )
    {
      t.printStackTrace();
    }
  }

  public void exit()
  {
    System.out.println( "Time property = " + time );
  }
}



