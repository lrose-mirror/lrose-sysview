// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:36 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IFileReader
//
//  $Id: IFileReader.java,v 1.6 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.file;

import edu.ucar.rap.msg.Msg;

/**
 *  This interface defines the operations required
 *  by FIDO file readers.
 */
public interface IFileReader
{
  /**
   *  Read a file, putting the contents into the response.
   *
   *  @param request The request message.
   *  @param response The response message.
   */
  public void readFile( Msg request, Msg response );
}


