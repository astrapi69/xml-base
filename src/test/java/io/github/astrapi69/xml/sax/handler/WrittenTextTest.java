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

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.xml.sax.InputSource;

import io.github.astrapi69.xml.sax.factory.ParserFactory;

/**
 * What the handlers write for the text and the attributes of an xml
 */
public class WrittenTextTest
{

	private static final String XML = "<a b=\"1 &lt; 2 &amp; &quot;3&quot;&#10;\">4 &lt; 5 &amp; 6 &gt; 5</a>";

	private static String write(final String xml, final WriterHandler handler) throws Exception
	{
		ParserFactory.newSAXParserFactory(false).newSAXParser()
			.parse(new InputSource(new StringReader(xml)), handler);
		return handler.getWriter().toString().lines().skip(1).reduce((one, two) -> one + "\n" + two)
			.orElse("").strip();
	}

	private static String copy(final String xml) throws Exception
	{
		return write(xml, new OutputStreamWriterHandler(new StringWriter()));
	}

	private static String fill(final String xml, final Map<String, String> data) throws Exception
	{
		return write(xml, new TemplateHandler(data, new StringWriter()));
	}

	@Test
	void aCopy_writesTextAndAttributesUnescaped() throws Exception
	{
		assertEquals("<a b=\"1 < 2 & \"3\"\n\">4 < 5 & 6 > 5</a>", copy(XML));
	}

	@Test
	void aTemplate_writesAValueUnescaped() throws Exception
	{
		assertEquals("<a>4 < 5 & 6</a>", fill("<a>$value</a>", Map.of("value", "4 < 5 & 6")));
	}

	@Test
	void aTemplate_writesNullForATextWithoutAValue() throws Exception
	{
		assertEquals("<a>null</a>", fill("<a>$5</a>", Map.of("value", "4")));
	}

}
