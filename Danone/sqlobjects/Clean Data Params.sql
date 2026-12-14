DECLARE @ParamToUpdate table(
    rownumber INT,
    paramidtochange varchar(2000),
    newparamid varchar(2000)
    );
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (0, 'Alpha Tocopherol_', 'Alpha tocopherol');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (1, 'Aspartic Acid_', 'Aspartic acid');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (2, 'Aw_', 'AW');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (3, 'Beta-Carotene_', 'beta-Carotene');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (4, 'C18:1w9, Oleic acid_', 'C18:1w9, Oleic Acid');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (5, 'C4:0, Butyric acid_', 'C4:0, Butyric Acid');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (6, 'Choline hydroxide_', 'Choline Hydroxide');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (7, 'Cronobacter Spp_', 'Cronobacter spp');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (8, 'Dry Matter_', 'Dry matter');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (9, 'Folic Acid_', 'Folic acid');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (10, 'Glutamic Acid_', 'Glutamic acid');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (11, 'Nicotinic Acid_', 'Nicotinic acid');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (12, 'OsmolaLity_', 'Osmolality');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (13, 'OsmolaRity_', 'Osmolarity');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (14, 'Other phospholipids_', 'Other Phospholipids');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (15, 'Protein content_', 'Protein Content');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (16, 'Pseudomonas Aeruginosa_', 'Pseudomonas aeruginosa');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (17, 'Salmonella Spp_', 'Salmonella spp');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (18, 'Saturated Fatty Acids_', 'Saturated fatty Acids');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (19, 'Total vitamin B6_', 'Total Vitamin B6');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (20, 'Vitamin B2 (riboflavin)_', 'Vitamin B2 (Riboflavin)');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (21, 'Vitamin B9_', 'vitamin B9');
INSERT @ParamToUpdate (rownumber, paramidtochange, newparamid) values (22, 'Sum of melamine and structural analogue_', 'SUM OF MELAMINE AND STRUCTURAL ANALOGUES');

DECLARE @ColumnsToUpdate table(
    rownumber INT,
    tableid varchar(2000),
	whereclause varchar(2000),
    columnid varchar(2000)
    );
-- Table paramlistitem
INSERT @ColumnsToUpdate (rownumber, tableid, whereclause, columnid) values (0, 'pli', 'paramlimits pli JOIN paramlist pl ON pli.paramlistid = pl.paramlistid AND pli.paramlistversionid = pl.paramlistversionid AND pli.variantid = pl.variantid AND pl.securitydepartment = ''S-NL6-SN-0001''', 'pli.paramid');
-- Table sdidataitem
INSERT @ColumnsToUpdate (rownumber, tableid,  whereclause, columnid) values (1, 'sdi', 'sdidataitem sdi JOIN sdidata sd ON sd.sdcid = sdi.sdcid AND sd.paramlistid = sdi.paramlistid AND sd.paramlistversionid = sdi.paramlistversionid AND sd.variantid = sdi.variantid AND sd.securitydepartment = ''S-NL6-SN-0001''', 'sdi.paramid');
-- Table specparamitems
INSERT @ColumnsToUpdate (rownumber, tableid,whereclause, columnid) values (2, 'spi', 'specparamitems spi JOIN spec s ON spi.specid = s.specid AND spi.specversionid = s.specversionid AND s.securitydepartment = ''S-NL6-SN-0001''', 'spi.paramid');

-- Table specparamlimits
--INSERT @ColumnsToUpdate (rownumber, tableid,whereclause, columnid) values (?, 'spl', 'specparamlimits spl JOIN spec s ON spl.specid = s.specid AND spl.specversionid = s.specversionid AND s.securitydepartment = ''S-NL6-SN-0001''', 'spl.paramid');
-- Table paramlimits
--INSERT @ColumnsToUpdate (rownumber, tableid, whereclause, columnid) values (?, 'pll', 'paramlimits pll JOIN paramlist pl ON pll.paramlistid = pl.paramlistid AND pll.paramlistversionid = pl.paramlistversionid AND pll.variantid = pl.variantid AND pl.securitydepartment = ''S-NL6-SN-0001''', 'pll.paramid');
-- Table s_qcbatchparamset
--INSERT @ColumnsToUpdate (rownumber, tableid,  whereclause, columnid) values (?, 'qcp', 's_qcbatchparamset qcp JOIN s_qcbatch qc ON qcp.s_qcbatchid = qc.s_qcbatchid AND qc.securitydepartment = ''S-NL6-SN-0001''', 'qcp.paramid');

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
SELECT  @v_countParamToUpdate= Count(*) FROM @ParamToUpdate;

-- loop on Values to Change
WHILE @i_ParamToUpdate < @v_countParamToUpdate BEGIN
    -- set variable : paramid to change and new paramid to update
    SELECT @paramidtochange = paramidtochange, @newparamid = newparamid FROM @ParamToUpdate WHERE rownumber=@i_ParamToUpdate;
    -- loop on table for updating column value
    WHILE @j_ColumnsToUpdate < @v_countColumnsToUpdate BEGIN
         -- set variable : table and column to update
        SELECT @tableid = tableid, @columnid = columnid, @whereclause=whereclause FROM @ColumnsToUpdate WHERE rownumber=@j_ColumnsToUpdate;
		Print 'UPDATE ' + @tableid + ' set ' + @columnid + ' = ''' + @newparamid + ''' FROM '+ @whereclause +' AND ' + @columnid + ' = ''' + @paramidtochange + '''';
        -- set variable UpdateSQL
        SET @updatesql = 'UPDATE ' + @tableid + ' set ' + @columnid + ' = ''' + @newparamid + ''' FROM '+ @whereclause +' AND ' + @columnid + ' = ''' + @paramidtochange + '''';
		-- execute the SQL statement
        EXECUTE(@updatesql);
        -- increment index for loop ColumnsToUpdate
        SET @j_ColumnsToUpdate = @j_ColumnsToUpdate + 1;
    END
	SET @j_ColumnsToUpdate = 0;
    -- increment index for loop ParamToUpdate
    SET @i_ParamToUpdate = @i_ParamToUpdate + 1;
END