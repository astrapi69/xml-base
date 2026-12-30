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
package io.github.astrapi69.xml.tag;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * What {@link Tag#toXmlString()} writes of the content around the child tags, and what the methods
 * that remove an attribute return
 */
public class TagContentTest
{

	private static Tag parent()
	{
		return Tag.builder().name("p").content("abcdefgh").endTag(true).build();
	}

	private static Tag child(final String name)
	{
		return Tag.builder().name(name).build();
	}

	@Test
	public void toXmlString_keepsTheWholeContent_withOneChild()
	{
		final Tag parent = parent();
		parent.addChild(child("x"), 2);
		assertEquals("<p>ab<x/>cdefgh</p>", parent.toXmlString());
	}

	@Test
	public void toXmlString_losesTheContentAfterTheLastChild_withTwoChildren()
	{
		final Tag parent = parent();
		parent.addChild(child("x"), 2);
		parent.addChild(child("y"), 4);
		assertEquals("<p>ab<x/>cd<y/>gh</p>", parent.toXmlString());
	}

	@Test
	public void toXmlString_fails_whenTheSecondChildStandsInTheBackHalf()
	{
		final Tag parent = parent();
		parent.addChild(child("x"), 2);
		parent.addChild(child("y"), 7);
		assertThrows(StringIndexOutOfBoundsException.class, parent::toXmlString);
	}

	@Test
	public void toXmlString_fails_whenTheChildrenAreNotAddedInTheirOrder()
	{
		final Tag parent = parent();
		parent.addChild(child("y"), 4);
		parent.addChild(child("x"), 2);
		assertThrows(StringIndexOutOfBoundsException.class, parent::toXmlString);
	}

	@Test
	public void removeAttribute_returnsNothing()
	{
		final Tag tag = parent();
		tag.addAttribute("class", "box");
		assertNull(tag.removeAttribute("class"));
		final SimpleTag simpleTag = SimpleTag.builder().name("p").build();
		simpleTag.addAttribute("class", "box");
		assertNull(simpleTag.removeAttribute("class"));
	}

	@Test
	public void removeAttribute_returnsNull_whenThereIsNoSuchAttribute()
	{
		assertNull(parent().removeAttribute("class"));
		assertNull(SimpleTag.builder().name("p").build().removeAttribute("class"));
	}

}
