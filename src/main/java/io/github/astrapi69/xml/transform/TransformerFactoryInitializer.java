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

import java.io.File;
import java.util.Map;

import javax.xml.XMLConstants;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamSource;

/**
 * The class {@link TransformerFactoryInitializer} provides method for initialize
 * {@link TransformerFactory} and {@link Transformer} objects. The {@link Transformer} objects load
 * no external DTD and no external entity, neither for an xml nor for a stylesheet; an xml that
 * comes as a stream or a file is read with the parser of the JDK
 */
public final class TransformerFactoryInitializer
{
	private TransformerFactoryInitializer()
	{
	}

	/**
	 * Factory method for create a new {@link TransformerFactory} object. A stylesheet that refers
	 * to an external DTD or an external entity is refused; what a stylesheet loads itself, with
	 * <code>xsl:include</code>, <code>xsl:import</code>, <code>document()</code> or an
	 * <code>xml-stylesheet</code> instruction, is loaded. The <code>newTransformer</code> methods
	 * of this class refuse such an xml too. Whoever creates a {@link Transformer} from the factory
	 * directly gives it an xml that is already read, for example from
	 * {@link io.github.astrapi69.xml.parser.DocumentBuilderFactoryInitializer#newDOMSource(File)}
	 *
	 * @return the new {@link TransformerFactory} object
	 * @throws IllegalArgumentException
	 *             is thrown if the implementation on the classpath does not know the attribute
	 *             {@link XMLConstants#ACCESS_EXTERNAL_DTD}
	 */
	public static TransformerFactory newTransformerFactory()
	{
		final TransformerFactory transformerFactory = TransformerFactory.newInstance();
		transformerFactory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
		return transformerFactory;
	}

	/**
	 * Factory method for create a new {@link TransformerFactory} object with the given attributes.
	 * They are set last, so {@link XMLConstants#ACCESS_EXTERNAL_DTD} among them decides which
	 * external parts are loaded
	 *
	 * @param attributes
	 *            the attributes for the {@link TransformerFactory} object
	 *
	 * @return the new {@link TransformerFactory} object
	 * @see #newTransformerFactory()
	 */
	public static TransformerFactory newTransformerFactory(final Map<String, Object> attributes)
	{
		TransformerFactory transformerFactory = newTransformerFactory();
		if (attributes != null && !attributes.isEmpty())
		{
			for (Map.Entry<String, Object> entry : attributes.entrySet())
			{
				transformerFactory.setAttribute(entry.getKey(), entry.getValue());
			}
		}
		return transformerFactory;
	}

	private static Transformer withOwnReader(final Transformer transformer,
		final Map<String, Object> attributes)
	{
		return new OwnReaderTransformer(transformer,
			attributes == null
				? ""
				: attributes.getOrDefault(XMLConstants.ACCESS_EXTERNAL_DTD, ""));
	}

	/**
	 * Factory method for create a new {@link Transformer} object
	 *
	 * @return the new {@link Transformer} object
	 * @throws TransformerConfigurationException
	 *             is thrown if there are errors when parsing the <code>Source</code> or it is not
	 *             possible to create a <code>Transformer</code> instance.
	 */
	public static Transformer newTransformer() throws TransformerConfigurationException
	{
		return newTransformer((Map<String, Object>)null);
	}

	/**
	 * Factory method for create a new {@link Transformer} object
	 *
	 * @param attributes
	 *            the attributes for the {@link TransformerFactory} object
	 * @return the new {@link Transformer} object
	 * @throws TransformerConfigurationException
	 *             is thrown if there are errors when parsing the <code>Source</code> or it is not
	 *             possible to create a <code>Transformer</code> instance.
	 */
	public static Transformer newTransformer(final Map<String, Object> attributes)
		throws TransformerConfigurationException
	{
		return withOwnReader(newTransformerFactory(attributes).newTransformer(), attributes);
	}

	/**
	 * Factory method for create a new {@link Transformer} object
	 *
	 * @param attributes
	 *            the attributes for the {@link TransformerFactory} object
	 * @param outputProperties
	 *            the output properties for the {@link Transformer} object
	 * @return the new {@link Transformer} object
	 * @throws TransformerConfigurationException
	 *             is thrown if there are errors when parsing the <code>Source</code> or it is not
	 *             possible to create a <code>Transformer</code> instance.
	 */
	public static Transformer newTransformer(final Map<String, Object> attributes,
		final Map<String, String> outputProperties) throws TransformerConfigurationException
	{
		Transformer transformer = newTransformer(attributes);
		for (Map.Entry<String, String> entry : outputProperties.entrySet())
		{
			transformer.setOutputProperty(entry.getKey(), entry.getValue());
		}
		return transformer;
	}

	/**
	 * Factory method for create a new {@link Transformer} object from the given xslt {@link File}
	 * object
	 *
	 * @param xsltFile
	 *            the xslt file
	 * @return the new {@link Transformer} object
	 * @throws TransformerConfigurationException
	 *             is thrown if there are errors when parsing the <code>Source</code> or it is not
	 *             possible to create a <code>Transformer</code> instance.
	 */
	public static Transformer newTransformer(final File xsltFile)
		throws TransformerConfigurationException
	{
		return newTransformer(new StreamSource(xsltFile));
	}

	/**
	 * Factory method for create a new {@link Transformer} object from the given xslt {@link Source}
	 * object
	 *
	 * @param xsltSource
	 *            the xslt {@link Source} object
	 * @return the new {@link Transformer} object
	 * @throws TransformerConfigurationException
	 *             is thrown if there are errors when parsing the <code>Source</code> or it is not
	 *             possible to create a <code>Transformer</code> instance.
	 */
	public static Transformer newTransformer(final Source xsltSource)
		throws TransformerConfigurationException
	{
		return withOwnReader(newTransformerFactory().newTransformer(xsltSource), null);
	}

	/**
	 * Factory method for create a new {@link Transformer} object from the given xslt file as
	 * {@link String} object
	 *
	 * @param xsltInputFile
	 *            the xslt input file
	 * @return the new {@link Transformer} object
	 * @throws TransformerConfigurationException
	 *             is thrown if there are errors when parsing the <code>Source</code> or it is not
	 *             possible to create a <code>Transformer</code> instance.
	 */
	public static Transformer newTransformer(final String xsltInputFile)
		throws TransformerConfigurationException
	{
		return newTransformer(new File(xsltInputFile));
	}

}
