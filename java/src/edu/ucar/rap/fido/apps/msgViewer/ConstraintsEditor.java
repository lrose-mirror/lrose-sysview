// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:51:3 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  ConstraintsEditor
//
//  $Id: ConstraintsEditor.java,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.apps.msgViewer;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.data.constraint.*;
import java.awt.*;
import javax.swing.*;

/**
 *  This class allows a user to edit a constraints container.
 */
public class ConstraintsEditor extends JPanel
{
  /** The constraints container. */
  private Constraints constraints;

  /**
   *  Create a new ConstraintsEditor instance with an empty Constraits container.
   */
  public ConstraintsEditor()
  {
    this( new Constraints() );
  }

  /**
   *  Create a new ConstraintsEditor with a given Constraints container.
   */
  public ConstraintsEditor( Constraints constraints )
  {
    this.constraints = constraints;

    setLayout( new GridBagLayout() );

  }
}


