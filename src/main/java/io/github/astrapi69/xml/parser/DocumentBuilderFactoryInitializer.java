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

import java.io.File;
import java.io.IOException;
import java.util.Objects;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamSource;

import org.w3c.dom.Document;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;

import io.github.astrapi69.xml.sax.factory.ParserFactory;

/**
 * The class {@link DocumentBuilderFactoryInitializer} provides method for initialize
 * {@link DocumentBuilderFactory}, {@link DocumentBuilder} and {@link DOMSource} objects. They read
 * with the parser of the JDK and load no external DTD and no external entity; an external entity
 * ends the parsing with a {@link SAXException}
 */
public final class DocumentBuilderFactoryInitializer
{

	/** The Constant SCHEMA_LANGUAGE_KEY. */
	private static final String SCHEMA_LANGUAGE_KEY = "http://java.sun.com/xml/jaxp/properties/schemaLanguage";

	/** The Constant SCHEMA_SOURCE_KEY. */
	private static final String SCHEMA_SOURCE_KEY = "http://java.sun.com/xml/jaxp/properties/schemaSource";

	private DocumentBuilderFactoryInitializer()
	{
	}

	/**
	 * Restricts the given factory to the xml it is given. A parser that does not know the
	 * attributes of JAXP 1.5, such as Apache Xerces, refuses every document type declaration
	 * instead, since it loads an external DTD whenever it validates
	 *
	 * @param factory
	 *            the factory
	 * @return the given factory
	 */
	private static DocumentBuilderFactory withoutExternalParts(final DocumentBuilderFactory factory)
	{
		try
		{
			factory.setFeature(ParserFactory.FEATURE_LOAD_EXTERNAL_DTD, false);
			try
			{
				factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
				factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
			}
			catch (final IllegalArgumentException unknownAttribute)
			{
				factory.setFeature(ParserFactory.FEATURE_DISALLOW_DOCTYPE_DECL, true);
			}
			return factory;
		}
		catch (final ParserConfigurationException unknownFeature)
		{
			throw new IllegalArgumentException("The parser " + factory.getClass().getName()
				+ " cannot be kept from loading external parts", unknownFeature);
		}
	}

	/**
	 * Creates a factory whose builders validate against the given schema
	 *
	 * @param schema
	 *            the path or the uri of the schema
	 * @param errorHandler
	 *            the {@link ErrorHandler} object for the schema, or null for one that throws every
	 *            error
	 * @return the document builder factory
	 * @throws SAXException
	 *             is thrown if the schema cannot be read
	 */
	private static DocumentBuilderFactory newValidatingFactory(final String schema,
		final ErrorHandler errorHandler) throws SAXException
	{
		Objects.requireNonNull(schema, "schema");
		final DocumentBuilderFactory factory = withoutExternalParts(
			DocumentBuilderFactory.newDefaultNSInstance());
		factory.setSchema(SchemaInitializer.newSchema(new StreamSource(schema), errorHandler));
		return factory;
	}

	/**
	 * Factory method for create a new {@link DocumentBuilder} object that validates against the
	 * given schema and reports the errors of both to the given {@link ErrorHandler} object
	 *
	 * @param schema
	 *            the path or the uri of the schema
	 * @param errorHandler
	 *            the {@link ErrorHandler} object
	 * @return the new {@link DocumentBuilder} object
	 * @throws SAXException
	 *             is thrown if the schema has a fatal error or the {@link ErrorHandler} object
	 *             throws
	 * @throws ParserConfigurationException
	 *             if a DocumentBuilder cannot be created which satisfies the configuration
	 *             requested.
	 */
	static DocumentBuilder newValidatingDocumentBuilder(final String schema,
		final ErrorHandler errorHandler) throws SAXException, ParserConfigurationException
	{
		final DocumentBuilder builder = newValidatingFactory(schema, errorHandler)
			.newDocumentBuilder();
		builder.setErrorHandler(errorHandler);
		return builder;
	}

