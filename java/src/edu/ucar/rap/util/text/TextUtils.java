// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 14:58:46 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.text;

import edu.ucar.rap.util.dataWrapper.LinearSearch;

public class TextUtils
{
  /**
   * I really dont know if this works in all cases, but...
   * It should insert \n characters near the end of each line between words, and if \n's dont already exist.
   * Line length is defined by maxNumColumnsPerLine
   * @param source
   * @param maxNumColumnsPerLine
   * @return a new string
   */
  public static String insertLineWraps( String source, int maxNumColumnsPerLine )
  {
    if( maxNumColumnsPerLine <= 1 || source == null || source.length() <= maxNumColumnsPerLine )
      return source;

    StringBuffer result = new StringBuffer( "" );

    int beginOfLineIndex = 0;
    int endOfLineIndex = beginOfLineIndex + maxNumColumnsPerLine;
    while( endOfLineIndex < source.length() )
    {
      // Is there already a break?
      int existingLineBreakRelativeIndex = source.substring( beginOfLineIndex, endOfLineIndex ).lastIndexOf( "\n" );
      int existingWhiteSpaceRelativeIndex = source.substring( beginOfLineIndex, endOfLineIndex ).lastIndexOf( " " );

      if( existingLineBreakRelativeIndex != -1 )
      {
        result.append( source.substring( beginOfLineIndex, beginOfLineIndex + existingLineBreakRelativeIndex + 1 ) );
        beginOfLineIndex = beginOfLineIndex + existingLineBreakRelativeIndex + 1;
      }
      // Can we find/replace a white space near the end of the line?
      else if( existingWhiteSpaceRelativeIndex != -1 )
      {
        result.append( source.substring( beginOfLineIndex, beginOfLineIndex + existingWhiteSpaceRelativeIndex + 1 ) + "\n" );
        beginOfLineIndex = beginOfLineIndex + existingWhiteSpaceRelativeIndex + 1;
      }
      // Force a break if the remainder is still too long
      else
      {
        result.append( source.substring( beginOfLineIndex, endOfLineIndex ) + "\n" );
        beginOfLineIndex = endOfLineIndex;
      }
      endOfLineIndex = beginOfLineIndex + maxNumColumnsPerLine;
    }
    // Append the last bit
    if( beginOfLineIndex < source.length() )
      result.append( source.substring( beginOfLineIndex, source.length() ) );

    return result.toString();
  }

  /**
   * Get the value of the command line argument with the given name.  Arguments are expected
   * to have the following form:
   * "-mode normal -happy true"
   *
   * If "-mode" was asked for when the arguments are the above string, the value "normal"
   * would be returned.  This method looks for the argument name, then grabs the next part
   * of the arguments as its value.  If either the argument name is not found or there is
   * not another argument following the argument with the given name, null is returned.
   * @param args
   * @param argName
   */
  public static String getNamedCommandLineArgument(String[] args, String argName)
  {
    int index = LinearSearch.findString( args, argName );
    if( index < 0 )
    {
      return null;
    }
    //make sure there's an argument following this one.  If not, return null
    if( (index + 1) >= args.length )
    {
      return null;
    }
    return args[index+1];
  }

  public static void main( String args[] )
  {
    String[] sampleStrings = {
      "Here's an end-f-line \n and heres some text for you supercalafragilisticexpyaladoshis this is the end",
      "boowaboowaboowaboowaboowaboowa",
      "I",
      "",
      "There once was a little itsy bitsy bird that said to me once that I shouldnt be wasting my time on something like this, " +
        "though the other voice inside my head said that this was a worthwhile endeavor.",
      "And in the way of an apology, he said: Some of the statements, some of the things that people have said I said about " +
        "Senator Obama, are simply not true. There are other statements that I made that I wish I had made more clearly, and there " +
        "are some that I made that I wish I had not made at all. And obviously in the heat of campaigns, that happens to all of us, " +
        "but I regret that and now it?s time to move on."
    };

    for( String s : sampleStrings )
    {
      System.out.println( "Result with 10 -----------------------------------------------" );
      System.out.println( insertLineWraps( s, 10 ) );
    }

    for( String s : sampleStrings )
    {
      System.out.println( "Result with 20 -----------------------------------------------" );
      System.out.println( insertLineWraps( s, 20 ) );
    }

    for( String s : sampleStrings )
    {
      System.out.println( "Result with 50 -----------------------------------------------" );
      System.out.println( insertLineWraps( s, 50 ) );
    }
  }
}
