// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:53:36 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IMetaRetriever
//
//  $Id: IMetaRetriever.java,v 1.6 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.retriever;

import edu.ucar.rap.msg.*;

/**
 *  A meta retriever can get meta data for a particular
 *  data type.  It can also find out what the date range
 *  of available data is.
 */
public interface IMetaRetriever
{
  /**
   *  Get the meta data for the request and put it in the response.
   */
  void retrieveMeta( Msg request, Msg response );

  /**
   *  Get the range of available data for the request and put it in
   *  the response.
   */
  void queryAvailable( Msg reqeust, Msg response );
}


