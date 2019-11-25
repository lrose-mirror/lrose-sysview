// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:33:51 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
//
//  Fields
//
//  $Id: Fields.java,v 1.6 2012/09/05 22:56:12 gaydos Exp $
//
package edu.ucar.rap.fido.data;

import java.util.*;

/**
 *  This class is a container for a list of fields
 *  in a data request.
 */
public class Fields implements java.io.Serializable
{
  /**
   *  The list of fields.
   */
  private ArrayList dataFields = new ArrayList();

  /**
   *  Create a new Fields instance.
   */
  public Fields()
  {
  }

  /**
   *  Get the number of fields in this container.
   */
  public int getNumFields()
  {
    return dataFields.size();
  }

  /**
   *  Returns true if the list of fields is empty.
   */
  public boolean isEmpty()
  {
    return ( dataFields.size() == 0 );
  }

  /**
   *  Add a field.
   */
  public void addField( String field )
  {
    dataFields.add( field );
  }

  /**
   * Add a field to a specified position
   */
   public void addField( int index, String field )
   {
     dataFields.add( index, field );
   }

  /**
   * Check to see if the arraylist contains this field
   */
  public boolean contains( String field )
  {
    boolean returnVal = false;

    for( int i = 0; i < dataFields.size(); i++ )
    {
      if ( field == null )
      {
        //Log.debug( "Field is null, not in list" );
      }
      else if ( field.equals( (String)dataFields.get( i ) ) )
      {
        returnVal = true;
      }
    }

    return returnVal;
  }

  /**
   *  Get the fields.
   */
  public Iterator getFields()
  {
    return dataFields.iterator();
  }

  /**
   *  Get the list of fields as an array.
   */
  public String[] getFieldArray()
  {
    String[] returnString = new String[ dataFields.size() ];
    for( int i = 0; i < dataFields.size(); i++ )
    {
      returnString[ i ] = (String)dataFields.get( i );
    }
    return returnString;
  }

}


