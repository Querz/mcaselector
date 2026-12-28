package net.querz.mcaselector.overlay.overlays;

import com.google.gson.JsonParser;
import net.querz.mcaselector.io.mca.ChunkData;
import net.querz.mcaselector.io.mca.RegionChunk;
import net.querz.mcaselector.overlay.OverlayParser;
import net.querz.mcaselector.util.exception.ParseException;
import net.querz.mcaselector.util.point.Point2i;
import net.querz.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PathOverlayTest {

	@Test
	void rejectsOverflowingIndicesWithoutUsingTheParent() {
		CompoundTag tag = new CompoundTag();
		tag.putInt("value", 76);
		RegionChunk chunk = new RegionChunk(new Point2i(0, 0));
		chunk.setData(tag);
		ChunkData data = new ChunkData(chunk, null, null, false);

		PathOverlay overlay = new PathOverlay();
		assertFalse(overlay.setMultiValuesString("region/value/[2147483648]"));
		assertEquals(0, overlay.parseValue(data));
		assertFalse(overlay.setMultiValuesString("region/value/[2147483648].size"));
		assertEquals(0, overlay.parseValue(data));
		assertTrue(overlay.setMultiValuesString("region/value"));
		assertEquals(76, overlay.parseValue(data));

		PathOverlay saved = new PathOverlay();
		saved.readCustomJSON(JsonParser.parseString("""
			{"root":"region","path":["[2147483648]","value"]}
			""").getAsJsonObject());
		assertEquals(0, saved.parseValue(data));
	}

	@Test
	void overlayParserChecksIndicesEvenWhenTheBoundsAreValid() {
		for (String suffix : new String[]{"", ".size", "/key"}) {
			OverlayParser parser = new OverlayParser("Path", "0", "1", "region/list/[2147483648]" + suffix, 0, 1);
			assertThrows(ParseException.class, parser::parse);
		}
		OverlayParser parser = new OverlayParser("Path", "0", "1", "region/list/[2147483647].size", 0, 1);
		assertDoesNotThrow(parser::parse);
		assertDoesNotThrow(new OverlayParser("InhabitedTime", "0", "1", null, 0, 1)::parse);
	}
}
