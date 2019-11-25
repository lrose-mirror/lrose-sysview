// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
// ** Copyright UCAR (c) 1992 - 2012
// ** University Corporation for Atmospheric Research(UCAR)
// ** National Center for Atmospheric Research(NCAR)
// ** Research Applications Laboratory(RAL)
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA
// ** 2012/9/5 16:14:26
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*
package edu.ucar.rap.didss;

import java.io.PrintStream;
import java.util.Vector;

/********************************************************************
 * Class for handling DIDSS URLs.  Regular DS URLs are of the form:
 *
 * protocol:translator:param_file//host:port:file_path?arg1=value1&arg2=value2&
 *
 * Here is a concrete example where the port has been left empty:
 * spdbp:Metar2Symprod:simple//tamc-mds1::spdb/metar?tunnel_url=http://www.rap.ucar.edu/DsServerTunnel&
 *
 * If the "use_http=true" argument/value pair is included in the URL, then
 * the HTTP protocol will be used when communicating with the DS server.
 *
 * HTTP URLs can also be used with the DS servers.  In that case, we have
 * the following form:
 *
 *   http://host:port/file_path?translator=server_name&params=params_extension
 *
 * So, for example, the following two URLs are equivalent:
 *
 *   mdvp::terrain//eldora.eol.ucar.edu:5440:front/mdv/terrain?use_http=true
 *   http://eldora.eol.ucar.edu:5440/front/mdv/terrain?translator=DsMdvServer&params=terrain
 *
 * Note that the translator is only required if it isn't the default translator, so the
 * following is also equivalent:
 *
 *   http://eldora.eol.ucar.edu:5440/front/mdv/terrain?params=terrain
 *
 * @author Nancy Rehak
 */

public class DsUrl
{
  ////////////////
  // Delimiters //
  ////////////////

  /**
   * Delimiter at the end of the protocol portion of a DS URL.
   */

  private static final String END_PROTOCOL_DELIM = ":";

  /**
   * Delimiters at the ends of each portion of a DS URL.
   */

  private static final String DS_END_TRANSLATOR_DELIM = ":";
  private static final String DS_END_PARAM_FILE_DELIM = "//";
  private static final String DS_END_HOST_DELIM = ":";
  private static final String DS_END_PORT_DELIM = ":";

  /**
   * Delimiters at the ends of each portion of an HTTP URL used
   * as a DS URL.
   */

  private static final String HTTP_END_PROTOCOL_EXTRAS = "//";
  private static final String HTTP_END_HOST_DELIM = ":";
  private static final String HTTP_END_PORT_DELIM = "/";

  /**
   * Delimiter at the beginning of the arguments portion of the URL.
   */

  private static final String BEGIN_ARGS_DELIM = "?";

  /**
   * Delmiter at the beginning of each argument (name/value pair)
   */
  private static final String ARG_DELIM = "&";

  /**
   * Delimiter between the name and the value for argument name/value pairs
   */
  private static final String PAIR_DELIM = "=";

  ///////////////
  // CONSTANTS //
  ///////////////
  /**
   * If the port on a DsUrl is set to this value, it indicates that the default port for
   * this URL should be used when contacting a server.  For example, 5440 will always be
   * used for mdvp if this is set as the port in a URL.  The DsServerMgr is not contacted
   */
  public static final int DEFAULT_PORT_INDICATOR = -999;


  ///////////////
  // URL parts //
  ///////////////

  /**
   * Protocol being used.
   */

  private String _protocol;

  /**
   * Translator being used.
   */

  private String _translator;

  /**
   * Parameter file being used by the server/translator being used.
   */

  private String _paramFile;

  /**
   * Host being used.
   */

  private String _host;

  /**
   * Port being used.
   */

  private int _port;

  /**
   * File/directory being used.
   */

  private String _file;

  /**
   * Arguments.
   */
  private String _args;

  /**
   * Arguments broken into name/value pairs
   */
  private ArgPair[] _argPairs;

  //////////////////
  // Constructors //
  //////////////////

  /************************************
   * Construct the URL from the given string.
   *
   * @param  url_string    string version of the URL.
   *
   * @exception DsUrlInvalidException
                           if the string does not contain a valid
   *                         URL specification.
   */

