// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:23 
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

public class ListEditPanel extends PropertyEditPanel
{
  private JCheckBox[] options;
  private ListEditValue internalValue;
  private JButton selectAllButton;
  private JButton unSelectAllButton;

  public ListEditPanel()
  {
    this( new String[] { "" }, new String[] { "" }, "", "" );
  }

  public ListEditPanel( Object[] choices, String defaultValue, String title )
  {
    super();
    try
    {
      setValue( defaultValue );

      internalValue = new ListEditValue( choices, defaultValue );
      options = new JCheckBox[ choices.length ];

      setLayout( new GridLayout( choices.length + 3, 1, 0, 5 ));
      //setLayout( new GridLayout( choices.length + 1, 1, 0, 5 ));
      add( new JLabel( title ) );

      selectAllButton = new JButton( "Select All" );
      add( selectAllButton );
      selectAllButton.addActionListener( new SelectAllListener() );

      unSelectAllButton = new JButton( "Un-Select All" );
      add( unSelectAllButton );
      unSelectAllButton.addActionListener( new UnselectAllListener() );

      for( int i = 0; i < choices.length; i++ )
      {
        options[i] = new JCheckBox( choices[i].toString(), internalValue.getBooleanValues()[i] );
        add( options[i] );
        options[i].addActionListener( new ChoiceListener(i) );
      }
    }
    catch( Throwable t )
    {
      Log.error( "ListEditPanel: " , t );
    }
  }

  public ListEditPanel( String[] choices, String[] plainEnglishNames, Object defaultValue, String title )
  {
    super();
    try
    {
      setValue( defaultValue );

      internalValue = new ListEditValue( choices, defaultValue );
      options = new JCheckBox[ choices.length ];

      setLayout( new GridLayout( choices.length + 3, 1, 0, 5 ));
      //setLayout( new GridLayout( choices.length + 1, 1, 0, 5 ));
      add( new JLabel( title ) );

      selectAllButton = new JButton( "Select All" );
      add( selectAllButton );
      selectAllButton.addActionListener( new SelectAllListener() );

      unSelectAllButton = new JButton( "Un-Select All" );
      add( unSelectAllButton );
      unSelectAllButton.addActionListener( new UnselectAllListener() );

      for( int i = 0; i < choices.length; i++ )
      {
        options[i] = new JCheckBox( plainEnglishNames[i], internalValue.getBooleanValues()[i] );
        add( options[i] );
        options[i].addActionListener( new ChoiceListener(i) );
      }
    }
    catch( Throwable t )
    {
      Log.error( "ListEditPanel: " , t );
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

  class SelectAllListener implements ActionListener
  {
    public void actionPerformed( ActionEvent e )
    {
      for( int i = 0; i < options.length; i++ )
      {
	options[ i ].setSelected( true );
	internalValue.getBooleanValues()[ i ] = true;
      }
      setValue( internalValue.toString() );
    }
  }

  class UnselectAllListener implements ActionListener
  {
    public void actionPerformed( ActionEvent e )
    {
      for( int i = 0; i < options.length; i++ )
      {
	options[ i ].setSelected( false );
	internalValue.getBooleanValues()[ i ] = false;
      }
      setValue( internalValue.toString() );
    }
  }
}


