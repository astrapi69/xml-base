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
package io.github.astrapi69.xml.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

/**
 * The unit test class for the schema and the parser a caller gives to
 * {@link DocumentBuilderFactoryInitializer}
 */
class GivenSchemaAndParserTest
{

	private static final String APACHE_XERCES = "org.apache.xerces.jaxp.DocumentBuilderFactoryImpl";

	private static final String SCHEMA = """
		<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
		  <xs:element name="amount" type="xs:integer"/>
		</xs:schema>
		""";

	private static final String VALID = "<amount>5</amount>";

	private static final String INVALID = "<amount>five</amount>";

	@TempDir
	Path folder;

	private String schema;

	@BeforeEach
	void writeTheSchema() throws IOException
	{
		schema = Files.writeString(folder.resolve("amount.xsd"), SCHEMA).toUri().toString();
	}

	private static String read(final DocumentBuilder builder, final String xml)
		throws SAXException, IOException
	{
		builder.setErrorHandler(new DefaultHandler()
		{
			@Override
			public void error(final SAXParseException exception) throws SAXException
			{
				throw exception;
			}
		});
		return builder.parse(new InputSource(new StringReader(xml))).getDocumentElement()
			.getTextContent();
	}

	private static void assertValidates(final DocumentBuilder builder) throws Exception
	{
		assertEquals("5", read(builder, VALID));
		assertThrows(SAXParseException.class, () -> read(builder, INVALID));
	}

	@Test
	void aBuilderForASchema_validates() throws Exception
	{
		assertValidates(DocumentBuilderFactoryInitializer.newDocumentBuilder(schema));
	}

	@ParameterizedTest
	@ValueSource(booleans = { true, false })
	void aFactoryForASchema_keepsTheFlagForTheNamespaces(final boolean namespaceAwareness)
	{
		assertEquals(namespaceAwareness,
			DocumentBuilderFactoryInitializer.newDocumentBuilderFactory(schema,
				XMLConstants.W3C_XML_SCHEMA_NS_URI, null, namespaceAwareness, true)
				.isNamespaceAware());
	}

	@Test
	void aFactoryForASchemaAndItsLanguage_validates() throws Exception
	{
		assertValidates(DocumentBuilderFactoryInitializer
			.newDocumentBuilderFactory(schema, XMLConstants.W3C_XML_SCHEMA_NS_URI, null, true, true)
			.newDocumentBuilder());
	}

	@Test
	void aMissingSchema_isNamedInTheException()
	{
		final String missing = folder.resolve("missing.xsd").toUri().toString();

		final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
			() -> DocumentBuilderFactoryInitializer.newDocumentBuilderFactory(missing));

		assertTrue(thrown.getMessage().contains(missing), thrown.getMessage());
		assertInstanceOf(SAXException.class, thrown.getCause());
	}

	@Test
	void aNamedParser_reads() throws Exception
	{
		final DocumentBuilderFactory factory = DocumentBuilderFactoryInitializer
			.newDocumentBuilderFactory(null, null, APACHE_XERCES, true, false);

		assertEquals(APACHE_XERCES, factory.getClass().getName());
		assertEquals("5", read(factory.newDocumentBuilder(), VALID));
	}

	@Test
	void aNamedParserWithASchema_validates() throws Exception
	{
		assertValidates(DocumentBuilderFactoryInitializer.newDocumentBuilderFactory(schema,
			XMLConstants.W3C_XML_SCHEMA_NS_URI, APACHE_XERCES, true, true).newDocumentBuilder());
	}

	@Test
	void aNamedParserWithoutFeatures_isNamedInTheException()
	{
		final String name = WithoutFeatures.class.getName();

		final IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
			() -> DocumentBuilderFactoryInitializer.newDocumentBuilderFactory(null, null, name,
				true, false));

		assertTrue(thrown.getMessage().contains(name), thrown.getMessage());
		assertInstanceOf(ParserConfigurationException.class, thrown.getCause());
	}

	/**
	 * A parser that knows no feature and no attribute
	 */
	public static class WithoutFeatures extends DocumentBuilderFactory
	{

		@Override
		public DocumentBuilder newDocumentBuilder() throws ParserConfigurationException
		{
			throw new ParserConfigurationException();
		}

		@Override
		public void setAttribute(final String name, final Object value)
		{
			throw new IllegalArgumentException(name);
		}

		@Override
		public Object getAttribute(final String name)
		{
			throw new IllegalArgumentException(name);
		}

		@Override
		public void setFeature(final String name, final boolean value)
			throws ParserConfigurationException
		{
			throw new ParserConfigurationException(name);
		}

		@Override
		public boolean getFeature(final String name) throws ParserConfigurationException
		{
			throw new ParserConfigurationException(name);
		}
	}

}
