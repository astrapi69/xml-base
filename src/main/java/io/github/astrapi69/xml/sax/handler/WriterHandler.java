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
package io.github.astrapi69.xml.sax.handler;

import java.io.Writer;
import java.util.Objects;

import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import io.github.astrapi69.throwable.RuntimeExceptionDecorator;

/**
 * The abstract class {@link WriterHandler} writes the elements, the attributes and the text of an
 * xml. Text and attribute values are escaped, so what is written holds the same text
 */
public abstract class WriterHandler extends DefaultHandler
{

	/** The writer. */
	private final Writer writer;
	/** The string builder. */
	private StringBuilder stringBuilder;

	/**
	 * Instantiates a new {@link WriterHandler} object with the given {@link Writer}
	 *
	 * @param writer
	 *            the writer
	 */
	public WriterHandler(final Writer writer)
	{
		Objects.requireNonNull(writer);
		this.writer = writer;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void characters(final char[] buf, final int offset, final int len) throws SAXException
	{
		final String string = new String(buf, offset, len);
		if (stringBuilder == null)
		{
			stringBuilder = new StringBuilder(string);
		}
		else
		{
			stringBuilder.append(string);
		}
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void endDocument() throws SAXException
	{
		insertNewLine();
		RuntimeExceptionDecorator.decorate(() -> {
			insertNewLine();
			writer.flush();
		});
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void endElement(final String namespaceURI, final String simpleName,
		final String qualifiedName) throws SAXException
	{
		writeToBuffer();
		write("</" + getName(simpleName, qualifiedName) + ">");
	}

	/**
	 * Gets the {@link Writer}
	 *
	 * @return the {@link Writer}
	 */
	public Writer getWriter()
	{
		return writer;
	}

	/**
	 * Insert a new line to the writer
	 *
	 * @throws SAXException
	 *             any SAX exception, possibly wrapping another exception
	 */
	private void insertNewLine() throws SAXException
	{
		RuntimeExceptionDecorator
			.decorate(() -> writer.write(System.getProperty("line.separator")));
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void startDocument() throws SAXException
	{
		write("<?xml version='1.0' encoding='UTF-8'?>");
		insertNewLine();
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void startElement(final String namespaceURI, final String simpleName,
		final String qualifiedName, final Attributes attributes) throws SAXException
	{
		writeToBuffer();
		write("<" + getName(simpleName, qualifiedName));
		if (attributes != null)
		{
			for (int i = 0; i < attributes.getLength(); i++)
			{
				String attributeName = getName(attributes.getLocalName(i), attributes.getQName(i));
				write(" ");
				write(attributeName + "=\"" + escapeAttribute(attributes.getValue(i)) + "\"");
			}
		}
		write(">");
	}

	/**
	 * Write the given {@link String} object
	 *
	 * @param string
	 *            the string
	 * @throws SAXException
	 *             any SAX exception, possibly wrapping another exception
	 */
	protected abstract void write(final String string) throws SAXException;

	/**
	 * Write to buffer.
	 *
	 * @throws SAXException
	 *             any SAX exception, possibly wrapping another exception
	 */
	private void writeToBuffer() throws SAXException
	{
		if (stringBuilder == null)
		{
			return;
		}
		write(escape(toText(stringBuilder.toString().trim())));
		stringBuilder = null;
	}

	/**
	 * Gets the text to write for the given text of the xml, before it is escaped
	 *
	 * @param text
	 *            the text of the xml
	 * @return the text to write, by default the given one
	 */
	protected String toText(final String text)
	{
		return text;
	}

	/**
	 * Escapes the given text for the content of an element
	 *
	 * @param text
	 *            the text
	 * @return the escaped text
	 */
	private static String escape(final String text)
	{
		return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\r",
			"&#13;");
	}

	/**
	 * Escapes the given value for an attribute in double quotes
	 *
	 * @param value
	 *            the value
	 * @return the escaped value
	 */
	private static String escapeAttribute(final String value)
	{
		return escape(value).replace("\"", "&quot;").replace("\t", "&#9;").replace("\n", "&#10;");
	}

	/**
	 * Gets the default name, or the alternative name if the default name is empty
	 *
	 * @param defaultName
	 *            the default name
	 * @param alternativeName
	 *            the alternative name
	 * @return the default name, or the alternative name if the default name is empty
	 */
	public String getName(String defaultName, String alternativeName)
	{
		if ("".equals(defaultName))
		{
			return alternativeName;
		}
		return defaultName;
	}
}
