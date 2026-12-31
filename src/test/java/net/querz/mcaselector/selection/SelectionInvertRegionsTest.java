package net.querz.mcaselector.selection;

import net.querz.mcaselector.util.point.Point2i;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SelectionInvertRegionsTest {

	// one chunk in every third region, the other regions are fully selected
	private static Selection mixedSelection(int size) {
		Selection selection = new Selection();
		for (int x = 0; x < size; x++) {
			for (int z = 0; z < size; z++) {
				Point2i region = new Point2i(x, z);
				if ((x * size + z) % 3 == 0) {
					selection.addChunk(region.regionToChunk());
				} else {
					selection.addRegion(region.asLong());
				}
			}
		}
		return selection;
	}

	@Test
	void invertsEveryRegionOfALargeSelection() {
		for (int size = 1; size <= 40; size++) {
			Selection selection = mixedSelection(size);
			selection.invertAll();

			for (int x = 0; x < size; x++) {
				for (int z = 0; z < size; z++) {
					Point2i region = new Point2i(x, z);
					Point2i first = region.regionToChunk();
					boolean partial = (x * size + z) % 3 == 0;
					String message = "size " + size + ", region " + region;
					assertFalse(selection.isChunkSelected(first), message);
					assertEquals(partial, selection.isChunkSelected(first.add(1)), message);
				}
			}
			assertEquals((size * size + 2) / 3 * 1023, selection.count(), "size " + size);
		}
	}

	@Test
	void removesAllFullySelectedRegions() {
		Selection selection = new Selection();
		for (int x = 0; x < 100; x++) {
			selection.addRegion(new Point2i(x, 0).asLong());
		}
		selection.invertAll();

		assertTrue(selection.isEmpty());
	}

	@Test
	void invertsASinglePartialRegion() {
		Selection selection = new Selection();
		selection.addChunk(new Point2i(0, 0));
		selection.invertAll();

		assertFalse(selection.isChunkSelected(0, 0));
		assertTrue(selection.isChunkSelected(31, 31));
		assertFalse(selection.isChunkSelected(32, 0));
		assertEquals(1023, selection.count());
	}

	@Test
	void mergesLargeInvertedSelections() {
		for (int size = 1; size <= 40; size++) {
			// both select everything except the first chunk of each of their regions
			Selection selection = new Selection();
			Selection other = new Selection();
			selection.setInverted(true);
			other.setInverted(true);
			for (int x = 0; x < size; x++) {
				for (int z = 0; z < size; z++) {
					Point2i region = new Point2i(x, z);
					selection.removeChunk(region.regionToChunk());
					if ((x * size + z) % 3 == 0) {
						other.removeChunk(region.regionToChunk());
					}
				}
			}
			selection.merge(other);

			for (int x = 0; x < size; x++) {
				for (int z = 0; z < size; z++) {
					Point2i region = new Point2i(x, z);
					boolean excludedByBoth = (x * size + z) % 3 == 0;
					assertEquals(!excludedByBoth, selection.isChunkSelected(region.regionToChunk()), "size " + size + ", region " + region);
				}
			}
		}
	}
}
