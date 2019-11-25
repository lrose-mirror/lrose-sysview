/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/* ** Copyright UCAR (c) 1992 - 2012 */
/* ** University Corporation for Atmospheric Research(UCAR) */
/* ** National Center for Atmospheric Research(NCAR) */
/* ** Research Applications Laboratory(RAL) */
/* ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA */
/* ** 2012/9/5 16:37:56 */
/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/*
 *  mm5skiptp.c
 *
 *
 *
 *  $Id: mm5skiptp.c,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 */

#include <assert.h>
#include <stdio.h>

#include <mm5file.h>

/*
 *  Skip the next time period.
 *
 *  Returns 1 if successful, otherwise 0.
 */
int MM5SkipNextTimePeriod(MM5DataFile *mm5file)
{
  int headerFlag;

  assert(mm5file != NULL);

  //  Skip 4 bytes of junk
  MM5SkipBytes(mm5file, 4);

  do {
    if (MM5ReadInteger(mm5file, &headerFlag)) {
      
      switch (headerFlag) {
      case MM5_FLAG_BIG_HEADER:
	MM5SkipBytes(mm5file, 8);

	MM5SkipBytes(mm5file, MM5_BIG_HEADER_SIZE);
	  
	MM5SkipBytes(mm5file, 8);
	break;

      case MM5_FLAG_SUB_HEADER:
	MM5SkipBytes(mm5file, 8);
	
	MM5ReadSubHeader(mm5file);

	MM5SkipBytes(mm5file,
		     (mm5file->mm5_subheader->endindex[0] *
		      mm5file->mm5_subheader->endindex[1] *
		      mm5file->mm5_subheader->endindex[2] *
		      mm5file->mm5_subheader->endindex[3] *
		      sizeof(float)) + 8);

	MM5SkipBytes(mm5file, 8);
	break;

      case MM5_FLAG_EOT:
	MM5SkipBytes(mm5file, 4);
	break;

      default:
	fprintf(stderr, "Unknown flag: %d\n", headerFlag);
	return 0;
      }
      
    } else {
      return 0;
    }

  } while (headerFlag != MM5_FLAG_EOT);

  mm5file->mm5_currenttimeperiod++;

  return 1;
}


