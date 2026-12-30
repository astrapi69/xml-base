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

import java.util.Properties;

import javax.xml.XMLConstants;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.ErrorListener;
import javax.xml.transform.Result;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.URIResolver;
import javax.xml.transform.sax.SAXSource;

import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;

/**
 * The class {@link OwnReaderTransformer} reads every xml that comes without a parser with a parser
 * of its own from the JDK, and leaves everything else to the {@link Transformer} object it is given
 */
final class OwnReaderTransformer extends Transformer
{

	private final Transformer transformer;

	private final Object accessExternalDtd;

	/**
	 * Instantiates a new {@link OwnReaderTransformer} object
	 *
	 * @param transformer
	 *            the {@link Transformer} object that transforms
	 * @param accessExternalDtd
	 *            the value of {@link XMLConstants#ACCESS_EXTERNAL_DTD} for the parser
	 */
	OwnReaderTransformer(final Transformer transformer, final Object accessExternalDtd)
	{
		this.transformer = transformer;
		this.accessExternalDtd = accessExternalDtd;
	}

	@Override
	public void transform(final Source xmlSource, final Result outputTarget)
		throws TransformerException
	{
		transformer.transform(needsReader(xmlSource)
			? new SAXSource(newReader(), SAXSource.sourceToInputSource(xmlSource))
			: xmlSource, outputTarget);
	}

	/**
	 * Only a source that names a text needs a parser: an empty one stands for an empty document,
	 * and a {@link javax.xml.transform.dom.DOMSource} is already read
	 */
	private static boolean needsReader(final Source xmlSource)
	{
		if (xmlSource instanceof final SAXSource saxSource && saxSource.getXMLReader() != null)
		{
			return false;
		}
		final InputSource inputSource = SAXSource.sourceToInputSource(xmlSource);
		return inputSource != null && (inputSource.getSystemId() != null
			|| inputSource.getByteStream() != null || inputSource.getCharacterStream() != null);
	}

	private XMLReader newReader() throws TransformerException
	{
		try
		{
			final XMLReader reader = SAXParserFactory.newDefaultNSInstance().newSAXParser()
				.getXMLReader();
			reader.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, accessExternalDtd);
			return reader;
		}
		catch (final ParserConfigurationException | SAXException exception)
		{
			throw new TransformerException("The parser for the xml cannot be created", exception);
		}
	}

	@Override
	public void reset()
	{
		transformer.reset();
	}

	@Override
	public void setParameter(final String name, final Object value)
	{
		transformer.setParameter(name, value);
	}

	@Override
	public Object getParameter(final String name)
	{
		return transformer.getParameter(name);
	}

	@Override
	public void clearParameters()
	{
		transformer.clearParameters();
	}

	@Override
	public void setURIResolver(final URIResolver resolver)
	{
		transformer.setURIResolver(resolver);
	}

	@Override
	public URIResolver getURIResolver()
	{
		return transformer.getURIResolver();
	}

	@Override
	public void setOutputProperties(final Properties outputProperties)
	{
		transformer.setOutputProperties(outputProperties);
	}

	@Override
	public Properties getOutputProperties()
	{
		return transformer.getOutputProperties();
	}

	@Override
	public void setOutputProperty(final String name, final String value)
	{
		transformer.setOutputProperty(name, value);
	}

	@Override
	public String getOutputProperty(final String name)
	{
		return transformer.getOutputProperty(name);
	}

	@Override
	public void setErrorListener(final ErrorListener listener)
	{
		transformer.setErrorListener(listener);
	}

	@Override
	public ErrorListener getErrorListener()
	{
		return transformer.getErrorListener();
	}

}
