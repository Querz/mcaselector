package net.querz.mcaselector.selection;

import net.querz.mcaselector.util.point.Point2i;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SelectionRadiusTest {

	@Test
	void rehashKeepsPartialRegionCentersAtTheirOriginalCoordinates() {
		Selection selection = new Selection();
		Point2i origin = new Point2i(-8, -8).regionToChunk();
		selection.addChunk(origin);
		selection.addChunk(origin.add(31, 31));

		selection.addRadius(128, null);

		assertTrue(selection.isChunkSelected(origin.add(31 + 128, 31)));
		assertTrue(selection.isChunkSelected(origin.add(31, 31 + 128)));
		assertFalse(selection.isChunkSelected(0, 0));
	}

	@Test
	void rehashKeepsFullRegionEdgesAtTheirOriginalCoordinates() {
		Selection selection = new Selection();
		Point2i region = new Point2i(-8, -8);
		Point2i origin = region.regionToChunk();
		selection.addRegion(region.asLong());

		selection.addRadius(128, null);

		assertTrue(selection.isChunkSelected(origin.add(31 + 128, 16)));
		assertTrue(selection.isChunkSelected(origin.add(15, 31 + 128)));
		assertFalse(selection.isChunkSelected(0, 0));
	}

	@Test
	void chunksAddedInAnAdjacentRegionDoNotBecomeCenters() {
		Selection selection = new Selection();
		selection.addChunk(new Point2i(31, 10));
		selection.addChunk(new Point2i(32, 20));

		selection.addRadius(1, null);

		assertEquals(10, selection.count());
		assertFalse(selection.isChunkSelected(33, 10));
		assertFalse(selection.isChunkSelected(30, 20));
	}

	@Test
	void boundsStillRestrictAddedChunks() {
		Selection selection = new Selection();
		selection.addChunk(new Point2i(-1, 0));
		Selection bounds = new Selection();
		bounds.addChunk(new Point2i(-1, 0));
		bounds.addChunk(new Point2i(0, 0));

		selection.addRadius(2, bounds);

		assertEquals(2, selection.count());
		assertTrue(selection.isChunkSelected(0, 0));
	}
}
