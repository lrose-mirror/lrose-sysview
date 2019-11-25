// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:1:38 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.transfer;

import java.util.EventObject;

/**
 * Event propagated when a Deleteable is deleted
 *
 * @author margolis@ucar.edu
 */
public class DeleteableEvent extends EventObject
{
  public DeleteableEvent( Deleteable source )
  {
    super( source );
  }

  public Deleteable getDeleteable()
  {
    return (Deleteable) getSource();
  }
}