  public DsUrl(String url_string)
    throws DsUrlInvalidException
  {
    if( url_string == null ){
      throw new NullPointerException( "Null URL string" );
    }
    _decodeUrlString(url_string);
  }

  /************************************
   * Construct a copy of the given URL.
   *
   * @param  url    the URL to clone.
   *
   * @exception DsUrlInvalidException
                           if the string does not contain a valid
   *                         URL specification.
   */

  public DsUrl(DsUrl url)
    throws DsUrlInvalidException
  {
    _decodeUrlString(url.toString());
  }

  @Override
  public boolean equals( Object obj )
  {
    if ( ! ( obj instanceof DsUrl ) ) return false;

    DsUrl url = ( DsUrl ) obj;

    boolean filesEquivalent = ( this.getFile() == null && url.getFile() == null ) ||
                              ( this.getFile() != null && this.getFile().equals( url.getFile() ) );
    boolean protocolsEquivalent = ( this.getProtocol() == null && url.getProtocol() == null ) ||
                              ( this.getProtocol() != null && this.getProtocol().equals( url.getProtocol() ) );
    boolean paramfilesEquivalent = ( this.getParamFile() == null && url.getParamFile() == null ) ||
                                 ( this.getParamFile() != null && this.getParamFile().equals( url.getParamFile() ) );
    boolean translatorsEquivalent = ( this.getTranslator() == null && url.getTranslator() == null ) ||
                              ( this.getTranslator() != null && this.getTranslator().equals( url.getTranslator() ) );
    boolean hostsEquivalent = ( this.getHost() == null && url.getHost() == null ) ||
                              ( this.getHost() != null && this.getHost().equals( url.getHost() ) );
    boolean portsEquivalent = ( this.getPort() == url.getPort() );
    boolean tunnelsEquivalent = ( this.getTunnelUrl() == null && url.getTunnelUrl() == null ) ||
                              ( this.getTunnelUrl() != null && this.getTunnelUrl().equals( url.getTunnelUrl() ) );
    boolean proxiesEquivalent = ( this.getProxyUrl() == null && url.getProxyUrl() == null ) ||
                                ( this.getProxyUrl() != null && this.getProxyUrl().equals( url.getProxyUrl() ) );

    return ( filesEquivalent && protocolsEquivalent && paramfilesEquivalent && translatorsEquivalent &&
             hostsEquivalent && portsEquivalent && tunnelsEquivalent && proxiesEquivalent );

  }


  ////////////////////
  // Access methods //
  ////////////////////
  /************************************
   * Returns the host field of the URL.
   *
   * @return  the host field of the URL.
   */

  public String getHost()
  {
    return _host;
  }

  /************************************
   * Returns the port field of the URL.
   *
   * @return  the port field of the URL.
   */

  public int getPort()
  {
    return _port;
  }

  public void setPort( int port )
  {
    _port = port;
  }

  /**
   * Return the protocol of the URL
   * @return the protocol for this URL
   */
  public String getProtocol()
  {
    return _protocol;
  }

  public String getFile()
  {
    return _file;
  }

  public String getTranslator()
  {
    return _translator;
  }

  public String getParamFile()
  {
    return _paramFile;
  }

  /************************************
   * Returns a flag indicating whether the URL points to a local
   * file system.
   *
   * @return   true if the file system is local, false if the file
   *              system is remote.
   */
  public boolean isLocalFile()
  {
    return (getProtocol() == null || getProtocol().equals("file") );
  }

  /**
   * Returns whether the URL points to the local host
   * @return true if the host portion points to the local host
   */
  public boolean isLocalhost()
  {
    return (_host.equals("localhost") || _host.equals("local"));
  }

  /**
   * Check whether the URL specifies forwarding through a proxy
   * or tunnel.
   *
   * @return true if forwarding is specified, false otherwise.
   */
  public boolean forwardingActive()
  {
    if( _args == null || _args.length() == 0 )
    {
      return false;
    }
    return getProxyUrl() != null || getTunnelUrl() != null;
  }

