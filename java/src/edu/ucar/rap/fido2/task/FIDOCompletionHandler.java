// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/6 11:34:40 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido2.task;

import edu.ucar.rap.msg.*;

public class FIDOCompletionHandler implements TaskCompletionHandler
{
  edu.ucar.rap.fido.client.IFIDOMsgHandler fidoHandler = null;

  /**
   *
   */
  public FIDOCompletionHandler( edu.ucar.rap.fido.client.IFIDOMsgHandler fidoHandler )
  {
    this.fidoHandler = fidoHandler;
  }

  /**
   *  Handle the completed task, by calling the FIDO handler for the msg.
   *
   *  @param task The task that has completed.
   */
  public void taskCompleted( Task task )
  {
    task.logDebug( "FIDOCompletionHandler", "Returning message." );
    Msg m = (Msg)task.getOutput();
    fidoHandler.handleMsg( m );
  }
}


