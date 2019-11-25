// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:36:51 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  IMetaDataConst
//
//  $Id: IMetaDataConst.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

/**
 *  This class contains constants for meta data.
 */
public interface IMetaDataConst extends IDataConst
{
  public final static String META_LATITUDE = VAR_LATITUDE;
  public final static String META_LONGITUDE = VAR_LONGITUDE;
  public final static String META_ELEVATION = VAR_ELEVATION;
  public final static String META_SITE_CODE = "site_code";
  public final static String META_SITE_TYPE = "site_type";
  public final static String META_SITE_DESC = "site_desc";
  public final static String META_DATA_FIELDS = "data_fields";
  public final static String META_SITE_CNTRY = "site_cntry";
  public final static String META_SITE_STATE = "site_state";
  public final static String META_PRODUCTS = "products";
}


