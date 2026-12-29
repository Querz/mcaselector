package net.querz.mcaselector.selection;

import net.querz.mcaselector.util.point.Point2i;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class SelectionSubtractTest {

	private final Point2i region = new Point2i(0, 0);
	private final Point2i chunk = new Point2i(1, 1);
	private final Selection selection = new Selection();

	SelectionSubtractTest() {
		selection.addChunk(chunk);
		selection.setInverted(true);
	}

	@Test
	void subtractsWholeRegionFromInvertedSelection(@TempDir Path dir) throws IOException {
		Path csv = Files.writeString(dir.resolve("selection.csv"), "0;0\n");
		selection.subtract(Selection.readFromFile(csv.toFile()));

		assertFalse(selection.isAnyChunkInRegionSelected(region));
		assertFalse(selection.isChunkSelected(31, 31));
		assertTrue(selection.isChunkSelected(32, 0));
	}

	@Test
	void partialSelectionsCanExcludeTheEntireRegion() {
		Selection other = new Selection();
		other.addRegion(region.asLong());
		other.removeChunk(chunk);
		selection.subtract(other);

		assertFalse(selection.isAnyChunkInRegionSelected(region));
		assertTrue(selection.isChunkSelected(32, 0));
	}

	@Test
	void editingTheResultDoesNotChangeTheImportedSelection() {
		Selection other = new Selection();
		Point2i adjacent = new Point2i(32, 0);
		other.addChunk(adjacent);
		selection.subtract(other);
		assertFalse(selection.isChunkSelected(adjacent));

		selection.addChunk(adjacent);
		assertTrue(other.isChunkSelected(adjacent));
	}
}
