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
package io.github.astrapi69.xml.node;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.w3c.dom.Document;

import io.github.astrapi69.xml.parser.DocumentFactory;

/**
 * The unit test class for the enum {@link NodeType}
 */
public class NodeTypeTest
{

	/**
	 * The value is the constant of {@link org.w3c.dom.Node}, the name is what
	 * {@link NodeType#getNodeType(short)} makes of it
	 */
	@ParameterizedTest(name = "{0} is {1}")
	@CsvSource({ "1, ATTRIBUTE_NODE", "2, CDATA_SECTION_NODE", "3, COMMENT_NODE",
			"4, DOCUMENT_FRAGMENT_NODE", "5, DOCUMENT_NODE", "6, DOCUMENT_TYPE_NODE",
			"7, ELEMENT_NODE", "8, ENTITY_NODE", "9, ENTITY_REFERENCE_NODE", "10, NOTATION_NODE",
			"11, PROCESSING_INSTRUCTION_NODE", "12, TEXT_NODE" })
	public void getNodeType_namesTheType(final short value, final NodeType expected)
	{
		assertEquals(expected, NodeType.getNodeType(value));
	}

	/**
	 * A value next to the range of the constants is no node type; 13 is the ordinal of
	 * {@link NodeType#UNDEFINED} itself
	 */
	@ParameterizedTest
	@ValueSource(shorts = { -1, 0, 13, 14 })
	public void getNodeType_isUndefined_whenTheValueIsNoConstant(final short value)
	{
		assertEquals(NodeType.UNDEFINED, NodeType.getNodeType(value));
	}

	/**
	 * Test method for {@link NodeType#getNodeType(org.w3c.dom.Node)} with nodes of a document
	 */
	@Test
	public void getNodeType_ofANode() throws Exception
	{
		final Document document = DocumentFactory.newDocument();
		assertEquals(NodeType.ATTRIBUTE_NODE, NodeType.getNodeType(document.createElement("a")));
		assertEquals(NodeType.COMMENT_NODE, NodeType.getNodeType(document.createTextNode("a")));
		assertEquals(NodeType.ENTITY_REFERENCE_NODE, NodeType.getNodeType(document));
	}

}
