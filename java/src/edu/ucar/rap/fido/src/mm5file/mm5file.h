/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/* ** Copyright UCAR (c) 1992 - 2012 */
/* ** University Corporation for Atmospheric Research(UCAR) */
/* ** National Center for Atmospheric Research(NCAR) */
/* ** Research Applications Laboratory(RAL) */
/* ** P.O.Box 3000, Boulder, Colorado, 80307-3000, USA */
/* ** 2012/9/5 16:38:12 */
/* *=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=*=* */
/*
 *  mm5file.h
 *
 *
 *  $Id: mm5file.h,v 1.3 2012/09/05 22:56:12 gaydos Exp $
 */

#ifndef _H_MM5Reader_
#define _H_MM5Reader_

/*
 *  Error codes.
 */
#define MM5_EOF           (-1)
#define MM5_ERROR_NONE    0
#define MM5_ERROR_OPEN    1
#define MM5_ERROR_MALLOC  2
#define MM5_ERROR_READ    3
#define MM5_ERROR_DATA    4

/*
 *  Most recent error.
 */
extern int mm5error;

/*
 *  Error descriptions.
 */
extern char *mm5errstr[];

/*
 *  Debug flag.
 */
extern int mm5debug;

/*
 *  Section flags
 */
#define MM5_FLAG_BAD         -1
#define MM5_FLAG_BIG_HEADER  0	/* start big header */
#define MM5_FLAG_SUB_HEADER  1	/* start sub header */
#define MM5_FLAG_EOT         2	/* End of time period */



/*
 *  Big Header definitions
 */
#define MM5_BIG_HEADER_SIZE   117600 	/* full size of big header */
#define MM5_BH_NUM_SECTIONS   20	/* number of variable sections */
#define MM5_BH_NUM_INT        50	/* number of integer variables */
#define MM5_BH_NUM_REAL       20	/* number of real variables */
#define MM5_BH_DESC_SIZE      80	/* variable description size */

/*
 *  Sub Header definitions
 */
#define MM5_SUB_HEADER_SIZE      152 /* size of sub header */
#define MM5_SH_INDEX_SIZE        4
#define MM5_SH_STAGGERING_SIZE   4
#define MM5_SH_ORDERING_SIZE     4
#define MM5_SH_CURRENT_DATE_SIZE 24
#define MM5_SH_NAME_SIZE         9
#define MM5_SH_UNIT_SIZE         25
#define MM5_SH_DESCRIPTION_SIZE  46

/*
 *  Field definitions
 */
#define MM5_MAX_FIELDS          200


/*
 *  MM5 Version 3 Big Header
 */
typedef struct {
  int bhi[MM5_BH_NUM_INT][MM5_BH_NUM_SECTIONS];
  float bhr[MM5_BH_NUM_REAL][MM5_BH_NUM_SECTIONS];
  char bhic[MM5_BH_NUM_INT][MM5_BH_NUM_SECTIONS][MM5_BH_DESC_SIZE];
  char bhrc[MM5_BH_NUM_REAL][MM5_BH_NUM_SECTIONS][MM5_BH_DESC_SIZE];
} MM5BigHeader;

/*
 *  MM5 Version 3 Sub Header
 */
typedef struct {
  int ndim;
  int startindex[MM5_SH_INDEX_SIZE];
  int endindex[MM5_SH_INDEX_SIZE];
  float xtime;
  char staggering[MM5_SH_STAGGERING_SIZE];
  char ordering[MM5_SH_ORDERING_SIZE];
  char currentdate[MM5_SH_CURRENT_DATE_SIZE];
  char name[MM5_SH_NAME_SIZE];
  char unit[MM5_SH_UNIT_SIZE];
  char description[MM5_SH_DESCRIPTION_SIZE];
} MM5SubHeader;

/*
 *  MM5 field
 */
typedef struct {
  int ndim;
  int endindex0;
  int endindex1;
  int endindex2;
  int endindex3;
  char *name;
  char *unit;
  char *description;
  float *fdata;
} MM5Field;


/*
 *  MM5 Version 3 data file.
 */
typedef struct {
  char *mm5_filename;
  int mm5_fd;
  int mm5_headerflag;
  int byteswap;
  MM5BigHeader *mm5_bigheader;
  MM5SubHeader *mm5_subheader;
  int mm5_currenttimeperiod;
  int mm5_currentfield;
  int mm5_numvars0d;
  int mm5_numvars1d;
  int mm5_numvars2d;
  int mm5_numvars3d;
  MM5Field fields[MM5_MAX_FIELDS];
} MM5DataFile;

