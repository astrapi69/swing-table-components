/**
 * The MIT License
 *
 * Copyright (C) 2021 Asterios Raptis
 *
 * Permission is hereby granted, free of charge, to any person obtaining
 * a copy of this software and associated documentation files (the
 * "Software"), to deal in the Software without restriction, including
 * without limitation the rights to use, copy, modify, merge, publish,
 * distribute, sublicense, and/or sell copies of the Software, and to
 * permit persons to whom the Software is furnished to do so, subject to
 * the following conditions:
 *
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
 * EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF
 * MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE
 * LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION
 * OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION
 * WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package io.github.astrapi69.swing.table.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javax.swing.JTable;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The unit test class for the class {@link GenericTableModel}: whatever changes the rows tells the
 * table, which keeps its size, its scroll bar and its selection until it is told
 */
public class GenericTableModelTest
{

	/**
	 * Creates a model with one column that shows the rows themselves
	 *
	 * @param rows
	 *            the rows
	 * @return the new model
	 */
	private static GenericTableModel<String> newModel(final List<String> rows)
	{
		return new GenericTableModel<>(rows)
		{
			private static final long serialVersionUID = 1L;

			@Override
			public int getColumnCount()
			{
				return 1;
			}

			@Override
			public Object getValueAt(final int rowIndex, final int columnIndex)
			{
				return get(rowIndex);
			}
		};
	}

	/**
	 * The new rows of a model that had two
	 *
	 * @return the name of the case and the rows
	 */
	static Stream<Arguments> newRows()
	{
		return Stream.of(Arguments.of("more rows than before", List.of("a", "b", "c")),
			Arguments.of("as many other rows", List.of("c", "d")),
			Arguments.of("no rows", List.of()));
	}

	/**
	 * Test that {@link GenericTableModel#setData(List)} tells the listeners, and that the model has
	 * the new rows by then
	 *
	 * @param caseName
	 *            the name of the case
	 * @param rows
	 *            the new rows
	 */
	@ParameterizedTest(name = "{0}")
	@MethodSource("newRows")
	public void testSetDataTellsTheListeners(final String caseName, final List<String> rows)
	{
		final GenericTableModel<String> model = newModel(List.of("a", "b"));
		final List<List<String>> told = new ArrayList<>();
		model.addTableModelListener(event -> told.add(List.copyOf(model.getData())));

		model.setData(rows);

		assertFalse(told.isEmpty(), "nobody was told");
		assertEquals(rows, told.getLast());
		assertSame(rows, model.getData(), "the model holds the list it was given");
	}

	/**
	 * Test that a table forgets the chosen row when its rows are replaced
	 */
	@Test
	public void testSetDataTakesTheSelectionOfTheTableAway()
	{
		final GenericTableModel<String> model = newModel(List.of("a", "b"));
		final JTable table = new JTable(model);
		table.setRowSelectionInterval(1, 1);

		model.setData(List.of("c"));

		assertEquals(-1, table.getSelectedRow());
	}

	/**
	 * Test that {@link GenericTableModel#replaceWith(List)} keeps the rows when it is given the
	 * list the model holds, which is the caller's own after {@link GenericTableModel#setData(List)}
	 */
	@Test
	public void testReplaceWithTheListTheModelHolds()
	{
		final List<String> rows = new ArrayList<>(List.of("a", "b"));
		final GenericTableModel<String> model = newModel(List.of());
		model.setData(rows);

		model.replaceWith(rows);

		assertEquals(List.of("a", "b"), model.getData());
		assertEquals(List.of("a", "b"), rows, "the caller's list");
	}

	/**
	 * Test that the listeners never see the model between the old and the new rows
	 */
	@Test
	public void testReplaceWithTellsTheListenersOnce()
	{
		final GenericTableModel<String> model = newModel(List.of("a", "b"));
		final List<List<String>> told = new ArrayList<>();
		model.addTableModelListener(event -> told.add(List.copyOf(model.getData())));

		model.replaceWith(List.of("c", "d"));

		assertEquals(List.of(List.of("c", "d")), told);
	}
}
