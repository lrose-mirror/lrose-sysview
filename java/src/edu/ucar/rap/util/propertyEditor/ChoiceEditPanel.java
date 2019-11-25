// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:27 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.propertyEditor;

import java.beans.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.text.*;
import javax.swing.*;
import javax.swing.event.*;
import edu.ucar.rap.util.log.*;

public class ChoiceEditPanel extends PropertyEditPanel
{
  private JCheckBox[] options;

  public ChoiceEditPanel()
  {
    this( new String[] { "" }, new String[] { "" }, "", "" );
  }

  public ChoiceEditPanel( Object[] choices, String defaultValue, String title )
  {
    super();
    try
    {
      ButtonGroup group = new ButtonGroup();
      setValue( defaultValue );
      options = new JCheckBox[ choices.length ];
      setLayout( new GridLayout( choices.length + 1, 1, 0, 5 ));
      add( new JLabel( title ) );
      for( int i = 0; i < choices.length; i++ )
      {
        boolean selected = ( defaultValue.equals( choices[i].toString() ) );
        options[i] = new JCheckBox( choices[i].toString(), selected );
        group.add( options[i] );
        add( options[i] );
        options[i].addActionListener( new ChoiceListener( choices[i].toString() ));
      }
    }
    catch( Throwable t )
    {
      Log.error( "ChoiceEditPanel: " , t );
    }
  }

  public ChoiceEditPanel( String[] choices, String[] plainEnglishNames, String defaultValue, String title )
  {
    super();
    try
    {
      ButtonGroup group = new ButtonGroup();
      setValue( defaultValue );
      options = new JCheckBox[ choices.length ];
      setLayout( new GridLayout( choices.length + 1, 1, 0, 5 ));
      add( new JLabel( title ) );
      for( int i = 0; i < choices.length; i++ )
      {
        //ChoiceParameterOption option = (ChoiceParameterOption) choices[i];
        //String plainEnglish = option.plainEnglish();
        boolean selected = ( defaultValue.equals( choices[i] ) );
        options[i] = new JCheckBox( plainEnglishNames[i], selected );
//        options[i] = new JCheckBox( choices[i].toString(), selected );
        group.add( options[i] );
        add( options[i] );
        options[i].addActionListener( new ChoiceListener( choices[i] ));
      }
    }
    catch( Throwable t )
    {
      Log.error( "ChoiceEditPanel: " , t );
    }
  }

  class ChoiceListener implements ActionListener
  {
    private String value = "";
    public ChoiceListener( String value )
    {
      this.value = value;
    }

    public void actionPerformed( ActionEvent e )
    {
      setValue( "" + value );
    }
  }
}