#define MM5GetCurrentTimePeriod(mm5file) (mm5file)->mm5_currenttimeperiod
#define MM5GetByteSwap(mm5file)          (mm5file)->byteswap
#define MM5SetByteSwap(mm5file, s)       {(mm5file)->byteswap = s;}
#define MM5GetBigHeader(mm5file)         (mm5file)->mm5_bigheader
#define MM5GetSubHeader(mm5file)         (mm5file)->mm5_subheader
#define MM5GetCurrentField(mm5file)      (mm5file)->mm5_currentfield
#define MM5GetNumFields(mm5file)         (mm5file)->mm5_currentfield
#define MM5GetNumVars0(mm5file)          (mm5file)->mm5_numvars0d
#define MM5GetNumVars1(mm5file)          (mm5file)->mm5_numvars1d
#define MM5GetNumVars2(mm5file)          (mm5file)->mm5_numvars2d
#define MM5GetNumVars3(mm5file)          (mm5file)->mm5_numvars3d


#define MM5GetProgramCode(bigheader)             (bigheader)->bhi[0][0]
#define MM5GetIDim(bigheader)                    (bigheader)->bhi[0][15]
#define MM5GetJDim(bigheader)                    (bigheader)->bhi[0][16]
#define MM5GetGridVsCoarseDomain(bigheader)      (bigheader)->bhi[0][19]
#define MM5GetNumSigma(bigheader)                (bigheader)->bhi[10][11]
#define MM5GetDomain(bigheader)                  (bigheader)->bhi[0][12]
#define MM5GetMapType(bigheader)                 (bigheader)->bhi[0][6]

#define MM5GetStartYear(bigheader)               (bigheader)->bhi[2][14]
#define MM5GetStartMonth(bigheader)              (bigheader)->bhi[2][15]
#define MM5GetStartDay(bigheader)                (bigheader)->bhi[2][16]
#define MM5GetStartHour(bigheader)               (bigheader)->bhi[2][17]
#define MM5GetStartMinute(bigheader)             (bigheader)->bhi[2][18]
#define MM5GetStartSecond(bigheader)             (bigheader)->bhi[2][19]

#define MM5GetPTop(bigheader)                    (bigheader)->bhr[1][1]
#define MM5GetReferencePressure(bigheader)       (bigheader)->bhr[4][1]
#define MM5GetCoarseDomainGridSpacing(bigheader) (bigheader)->bhr[0][0]
#define MM5GetCoarseDomainCenterLat(bigheader)   (bigheader)->bhr[0][1]
#define MM5GetCoarseDomainCenterLon(bigheader)   (bigheader)->bhr[0][2]
#define MM5GetTrueLatitude1(bigheader)           (bigheader)->bhr[0][4]
#define MM5GetTrueLatitude2(bigheader)           (bigheader)->bhr[0][5]
#define MM5GetPolePosition(bigheader)            (bigheader)->bhr[0][6]
#define MM5GetGridSpacing(bigheader)             (bigheader)->bhr[0][8]
#define MM5GetPTOP(bigheader)                    (bigheader)->bhr[1][1]
#define MM5GetSealLevelTemp(bigheader)           (bigheader)->bhr[4][2]
#define MM5GetLapseRate(bigheader)               (bigheader)->bhr[4][3]


#ifdef __cplusplus
extern "C" {
#endif // __cplusplus

/*
 *  Function prototypes.
 */
extern MM5DataFile  * MM5OpenFile(const char *filename);
extern MM5BigHeader * MM5ReadBigHeader(MM5DataFile *mm5file);
extern MM5SubHeader * MM5ReadSubHeader(MM5DataFile *mm5file);
extern void           MM5CloseFile(MM5DataFile *mm5file);
extern int            MM5ReadInteger(MM5DataFile *mm5file, int *i);
extern int            MM5SkipBytes(MM5DataFile *mm5file, int numBytes);
extern int            MM5ReadField(MM5DataFile *mm5file);
extern int            MM5ReadField1D(MM5DataFile *mm5file);
extern int            MM5ReadField2D(MM5DataFile *mm5file);
extern int            MM5ReadField3D(MM5DataFile *mm5file);
MM5Field            * MM5GetField(MM5DataFile *mm5file, const char *fieldname);
extern int            MM5StoreField(MM5DataFile *mm5file, void *data);
extern void           MM5ClearFields(MM5DataFile *mm5file);
extern int            MM5ReadNextTimePeriod(MM5DataFile *mm5file);
extern int            MM5ReadNextTimePeriodFields(MM5DataFile *mm5file,
                                                  const char *fieldsnames[],
                                                  int numfields);
extern void           MM5PrintField(MM5DataFile *mm5file);
extern void           MM5PrintSubHeader(MM5DataFile *mm5file);
extern void           MM5PrintBigHeader(MM5DataFile *mm5file);

extern void           MM5ClearVarStats(MM5DataFile *mm5file);
extern void           MM5AddVarStats(MM5DataFile *mm5file);
extern char         * MM5GetFieldNames(MM5DataFile *mm5file);
extern int            MM5SkipNextTimePeriod(MM5DataFile *mm5file);

#ifdef __cplusplus
}
#endif // __cplusplus

#endif // _H_MM5Reader_






