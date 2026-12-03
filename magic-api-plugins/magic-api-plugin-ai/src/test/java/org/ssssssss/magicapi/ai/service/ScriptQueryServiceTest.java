package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScriptQueryServiceTest {

	@Test
	void acceptsReadonlySelect() {
		assertDoesNotThrow(() -> ScriptQueryService.checkReadOnly("return db.select('select id from t')"));
	}

	@Test
	void rejectsWriteStatements() {
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> ScriptQueryService.checkReadOnly(
						"var rows = db.select('select id from t');\nreturn db.update('delete from t where id = 1')"));
		assertTrue(ex.getMessage().contains("只允许查询") || ex.getMessage().contains("写入"));
	}

	@Test
	void rejectsEmptyScript() {
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> ScriptQueryService.checkReadOnly("   "));
		assertTrue(ex.getMessage().contains("不能为空"));
	}

	@Test
	void rejectsImport() {
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> ScriptQueryService.checkReadOnly(
						"import java.lang.Runtime;\nreturn db.select('select 1')"));
		assertTrue(ex.getMessage().contains("import") || ex.getMessage().contains("危险"));
	}

	@Test
	void rejectsReflection() {
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> ScriptQueryService.checkReadOnly(
						"var c = Class.forName('java.lang.Runtime');\nreturn db.select('select 1')"));
		assertTrue(ex.getMessage().contains("反射") || ex.getMessage().contains("危险"));
	}

	@Test
	void rejectsRuntimeEscape() {
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> ScriptQueryService.checkReadOnly(
						"Runtime.getRuntime().exec('id');\nreturn db.select('select 1')"));
		assertTrue(ex.getMessage().contains("危险") || ex.getMessage().contains("import"));
	}
}
