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
package io.github.astrapi69.xml;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Stream;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

import io.github.astrapi69.xml.parser.DocumentBuilderFactoryInitializer;
import io.github.astrapi69.xml.parser.DocumentFactory;
import io.github.astrapi69.xml.parser.SchemaInitializer;
import io.github.astrapi69.xml.parser.ValidatorExtensions;
import io.github.astrapi69.xml.parser.ValidatorHandler;
import io.github.astrapi69.xml.sax.factory.ParserFactory;
import io.github.astrapi69.xml.transform.TransformerFactoryInitializer;
import io.github.astrapi69.xml.transform.dom.DOMResultFactory;
import io.github.astrapi69.xml.xpath.XPathExtensions;

/**
 * Every entry point that parses reads the xml it is given and nothing that this xml names
 */
public class ReadsOnlyItsSourcesTest
{

	private static final String FACTORY_KEY = "javax.xml.parsers.DocumentBuilderFactory";
	private static final String XERCES = "org.apache.xerces.jaxp.DocumentBuilderFactoryImpl";
	private static final String XSD_LANGUAGE = XMLConstants.W3C_XML_SCHEMA_NS_URI;
	private static final String XSD = """
		<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema">
		  <xs:element name="root" type="xs:string"/>
		</xs:schema>
		""";
	private static final String XSL = """
		<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
		  <xsl:output method="text"/>
		  %s
		</xsl:stylesheet>
		""";

	/**
	 * Reads a file with one of the entry points
	 */
	@FunctionalInterface
	interface Reading
	{
		/**
		 * Reads the given file
		 *
		 * @param xml
		 *            the file
		 * @return the root element
		 * @throws Exception
		 *             is thrown if the reading fails
		 */
		Node read(File xml) throws Exception;
	}

	@TempDir
	Path folder;
	private Path outside;

	@BeforeEach
	void writeTheOtherFile() throws Exception
	{
		outside = Files.writeString(folder.resolve("outside.txt"), "outside");
	}

	private File file(final String name, final String content) throws Exception
	{
		return Files.writeString(folder.resolve(name), content).toFile();
	}

	private File withEntity() throws Exception
	{
		return file("entity.xml", "<!DOCTYPE root [<!ENTITY part SYSTEM \"" + outside.toUri()
			+ "\">]><root>&part;</root>");
	}

	private File withParameterEntity() throws Exception
	{
		final File part = file("part.dtd", "<!ATTLIST root from CDATA \"outside\">");
		return file("parameter.xml", "<!DOCTYPE root [<!ENTITY % parts SYSTEM \"" + part.toURI()
			+ "\"> %parts;]><root>inside</root>");
	}

	private File withDtd() throws Exception
	{
		final File dtd = file("root.dtd",
			"<!ELEMENT root (#PCDATA)><!ATTLIST root from CDATA \"outside\">");
		return file("dtd.xml", "<!DOCTYPE root SYSTEM \"" + dtd.toURI() + "\"><root>inside</root>");
	}

	private File withInternalEntity() throws Exception
	{
		return file("internal.xml",
			"<!DOCTYPE root [<!ENTITY part \"inside\">]><root>&part;</root>");
	}

	private static Named<Reading> named(final String name, final Reading reading)
	{
		return Named.of(name, reading);
	}

	private static Node root(final DOMSource source)
	{
		return ((Document)source.getNode()).getDocumentElement();
	}

	static Stream<Named<Reading>> readings()
	{
		return Stream.of(
			named("DocumentFactory.newDocument(File)",
				xml -> DocumentFactory.newDocument(xml).getDocumentElement()),
			named("DocumentFactory.newDocument(String)",
				xml -> DocumentFactory.newDocument(Files.readString(xml.toPath()))
					.getDocumentElement()),
			named("DocumentFactory.newDocument(InputSource)",
				xml -> DocumentFactory.newDocument(new InputSource(xml.toURI().toString()))
					.getDocumentElement()),
			named("newDocumentBuilder(false)",
				xml -> DocumentBuilderFactoryInitializer.newDocumentBuilder(false).parse(xml)
					.getDocumentElement()),
			named("newDocumentBuilderFactory with the parser of the JDK",
				xml -> DocumentBuilderFactoryInitializer
					.newDocumentBuilderFactory(null, null, null, true, false).newDocumentBuilder()
					.parse(xml).getDocumentElement()),
			named("parse(File)",
				xml -> DocumentBuilderFactoryInitializer.parse(xml).getDocumentElement()),
			named("parse(File, ErrorHandler)",
				xml -> DocumentBuilderFactoryInitializer.parse(xml, new ValidatorHandler())
					.getDocumentElement()),
			named("newDOMSource(File)",
				xml -> root(DocumentBuilderFactoryInitializer.newDOMSource(xml))),
			named("newDOMSource(File, ErrorHandler)",
				xml -> root(
					DocumentBuilderFactoryInitializer.newDOMSource(xml, new ValidatorHandler()))),
			named("XPathExtensions.getNodeList(File, String)",
				xml -> XPathExtensions.getNodeList(xml, "/root").item(0)),
			named("XPathExtensions.getNodeList(String, String)", xml -> XPathExtensions
				.getNodeList(Files.readString(xml.toPath()), "/root").item(0)));
	}

