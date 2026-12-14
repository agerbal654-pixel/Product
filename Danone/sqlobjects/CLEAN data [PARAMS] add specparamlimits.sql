USE [danoneworld_dev];
SET NOCOUNT ON;
GO
DECLARE @Debug bit = 0;

DECLARE @ParamToUpdate table(
    rownumber INT,
    paramidtochange varchar(2000),
    newparamid varchar(2000)
    );
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid)
VALUES (0, 'Alpha Tocopherol_', 'Alpha tocopherol')
     , (1, 'Aspartic Acid_', 'Aspartic acid')
     , (2, 'Aw_', 'AW')
     , (3, 'Beta-Carotene_', 'beta-Carotene')
     , (4, 'C18:1w9, Oleic acid_', 'C18:1w9, Oleic Acid')
     , (5, 'C4:0, Butyric acid_', 'C4:0, Butyric Acid')
     , (6, 'Choline hydroxide_', 'Choline Hydroxide')
     , (7, 'Cronobacter Spp_', 'Cronobacter spp')
     , (8, 'Dry Matter_', 'Dry matter')
     , (9, 'Folic Acid_', 'Folic acid')
     , (10, 'Glutamic Acid_', 'Glutamic acid')
     , (11, 'Nicotinic Acid_', 'Nicotinic acid')
     , (12, 'OsmolaLity_', 'Osmolality')
     , (13, 'OsmolaRity_', 'Osmolarity')
     , (14, 'Other phospholipids_', 'Other Phospholipids')
     , (15, 'Protein content_', 'Protein Content')
     , (16, 'Pseudomonas Aeruginosa_', 'Pseudomonas aeruginosa')
     , (17, 'Salmonella Spp_', 'Salmonella spp')
     , (18, 'Saturated Fatty Acids_', 'Saturated fatty Acids')
     , (19, 'Total vitamin B6_', 'Total Vitamin B6')
     , (20, 'Vitamin B2 (riboflavin)_', 'Vitamin B2 (Riboflavin)')
     , (21, 'Vitamin B9_', 'vitamin B9')
     , (22, 'Sum of melamine and structural analogue_', 'SUM OF MELAMINE AND STRUCTURAL ANALOGUES')
;

DECLARE @ColumnsToUpdate table(
    rownumber INT,
    tableid varchar(2000),
	  whereclause varchar(2000),
    columnid varchar(2000)
    );
-- Table paramlistitem
INSERT @ColumnsToUpdate (rownumber, tableid, whereclause, columnid)
VALUES
/** [paramlistitem] **/
   (0, 'pli', 'paramlimits pli JOIN paramlist pl ON pli.paramlistid = pl.paramlistid AND pli.paramlistversionid = pl.paramlistversionid AND pli.variantid = pl.variantid AND pl.securitydepartment = ''S-NL6-SN-0001''', 'pli.paramid')
/** [sdidataitem] **/
 , (1, 'sdi', 'sdidataitem sdi JOIN sdidata sd ON sd.sdcid = sdi.sdcid AND sd.paramlistid = sdi.paramlistid AND sd.paramlistversionid = sdi.paramlistversionid AND sd.variantid = sdi.variantid AND sd.securitydepartment = ''S-NL6-SN-0001''', 'sdi.paramid')
/** [specparamitems] **/
 , (2, 'spi', 'specparamitems spi JOIN spec s ON spi.specid = s.specid AND spi.specversionid = s.specversionid AND s.securitydepartment = ''S-NL6-SN-0001''', 'spi.paramid')
/** [specparamlimits] **/
 , (3, 'spl', 'specparamlimits spl JOIN spec s ON spl.specid = s.specid AND spl.specversionid = s.specversionid AND s.securitydepartment = ''S-NL6-SN-0001''', 'spl.paramid')
/** [sdidataitemspec] **/
 , (4, 'sdis', 'sdidataitemspec sdis JOIN spec s ON sdis.specid = s.specid AND sdis.specversionid = s.specversionid AND s.securitydepartment = ''S-NL6-SN-0001''', 'sdis.paramid')
/** [paramlimits] **/
--,(?, 'pll', 'paramlimits pll JOIN paramlist pl ON pll.paramlistid = pl.paramlistid AND pll.paramlistversionid = pl.paramlistversionid AND pll.variantid = pl.variantid AND pl.securitydepartment = ''S-NL6-SN-0001''', 'pll.paramid')
/** [s_qcbatchparamset] **/
--,(?, 'qcp', 's_qcbatchparamset qcp JOIN s_qcbatch qc ON qcp.s_qcbatchid = qc.s_qcbatchid AND qc.securitydepartment = ''S-NL6-SN-0001''', 'qcp.paramid')
;

DECLARE @paramidtochange varchar(2000);
DECLARE @newparamid varchar(2000);
DECLARE @tableid varchar(2000);
DECLARE @whereclause varchar(2000);
DECLARE @columnid varchar(2000);
DECLARE @updatesql varchar(2000);

DECLARE @i_ParamToUpdate INT =0;
DECLARE @j_ColumnsToUpdate INT =0;
DECLARE @v_countParamToUpdate INT=0;
DECLARE @v_countColumnsToUpdate INT=0;

--Nb table to update :
SELECT @v_countColumnsToUpdate= Count(*) FROM @ColumnsToUpdate;

--NB value to update :
SELECT @v_countParamToUpdate= Count(*) FROM @ParamToUpdate;

-- loop on Values to Change
WHILE ( @i_ParamToUpdate < @v_countParamToUpdate )
BEGIN
    -- set variable : paramid to change and new paramid to update
    SELECT @paramidtochange = [paramidtochange]
         , @newparamid = [newparamid]
     FROM @ParamToUpdate WHERE [rownumber] = @i_ParamToUpdate ;

    PRINT ''
    PRINT '=============================================================='
    PRINT 'Param to UPDATE is [ '+@paramidtochange+ ' ]...'
    PRINT '------------------'

    -- loop on table for updating column value
    WHILE ( @j_ColumnsToUpdate < @v_countColumnsToUpdate )
    BEGIN
        -- set variable : table and column to update
        SELECT @tableid = [tableid]
             , @columnid = [columnid]
             , @whereclause = [whereclause]
          FROM @ColumnsToUpdate WHERE [rownumber]=  @j_ColumnsToUpdate ;

        -- set variable UpdateSQL
        SET @updatesql = 'UPDATE '+ @tableid +' set '+ @columnid +' = '''+ @newparamid +''' FROM '+ @whereclause +' AND '+ @columnid +' = '''+ @paramidtochange +'''' ;
        PRINT 'Generated QUERY => '+ @updatesql

		-- execute the SQL statement
		SET NOCOUNT OFF;
		BEGIN TRAN
        IF (@Debug=0) EXECUTE(@updatesql);
          COMMIT TRAN
		SET NOCOUNT ON;

        -- increment index for loop ColumnsToUpdate
        SET @j_ColumnsToUpdate = @j_ColumnsToUpdate + 1;
    END;

    -- increment index for loop ParamToUpdate
    SET @i_ParamToUpdate = @i_ParamToUpdate + 1;
	  SET @j_ColumnsToUpdate = 0;
END;


--ROLLBACK TRAN
GO