// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:52:13 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.log;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Company: </p>
 * @author unascribed
 * @version 1.0
 */
import edu.ucar.rap.util.log.Severity;

public class ErrorContainer implements java.io.Serializable
{
  private int severity = Severity.ERROR;
  private String throwableString = "";
  private String englishString = "error";
  private Throwable t = null;

  public ErrorContainer( int severity, String throwableString, String englishString )
  {
    this.severity = severity;
    this.throwableString = throwableString;
    this.englishString = englishString;
  }

  public ErrorContainer( int severity, Throwable t, String englishString )
  {
    this.severity = severity;
    if( t == null ) this.throwableString = "<no exception>";
    else
    {
      this.throwableString = ExceptionToString.toString( t );// t.toString();
      this.t = t;
    }
    this.englishString = englishString;
  }

  public Throwable getThrowable()
  {
    return t;
  }

  public void setThrowable( Throwable t )
  {
    this.t = t;
    setThrowableString( ExceptionToString.toString( t ) );
  }
  public String getEnglishString()
  {
    return englishString;
  }
  public int getSeverity()
  {
    return severity;
  }
  public String getThrowableString()
  {
    return throwableString;
  }
  public void setEnglishString(String englishString)
  {
    this.englishString = englishString;
  }
  public void setSeverity(int severity)
  {
    this.severity = severity;
  }
  public void setThrowableString(String throwableString)
  {
    this.throwableString = throwableString;
  }

  public String toString()
  {
    return getEnglishString();
  }
}


