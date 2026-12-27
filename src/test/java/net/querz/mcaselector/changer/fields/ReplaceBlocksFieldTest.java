package net.querz.mcaselector.changer.fields;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReplaceBlocksFieldTest {

	@Test
	void quotedTargetStopsBeforeTheNextReplacement() {
		ReplaceBlocksField field = new ReplaceBlocksField();
		assertTrue(field.parseNewValue("'mod:a'='mod:b', 'mod:c'='mod:d'"));
		assertEquals(2, field.getNewValue().size());
		assertEquals("mod:b", field.getNewValue().get("mod:a").getName(1343));
		assertEquals("mod:d", field.getNewValue().get("mod:c").getName(1343));
	}

	@Test
	void quotedTargetCanHaveBlockEntityData() {
		ReplaceBlocksField field = new ReplaceBlocksField();
		assertTrue(field.parseNewValue("'mod:a'='mod:b';{id:\"mod:b\",value:42}"));
		var replacement = field.getNewValue().get("mod:a");
		assertEquals("mod:b", replacement.getName(1343));
		assertEquals(42, replacement.getTile().getInt("value"));
	}

	@Test
	void rejectsEmptyAndUnterminatedTargets() {
		ReplaceBlocksField field = new ReplaceBlocksField();
		assertFalse(field.parseNewValue("'mod:a'=''"));
		assertFalse(field.parseNewValue("'mod:a'='mod:b"));
	}
}