	/**
	 * Factory method for create a new {@link DocumentBuilderFactory} object. If the parser of the
	 * JDK is to validate against a given W3C XML schema, the factory is the one of
	 * {@link #newDocumentBuilderFactory(String)}; without a schema an xml that names one is
	 * refused, and so is an xml with an external DTD if the parser validates. A parser that does
	 * not know the attributes of JAXP 1.5, such as Apache Xerces, refuses an xml with a document
	 * type declaration, and loads the schemas an xml names if it is given a schema language
	 *
	 * @param schema
	 *            the schema
	 * @param schemaLanguage
	 *            the schema language
	 * @param documentBuilderFactoryName
	 *            the class name of the document builder factory, or null for the one of the JDK
	 * @param namespaceAwareness
	 *            the flag if the namespace should be aware
	 * @param factoryValidating
	 *            the flag if the factory should validate
	 * @return the document builder factory
	 */
	public static DocumentBuilderFactory newDocumentBuilderFactory(final String schema,
		final String schemaLanguage, final String documentBuilderFactoryName,
		boolean namespaceAwareness, boolean factoryValidating)
	{
		if (documentBuilderFactoryName == null && factoryValidating && schema != null
			&& XMLConstants.W3C_XML_SCHEMA_NS_URI.equals(schemaLanguage))
		{
			final DocumentBuilderFactory validatingFactory = newDocumentBuilderFactory(schema);
			validatingFactory.setNamespaceAware(namespaceAwareness);
			return validatingFactory;
		}
		final DocumentBuilderFactory factory = withoutExternalParts(
			documentBuilderFactoryName != null
				? DocumentBuilderFactory.newInstance(documentBuilderFactoryName, null)
				: DocumentBuilderFactory.newDefaultInstance());
		factory.setNamespaceAware(namespaceAwareness);
		factory.setValidating(factoryValidating);

		if (schemaLanguage != null)
		{
			factory.setAttribute(SCHEMA_LANGUAGE_KEY, schemaLanguage);
		}
		if (schema != null)
		{
			factory.setAttribute(SCHEMA_SOURCE_KEY, schema);
		}
		return factory;
	}

	/**
	 * Factory method for create a new {@link DocumentBuilderFactory} object whose builders validate
	 * against the given schema. The schema is read at once. The schemas it includes or imports are
	 * loaded, those an xml names are ignored. {@link DocumentBuilderFactory#isValidating()} of the
	 * factory is false, since it stands for a validation against a DTD
	 *
	 * @param schema
	 *            the path or the uri of the schema
	 * @return the document builder factory
	 * @throws IllegalArgumentException
	 *             is thrown if the schema cannot be read
	 */
	public static DocumentBuilderFactory newDocumentBuilderFactory(final String schema)
	{
		try
		{
			return newValidatingFactory(schema, null);
		}
		catch (final SAXException exception)
		{
			throw new IllegalArgumentException("The schema " + schema + " cannot be read",
				exception);
		}
	}

	/**
	 * Factory method for create a new {@link DocumentBuilder} object that validates against the
	 * given schema
	 *
	 * @param schema
	 *            the path or the uri of the schema
	 * @return the new {@link DocumentBuilder} object
	 * @throws ParserConfigurationException
	 *             if a DocumentBuilder cannot be created which satisfies the configuration
	 *             requested.
	 * @throws IllegalArgumentException
	 *             is thrown if the schema cannot be read
	 * @see #newDocumentBuilderFactory(String)
	 */
	public static DocumentBuilder newDocumentBuilder(final String schema)
		throws ParserConfigurationException
	{
		final DocumentBuilderFactory factory = DocumentBuilderFactoryInitializer
			.newDocumentBuilderFactory(schema);
		return factory.newDocumentBuilder();
	}

	/**
	 * Factory method for create a new {@link DocumentBuilder} object
	 *
	 * @return the new {@link DocumentBuilder} object
	 * @throws ParserConfigurationException
	 *             if a DocumentBuilder cannot be created which satisfies the configuration
	 *             requested.
	 */
	public static DocumentBuilder newDocumentBuilder() throws ParserConfigurationException
	{
		return newDocumentBuilder(true);
	}

