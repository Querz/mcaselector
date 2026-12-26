package net.querz.mcaselector.filter;

import net.querz.mcaselector.util.exception.ParseException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FilterParserTest {

	@Test
	void statusFiltersRoundTripThroughQueryText() throws ParseException {
		String query = "Status = \"minecraft:structure_starts\" OR Status != \"'mod:custom_status'\"";
		String copied = new FilterParser(query).parse().toString();

		var filters = new FilterParser(copied).parse().getFilterValue();
		assertEquals("minecraft:structure_starts", filters.getFirst().getRawValue());
		assertEquals("'mod:custom_status'", filters.getLast().getRawValue());
	}
}
