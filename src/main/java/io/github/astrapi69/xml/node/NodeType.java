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

import org.w3c.dom.Node;

/**
 * The Enum NodeType is a helper enum class for determine the type of <code>org.w3c.dom.Node</code>
 * object
 */
public enum NodeType
{
	/**
	 * The node is an <code>Attr</code>.
	 */
	ATTRIBUTE_NODE,
	/**
	 * The node is a <code>CDATASection</code>.
	 */
	CDATA_SECTION_NODE,
	/**
	 * The node is a <code>Comment</code>.
	 */
	COMMENT_NODE,
	/**
	 * The node is a <code>DocumentFragment</code>.
	 */
	DOCUMENT_FRAGMENT_NODE,
	/**
	 * The node is a <code>Document</code>.
	 */
	DOCUMENT_NODE,
	/**
	 * The node is a <code>DocumentType</code>.
	 */
	DOCUMENT_TYPE_NODE,
	/**
	 * The node is an <code>Element</code>.
	 */
	ELEMENT_NODE,
	/**
	 * The node is an <code>Entity</code>.
	 */
	ENTITY_NODE,
	/**
	 * The node is an <code>EntityReference</code>.
	 */
	ENTITY_REFERENCE_NODE,
	/**
	 * The node is a <code>Notation</code>.
	 */
	NOTATION_NODE,
	/**
	 * The node is a <code>ProcessingInstruction</code>.
	 */
	PROCESSING_INSTRUCTION_NODE,
	/**
	 * The node is a <code>Text</code> node.
	 */
	TEXT_NODE,

	/** The UNDEFINED is a NullObject and is returned when nothing matches to the other one. */
	UNDEFINED;

	/**
	 * Gets the node type from the given node.
	 *
	 * @param node
	 *            the node
	 * @return the node type from the given node.
	 */
	public static NodeType getNodeType(final Node node)
	{
		return getNodeType(node.getNodeType());
	}

	/**
	 * Gets the node type from the given short value, which is one of the constants of {@link Node}.
	 *
	 * @param value
	 *            the short value.
	 * @return the node type, or {@link #UNDEFINED} if the value is none of the constants
	 */
	public static NodeType getNodeType(final short value)
	{
		return switch (value)
		{
			case Node.ATTRIBUTE_NODE -> ATTRIBUTE_NODE;
			case Node.CDATA_SECTION_NODE -> CDATA_SECTION_NODE;
			case Node.COMMENT_NODE -> COMMENT_NODE;
			case Node.DOCUMENT_FRAGMENT_NODE -> DOCUMENT_FRAGMENT_NODE;
			case Node.DOCUMENT_NODE -> DOCUMENT_NODE;
			case Node.DOCUMENT_TYPE_NODE -> DOCUMENT_TYPE_NODE;
			case Node.ELEMENT_NODE -> ELEMENT_NODE;
			case Node.ENTITY_NODE -> ENTITY_NODE;
			case Node.ENTITY_REFERENCE_NODE -> ENTITY_REFERENCE_NODE;
			case Node.NOTATION_NODE -> NOTATION_NODE;
			case Node.PROCESSING_INSTRUCTION_NODE -> PROCESSING_INSTRUCTION_NODE;
			case Node.TEXT_NODE -> TEXT_NODE;
			default -> UNDEFINED;
		};
	}

}
