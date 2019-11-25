// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:54:5 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  DBUpperAirRetriever
//
//  $Id: DBUpperAirRetriever.java,v 1.5 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.retriever;

import edu.ucar.rap.fido.db.*;
import java.util.*;

/**
 *  This class is the base class for retrievers that get upper air data.
 */
public abstract class DBUpperAirRetriever extends DBSiteRetriever
{
  /** List of data tables. */
  String [] dbDataTables;

  /**
   *  Create a new UpperAirDBRetriever instance.
   */
  public DBUpperAirRetriever( String dbDataType, String dbDataTable, String fidoDataType )
  {
    super( dbDataType, dbDataTable, fidoDataType );
  }

  /**
   *  Set the list of data tables.
   */
  public void setDBDataTables( String [] dbDataTables )
  {
    this.dbDataTables = dbDataTables;
  }

  /**
   *  Get the list of data tables.
   */
  public String [] getDBDataTables()
  {
    return dbDataTables;
  }

  /**
   *  Get a list of data fields.
   */
  protected String [] getDataFields()
  {
    String [] dbFields = null;
    DBTableFields dbTableFields = DBTableFields.getInstance();
    HashMap fieldHash = new HashMap();
    String [] dataTables = getDBDataTables();
    for( int i = 0; i < dataTables.length; i++ )
    {
       String [] fields = dbTableFields.getFields( dataTables[ i ] );
       for( int j = 0; j < fields.length; j++ )
       {
         fieldHash.put( fields[ j ], fields[ j ] );
       }
    }
    int numFields = fieldHash.size();
    dbFields = new String[ numFields ];
    if( numFields > 0 )
    {
      Iterator iter = fieldHash.keySet().iterator();
      int i = 0;
      while( iter.hasNext() )
      {
        dbFields[ i ] = (String)iter.next();
        i++;
      }
    }
    return dbFields;
  }

}


