// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/5 16:52:45 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.fido.decorator;

import edu.ucar.rap.fido.data.*;
import edu.ucar.rap.fido.db.*;

import edu.ucar.rap.msg.*;
import java.io.*;
import java.lang.reflect.*;
import java.util.*;


public class DerivedFieldsDecorator  extends DataSetDecorator
{

  private Fields fields;

  private static class DerivedField
  {
    //String fieldName;
    String className;
    String methodName;
    String [] parameters;

    public DerivedField( String className, String methodName, String [] parameters )
    {
      //this.fieldName = fieldName;
      this.className = className;
      this.methodName = methodName;
      this.parameters = parameters;
    }
  }

  private static Map derivedFieldsMap = new HashMap();
  static
  {
    derivedFieldsMap.put( IDBDataConst.DB_UWND, new DerivedField( "edu.ucar.rap.util.unit.DerivedFields", "calcUWind",
          new String [] { IDBDataConst.DB_DRCT, IDBDataConst.DB_SPED } ) );
    derivedFieldsMap.put( IDBDataConst.DB_VWND, new DerivedField( "edu.ucar.rap.util.unit.DerivedFields", "calcVWind",
          new String [] { IDBDataConst.DB_DRCT, IDBDataConst.DB_SPED } ) );
    derivedFieldsMap.put( IDBDataConst.DB_WINDCHILL, new DerivedField( "edu.ucar.rap.util.unit.DerivedFields", "calcWindChill",
                      new String [] { IDBDataConst.DB_TMPC, IDBDataConst.DB_SPED } ) );

  }

  public DerivedFieldsDecorator( IDataSet ids, HashMap params )
  {
    super( ids, params );
    fields = (Fields)params.get(PARAM_DERIVED_FIELDS);

  }

  public void decorate( Msg response )
  {
    if (fields == null) return;

    Iterator it = fields.getFields();

    while (it.hasNext())
    {
      String fieldName = (String)it.next();
      deriveField( fieldName, response );
    }
  }

  private void deriveField( String field, Msg response )
  {
    //  Check to see if the field already exists in the data set, if it
    //  does then we don't need to derive it.
    Variable variable = getDataSet().findVariable( field );
    if( variable != null )
    {
      //  Variable exists in data set...
    }
    else
    {
      //  Variable does not exist in the data set, see if there is a
      //  DerivedField entry which describes how to derive the field.
      DerivedField derivedField = (DerivedField)derivedFieldsMap.get( field );
      if( derivedField == null )
      {
  response.warning( "Do not know how to derive field "+ field + ". No entry in derived field map", null );
  //  Cannot derive field...
      }
      else
      {
  //  First get the variable data for the parameters to the derived
  //  fields method.
  Dimension [] dims = null;
  Object [] variableData = new Object[ derivedField.parameters.length ];
  for( int i = 0; i < variableData.length; i++ )
  {
    variable = getDataSet().findVariable( derivedField.parameters[ i ] );
    if( variable == null )
    {
      //  A required parameter is not found, cannot derive the field...
    }
    else
    {
      variableData[ i ] = variable.getData();
      if( dims == null )
      {
        dims = variable.getDimensions();
      }
    }
  }


  try
  {
    //  Invoke the derived field method using reflection, passing in
    //  the parameters that were set up in the previous section.
    Class [] paramTypes = new Class[ variableData.length ];
    for( int i = 0; i < variableData.length; i++ )
    {
      paramTypes[ i ] = variableData[ i ].getClass();
    }
    Class derivedFieldClass = Class.forName( derivedField.className );
    Method derivedFieldMethod = derivedFieldClass.getMethod( derivedField.methodName, paramTypes );
    Object derivedData = derivedFieldMethod.invoke( DerivedField.class, variableData );

    Variable derivedVariable = new Variable( field, dims, (Serializable)derivedData );
    getDataSet().addVariable( derivedVariable );
  }
  catch( ClassNotFoundException cnfe )
  {
    response.error("Reflection error. Can not load class for derived fields.",cnfe);
  }
  catch( NoSuchMethodException nsme )
  {
    response.error("Reflection error. Can not find method for derived fields.",nsme);
  }
  catch( InvocationTargetException ite )
  {
    response.error("Reflection error. Can not invoke method for derived fields.",ite);
  }
  catch( IllegalAccessException iae )
  {
    response.error("Reflection error. Can not invoke method for derived fields.",iae);
  }
  catch( ClassCastException cce )
  {
    response.error("Derived data not serializable.",cce);
  }
      }
    }
  }
}
