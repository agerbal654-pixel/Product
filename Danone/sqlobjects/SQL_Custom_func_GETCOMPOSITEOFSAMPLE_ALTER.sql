ALTER FUNCTION [dbo].[GETCOMPOSITEOFSAMPLE] (@sampleid_input VARCHAR(40)) RETURNS VARCHAR(max)
AS
BEGIN
DECLARE c_emp CURSOR FOR select compositelink.compositeid from u_samplelinked compositelink where compositelink.sampleid=@sampleid_input group by compositelink.compositeid order by compositelink.compositeid ASC;
DECLARE @er nvarchar;
DECLARE @composite VARCHAR(MAX);
DECLARE @composites VARCHAR(MAX);
DECLARE @n int

    OPEN c_emp
	SET @n=0
	SET @composites=' '

	FETCH NEXT FROM c_emp INTO @composite

	WHILE @@FETCH_STATUS=0
	BEGIN
		IF (@composite != ' ')
			SET @composites = @composites + '<br>' + @composite
		ELSE
			SET @composites = @composite
		SET @n=@n+1
		FETCH c_emp INTO @composite;
	END
	close c_emp
	deallocate c_emp
	-- Add the T-SQL statements to compute the return value here
	IF @n=0
		SET @composites=''
	ELSE
		SET @composites=ltrim(substring(@composites, 6, len(@composites)))

	-- Return the result of the function
	RETURN @composites

END