package net.querz.mcaselector.version.java_1_17;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class HeightmapTest {

	@ParameterizedTest
	@ValueSource(ints = {7, 8, 9, 10, 11, 12})
	void packsAllColumnsWithoutCrossingWordBoundaries(int bits) {
		short[] heights = new short[256];
		long mask = (1L << bits) - 1;
		for (int i = 0; i < heights.length; i++) {
			heights[i] = (short) ((i * 31 + 3) & mask);
		}

		long[] packed = new ChunkFilter_21w06a.Heightmap().applyHeightMap(heights, bits);
		int perWord = Long.SIZE / bits;
		assertEquals(Math.ceilDiv(heights.length, perWord), packed.length);
		for (int i = 0; i < heights.length; i++) {
			int shift = (i % perWord) * bits;
			assertEquals(heights[i], (packed[i / perWord] >>> shift) & mask, "column " + i);
		}
		for (long word : packed) {
			if (perWord * bits < Long.SIZE) {
				assertEquals(0L, word >>> (perWord * bits), "padding must be zero");
			}
		}
	}
}
