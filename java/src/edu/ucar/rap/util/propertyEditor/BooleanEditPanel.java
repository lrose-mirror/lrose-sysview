// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:48:6 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.propertyEditor;

import java.beans.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.text.*;
import javax.swing.*;
import javax.swing.event.*;

public class BooleanEditPanel extends PropertyEditPanel
{
  private String selectedValue = " false ";
  private JCheckBox t;
  private JCheckBox f;

  public BooleanEditPanel()
  {
    this( new Boolean( true ) );
  }

  public BooleanEditPanel( Boolean bool )
  {
    try
    {
      String defaultValue = bool.toString();

      ButtonGroup bg = new ButtonGroup();
      t = new JCheckBox( " true " );
      f = new JCheckBox( " false " );
      bg.add( t );
      bg.add( f );
      selectedValue = defaultValue.toLowerCase().trim();

      if( defaultValue.toLowerCase().trim().equals( "true" ) )
      {
        t.setSelected( true );
        f.setSelected( false );
      }
      else
      {
        f.setSelected( true );
        t.setSelected( false );
      }
      setLayout( new GridLayout(3, 1) );
      add( t );
      add( f );
      t.addActionListener( new CheckListener() );
      f.addActionListener( new CheckListener() );
    }
    catch( Throwable t )
    {
      System.out.println( "BooleanPanel: " + t );
    }
  }

  class CheckListener implements ActionListener
  {
    public void actionPerformed( ActionEvent e )
    {
      setValue( "" + t.isSelected() );
    }
  }
}