	@ParameterizedTest
	@MethodSource("readings")
	void anExternalEntity_isRefused(final Reading reading) throws Exception
	{
		final File xml = withEntity();
		assertThrows(SAXException.class, () -> reading.read(xml));
	}

	@ParameterizedTest
	@MethodSource("readings")
	void anExternalParameterEntity_isRefused(final Reading reading) throws Exception
	{
		final File xml = withParameterEntity();
		assertThrows(SAXException.class, () -> reading.read(xml));
	}

	@ParameterizedTest
	@MethodSource("readings")
	void anExternalDtd_isNotLoaded(final Reading reading) throws Exception
	{
		final Element root = (Element)reading.read(withDtd());
		assertEquals("inside", root.getTextContent());
		assertFalse(root.hasAttribute("from"));
	}

	@ParameterizedTest
	@MethodSource("readings")
	void anInternalEntity_isRead(final Reading reading) throws Exception
	{
		assertEquals("inside", reading.read(withInternalEntity()).getTextContent());
	}

	@ParameterizedTest
	@ValueSource(booleans = { true, false })
	void aNamedParserWithoutTheJaxpAttributes_refusesADocumentType(final boolean validating)
		throws Exception
	{
		final DocumentBuilder builder = DocumentBuilderFactoryInitializer
			.newDocumentBuilderFactory(null, null, XERCES, true, validating).newDocumentBuilder();
		builder.setErrorHandler(new ValidatorHandler());
		for (final File xml : new File[] { withEntity(), withParameterEntity(), withDtd() })
		{
			assertThrows(SAXException.class, () -> builder.parse(xml));
		}
		assertEquals("inside", builder.parse(file("plain.xml", "<root>inside</root>"))
			.getDocumentElement().getTextContent());
	}

	@Test
	void aValidatingParserOfTheJdk_refusesAnExternalDtd() throws Exception
	{
		final File xml = withDtd();
		final DocumentBuilder builder = DocumentBuilderFactoryInitializer
			.newDocumentBuilderFactory(null, null, null, true, true).newDocumentBuilder();
		builder.setErrorHandler(new ValidatorHandler());
		assertThrows(SAXException.class, () -> builder.parse(xml));
	}

	@Test
	void theValidation_refusesAnExternalEntity() throws Exception
	{
		final File xsd = file("root.xsd", XSD);
		for (final File xml : new File[] { withEntity(), withParameterEntity() })
		{
			assertThrows(SAXParseException.class,
				() -> ValidatorExtensions.validateSchema(xsd, xml, new ValidatorHandler()));
			assertThrows(SAXParseException.class,
				() -> ValidatorExtensions.validateSchema(xsd.getPath(), xml.getPath()));
		}
	}

	@Test
	void theValidation_acceptsAnXmlWithAnExternalDtdWithoutLoadingIt() throws Exception
	{
		final File xsd = file("root.xsd", XSD);
		final File xml = withDtd();
		final ValidatorHandler handler = new ValidatorHandler();
		ValidatorExtensions.validateSchema(xsd, xml, handler);
		assertTrue(handler.isValid());
		assertTrue(ValidatorExtensions.validateSchema(xsd.getPath(), xml.getPath()));
	}

	/**
	 * The given schema asks for an element of another schema, and only the xml says where that one
	 * is: the xml is valid only if the other schema is loaded
	 */
	@Test
	void aSchemaAnXmlNames_isIgnoredWhenASchemaIsGiven() throws Exception
	{
		final File xsd = file("open.xsd",
			"<xs:schema xmlns:xs=\"" + XSD_LANGUAGE
				+ "\"><xs:element name=\"root\"><xs:complexType><xs:sequence>"
				+ "<xs:any namespace=\"##other\" processContents=\"strict\"/>"
				+ "</xs:sequence></xs:complexType></xs:element></xs:schema>");
		file("other.xsd", "<xs:schema xmlns:xs=\"" + XSD_LANGUAGE
			+ "\" targetNamespace=\"urn:other\"><xs:element name=\"part\" type=\"xs:string\"/></xs:schema>");
		final File xml = file("other.xml",
			"<root xmlns:xsi=\"" + XMLConstants.W3C_XML_SCHEMA_INSTANCE_NS_URI
				+ "\" xsi:schemaLocation=\"urn:other other.xsd\">"
				+ "<part xmlns=\"urn:other\">inside</part></root>");
		assertFalse(ValidatorExtensions.validateSchema(xsd.getPath(), xml.getPath()));

		final ValidatorHandler handler = new ValidatorHandler();
		final DocumentBuilder builder = DocumentBuilderFactoryInitializer
			.newDocumentBuilderFactory(xsd.toURI().toString(), XSD_LANGUAGE, null, true, true)
			.newDocumentBuilder();
		builder.setErrorHandler(handler);
		builder.parse(xml);
		assertFalse(handler.isValid());
	}

