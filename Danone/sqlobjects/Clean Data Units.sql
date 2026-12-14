DECLARE @UnitsToUpdate TABLE (
    rownumber INT,
    unitsidtochange varchar(2000),
    newunitsid varchar(2000)
    );

INSERT @UnitsToUpdate (rownumber, unitsidtochange, newunitsid) values (0, 'cfu/ml_', 'CFU/ml');
INSERT @UnitsToUpdate (rownumber, unitsidtochange, newunitsid) values (1, 'cfu/1g_', 'CFU/1g')
INSERT @UnitsToUpdate (rownumber, unitsidtochange, newunitsid) values (2, 'cfu/g_', 'CFU/g');
INSERT @UnitsToUpdate (rownumber, unitsidtochange, newunitsid) values (3, 'kcal/100g_', 'KCAL/100g');
INSERT @UnitsToUpdate (rownumber, unitsidtochange, newunitsid) values (4, 'kcal/100ml_', 'KCAL/100ml');
INSERT @UnitsToUpdate (rownumber, unitsidtochange, newunitsid) values (5, 'kJ/100g_', 'KJ/100g');
INSERT @UnitsToUpdate (rownumber, unitsidtochange, newunitsid) values (6, 'kJ/100ml_', 'KJ/100ml');
INSERT @UnitsToUpdate (rownumber, unitsidtochange, newunitsid) values (7, 'mg/kg_', 'mg/Kg');
INSERT @UnitsToUpdate (rownumber, unitsidtochange, newunitsid) values (8, 'µm_', 'µm');

DECLARE @ColumnsToUpdate TABLE (
    rownumber INT,
    tableid varchar(2000),
	whereclause varchar(2000),
    columnid varchar(2000)
    );
-- Table paramlistitem
INSERT @ColumnsToUpdate (rownumber, tableid, whereclause, columnid) values (0, 'pli', 'paramlistitem pli JOIN paramlist pl ON pli.paramlistid = pl.paramlistid AND pli.paramlistversionid = pl.paramlistversionid AND pli.variantid = pl.variantid AND pl.securitydepartment = ''S-NL6-SN-0001''', 'displayunits');
-- Table specparamitems
INSERT @ColumnsToUpdate (rownumber, tableid, whereclause, columnid) values (1, 'spi', 'specparamitems spi JOIN spec s ON spi.specid = s.specid AND spi.specversionid = s.specversionid AND s.securitydepartment = ''S-NL6-SN-0001''', 'spi.unitsid');
-- Table specparamlimits
INSERT @ColumnsToUpdate (rownumber, tableid, whereclause,columnid) values (2, 'spl','specparamlimits spl JOIN spec s ON spl.specid = s.specid AND spl.specversionid = s.specversionid AND s.securitydepartment = ''S-NL6-SN-0001''', 'spl.unitsid');
-- Table sdidataitem
INSERT @ColumnsToUpdate (rownumber, tableid, whereclause, columnid) values (3, 'sdi', 'sdidataitem sdi JOIN sdidata sd ON sd.sdcid = sdi.sdcid AND sd.paramlistid = sdi.paramlistid AND sd.paramlistversionid = sdi.paramlistversionid AND sd.variantid = sdi.variantid AND sd.securitydepartment = ''S-NL6-SN-0001''', 'sdi.displayunits');

-- Table sdidataitem
--INSERT @ColumnsToUpdate (rownumber, tableid, whereclause, columnid) values (?, 'sdi', 'sdidataitem sdi JOIN sdidata sd ON sd.sdcid = sdi.sdcid AND sd.paramlistid = sdi.paramlistid AND sd.paramlistversionid = sdi.paramlistversionid AND sd.variantid = sdi.variantid AND sd.securitydepartment = ''S-NL6-SN-0001''', 'sdi.enteredunits');
-- Table sdidataitemspec
--INSERT @ColumnsToUpdate (rownumber, tableid, whereclause, columnid) values (?, 'sdi', 'sdidataitemspec sdi JOIN sdidata sd ON sd.sdcid = sdi.sdcid AND sd.paramlistid = sdi.paramlistid AND sd.paramlistversionid = sdi.paramlistversionid AND sd.variantid = sdi.variantid AND sd.securitydepartment = ''S-NL6-SN-0001''', 'enteredunits');
-- Table paramlimits
--INSERT @ColumnsToUpdate (rownumber, tableid, whereclause, columnid) values (?, 'pll', 'paramlimits pll JOIN paramlist pl ON pll.paramlistid = pl.paramlistid AND pll.paramlistversionid = pl.paramlistversionid AND pll.variantid = pl.variantid AND pl.securitydepartment = ''S-NL6-SN-0001''', 'unitsid');

DECLARE @unitsidtochange varchar(2000);
DECLARE @newunitsid varchar(2000);
DECLARE @tableid varchar(2000);
DECLARE @whereclause varchar(2000);
DECLARE @columnid varchar(2000);
DECLARE @updatesql varchar(2000);

DECLARE @i_UnitsToUpdate INT =0;
DECLARE @j_ColumnsToUpdate INT =0;
DECLARE @v_countUnitsToUpdate INT=0;
DECLARE @v_countColumnsToUpdate INT=0;

--Nb table to update
SELECT @v_countColumnsToUpdate= Count(*) FROM @ColumnsToUpdate;
--NB value to update
SELECT @v_countUnitsToUpdate= Count(*) FROM @UnitsToUpdate;

-- loop on Values to Change
WHILE @i_UnitsToUpdate < @v_countUnitsToUpdate BEGIN
    -- set variable : unitsid to change and new unitsid to update
    SELECT @unitsidtochange = unitsidtochange, @newunitsid = newunitsid FROM @UnitsToUpdate WHERE rownumber=@i_UnitsToUpdate;
    -- loop on table for updating column value
    WHILE @j_ColumnsToUpdate < @v_countColumnsToUpdate BEGIN
         -- set variable : table and column to update
		Print 'table and column to update ';
        SELECT @tableid = tableid, @columnid = columnid, @whereclause=whereclause FROM @ColumnsToUpdate WHERE rownumber=@j_ColumnsToUpdate;
		Print 'UPDATE ' + @tableid + ' set ' + @columnid + ' = ''' + @newunitsid + ''' FROM '+ @whereclause +' AND ' + @columnid + ' = ''' + @unitsidtochange + '''';
        -- set variable UpdateSQL
        SET @updatesql = 'UPDATE ' + @tableid + ' set ' + @columnid + ' = ''' + @newunitsid + ''' FROM '+ @whereclause +' AND ' + @columnid + ' = ''' + @unitsidtochange + '''';
		-- execute the SQL statement
        EXECUTE(@updatesql);
        -- increment index for loop ColumnsToUpdate
        SET @j_ColumnsToUpdate = @j_ColumnsToUpdate + 1;
    END
    SET @j_ColumnsToUpdate = 0;
    -- increment index for loop UnitsToUpdate
    SET @i_UnitsToUpdate = @i_UnitsToUpdate + 1;
END