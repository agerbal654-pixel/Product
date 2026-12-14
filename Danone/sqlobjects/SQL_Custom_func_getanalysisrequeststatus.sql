-- ================================================
-- Template generated from Template Explorer using:
-- Create Scalar Function (New Menu).SQL
--
-- Use the Specify Values for Template Parameters 
-- command (Ctrl-Shift-M) to fill in the parameter 
-- values below.
--
-- This block of comments will not be included in
-- the definition of the function.
-- ================================================
SET ANSI_NULLS ON
GO
SET QUOTED_IDENTIFIER ON
GO
-- =============================================
-- Author:		<Author,,Name>
-- Create date: <Create Date, ,>
-- Description:	<Description, ,>
-- =============================================
create or ALTER FUNCTION                 dbo.Getanalysisrequeststatus (@S_Requestid VARCHAR(50))
   RETURNs varchar(20)
BEGIN

	DECLARE @tot integer = 0
	DECLARE @sinitial integer = 0
	DECLARE @sconfirmed integer = 0
	DECLARE @sinprogress integer = 0
	DECLARE @scompleted integer = 0
	DECLARE @cancelled integer = 0
	DECLARE @ret varchar(20) = null
    
	DECLARE pilotid CURSOR  for
      SELECT requeststatus
        FROM S_Request
       WHERE U_Pilotrequestid = @S_Requestid
	OPEN pilotid
    DECLARE @soloRow as VARCHAR(10)
	fetch pilotid into @soloRow
	WHILE @@FETCH_STATUS=0
		BEGIN
			if @soloRow='Initial' 
				SET @sinitial = @sinitial+1
			if @soloRow='Confirmed' 
				SET @sconfirmed = @sconfirmed+1
			if @soloRow='InProgress' 
				SET @sinprogress = @sinprogress+1
			if @soloRow='Completed' 
				SET @scompleted = @scompleted+1
			if @soloRow='Cancelled' 
				SET @cancelled = @cancelled+1
		SET @tot = @tot+1
		fetch pilotid into @soloRow
	END
    CLOSE pilotid
	IF @tot = 0
		set @ret = null;
	else
		BEGIN
			if @tot = @sinitial 
				set @ret = 'Draft' 
			else
				BEGIN
					if @tot = @sconfirmed 
						set @ret = 'To Do'
					else 
						BEGIN
							if @tot = @scompleted 
								set @ret = 'Completed';
							else
								BEGIN
									if @tot = @cancelled 
										set @ret = 'Cancelled'
									else
										BEGIN
											if @sinprogress > 0
												set @ret = 'In Progress';
										END
								END
						END
				END 
		END
	RETURN @ret;
END;

GO

