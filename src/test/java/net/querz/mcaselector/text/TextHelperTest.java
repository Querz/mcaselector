package net.querz.mcaselector.text;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TextHelperTest {

	@Test
	void parseDurationAvoidsIntOverflowAndQuotesMatchedElements() {
		assertEquals(3153600000L, TextHelper.parseDuration("100 years"));
		assertEquals(31536005L, TextHelper.parseDuration("1 year 5 seconds"));
		assertEquals(3661L, TextHelper.parseDuration("1+h 1.min 1.s"));
	}
}
