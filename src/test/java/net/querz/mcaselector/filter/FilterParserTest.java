package net.querz.mcaselector.filter;

import net.querz.mcaselector.util.exception.ParseException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FilterParserTest {

	@ParameterizedTest
	@ValueSource(strings = {
			"Palette !intersects stone",
			"Biome !intersects plains",
			"Entities !intersects pig",
			"Structures !intersects mineshaft"
	})
	void parsesNegatedIntersection(String query) throws ParseException {
		var group = new FilterParser(query).parse();
		assertEquals(Comparator.INTERSECTS_NOT, group.getFilterValue().getFirst().getComparator());
	}
}