	@Test
	void aSchemaAnXmlNames_isRefusedWhenNoSchemaIsGiven() throws Exception
	{
		file("root.xsd", XSD);
		final File xml = file("named.xml",
			"<root xmlns:xsi=\"" + XMLConstants.W3C_XML_SCHEMA_INSTANCE_NS_URI
				+ "\" xsi:noNamespaceSchemaLocation=\"root.xsd\">inside</root>");
		final DocumentBuilder builder = DocumentBuilderFactoryInitializer
			.newDocumentBuilderFactory(null, XSD_LANGUAGE, null, true, true).newDocumentBuilder();
		builder.setErrorHandler(new ValidatorHandler());
		assertThrows(SAXException.class, () -> builder.parse(xml));
	}

	@Test
	void anXml_thatNamesTheGivenSchemaItself_isValid() throws Exception
	{
		final File xsd = file("root.xsd", XSD);
		final File xml = file("named.xml",
			"<root xmlns:xsi=\"" + XMLConstants.W3C_XML_SCHEMA_INSTANCE_NS_URI
				+ "\" xsi:noNamespaceSchemaLocation=\"root.xsd\">inside</root>");
		assertTrue(ValidatorExtensions.validateSchema(xsd.getPath(), xml.getPath()));
		final ValidatorHandler handler = new ValidatorHandler();
		ValidatorExtensions.validateSchema(xsd, xml, handler);
		assertTrue(handler.isValid());
		final DocumentBuilder builder = DocumentBuilderFactoryInitializer
			.newDocumentBuilderFactory(xsd.toURI().toString(), XSD_LANGUAGE, null, true, true)
			.newDocumentBuilder();
		builder.setErrorHandler(handler);
		builder.parse(xml);
		assertTrue(handler.isValid());
	}

	@Test
	void aMissingSchema_makesTheXmlInvalid() throws Exception
	{
		final File xml = file("plain.xml", "<root>inside</root>");
		assertFalse(ValidatorExtensions.validateSchema(folder.resolve("missing.xsd").toString(),
			xml.getPath()));
	}

	@Test
	void aSchemaWithAnExternalPart_isRefused() throws Exception
	{
		final String type = "<!DOCTYPE xs:schema [<!ENTITY part SYSTEM \"" + outside.toUri()
			+ "\">]>";
		final File xsd = file("entity.xsd", type + XSD.replace("<xs:element",
			"<xs:annotation><xs:documentation>&part;</xs:documentation></xs:annotation><xs:element"));
		final File xml = file("plain.xml", "<root>inside</root>");
		assertThrows(SAXException.class, () -> SchemaInitializer.newSchema(xsd));
		assertThrows(SAXException.class,
			() -> SchemaInitializer.newSchema(xsd, new ValidatorHandler()));
		assertThrows(SAXException.class,
			() -> ValidatorExtensions.validateSchema(xsd.getPath(), xml.getPath()));
		assertThrows(IllegalArgumentException.class,
			() -> DocumentBuilderFactoryInitializer.newDocumentBuilderFactory(xsd.getPath()));
	}

	@Test
	void aSchema_includesItsOwnParts() throws Exception
	{
		file("root.xsd", XSD);
		final File xsd = file("main.xsd", "<xs:schema xmlns:xs=\"" + XSD_LANGUAGE
			+ "\"><xs:include schemaLocation=\"root.xsd\"/>" + "</xs:schema>");
		final File xml = file("plain.xml", "<root>inside</root>");
		assertTrue(ValidatorExtensions.validateSchema(xsd.getPath(), xml.getPath()));
		final ValidatorHandler handler = new ValidatorHandler();
		ValidatorExtensions.validateSchema(xsd, xml, handler);
		assertTrue(handler.isValid());
	}

	@Test
	void aSchemaForTheParserOfTheJdk_isReadFromThePathItIsGiven() throws Exception
	{
		final File xsd = file("root.xsd", XSD);
		final DocumentBuilder builder = DocumentBuilderFactoryInitializer
			.newDocumentBuilderFactory(xsd.toURI().toString(), XSD_LANGUAGE, null, true, true)
			.newDocumentBuilder();
		final ValidatorHandler handler = new ValidatorHandler();
		builder.setErrorHandler(handler);
		builder.parse(file("plain.xml", "<root>inside</root>"));
		assertTrue(handler.isValid());
		builder.parse(file("other.xml", "<other>inside</other>"));
		assertFalse(handler.isValid());
	}

