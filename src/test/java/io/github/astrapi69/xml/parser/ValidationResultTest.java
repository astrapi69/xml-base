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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;

import org.junit.jupiter.api.Test;
import org.xml.sax.SAXParseException;

import io.github.astrapi69.file.search.PathFinder;

/**
 * What the validation reports for an xml file that fits its schema and for one that does not
 */
public class ValidationResultTest
{

	private static final File XSD = new File(PathFinder.getSrcTestResourcesDir(), "dataset.xsd");

	private static ValidatorHandler validate(final String xml) throws Exception
	{
		final ValidatorHandler handler = new ValidatorHandler();
		ValidatorExtensions.validateSchema(XSD, new File(PathFinder.getSrcTestResourcesDir(), xml),
			handler);
		return handler;
	}

	@Test
	public void aFileThatFitsItsSchema_reportsAnError() throws Exception
	{
		final ValidatorHandler handler = validate("dataset.xml");
		assertTrue(handler.isValidationError());
		assertTrue(handler.isValid());
	}

	@Test
	public void aFileThatDoesNotFitTheSchema_endsWithAnException()
	{
		assertThrows(SAXParseException.class, () -> validate("xml2xsdTest.xml"));
	}

	@Test
	public void aNewHandler_isNotValid()
	{
		assertFalse(new ValidatorHandler().isValid());
	}

	@Test
	public void parse_reportsAnErrorForAWellFormedFile() throws Exception
	{
		final ValidatorHandler handler = new ValidatorHandler();
		DocumentBuilderFactoryInitializer
			.parse(new File(PathFinder.getSrcTestResourcesDir(), "test-xml.xml"), handler);
		assertTrue(handler.isValidationError());
	}

}
