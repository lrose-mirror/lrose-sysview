// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:47:57 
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

public class TextAreaEditPanel extends PropertyEditPanel
{

  private JTextArea textarea;

  public TextAreaEditPanel()
  {
    this( new String( "" ) );
  }

  public TextAreaEditPanel( String text )
  {
    super();
    try
    {
      String textOutput = "";

      int pos2 = text.indexOf("%%");
      String copy_text = null;
      String partial_text = null;
      int pos =0;
      int st =0;

      if(text.length() > 85  && pos2 < 0){

        copy_text = text;
        copy_text = copy_text.concat("   ");
        pos = 85;
        st = 0;
        int rep = 0;
        while(pos < copy_text.length()){
            pos = copy_text.indexOf(" ", pos);
            partial_text = copy_text.substring(st, pos);
            st =  pos+1;
            pos = pos +85;
            if(pos >= copy_text.length() && rep == 0){
              pos = copy_text.length()-1;
              rep = 1 ;
            }
            textOutput = textOutput  +  partial_text + System.getProperty( "line.separator" );

         }
      }
      else if( pos2 >= 0)
      {
        String subText = null;
        String leftText = text;
        while( pos2 >= 0)
        {
          subText = leftText.substring( 0, pos2 );
          leftText = leftText.substring( pos2+2, leftText.length() );
          textOutput = textOutput  +  subText + System.getProperty( "line.separator" );
          pos2 = leftText.indexOf("%%");
        }
        textOutput = textOutput  +  leftText;
      }
      else
      {
         textOutput = text;
      }
      textOutput = textOutput  + System.getProperty( "line.separator" );

      setValue(textOutput);
      JPanel textPanel  = new JPanel( new BorderLayout( 5, 5 ) );
      JScrollPane textScrollPane = new JScrollPane();
      textarea = new JTextArea( textOutput );
//      textarea.setLineWrap(true);
      textarea.setWrapStyleWord(true);
      textarea.setFont(new Font("Dialog",Font.BOLD,12));
//      textarea.setPreferredSize( new Dimension(500,200) );
      textPanel.add( textarea );
      textScrollPane.setViewportView( textPanel );
//      Dimension d = getSize();
//      d.setSize(d.getWidth() + 40.0, d.getHeight() + 20.0);
//      textScrollPane.setPreferredSize( d );
      setLayout( new GridLayout(1, 1) );
      add( textScrollPane );
      textarea.addCaretListener(new TextAreaListener());

    }
    catch( Throwable t )
    {
      Log.error( "TextAreaPanel: " , t );
    }
  }

  class TextAreaListener implements CaretListener
  {
    public void caretUpdate( CaretEvent e )
    {

      String out = textarea.getText().replaceAll(System.getProperty( "line.separator" ), "");
      setValue( out );
    }
  }
}


