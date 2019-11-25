// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
// ** Copyright UCAR (c) 1992 - 2012 
// ** University Corporation for Atmospheric Research(UCAR) 
// ** National Center for Atmospheric Research(NCAR) 
// ** Research Applications Laboratory(RAL) 
// ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA 
// ** 2012/9/24 15:1:58 
// *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* 
package edu.ucar.rap.util.jar;

import java.util.jar.JarInputStream;
import java.util.jar.JarEntry;
import java.util.logging.Logger;
import java.util.logging.Level;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.FileNotFoundException;

/**
 * This class provides utility methods for handling Jar files.
 */

public class JarUtil
{
    /**
     * Utility method for Unjar-ing a Jar file to a directory.
     *
     * Copied from org.apache.tools.ant.taskdefs.Expand
     *
     * @param File JarFile to expand
     * @param File Directory in which to unjar.
     *
     */

    public static int  unjar (File jarFile, File destDir) throws IOException
    {
        return unjar (jarFile, destDir, true);
    }

    /**
     * Utility method for Unjar-ing a Jar file to a directory.
     *
     * Copied from org.apache.tools.ant.taskdefs.Expand
     *
     * @param File JarFile to expand
     * @param File Directory in which to unjar.
     * @param verbose if <code>true</code>, print messages to stdout
     *
     */

    public static int unjar(File jarFile, File destDir, boolean verbose)  throws IOException
    {
        JarInputStream jis = null;
        Logger logger = Logger.getLogger(JarUtil.class.getName());
        int numEntries = 0;
        try
        {
            if (verbose)
            {
                logger.logp(Level.INFO, "JarUtil", "unjar",
                           "Expanding: " + jarFile.getAbsolutePath() +
                           " into " + destDir.getAbsolutePath());
            }

            jis = new JarInputStream(new FileInputStream(jarFile));
            JarEntry je = null;
            while ((je = jis.getNextJarEntry()) != null)
            {
                numEntries++;
                File f = new File(destDir, je.getName());
                try
                {
                    if (verbose)
                    {
                       logger.logp(Level.INFO, "JarUtil", "unjar",
                                   "expand-file " + je.getName());
                    }

                // create intermediary directories
                File parent = new File(f.getParent());
                parent.mkdirs();

                if (je.isDirectory())
                {
                  f.mkdirs();
                }
                else
                {
                   byte[] buffer = new byte[1024];
                   int length = 0;

                   FileOutputStream fos = new FileOutputStream(f);

                  // read() returns -1 when the end of the
                  // JarEntry is reached.

                  while ((length = jis.read(buffer)) >= 0)
                  {
                    fos.write(buffer, 0, length);
                  }

                  fos.close();
                }
             }
             catch( FileNotFoundException ex )
             {
               logger.logp(Level.SEVERE, "JarUtil", "unjar", "Unable to expand to file " + f.getAbsolutePath());
             }
         }

         if (verbose)
         {
           logger.logp(Level.INFO, "JarUtil", "unjar", "expand complete");
         }
        }

        finally
        {
            if (jis != null)
            {
                try
                {
                    jis.close();
                }
                catch (IOException e)
                {
                   logger.logp(Level.WARNING, "JarUtil", "unjar:finally", "Unable to close to JarInputStream");
                }
            }
        }
        return numEntries;
    } // end unjar





    /**

     * Main method for testing

     */

    public static void main(String[] args)
    {
        if(args.length != 2)
        {
            System.err.println("Usage: JarUtil <jar file> <dest dir>");
            System.exit(1);
        }

        try
        {
            JarUtil.unjar(new File(args[0]), new File(args[1]));
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }

        System.exit(0);
    }

}

