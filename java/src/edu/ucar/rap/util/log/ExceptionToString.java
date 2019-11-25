// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:52:1 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//////////////////////////////////////////////////////////////////////////////
// File: javaUtils.log.ExceptionToString.java
// By David Leberknight
// This code may be freely distributed and reused by anyone, anytime.
// Convert an Throwable to a String the way we like it, with a Stack trace.

package edu.ucar.rap.util.log;

import java.io.*;

public class ExceptionToString
{
  public static String toString( Throwable t )
  {
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    PrintWriter pw = new PrintWriter( baos );
    pw.println( t.toString() );
    t.printStackTrace( pw );
    pw.flush();
    String rc = baos.toString();
    return rc ;
  }
}


