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

import java.io.InputStream;
import java.lang.module.ModuleDescriptor;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import io.github.astrapi69.xml.node.NodeType;

/**
 * The packages an application with a module descriptor of its own can use
 */
public class ModuleExportsTest
{

	@Test
	public void theModuleExportsItsPackages_exceptNodeAndTag() throws Exception
	{
		final Path classes = Path
			.of(NodeType.class.getProtectionDomain().getCodeSource().getLocation().toURI());
		final Set<String> packages;
		try (Stream<Path> files = Files.walk(classes))
		{
			packages = files.filter(file -> file.toString().endsWith(".class"))
				.map(file -> classes.relativize(file).getParent()).filter(parent -> parent != null)
				.map(
					parent -> parent.toString().replace(parent.getFileSystem().getSeparator(), "."))
				.collect(Collectors.toCollection(TreeSet::new));
		}
		final Set<String> exports;
		try (InputStream descriptor = Files.newInputStream(classes.resolve("module-info.class")))
		{
			exports = ModuleDescriptor.read(descriptor).exports().stream()
				.map(ModuleDescriptor.Exports::source)
				.collect(Collectors.toCollection(TreeSet::new));
		}
		packages.remove("io.github.astrapi69.xml.node");
		packages.remove("io.github.astrapi69.xml.tag");
		assertEquals(packages, exports);
	}

}