  public String getTunnelUrl()
  {
    String tunnelUrl = getArg( "tunnel_url" );
    if( tunnelUrl == null )
    {
      return getArg( "forward_url" );
    }
    return tunnelUrl;
  }

  protected String getArg( String argName )
  {
    if( _args == null ||
        _argPairs == null )
    {
      return null;
    }
    for (int ii = 0; ii < _argPairs.length; ii++) {
      if (_argPairs[ii].getName().equals(argName) ) {
        return _argPairs[ii].getValue();
      }
    }
    return null;
  }

  // Determine if this URL should use the HTTP protocol

  public boolean isHttpUrl()
  {
    // If the HTTP protocol is specified, then it should be used

    if (getProtocol().equals("http"))
      return true;
    
    // If the URL includes the "use_http" argument and sets it to true,
    // we should use the HTTP protocol

    String use_http_arg = getArg("use_http");
    if (use_http_arg != null && use_http_arg.equals("true"))
      return true;
    
    // If we get here, this is not an HTTP url

    return false;
  }
  
  // Convert this URL to an HTTP URL.  Returns null if this is not an HTTP URL

  public String getHttpUrlString()
  {
    if (!isHttpUrl())
      return null;
    
    return "http://" + getHost() + ":" + getPort() + "/" + getFile();
  }
  
  public void setTunnelUrl( String tunnelUrl )
  {
    if( tunnelUrl == null )
    {
      //removal not implemented yet, maybe this is the right thing to do in any case?
      //throw new UnsupportedOperationException( "Removal not yet implemented" );
	    throw new IllegalStateException("Trying to set a null tunnel url in DsUrl.setTunnelUrl");
    }
    //if the same tunnel URL is being set as already exists, ignore it
    if( tunnelUrl.equals( getTunnelUrl() ) )
    {
      return;
    }
    if( getTunnelUrl() != null )
    {
      throw new IllegalStateException( "Tunnel URL already set.  Existing="+getTunnelUrl()+", attempted="+tunnelUrl );
    }
    addArgument( "tunnel_url", tunnelUrl );
  }

  public String getProxyUrl()
  {
    if( _args == null ||
        _argPairs == null )
    {
      return null;
    }
    return getArg( "proxy_url" );
  }

  /////////////////////
  // Utility methods //
  /////////////////////

  /************************************
   * Decodes the given URL string into the URL fields.
   *
   * @param  url_string    string version of the URL.
   *
   * @throws  DsUrlInvalidException if the string doesn't contain a valid
   *                                   DIDSS URL.
   */

  private void _decodeUrlString(String url_string)
    throws DsUrlInvalidException
  {
    String work_string = url_string;

    // Get the protocol string
    int protocolDelimIndex = work_string.indexOf(END_PROTOCOL_DELIM);
    if (protocolDelimIndex < 0){
      //this is pointing to a local file
      _protocol = "file";
    } else {
      _protocol = _getDelimSubstring(work_string, END_PROTOCOL_DELIM, url_string, "protocol/translator").toLowerCase();
      work_string = work_string.substring(_protocol.length() + END_PROTOCOL_DELIM.length());
    }

    if( isLocalFile() ){
      //URLs of the form: file:///tmp/foo.bar or file://data/foo.map do not have a translator, paramFile, host, or port
      //file:// protocol
      //chop off the "//"
      _file = work_string;
    }
    else{
      // This is a server URL

      if (_protocol.equals("http"))
	_decodeHttpUrlString(url_string, work_string);
      else
	_decodeDsUrlString(url_string, work_string);
    }
  }

  // Decode a DS url string.  Note that in start_work_string, the protocol has already
  // been removed from the string and set in the object.

