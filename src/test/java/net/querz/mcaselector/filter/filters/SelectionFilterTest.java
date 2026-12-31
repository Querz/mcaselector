package net.querz.mcaselector.filter.filters;

import net.querz.mcaselector.filter.Comparator;
import net.querz.mcaselector.filter.RegionMatcher.MatchType;
import net.querz.mcaselector.util.point.Point2i;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SelectionFilterTest {

	@TempDir Path directory;

	@Test
	void matchesWholePartialAndAbsentRegions() throws IOException {
		checkRegions("-1;0\n0;0;3;1\n", MatchType.FULL, MatchType.NONE);
	}

	@Test
	void matchesWholePartialAndAbsentRegionsInInvertedSelection() throws IOException {
		checkRegions("inverted\n-1;0\n0;0;3;1\n", MatchType.NONE, MatchType.FULL);
	}

	private void checkRegions(String rows, MatchType listed, MatchType absent) throws IOException {
		Path csv = Files.writeString(directory.resolve("selection.csv"), rows);
		SelectionFilter filter = new SelectionFilter();
		filter.setFilterValue(csv.toString());
		assertEquals(listed, filter.matchesRegion(new Point2i(-1, 0)));
		assertEquals(MatchType.PARTIAL, filter.matchesRegion(new Point2i(0, 0)));
		assertEquals(absent, filter.matchesRegion(new Point2i(1, 0)));

		filter.setComparator(Comparator.NOT_EQUAL);
		assertEquals(absent, filter.matchesRegion(new Point2i(-1, 0)));
		assertEquals(MatchType.PARTIAL, filter.matchesRegion(new Point2i(0, 0)));
		assertEquals(listed, filter.matchesRegion(new Point2i(1, 0)));
	}
}
