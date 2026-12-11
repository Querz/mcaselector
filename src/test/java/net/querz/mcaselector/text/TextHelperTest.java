package net.querz.mcaselector.text;

import net.querz.mcaselector.util.exception.ParseException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TextHelperTest {

	@Test
	void splitWithEscapingPreservesSingleCharSegmentsAndConsecutiveDelimiters() throws ParseException {
		assertArrayEquals(new String[]{"region", "x"}, TextHelper.splitWithEscaping("region/x", '/', '\\'));
		assertArrayEquals(new String[]{"x"}, TextHelper.splitWithEscaping("x", '/', '\\'));
		assertArrayEquals(new String[]{"a", "", "b"}, TextHelper.splitWithEscaping("a//b", '/', '\\'));
		assertArrayEquals(new String[]{"a/b", "c"}, TextHelper.splitWithEscaping("a\\/b/c", '/', '\\'));
		assertArrayEquals(new String[]{"a\\b", "c"}, TextHelper.splitWithEscaping("a\\\\b/c", '/', '\\'));
		assertThrows(ParseException.class, () -> TextHelper.splitWithEscaping("a\\", '/', '\\'));
	}
}
