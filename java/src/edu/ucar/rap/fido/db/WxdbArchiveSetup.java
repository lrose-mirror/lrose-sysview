// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:50:8 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.db;

public class WxdbArchiveSetup extends WxdbSetup
{
  public WxdbArchiveSetup()
  {
    super();
    setDatabase( WxdbSetupFactory.DEFAULT_ARCHIVE_DATABASE_NAME );
  }

  public WxdbArchiveSetup( String driver )
  {
    super( driver );
    setDatabase( WxdbSetupFactory.DEFAULT_ARCHIVE_DATABASE_NAME );
  }
}




