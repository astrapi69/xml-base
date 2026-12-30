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

import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

/**
 * The class {@link ValidatorHandler}
 */
public class ValidatorHandler extends DefaultHandler
{

	/** The sax parse exception. */
	private SAXParseException saxParseException;

	/** The flag for the validation error. */
	private boolean validationError;

	/**
	 * Creates a new {@link ValidatorHandler} object
	 */
	public ValidatorHandler()
	{
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void error(final SAXParseException exception) throws SAXException
	{
		validationError = true;
		setSaxParseException(exception);
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void fatalError(final SAXParseException exception) throws SAXException
	{
		validationError = true;
		setSaxParseException(exception);
	}

	/**
	 * Gets the last reported {@link SAXParseException}
	 *
	 * @return the last reported {@link SAXParseException}
	 */
	public SAXParseException getSaxParseException()
	{
		return saxParseException;
	}

	/**
	 * Sets the last reported {@link SAXParseException}
	 *
	 * @param saxParseException
	 *            the last reported {@link SAXParseException}
	 */
	public void setSaxParseException(SAXParseException saxParseException)
	{
		this.saxParseException = saxParseException;
	}

	/**
	 * Checks if no validation error was reported; a warning is no validation error.
	 *
	 * @return true, if no validation error was reported
	 */
	public boolean isValid()
	{
		return !isValidationError();
	}

	/**
	 * Gets the flag that signals if a validation error was reported
	 *
	 * @return the flag that signals if a validation error was reported
	 */
	public boolean isValidationError()
	{
		return validationError;
	}

	/**
	 * Sets the flag that signals if a validation error was reported
	 *
	 * @param validationError
	 *            the flag that signals if a validation error was reported
	 */
	public void setValidationError(boolean validationError)
	{
		this.validationError = validationError;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public void warning(final SAXParseException exception) throws SAXException
	{
		setSaxParseException(exception);
	}

}
