// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:37:29 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IFileDataConst
//
//  $Id: IFileDataConst.java,v 1.6 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.file;

import edu.ucar.rap.fido.data.IDataConst;

/**
 *  This interface contains constants for file based data.
 */
public interface IFileDataConst extends IDataConst
{
  /**
   *  Use ConstraintType.DIRECTORY instead.
   *
   * @deprecated
   */
  public final static String FILE_DIRECTORY    = "directory";
  public final static String FILE_TIMESTAMP    = VAR_TIMESTAMP;
  public final static String FILE_TYPE         = "file_type";
  public final static String FILE_LATITUDE     = VAR_LATITUDE;
  public final static String FILE_LONGITUDE    = VAR_LONGITUDE;
  public final static String FILE_ELEVATION    = VAR_ELEVATION;
  public final static String FILE_ALBEDO       = "albedo";
  public final static String FILE_TEMPERATURE  = "temperature";
  public final static String FILE_WVTEMP       = "wvtemp";

}