  private void _decodeDsUrlString(String url_string, String start_work_string)
    throws DsUrlInvalidException
  {
    String work_string = start_work_string;

    // Get the optional translator string

    _translator = _getDelimSubstring(work_string, DS_END_TRANSLATOR_DELIM,url_string, "translator/params");
    work_string = work_string.substring(_translator.length() +DS_END_TRANSLATOR_DELIM.length());

    // Get the optional parameter file string

    _paramFile = _getDelimSubstring(work_string, DS_END_PARAM_FILE_DELIM,url_string, "params/host");
    work_string = work_string.substring(_paramFile.length() + DS_END_PARAM_FILE_DELIM.length());

    // Get the optional host string

    _host = _getDelimSubstring(work_string, DS_END_HOST_DELIM, url_string, "host/port");
    work_string = work_string.substring(_host.length() + DS_END_HOST_DELIM.length());

    // Get the optional port string

    String port_string =
      _getDelimSubstring(work_string, DS_END_PORT_DELIM, url_string, "port/file");
    work_string = work_string.substring(port_string.length() + DS_END_PORT_DELIM.length());

    //if the port portion is not present, indicate that the default port should be used
    if (port_string == null || port_string.length() == 0)
      setPort( DEFAULT_PORT_INDICATOR );
    else
    {
      try
      {
	setPort( Integer.parseInt(port_string) );
      }
      catch (NumberFormatException exc)
      {
	throw(new DsUrlInvalidException("Invalid port number specified in URL string " +
					url_string));
      }
    }

    // Get the required file string.  Note that the file string either
    // ends the URL string or is followed by the optional argument
    // information.  It is okay if the reference delimiter doesn't
    // exist so we can't call _getDelimSubstring() here.

    int index = work_string.indexOf(BEGIN_ARGS_DELIM);

    if (index < 0)
      _file = work_string;
    else
    {
      _file = work_string.substring(0, index);
      setArgs( work_string.substring(index + BEGIN_ARGS_DELIM.length()) );
    }
  }

  // Decode an HTTP url string.  Note that in start_work_string, the protocol has already
  // been removed from the string and set in the object.

  private void _decodeHttpUrlString(String url_string, String start_work_string)
    throws DsUrlInvalidException
  {
    String work_string = start_work_string;

    // Remove the extra protocol delimiters from the work string

    if (work_string.indexOf(HTTP_END_PROTOCOL_EXTRAS) != 0)
      throw(new DsUrlInvalidException("URL string " + url_string +
				      " doesn't include required protocol/host delimiter \"" +
				      END_PROTOCOL_DELIM + HTTP_END_PROTOCOL_EXTRAS +
				      "\""));
    work_string = work_string.substring(HTTP_END_PROTOCOL_EXTRAS.length());
				      
    // Get the optional host string

    _host = _getDelimSubstring(work_string, HTTP_END_HOST_DELIM, url_string, "host/port");
    work_string = work_string.substring(_host.length() + HTTP_END_HOST_DELIM.length());

    // Get the optional port string

    String port_string =
      _getDelimSubstring(work_string, HTTP_END_PORT_DELIM, url_string, "port/file");
    work_string = work_string.substring(port_string.length() + HTTP_END_PORT_DELIM.length());

    //if the port portion is not present, indicate that the default port should be used
    if (port_string == null || port_string.length() == 0)
      setPort( DEFAULT_PORT_INDICATOR );
    else
    {
      try
      {
	setPort( Integer.parseInt(port_string) );
      }
      catch (NumberFormatException exc)
      {
	throw(new DsUrlInvalidException("Invalid port number specified in URL string " +
					url_string));
      }
    }

    // Get the required file string.  Note that the file string either
    // ends the URL string or is followed by the optional argument
    // information.  It is okay if the reference delimiter doesn't
    // exist so we can't call _getDelimSubstring() here.

    int index = work_string.indexOf(BEGIN_ARGS_DELIM);

    if (index < 0)
      _file = work_string;
    else
    {
      _file = work_string.substring(0, index);
      setArgs( work_string.substring(index + BEGIN_ARGS_DELIM.length()) );
    }
  }

  private void setArgs( String args )
  {
    _args = args;
    _argPairs = decodeArgPairs( _args );
  }

  /**
   * Add the given name/value pair to the arguments in this URL
   * @param argName
   * @param argValue
   */
  public void addArgument( String argName, String argValue )
  {
    String args = _args;
    //create the string from scratch
    if( args == null || args.equals( "" ) )
    {
      args = "";
    }
    //concatenate the name/value pair
    args += argName + PAIR_DELIM + argValue + ARG_DELIM;
    setArgs( args );
  }

