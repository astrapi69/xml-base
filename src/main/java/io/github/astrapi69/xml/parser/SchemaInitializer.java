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

import javax.xml.XMLConstants;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;

/**
 * The class {@link SchemaInitializer} provides method for initialize {@link Schema} objects with
 * the {@link SchemaFactory} of the JDK. A schema that refers to an external DTD or an external
 * entity is refused with a {@link SAXException}; the schemas it includes or imports are loaded
 */
public final class SchemaInitializer
{

	private SchemaInitializer()
	{
	}

	/**
	 * Factory method for create a new {@link Schema} object from the given {@link File} object and
	 * the given {@link ErrorHandler} object
	 *
	 * @param xsd
	 *            the xsd {@link File} object
	 * @param errorHandler
	 *            the {@link ErrorHandler} object
	 * @return the new {@link Schema} object from the given {@link File} object
	 * @throws SAXException
	 *             If a SAX error occurs during parsing
	 */
	public static Schema newSchema(final File xsd, final ErrorHandler errorHandler)
		throws SAXException
	{
		return newSchema(new StreamSource(xsd), errorHandler);
	}

	/**
	 * Factory method for create a new {@link Schema} object from the given {@link Source} object
	 * and the given {@link ErrorHandler} object
	 *
	 * @param xsd
	 *            the xsd {@link Source} object
	 * @param errorHandler
	 *            the {@link ErrorHandler} object, or null for one that throws every error
	 * @return the new {@link Schema} object from the given {@link Source} object
	 * @throws SAXException
	 *             If a SAX error occurs during parsing
	 */
	static Schema newSchema(final Source xsd, final ErrorHandler errorHandler) throws SAXException
	{
		final SchemaFactory schemaFactory = SchemaFactory.newDefaultInstance();
		schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
		schemaFactory.setErrorHandler(errorHandler);
		return schemaFactory.newSchema(xsd);
	}

	/**
	 * Factory method for create a new {@link Schema} object from the given {@link File} object
	 *
	 * @param xsd
	 *            the xsd {@link File} object
	 * @return the schema
	 * @throws SAXException
	 *             If a SAX error occurs during parsing
	 */
	public static Schema newSchema(final File xsd) throws SAXException
	{
		return newSchema(xsd, null);
	}
}
