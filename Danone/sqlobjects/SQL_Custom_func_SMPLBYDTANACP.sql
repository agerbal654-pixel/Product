/****** Object:  UserDefinedFunction [dbo].[SMPLBYDTANACP]    Script Date: 06/08/2021 12:49:36 ******/
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
CREATE OR ALTER   FUNCTION [dbo].[SMPLBYDTANACP] (
    @start_dt VARCHAR(max),
    @end_dt VARCHAR(max),
    @analysis VARCHAR(max),
    @controlpoints VARCHAR(max),
    @connection_id VARCHAR(max)) RETURNS VARCHAR(max)    
BEGIN
	DECLARE @SoloRow VARCHAR(50)
	DECLARE @output  VARCHAR(max) = ''
     
   
	IF (isnull(LEN(@start_dt), 0)!=0 AND isnull(LEN(@end_dt), 0)!=0 AND isnull(LEN(@analysis), 0)!=0 AND isnull(LEN(@controlpoints), 0)!=0)          
		BEGIN
			IF LEN(@analysis)>0
			BEGIN -- @analysis not empty
				IF LEN(@controlpoints)>0 
					BEGIN -- @analysis and @controlpoints not empty
						IF (LEN(@start_dt)>0)
							BEGIN -- @analysis, @controlpoints and @start_dt not empty
								IF (LEN(@end_dt)>0) 
									-- @analysis, @controlpoints, @start_dt and @end_dt not empty
									DECLARE c_emp CURSOR  FOR 
										SELECT s_sampleid  
										FROM s_sample sa 
											JOIN sdidata sdi ON sdi.keyid1 = sa.s_sampleid AND sdi.sdcid = 'Sample' -- @analysis not empty
										WHERE 
											sdi.paramlistid = @analysis -- @analysis not empty
											AND sa.samplepointid IN (REPLACE(@controlpoints, '%3B', ',')) -- @controlpoints not empty
											AND (sa.u_sampling_dt IS NOT NULL AND convert( date, sa.u_sampling_dt, 1) >= convert( date,convert(date, @start_dt ,20), 1)) -- @start_dt not empty 
											AND (sa.u_sampling_dt IS NOT NULL AND convert( date, sa.u_sampling_dt, 1) < dateadd(day, 1, convert( date,convert(date, @end_dt ,20),1) )) -- @end_dt not empty
								ELSE -- @analysis, @controlpoints and @start_dt not empty but @end_dt is empty
									DECLARE c_emp CURSOR  FOR 
										SELECT s_sampleid  
										FROM s_sample sa 
											JOIN sdidata sdi ON sdi.keyid1 = sa.s_sampleid AND sdi.sdcid = 'Sample' -- @analysis not empty
										WHERE 
											sdi.paramlistid = @analysis -- @analysis not empty
											AND sa.samplepointid IN (REPLACE(@controlpoints, '%3B', ',')) -- @controlpoints not empty
											AND (sa.u_sampling_dt IS NOT NULL AND convert( date, sa.u_sampling_dt, 1) >= convert( date,convert(date, @start_dt ,20), 1)) -- @start_dt not empty 
							end -- @analysis, @controlpoints and @start_dt not empty
						ELSE -- @analysis and @controlpoints not empty but @start_dt is empty
							BEGIN
								IF (LEN(@end_dt)>0)
									-- @analysis, @controlpoints and @end_dt not empty but @start_dt is empty
									DECLARE c_emp CURSOR  FOR 
										SELECT s_sampleid  
										FROM s_sample sa 
											JOIN sdidata sdi ON sdi.keyid1 = sa.s_sampleid AND sdi.sdcid = 'Sample' -- @analysis not empty
										WHERE 
											sdi.paramlistid = @analysis -- @analysis not empty
											AND sa.samplepointid IN (REPLACE(@controlpoints, '%3B', ',')) -- @controlpoints not empty 
											AND (sa.u_sampling_dt IS NOT NULL AND convert( date, sa.u_sampling_dt, 1) < dateadd(day, 1, convert( date,convert(date, @end_dt ,20),1) )) -- @end_dt not empty
								ELSE -- @analysis, @controlpoints and @end_dt not empty But @start_dt and @end_dt are empty
									DECLARE c_emp CURSOR  FOR 
										SELECT s_sampleid  
										FROM s_sample sa 
											JOIN sdidata sdi ON sdi.keyid1 = sa.s_sampleid AND sdi.sdcid = 'Sample' -- @analysis not empty
										WHERE 
											sdi.paramlistid = @analysis -- @analysis not empty
											AND sa.samplepointid IN (REPLACE(@controlpoints, '%3B', ',')) -- @controlpoints not empty
							END -- @analysis and @controlpoints not empty but @start_dt is empty
					end -- @analysis and @controlpoints not empty
				else -- @analysis not empty but @controlpoints is empty
					BEGIN
						IF (LEN(@start_dt)>0)
							BEGIN-- @analysis and @start_dt not empty but @controlpoints is empty
								IF (LEN(@end_dt)>0)
									-- @analysis, @start_dt and @end_dt not empty but @controlpoints is empty
									DECLARE c_emp CURSOR  FOR 
										SELECT s_sampleid  
										FROM s_sample sa 
											JOIN sdidata sdi ON sdi.keyid1 = sa.s_sampleid AND sdi.sdcid = 'Sample' -- @analysis not empty
										WHERE 
											sdi.paramlistid = @analysis -- @analysis not empty
											AND (sa.u_sampling_dt IS NOT NULL AND convert( date, sa.u_sampling_dt, 1) >= convert( date,convert(date, @start_dt ,20), 1)) -- @start_dt not empty 
											AND (sa.u_sampling_dt IS NOT NULL AND convert( date, sa.u_sampling_dt, 1) < dateadd(day, 1, convert( date,convert(date, @end_dt ,20),1) )) -- @end_dt not empty
								ELSE -- @analysis and @start_dt are not empty but @controlpoints and @end_dt are empty
									DECLARE c_emp CURSOR  FOR 
										SELECT s_sampleid  
										FROM s_sample sa 
											JOIN sdidata sdi ON sdi.keyid1 = sa.s_sampleid AND sdi.sdcid = 'Sample' -- @analysis not empty
										WHERE 
											sdi.paramlistid = @analysis -- @analysis not empty
											AND (sa.u_sampling_dt IS NOT NULL AND convert( date, sa.u_sampling_dt, 1) >= convert( date,convert(date, @start_dt ,20), 1)) -- @start_dt not empty
							END-- @analysis and @start_dt not empty but @controlpoints is empty
						ELSE -- @analysis not empty but @controlpoints and @start_dt are empty
							BEGIN
								IF (LEN(@end_dt)>0)
									-- @analysis and @end_dt not empty but @controlpoints and @start_dt are empty
									DECLARE c_emp CURSOR  FOR 
										SELECT s_sampleid  
										FROM s_sample sa 
											JOIN sdidata sdi ON sdi.keyid1 = sa.s_sampleid AND sdi.sdcid = 'Sample' -- @analysis not empty
										WHERE 
											sdi.paramlistid = @analysis -- @analysis not empty
											AND (sa.u_sampling_dt IS NOT NULL AND convert( date, sa.u_sampling_dt, 1) < dateadd(day, 1, convert( date,convert(date, @end_dt ,20),1) )) -- @end_dt not empty
								ELSE -- @analysis is not empty but @controlpoints, @start_dt and @end_dt are empty
									DECLARE c_emp CURSOR  FOR 
										SELECT s_sampleid  
										FROM s_sample sa 
											JOIN sdidata sdi ON sdi.keyid1 = sa.s_sampleid AND sdi.sdcid = 'Sample' -- @analysis not empty
										WHERE 
											sdi.paramlistid = @analysis -- @analysis not empty
							END -- @analysis not empty but @controlpoints and @start_dt are empty
					END -- @analysis not empty but --@analysis is empty empty
			end -- @analysis not empty
			ELSE--@analysis is empty
				BEGIN
					IF LEN(@controlpoints)>0
						BEGIN --@controlpoints is not empty but @analysis is empty
							IF LEN(@start_dt)>0
								BEGIN --@controlpoints and @start_dt are not empty but @analysis is empty
									IF LEN(@end_dt)>0 
										DECLARE c_emp CURSOR  FOR --@controlpoints, @start_dt and @end_dt are not empty but @analysis is empty
										SELECT s_sampleid  
										FROM s_sample sa 
										WHERE 
											sa.samplepointid IN (REPLACE(@controlpoints, '%3B', ',')) -- @controlpoints not empty
											AND (sa.u_sampling_dt IS NOT NULL AND convert( date, sa.u_sampling_dt, 1) >= convert( date,convert(date, @start_dt ,20), 1)) -- @start_dt not empty 
											AND (sa.u_sampling_dt IS NOT NULL AND convert( date, sa.u_sampling_dt, 1) < dateadd(day, 1, convert( date,convert(date, @end_dt ,20),1) )) -- @end_dt not empty
									ELSE --@controlpoints and @start_dt are not empty but @analysis and @end_dt are empty
										DECLARE c_emp CURSOR  FOR 
										SELECT s_sampleid  
										FROM s_sample sa 
										WHERE 
											sa.samplepointid IN (REPLACE(@controlpoints, '%3B', ',')) -- @controlpoints not empty
											AND (sa.u_sampling_dt IS NOT NULL AND convert( date, sa.u_sampling_dt, 1) >= convert( date,convert(date, @start_dt ,20), 1)) -- @start_dt not empty
								END --@controlpoints and @start_dt are not empty but @analysis is empty
							ELSE --@controlpoints is not empty but @analysis and @start_dt are empty
								BEGIN
									IF LEN(@end_dt)>0
										DECLARE c_emp CURSOR  FOR --@controlpoints and @end_dt are not empty but @analysis and @start_dt are empty
										SELECT s_sampleid  
										FROM s_sample sa 
										WHERE 
											sa.samplepointid IN (REPLACE(@controlpoints, '%3B', ',')) -- @controlpoints not empty
											AND (sa.u_sampling_dt IS NOT NULL AND convert( date, sa.u_sampling_dt, 1) < dateadd(day, 1, convert( date,convert(date, @end_dt ,20),1) )) -- @end_dt not empty
									ELSE --@controlpoints is not empty but @analysis, @start_dt and @end_dt are empty
										DECLARE c_emp CURSOR  FOR 
										SELECT s_sampleid  
										FROM s_sample sa 
										WHERE
											sa.samplepointid IN (REPLACE(@controlpoints, '%3B', ',')) -- @controlpoints not empty
								END --@controlpoints is not empty but @analysis and @start_dt are empty
						END--@controlpoints is not empty but @analysis is empty
					ELSE --@analysis and @controlpoints are empty
						BEGIN
							IF LEN(@start_dt)>0
								BEGIN --@start_dt is not empty but @analysis and @controlpoints is empty
									IF LEN(@end_dt)>0 
										DECLARE c_emp CURSOR  FOR --@start_dt and @end_dt are not empty but @analysis and @controlpoints are empty
										SELECT s_sampleid  
										FROM s_sample sa 
										WHERE 
											(sa.u_sampling_dt IS NOT NULL AND convert( date, sa.u_sampling_dt, 1) >= convert( date,convert(date, @start_dt ,20), 1)) -- @start_dt not empty 
											AND (sa.u_sampling_dt IS NOT NULL AND convert( date, sa.u_sampling_dt, 1) < dateadd(day, 1, convert( date,convert(date, @end_dt ,20),1) )) -- @end_dt not empty
									ELSE --@start_dt is not empty but @analysis, @controlpoints and @end_dt are empty
										DECLARE c_emp CURSOR  FOR 
										SELECT s_sampleid  
										FROM s_sample sa 
										WHERE 
											(sa.u_sampling_dt IS NOT NULL AND convert( date, sa.u_sampling_dt, 1) >= convert( date,convert(date, @start_dt ,20), 1)) -- @start_dt not empty
								END --@controlpoints and @start_dt are not empty but @analysis is empty
							ELSE -- @analysis, @controlpoints and @start_dt are empty
								BEGIN
									IF LEN(@end_dt)>0
										DECLARE c_emp CURSOR  FOR --@end_dt are not empty but @analysis, @controlpoints and @start_dt are empty
										SELECT s_sampleid  
										FROM s_sample sa 
										WHERE 
											(sa.u_sampling_dt IS NOT NULL AND convert( date, sa.u_sampling_dt, 1) < dateadd(day, 1, convert( date,convert(date, @end_dt ,20),1) )) -- @end_dt not empty
									--ELSE all params are empty
								END-- @analysis, @controlpoints and @start_dt are empty
						END --@analysis and @controlpoints are empty
				end--@analysis is empty
		end -- not all params are empty
		Else -- all params are empty  !!! not suposed to happen !!! check befor use for optimisation issue
			DECLARE c_emp CURSOR  FOR SELECT s_sampleid FROM s_sample sa
	

	-- Depending if the params were filled or not the right cursor has been declared
	open c_emp
	FETCH NEXT FROM c_emp INTO @soloRow
	SET @output=''

	WHILE @@FETCH_STATUS=0
		BEGIN
			fetch c_emp into @soloRow;
			IF (@output !='')
				SET @output = @output + ';' + @soloRow
			ELSE 
				SET @output = @soloRow
			FETCH NEXT FROM c_emp INTO @soloRow
		END
       CLOSE c_emp;
          
	RETURN  @output
END;