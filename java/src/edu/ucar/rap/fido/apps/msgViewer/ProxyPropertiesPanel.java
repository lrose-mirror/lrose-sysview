// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:55 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ProxyPropertiesPanel
//
//  $Id: ProxyPropertiesPanel.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import edu.ucar.rap.fido.client.*;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class ProxyPropertiesPanel extends JPanel
{
  JTabbedPane jtp;

  int pingStrategy = FIDOProxy.PING_STRATEGY_NEVER;

  public ProxyPropertiesPanel()
  {
    //setLayout( new GridBagLayout() );
    setSize( 400, 300 );

    //  Set up ping strategy panel.
    JPanel pingPanel = new JPanel();
    JRadioButton neverRadio = new JRadioButton();
    neverRadio.setText( "Never" );
    neverRadio.setSelected( true );
    JRadioButton messageRadio = new JRadioButton();
    messageRadio.setText( "Message" );
    JRadioButton alwaysRadio = new JRadioButton();
    alwaysRadio.setText( "Always" );
    ButtonGroup pingGroup = new ButtonGroup();
    JPanel groupPanel = new JPanel();
    groupPanel.setLayout( new GridBagLayout() );
    groupPanel.setBorder( new BevelBorder( BevelBorder.LOWERED ) );
    pingGroup.add( neverRadio );
    pingGroup.add( messageRadio );
    pingGroup.add( alwaysRadio );
    pingPanel.setLayout( new GridBagLayout() );
    pingPanel.setBorder( new EtchedBorder( EtchedBorder.LOWERED ) );
    GridBagConstraints c = new GridBagConstraints();
    c.anchor = GridBagConstraints.WEST;
    c.gridx = 0; c.gridy = 0;
    c.fill = GridBagConstraints.NONE;
    groupPanel.add( neverRadio, c );
    c.gridy = 1;
    groupPanel.add( messageRadio, c );
    c.gridy = 2;
    groupPanel.add( alwaysRadio, c );

    pingPanel.add( groupPanel );

    c.anchor = GridBagConstraints.NORTHWEST;
    c.fill = GridBagConstraints.BOTH;
    c.gridx = 0; c.gridy = 0;
    c.gridwidth = 0; c.gridheight = 0;
    c.weightx = 1.0; c.weighty = 1.0;
    jtp = new JTabbedPane();
    jtp.addTab( "nothing", new JLabel( "Reserved" ) );
    jtp.addTab( "Ping Strategy", pingPanel );
    add( jtp, c );
  }

  public int getPingStrategy()
  {
    return pingStrategy;
  }

  public void setPingStrategy( int strategy )
  {
  }
}


