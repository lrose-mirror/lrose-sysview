// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:56 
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

/**
 * This is a very specialized class for use with edu.ucar.rap.cqt.javaQueries.ClimoStatsQuery
 * And the edu.ucar.rap.cqt.FieldParameter classes!
 */
public class FieldEditPanel extends PropertyEditPanel
{
  private JCheckBox[] options;
  private ListEditValue internalValue;

  public FieldEditPanel()
  {
    this( new String[] { "" }, new String[] { "" }, "", "" );
  }

  public FieldEditPanel( Object[] choices, Object[] fieldGridType, String defaultValue, String title )
  {
    super();
    try
    {
      setValue( defaultValue );

      internalValue = new ListEditValue( choices, defaultValue );
      options = new JCheckBox[ choices.length ];
      setLayout( new GridLayout( choices.length + 2, 1, 0, 5 ));

      /* do a pass over the choices and add only the 2D fields */
      add( new JLabel( "2D Fields" ) );
      for( int i = 0; i < choices.length; i++ )
      {
        if( fieldGridType[i].toString().equals("2D") )
        {
          options[i] = new JCheckBox( choices[i].toString(), internalValue.getBooleanValues()[i] );
          add( options[i] );
          options[i].addActionListener( new ChoiceListener(i) );
        }
      }

      /* do a pass over the choices and add only the 3D fields */
      add( new JLabel( "3D Fields" ) );
      for( int i = 0; i < choices.length; i++ )
      {
        if( fieldGridType[i].toString().equals("3D") )
        {
          options[i] = new JCheckBox( choices[i].toString(), internalValue.getBooleanValues()[i] );
          add( options[i] );
          options[i].addActionListener( new ChoiceListener(i) );
        }
      }
    }
    catch( Throwable t )
    {
      Log.error( "FieldEditPanel: " , t );
    }
  }

  class ChoiceListener implements ActionListener
  {
    private int index;

    public ChoiceListener( int index )
    {
      this.index = index;
    }

    public void actionPerformed( ActionEvent e )
    {
      internalValue.getBooleanValues()[ index ] = options[ index ].isSelected();
      setValue( internalValue.toString() );
    }
  }
}