	@Test
	void aFactory_leavesTheParserOfTheVirtualMachineAsItIs() throws Exception
	{
		final String before = System.getProperty(FACTORY_KEY);
		System.clearProperty(FACTORY_KEY);
		try
		{
			final DocumentBuilderFactory named = DocumentBuilderFactoryInitializer
				.newDocumentBuilderFactory(null, null, XERCES, true, false);
			DocumentBuilderFactoryInitializer
				.newDocumentBuilderFactory(file("root.xsd", XSD).getPath());
			assertEquals(XERCES, named.getClass().getName());
			assertNull(System.getProperty(FACTORY_KEY));
		}
		finally
		{
			if (before != null)
			{
				System.setProperty(FACTORY_KEY, before);
			}
		}
	}

	@ParameterizedTest
	@ValueSource(booleans = { true, false })
	void theSaxParser_leavesExternalPartsOut(final boolean withoutDocumentType) throws Exception
	{
		final StringBuilder read = new StringBuilder();
		final DefaultHandler handler = new DefaultHandler()
		{
			@Override
			public void startElement(final String uri, final String localName, final String name,
				final Attributes attributes)
			{
				read.append(attributes.getLength());
			}

			@Override
			public void characters(final char[] characters, final int start, final int length)
			{
				read.append(characters, start, length);
			}
		};
		final File[] files = { withEntity(), withParameterEntity(), withDtd(),
				withInternalEntity() };
		final String[] expected = { "0", "0inside", "0inside", "0inside" };
		for (int i = 0; i < files.length; i++)
		{
			final File xml = files[i];
			read.setLength(0);
			final var parser = ParserFactory.newSAXParserFactory(withoutDocumentType)
				.newSAXParser();
			if (withoutDocumentType)
			{
				assertThrows(SAXException.class, () -> parser.parse(xml, handler));
				assertEquals("", read.toString());
			}
			else
			{
				parser.parse(xml, handler);
				assertEquals(expected[i], read.toString());
			}
		}
	}

	@Test
	void aTransformer_refusesAnXmlWithExternalParts() throws Exception
	{
		for (final File xml : new File[] { withEntity(), withParameterEntity(), withDtd() })
		{
			assertThrows(TransformerException.class,
				() -> transform(TransformerFactoryInitializer.newTransformer(),
					new StreamSource(xml)));
			assertThrows(TransformerException.class,
				() -> DOMResultFactory.newDOMResult(Files.readString(xml.toPath())));
		}
	}

	@Test
	void aTransformer_readsAnInternalEntity() throws Exception
	{
		final File xml = withInternalEntity();
		assertTrue(transform(TransformerFactoryInitializer.newTransformer(), new StreamSource(xml))
			.contains("<root>inside</root>"));
		assertEquals("inside", DOMResultFactory.newDOMResult(Files.readString(xml.toPath()))
			.getNode().getLastChild().getTextContent());
	}

	@Test
	void aStylesheetWithAnExternalEntity_isRefused() throws Exception
	{
		final File xsl = file("entity.xsl",
			"<!DOCTYPE xsl:stylesheet [<!ENTITY part SYSTEM \"" + outside.toUri() + "\">]>"
				+ XSL.formatted("<xsl:template match=\"/\">&part;</xsl:template>"));
		assertThrows(TransformerException.class,
			() -> transform(TransformerFactoryInitializer.newTransformer(xsl),
				new StreamSource(new StringReader("<root/>"))));
		assertThrows(TransformerException.class,
			() -> transform(TransformerFactoryInitializer.newTransformer(xsl.getPath()),
				new StreamSource(new StringReader("<root/>"))));
	}

	@Test
	void aStylesheet_includesItsOwnParts() throws Exception
	{
		file("part.xsl", XSL.formatted("<xsl:template match=\"/\">inside</xsl:template>"));
		final File xsl = file("main.xsl", XSL.formatted("<xsl:include href=\"part.xsl\"/>"));
		assertEquals("inside", transform(TransformerFactoryInitializer.newTransformer(xsl),
			new StreamSource(new StringReader("<root/>"))));
	}

	@Test
	void anAttributeOfTheCaller_allowsExternalParts() throws Exception
	{
		final Transformer transformer = TransformerFactoryInitializer
			.newTransformer(Map.of(XMLConstants.ACCESS_EXTERNAL_DTD, "file"));
		assertTrue(transform(transformer, new StreamSource(withEntity())).contains("outside"));
	}

	private static String transform(final Transformer transformer, final Source source)
		throws TransformerException
	{
		final StringWriter written = new StringWriter();
		transformer.transform(source, new StreamResult(written));
		return written.toString();
	}

}
