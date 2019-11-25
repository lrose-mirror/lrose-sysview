/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/* ** Copyright UCAR (c) 1992 - 2012 */
/* ** University Corporation for Atmospheric Research(UCAR) */
/* ** National Center for Atmospheric Research(NCAR) */
/* ** Research Applications Laboratory(RAL) */
/* ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA */
/* ** 2012/9/5 16:38:9 */
/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/*
 *  mm5open.c
 *
 *  Open an MM5 version 3 file for reading.
 *
 *
 *  $Id: mm5open.c,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 */

#include <assert.h>
#include <sys/types.h>
#include <sys/stat.h>
#include <fcntl.h>
#include <string.h>
#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>

#include <mm5file.h>

static int MM5ByteOrder(MM5DataFile *mm5file);


/*
 *  Opens an MM5 version 3 file for reading.
 *
 *  Returns a valid MM5DataFile if successful, otherwise returns NULL
 *  and sets mm5error.
 */
MM5DataFile * MM5OpenFile(const char *filename)
{

  int fd;
  char *fn;
  MM5DataFile *mm5file = NULL;

  assert(filename != NULL);

  // Make a copy of the filename.
  fn = strdup(filename);

  //  If the filename is "-", then get data from stdin
  if (strcmp(filename, "-") == 0) {
    if (mm5debug)
      fprintf(stdout, "Reading data from stdin\n");
    /* fd=0 -> stdin */
    fd = 0;
  } else {

    //  Open the file.
    if ((fd = open(fn, O_RDONLY)) < 0) {
      mm5error = MM5_ERROR_OPEN;
      return NULL;
    }
  }

  //
  if (!(mm5file = (MM5DataFile *)malloc(sizeof(MM5DataFile)))) {
    mm5error = MM5_ERROR_MALLOC;
    return NULL;
  }

  mm5file->mm5_filename = fn;
  mm5file->mm5_fd = fd;
  mm5file->mm5_headerflag = MM5_FLAG_BAD;

  //  SET BYTE SWAP
  //mm5file->byteswap = 1;

  mm5file->mm5_bigheader = NULL;
  mm5file->mm5_subheader = NULL;

  mm5file->mm5_currentfield = 0;
  mm5file->mm5_currenttimeperiod = 0;

  MM5ClearVarStats(mm5file);

  if (!MM5ByteOrder(mm5file)) {
    fprintf(stderr,
            "Error: Couldn't determine byte order in output file: %s\n",
            mm5file->mm5_filename);
    MM5CloseFile(mm5file);
    return NULL;
  }

  return mm5file;
}

/*
 *
 */
static int MM5ByteOrder(MM5DataFile *mm5file)
{
  int headerFlag;
  int skipAmount;

  //  Determine location of first subheader flag
  skipAmount =
    4 +				/* first 4 bytes of junk */
    4 +				/* big header flag */
    8 +				/* more junk */
    MM5_BIG_HEADER_SIZE +	/* big header */
    8;				/* more junk */

  //  Turn byteswap off and
  //  skip to where first subheader flag should be
  MM5SetByteSwap(mm5file, 0);
  lseek(mm5file->mm5_fd, skipAmount, SEEK_SET);
  MM5ReadInteger(mm5file, &headerFlag);

  if (headerFlag == MM5_FLAG_SUB_HEADER) {
    //  no byte swap is necessary
    //  go back to beginning of file
    lseek(mm5file->mm5_fd, 0, SEEK_SET);
    return 1;
  }

  //  Set the byteswap on and read again
  MM5SetByteSwap(mm5file, 1);
  lseek(mm5file->mm5_fd, skipAmount, SEEK_SET);
  MM5ReadInteger(mm5file, &headerFlag);
  lseek(mm5file->mm5_fd, 0, SEEK_SET);

  if (headerFlag == MM5_FLAG_SUB_HEADER) {
    return 1;
  }

  //  Couldn't read header flag either way
  MM5SetByteSwap(mm5file, 0);
  return 0;
}


