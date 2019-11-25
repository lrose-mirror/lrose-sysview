/**=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 ** Copyright UCAR (c) 2005 - 2006
 ** University Corporation for Atmospheric Research(UCAR)
 ** National Center for Atmospheric Research(NCAR)
 ** Research Applications Laboratory(RAL)
 ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
 *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
 * Created by dumont on Mar 19, 2008 
 */
package edu.ucar.rap.sysview.extensions;

import java.awt.*;
import javax.swing.*;

public class IMapInfoConstListCellRenderer extends JLabel implements ListCellRenderer {

  /** No args constructor which sets the component to be opaque. */
  public IMapInfoConstListCellRenderer() {
    setOpaque( true );
  }

  public Component getListCellRendererComponent( JList list, Object value, int index, boolean isSelected,
                                                 boolean cellHasFocus ) {
    // Get the raw text
    String rawText;
    if( index == -1 ) {
      rawText = list.getSelectedValue().toString();
    } else {
      rawText = value.toString();
    }

    // strip off the leading numbers, if appropriate
    int substringIndex = 0;
    while( Character.getType( rawText.charAt( substringIndex ) ) == Character.DECIMAL_DIGIT_NUMBER ||
           Character.getType( rawText.charAt( substringIndex ) ) == Character.SPACE_SEPARATOR ) {
      substringIndex++;
    }
    setText( rawText.substring( substringIndex ) );

    // Pick the colors
    setForeground( ( isSelected && index != -1 ) ?
                   UIManager.getColor( "ComboBox.selectionForeground" ) :
                   UIManager.getColor( "ComboBox.foreground" ) );
    setBackground( ( isSelected && index != -1 ) ?
                   UIManager.getColor( "ComboBox.selectionBackground" ) :
                   UIManager.getColor( "ComboBox.background" ) );
    return this;
  }
}