  /**
   * Decodes the name/value pairs from the raw arg String
   * @param args
   */
  private ArgPair[] decodeArgPairs( String args )
  {
    Vector v = new Vector();
    int startOfNext = 0;

    // loop through looking for args
    while( startOfNext != args.length() )
    {
      int endOfArg = _args.indexOf( ARG_DELIM, startOfNext );
      if (endOfArg == -1) //for the last arg
        endOfArg = args.length();

      String arg = _args.substring( startOfNext, endOfArg );

      // Is this a name+value pair?
      int pairDelim = arg.indexOf( PAIR_DELIM, 0 );
      if( pairDelim == args.length() )
      {
        v.addElement( arg );
      }
      else
      {
        ArgPair pair =
            new ArgPair( arg.substring( 0, pairDelim ), arg.substring( pairDelim + 1 ) );
        v.addElement( pair );
      }

      if( endOfArg == args.length() )
        break;

      startOfNext = endOfArg + 1;
    } // while

    //convert to an array
    ArgPair[] pairs = new ArgPair[v.size()];
    for( int i = 0; i < pairs.length; i++ )
      pairs[ i ] = (ArgPair) v.elementAt( i );

    return pairs;
  }


  /************************************
   * Pull a substring off of the beginning of the given string that
   * includes everything in the string up to the given delimiter.
   *
   * @param  base_string     base string for operation.
   * @param  delim           delimiter to use.
   * @param  url_string      original URL string used for error messages.
   * @param  delim_type      string indicating the type of delimiter used
   *                            for error messages.
   *
   * @throws  DsUrlInvalidException if the delimiter string isn't found
   *                                  in the base string.
   */

  private static String _getDelimSubstring(String base_string,
             String delim,
             String url_string,
             String delim_type)
    throws DsUrlInvalidException
  {
    int index = base_string.indexOf(delim);

    if (index < 0)
      throw(new DsUrlInvalidException("URL string " + url_string +
              " doesn't include required " +
              delim_type + " delimiter \"" +
              delim + "\""));

    return base_string.substring(0, index);
  }


  //////////////////////
  // Printing methods //
  //////////////////////

  /************************************
   * Print the contents of the DsUrl object for testing.
   *
   * @param   stream    stream to use for printing.
   */

  private void _print(PrintStream stream)
  {
    stream.println();
    stream.println("DsUrl:");
    stream.println("   protocol = " + _protocol);
    stream.println("   translator = " + _translator);
    stream.println("   param file = " + _paramFile);
    stream.println("   host = " + _host);
    stream.println("   port = " + _port);
    stream.println("   file = " + _file);
    stream.println("   args = " + _args);
    stream.println();
  }

  /************************************
   * Converts the URL object to a String.
   *
   * @return   the URL in string format.
   */

  public String toString()
  {
    if( isLocalFile() ){
      return _file;
    }
    else {
      // This is a full URL.  Construct the main URL based on the protocol type

      String baseString = null;
      
      if (_protocol.equals("http")) {
	baseString = _protocol + END_PROTOCOL_DELIM + HTTP_END_PROTOCOL_EXTRAS +
	  _host + HTTP_END_HOST_DELIM +
	  _port + HTTP_END_PORT_DELIM +
	  _file;
      }
      else{
	baseString = _protocol + END_PROTOCOL_DELIM +
	  _translator + DS_END_TRANSLATOR_DELIM +
	  _paramFile + DS_END_PARAM_FILE_DELIM +
	  _host + DS_END_HOST_DELIM +
	  _port + DS_END_PORT_DELIM +
	  _file;
      }

      // Now add the arguments

      if (_args == null)
      {
	return baseString;
      }
      else
      {
	if (_args.charAt( _args.length()-1) == ARG_DELIM.charAt(0))  //trim the extra delimiter if it is at the end.
	  return baseString + BEGIN_ARGS_DELIM + _args.substring( 0, _args.length()-1 );
	else
	  return baseString + BEGIN_ARGS_DELIM + _args;
      }
    }

  }

  private static class ArgPair
  {
    private String _name;
    private String _value;

    private ArgPair( String name, String value )
    {
      _name = name;
      _value = value;
    }
    private String getName(){ return _name; }
    private String getValue(){ return _value; }
  }
}  // end of class DsUrl
