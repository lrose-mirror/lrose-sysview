// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/20 14:50:35 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IdGenerator
//
//  $Id: IdGenerator.java,v 1.2 2012/09/20 22:47:29 gaydos Exp $
//
package edu.ucar.rap.msg;

/**
 *  This class generates unique IDs that can be used in messages.
 */
public class IdGenerator
{
  protected static int id = 1;

  /**
   *  Get a unique ID.
   */
  public static synchronized String getId()
  {
    return ""+id++;
  }
}


