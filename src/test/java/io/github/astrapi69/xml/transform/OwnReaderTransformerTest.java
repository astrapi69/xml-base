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
package io.github.astrapi69.xml.transform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.ErrorListener;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.URIResolver;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.sax.SAXSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.XMLFilterImpl;

import io.github.astrapi69.xml.parser.DocumentFactory;

/**
 * The unit test class for the class {@link OwnReaderTransformer}
 */
public class OwnReaderTransformerTest
{

	private static final String XML = "<root>inside</root>";

	private Transformer transformer;

	@BeforeEach
	void createTheTransformer() throws Exception
	{
		transformer = TransformerFactoryInitializer.newTransformer();
	}

	private String transform(final Source source) throws TransformerException
	{
		final StringWriter written = new StringWriter();
		transformer.transform(source, new StreamResult(written));
		return written.toString();
	}

	@Test
	void everyKindOfSource_isRead(@TempDir final Path folder) throws Exception
	{
		final Path file = Files.writeString(folder.resolve("root.xml"), XML);
		final Source[] sources = { new StreamSource(new StringReader(XML)),
				new StreamSource(new ByteArrayInputStream(XML.getBytes(StandardCharsets.UTF_8))),
				new StreamSource(file.toFile()),
				new SAXSource(new InputSource(new StringReader(XML))),
				new DOMSource(DocumentFactory.newDocument(XML)) };
		for (final Source source : sources)
		{
			assertTrue(transform(source).endsWith(XML), source.getClass().getName());
		}
	}

	@Test
	void theParserOfTheCaller_isUsed() throws Exception
	{
		final AtomicBoolean used = new AtomicBoolean();
		final XMLFilterImpl reader = new XMLFilterImpl(
			SAXParserFactory.newDefaultNSInstance().newSAXParser().getXMLReader())
		{
			@Override
			public void parse(final InputSource input) throws SAXException, IOException
			{
				used.set(true);
				super.parse(input);
			}
		};
		assertTrue(
			transform(new SAXSource(reader, new InputSource(new StringReader(XML)))).endsWith(XML));
		assertTrue(used.get());
	}

	@Test
	void anEmptySource_isAnEmptyDocument() throws Exception
	{
		assertFalse(transform(new StreamSource()).contains("<root"));
		assertFalse(transform(new SAXSource()).contains("<root"));
	}

	@Test
	void theOutputProperties_reachTheTransformer() throws Exception
	{
		transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
		assertEquals("yes", transformer.getOutputProperty(OutputKeys.OMIT_XML_DECLARATION));
		assertEquals(XML, transform(new StreamSource(new StringReader(XML))));

		final Properties outputProperties = new Properties();
		outputProperties.setProperty(OutputKeys.METHOD, "text");
		transformer.setOutputProperties(outputProperties);
		assertEquals("text", transformer.getOutputProperties().getProperty(OutputKeys.METHOD));
		assertEquals("inside", transform(new StreamSource(new StringReader(XML))));
	}

	@Test
	void theOtherSettings_reachTheTransformer()
	{
		final URIResolver resolver = (href, base) -> null;
		final ErrorListener listener = new ErrorListener()
		{
			@Override
			public void warning(final TransformerException exception)
			{
			}

			@Override
			public void error(final TransformerException exception)
			{
			}

			@Override
			public void fatalError(final TransformerException exception)
			{
			}
		};
		transformer.setURIResolver(resolver);
		transformer.setErrorListener(listener);
		transformer.setParameter("name", "value");
		assertSame(resolver, transformer.getURIResolver());
		assertSame(listener, transformer.getErrorListener());
		assertEquals("value", transformer.getParameter("name"));

		transformer.clearParameters();
		assertNull(transformer.getParameter("name"));

		transformer.reset();
		assertNull(transformer.getURIResolver());
	}

}