	/**
	 * Factory method for create a new {@link DocumentBuilder} object
	 *
	 * @param namespaceAware
	 *            the flag if the namespace should be considered
	 * @return the new {@link DocumentBuilder} object
	 * @throws ParserConfigurationException
	 *             if a DocumentBuilder cannot be created which satisfies the configuration
	 *             requested.
	 */
	public static DocumentBuilder newDocumentBuilder(boolean namespaceAware)
		throws ParserConfigurationException
	{
		return newDocumentBuilderFactory(null, null, null, namespaceAware, false)
			.newDocumentBuilder();
	}

	/**
	 * Parses the given xml {@link File} object without a validation and reports to the given
	 * {@link ErrorHandler} object
	 *
	 * @param xml
	 *            the {@link File} object
	 * @param errorHandler
	 *            the {@link ErrorHandler} object
	 * @return the {@link Document} object from the given xml {@link File} object
	 * @throws SAXException
	 *             If a SAX error occurs during parsing.
	 * @throws ParserConfigurationException
	 *             if a DocumentBuilder cannot be created which satisfies the configuration
	 *             requested.
	 * @throws IOException
	 *             Signals that an I/O exception has occurred.
	 */
	public static Document parse(final File xml, final ErrorHandler errorHandler)
		throws SAXException, ParserConfigurationException, IOException
	{
		final DocumentBuilder builder = DocumentBuilderFactoryInitializer.newDocumentBuilder();
		if (errorHandler != null)
		{
			builder.setErrorHandler(errorHandler);
		}
		return builder.parse(xml);
	}

	/**
	 * Parses the given xml {@link File} object
	 *
	 * @param xml
	 *            the {@link File} object
	 * @return the {@link Document} object from the given xml {@link File} object
	 * @throws SAXException
	 *             If a SAX error occurs during parsing.
	 * @throws ParserConfigurationException
	 *             if a DocumentBuilder cannot be created which satisfies the configuration
	 *             requested.
	 * @throws IOException
	 *             Signals that an I/O exception has occurred.
	 */
	public static Document parse(final File xml)
		throws SAXException, ParserConfigurationException, IOException
	{
		return parse(xml, null);
	}

	/**
	 * Factory method for create a new {@link DOMSource} object with the given {@link File} object
	 * and the given {@link ErrorHandler} object
	 *
	 * @param xml
	 *            the xml {@link File} object
	 * @param errorHandler
	 *            the {@link ErrorHandler} object
	 * @return the new {@link DOMSource} object with the given {@link File} object
	 *
	 * @throws SAXException
	 *             If a SAX error occurs during parsing.
	 * @throws ParserConfigurationException
	 *             if a DocumentBuilder cannot be created which satisfies the configuration
	 *             requested.
	 * @throws IOException
	 *             Signals that an I/O exception has occurred.
	 */
	public static DOMSource newDOMSource(final File xml, final ErrorHandler errorHandler)
		throws SAXException, ParserConfigurationException, IOException
	{
		return newDOMSource(DocumentBuilderFactoryInitializer.parse(xml, errorHandler));
	}

	/**
	 * Factory method for create a new {@link DOMSource} object with the given {@link File} object
	 *
	 * @param xml
	 *            the xml {@link File} object
	 * @return the new {@link DOMSource} object with the given {@link File} object
	 *
	 * @throws SAXException
	 *             If a SAX error occurs during parsing.
	 * @throws ParserConfigurationException
	 *             if a DocumentBuilder cannot be created which satisfies the configuration
	 *             requested.
	 * @throws IOException
	 *             Signals that an I/O exception has occurred.
	 */
	public static DOMSource newDOMSource(final File xml)
		throws SAXException, ParserConfigurationException, IOException
	{
		return newDOMSource(DocumentBuilderFactoryInitializer.parse(xml));
	}

	/**
	 * Factory method for create a new {@link DOMSource} object with the given {@link Document}
	 * object
	 *
	 * @param document
	 *            the {@link Document} object
	 * @return the new {@link DOMSource} object with the given {@link Document} object
	 */
	public static DOMSource newDOMSource(final Document document)
	{
		return new DOMSource(document);
	}

}
