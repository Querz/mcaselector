package net.querz.mcaselector.ui.dialog;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PackedArrayTest {

	@Test
	void spareBitsDontMoveEarlierFields() {
		long[] words = {0, 0, Long.MIN_VALUE};
		PackedArray fields = new PackedArray(words, 5, true);
		assertEquals(38, fields.size());
		fields.set(19, 31);
		fields.set(37, 31);
		assertArrayEquals(new long[]{0, 31L << 31, Long.MIN_VALUE | (31L << 57)}, words);
		assertEquals(31, fields.get(19));
		assertEquals(31, fields.get(37));
	}

	@Test
	void unsignedValuesAreBounded() {
		long[] words = {0};
		PackedArray fields = new PackedArray(words, 32, false);
		fields.set(0, 0xFFFF_FFFFL);
		assertEquals(0xFFFF_FFFFL, fields.get(0));
		assertThrows(IllegalArgumentException.class, () -> fields.set(0, 1L << 32));
		assertThrows(IllegalArgumentException.class, () -> fields.set(1, -1));
		assertThrows(IndexOutOfBoundsException.class, () -> fields.set(2, 0));
		assertEquals(0xFFFF_FFFFL, words[0]);
	}

	@Test
	void bitsOutsideTheEditedFieldArePreserved() {
		long[] original = {Long.MIN_VALUE, -1, 0x123456789abcdefL, 0, -123456789};
		for (int bits = 1; bits <= 32; bits++) {
			for (boolean overlapping : new boolean[]{true, false}) {
				PackedArray fields = new PackedArray(original.clone(), bits, overlapping);
				int start = 0;
				int row = 0;
				while (start + bits <= 64 * original.length) {
					if (!overlapping && start % 64 + bits > 64) {
						start += 64 - start % 64;
						continue;
					}
					long[] inverted = original.clone();
					long expected = 0;
					for (int i = 0; i < bits; i++) {
						int pos = start + i;
						expected |= ((original[pos / 64] >>> (pos % 64)) & 1) << i;
						inverted[pos / 64] ^= 1L << (pos % 64);
					}
					assertEquals(expected, fields.get(row));
					fields.set(row, expected ^ fields.maxValue());
					assertArrayEquals(inverted, fields.words());
					fields.set(row, expected);
					row++;
					start += bits;
				}
				assertEquals(row, fields.size());
				assertArrayEquals(original, fields.words());
			}
		}
	}
}
