// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:39:29 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IFIDOClientClient
//
//  $Id: IFIDOClientClient.java,v 1.8 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.client;

import edu.ucar.rap.msg.*;

public interface IFIDOClientClient
{
  void setFIDOState( int newState );
  void handleMsg( Msg m );
  void resendUpdates();
  int getFIDOState();
}


