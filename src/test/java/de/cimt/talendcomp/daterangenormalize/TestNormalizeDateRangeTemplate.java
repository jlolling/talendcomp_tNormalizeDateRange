package de.cimt.talendcomp.daterangenormalize;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.file.Paths;

import org.junit.BeforeClass;
import org.junit.Test;

import de.jlo.talendcomp.javajet.JetComponent;
import de.jlo.talendcomp.javajet.mock.FakeConnection;
import de.jlo.talendcomp.javajet.mock.FakeMetadataTable;
import de.jlo.talendcomp.javajet.mock.FakeNode;
import de.jlo.talendcomp.javajet.mock.FakeProcess;

/**
 * Generates tNormalizeDateRange with and without flows.
 */
public class TestNormalizeDateRangeTemplate {

	private static JetComponent component;

	@BeforeClass
	public static void loadComponent() {
		component = JetComponent.load(Paths.get("src/main/components/tNormalizeDateRange"));
	}

	@Test
	public void testConnected() {
		FakeProcess job = new FakeProcess("testjob");
		FakeNode input = job.addNode(new FakeNode("tFixedFlowInput_1", "tFixedFlowInput"));
		input.setSchema(new FakeMetadataTable("tFixedFlowInput_1")
				.addColumn("id", "id_Integer", false)
				.addColumn("start_date", "id_Date")
				.addColumn("end_date", "id_Date"));
		FakeNode node = job.addNode(component.createNode("tNormalizeDateRange_1"));
		node.setSchema(new FakeMetadataTable("tNormalizeDateRange_1")
				.addColumn("id", "id_Integer", false)
				.addColumn("current_date", "id_Date"));
		node.setParam("DATE_RANGE_START_COLUMN", "start_date");
		node.setParam("DATE_RANGE_END_COLUMN", "end_date");
		node.setParam("CURRENT_DATE_COLUMN", "current_date");
		FakeNode output = job.addNode(new FakeNode("tLogRow_1", "tLogRow"));
		FakeConnection.connect(input, node, "row1");
		FakeConnection.connect(node, output, "row2");
		String begin = component.generate(JetComponent.BEGIN, node);
		String main = component.generate(JetComponent.MAIN, node);
		String end = component.generate(JetComponent.END, node);
		assertTrue(begin, begin.contains("int nb_line_in_tNormalizeDateRange_1 = 0;"));
		assertTrue(main, main.contains("tNormalizeDateRange_1.setDateRange(row1.start_date, row1.end_date);"));
		assertTrue(main, main.contains("row2.current_date = tNormalizeDateRange_1.getNextDate();"));
		assertTrue(main, main.contains("row2.id = row1.id;"));
		assertFalse(main, main.contains("row2.current_date = row1.current_date;"));
		assertTrue(end, end.contains("globalMap.put(\"tNormalizeDateRange_1_NB_LINE_IN\", nb_line_in_tNormalizeDateRange_1);"));
	}

	@Test
	public void testNotConnected() {
		FakeNode node = component.createNode("tNormalizeDateRange_1");
		String main = component.generate(JetComponent.MAIN, node);
		String end = component.generate(JetComponent.END, node);
		assertFalse(main, main.contains("nb_line_in_"));
		assertFalse(end, end.contains("nb_line_in_"));
	}

}
