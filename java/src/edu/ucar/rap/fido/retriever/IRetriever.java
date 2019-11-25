// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:55 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IRetriever
//
//  $Id: IRetriever.java,v 1.8 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.retriever;

import edu.ucar.rap.msg.*;

/**
 *  This interface defines the operations required by a data retriever.
 */
public interface IRetriever extends java.io.Serializable
{
  /**
   *  Gets the information requested, and
   *  returns it in the response.
   *
   * @param request The request message.
   * @param response The response message.
   */
  void retrieve( Msg request, Msg response );
}


