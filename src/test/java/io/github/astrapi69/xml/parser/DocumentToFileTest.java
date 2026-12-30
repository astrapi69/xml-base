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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/**
 * What {@link DocumentExtensions#toFile(org.w3c.dom.Document, java.io.File)} leaves behind
 */
public class DocumentToFileTest
{

	@TempDir
	Path folder;

	private Path written() throws Exception
	{
		final Path xml = folder.resolve("written.xml");
		DocumentExtensions.toFile(DocumentFactory.newDocument("<name>Jürgen</name>"), xml.toFile());
		return xml;
	}

	private static boolean isOpen(final Path file) throws IOException
	{
		final Path expected = file.toRealPath();
		try (Stream<Path> descriptors = Files.list(Path.of("/proc/self/fd")))
		{
			return descriptors.anyMatch(descriptor -> {
				try
				{
					return expected.equals(descriptor.toRealPath());
				}
				catch (final IOException notAFile)
				{
					return false;
				}
			});
		}
	}

	@Test
	@EnabledOnOs(OS.LINUX)
	void toFile_leavesTheFileOpen() throws Exception
	{
		assertTrue(isOpen(written()));
	}

	@Test
	void toFile_writesWhatIsReadBack() throws Exception
	{
		assertEquals("Jürgen",
			DocumentFactory.newDocument(written().toFile()).getDocumentElement().getTextContent());
	}

}
