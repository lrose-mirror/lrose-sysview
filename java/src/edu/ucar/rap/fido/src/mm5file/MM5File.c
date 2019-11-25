/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/* ** Copyright UCAR (c) 1992 - 2012 */
/* ** University Corporation for Atmospheric Research(UCAR) */
/* ** National Center for Atmospheric Research(NCAR) */
/* ** Research Applications Laboratory(RAL) */
/* ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA */
/* ** 2012/9/5 16:37:58 */
/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
//
//  Wrapper for java JNI.
//
//  $Id: MM5File.c,v 1.3 2012/09/05 22:56:12 gaydos Exp $
//
#include <stdio.h>
#include <jni.h>
#include "edu_ucar_rap_fido_file_MM5File.h"

#include "mm5file.h"

//#define DEBUG 1

/*
 *  Open a MM5 output file.
 */
JNIEXPORT jint JNICALL Java_edu_ucar_rap_fido_file_MM5File_openFile( JNIEnv *env, jobject obj, jstring filename )
{
  char buf[ 128 ];
  const char *strFilename = (*env)->GetStringUTFChars( env, filename, 0 );
  MM5DataFile *mm5file = 0;
#ifdef DEBUG
    mm5debug = 1;
#endif DEBUG
  mm5file = MM5OpenFile( strFilename );
  (*env)->ReleaseStringUTFChars( env, filename, strFilename );
  return (jint)mm5file;
}

/*
 *  Close the MM5 output file.
 */
JNIEXPORT void JNICALL Java_edu_ucar_rap_fido_file_MM5File_closeFile( JNIEnv *env, jobject obj, jint file )
{
  MM5DataFile *mm5file = (MM5DataFile *)file;
  MM5CloseFile( mm5file );
}

/*
 *
 */
JNIEXPORT jint JNICALL Java_edu_ucar_rap_fido_file_MM5File_readNextTimePeriod( JNIEnv *env, jobject obj, jint file )
{
  MM5DataFile *mm5file = (MM5DataFile *)file;
  return MM5ReadNextTimePeriod( mm5file );
}

/*
 *
 */
JNIEXPORT jint JNICALL Java_edu_ucar_rap_fido_file_MM5File_getBigHeader( JNIEnv *env, jobject obj, jint file )
{
  MM5DataFile *mm5file = (MM5DataFile *)file;
  MM5BigHeader *mm5bigheader = MM5GetBigHeader( mm5file );
  return (jint)mm5bigheader;
}


/*
 *
 */
JNIEXPORT jint JNICALL Java_edu_ucar_rap_fido_file_MM5File_getStartYear( JNIEnv *env, jobject obj, jint file )
{
  jint retval = -1;
  MM5DataFile *mm5file = (MM5DataFile *)file;
  MM5BigHeader *mm5bigheader = MM5GetBigHeader( mm5file );
  if( mm5bigheader != 0 )
  {
    retval = MM5GetStartYear( mm5bigheader );
  }
  return retval;
}

/*
 *
 */
JNIEXPORT jint JNICALL Java_edu_ucar_rap_fido_file_MM5File_getStartMonth( JNIEnv *env, jobject obj, jint file )
{
  jint retval = -1;
  MM5DataFile *mm5file = (MM5DataFile *)file;
  MM5BigHeader *mm5bigheader = MM5GetBigHeader( mm5file );
  if( mm5bigheader != 0 )
  {
    retval = MM5GetStartMonth( mm5bigheader );
  }
  return retval;
}

/*
 *
 */
JNIEXPORT jint JNICALL Java_edu_ucar_rap_fido_file_MM5File_getStartDay( JNIEnv *env, jobject obj, jint file )
{
  jint retval = -1;
  MM5DataFile *mm5file = (MM5DataFile *)file;
  MM5BigHeader *mm5bigheader = MM5GetBigHeader( mm5file );
  if( mm5bigheader != 0 )
  {
    retval = MM5GetStartDay( mm5bigheader );
  }
  return retval;
}

/*
 *
 */
JNIEXPORT jint JNICALL Java_edu_ucar_rap_fido_file_MM5File_getStartHour( JNIEnv *env, jobject obj, jint file )
{
  jint retval = -1;
  MM5DataFile *mm5file = (MM5DataFile *)file;
  MM5BigHeader *mm5bigheader = MM5GetBigHeader( mm5file );
  if( mm5bigheader != 0 )
  {
    retval = MM5GetStartHour( mm5bigheader );
  }
  return retval;
}

/*
 *
 */
JNIEXPORT jint JNICALL Java_edu_ucar_rap_fido_file_MM5File_getStartMinute( JNIEnv *env, jobject obj, jint file )
{
  jint retval = -1;
  MM5DataFile *mm5file = (MM5DataFile *)file;
  MM5BigHeader *mm5bigheader = MM5GetBigHeader( mm5file );
  if( mm5bigheader != 0 )
  {
    retval = MM5GetStartMinute( mm5bigheader );
  }
  return retval;
}

/*
 *
 */
JNIEXPORT jint JNICALL Java_edu_ucar_rap_fido_file_MM5File_getStartSecond( JNIEnv *env, jobject obj, jint file )
{
  jint retval = -1;
  MM5DataFile *mm5file = (MM5DataFile *)file;
  MM5BigHeader *mm5bigheader = MM5GetBigHeader( mm5file );
  if( mm5bigheader != 0 )
  {
    retval = MM5GetStartSecond( mm5bigheader );
  }
  return retval;
}

JNIEXPORT void JNICALL Java_edu_ucar_rap_fido_file_MM5File_printBigHeader( JNIEnv *env, jobject obj, jint file )
{
  MM5DataFile *mm5file = (MM5DataFile *)file;
  MM5PrintBigHeader( mm5file );
}


