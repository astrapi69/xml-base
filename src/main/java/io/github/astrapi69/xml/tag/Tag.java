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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The class {@link Tag} represents an tag for xml or html where you can set the position of the
 * child tags
 */
public class Tag implements Serializable
{

	/**
	 * The Constant serialVersionUID.
	 */
	private static final long serialVersionUID = 1L;
	/** The attributes of the tag. */
	private Map<String, String> attributes;
	/** The children. */
	private List<ChildTagPosition> childTagPositions;
	/** The content of the tag. */
	private String content;
	/** The flag endTag signals if this tag has an ending tag. */
	private boolean endTag;
	/** The name of the tag. */
	private String name;

	/**
	 * Creates a new {@link Tag} object without any values
	 */
	public Tag()
	{
	}

	/**
	 * Creates a new {@link Tag} object with the given values
	 *
	 * @param attributes
	 *            the attributes of the tag
	 * @param childTagPositions
	 *            the children of the tag with their positions
	 * @param content
	 *            the content of the tag
	 * @param endTag
	 *            the flag that signals if the tag has an end tag
	 * @param name
	 *            the name
	 */
	public Tag(Map<String, String> attributes, List<ChildTagPosition> childTagPositions,
		String content, boolean endTag, String name)
	{
		this.attributes = attributes;
		this.childTagPositions = childTagPositions;
		this.content = content;
		this.endTag = endTag;
		this.name = name;
	}

	/**
	 * Creates a new builder for {@link Tag} objects
	 *
	 * @return the new builder
	 */
	public static TagBuilder builder()
	{
		return new TagBuilder();
	}

	/**
	 * Adds the attribute with the given name and value.
	 *
	 * @param name
	 *            the name
	 * @param value
	 *            the value
	 * @return the string
	 */
	public String addAttribute(final String name, final String value)
	{
		if (getAttributes() == null)
		{
			this.attributes = new LinkedHashMap<>();
		}
		return getAttributes().put(name, value);
	}

	/**
	 * Adds the given {@link Tag} child to the given position.
	 *
	 * @param child
	 *            the {@link Tag} child
	 * @param position
	 *            the position to add
	 * @return true, if the given {@link Tag} child was added successfully to the given position
	 *         otherwise false
	 */
	public boolean addChild(final Tag child, final Integer position)
	{
		if (getChildren() == null)
		{
			this.childTagPositions = new ArrayList<>();
		}
		final ChildTagPosition childTagPosition = ChildTagPosition.builder().child(child)
			.position(position).build();
		return getChildren().add(childTagPosition);
	}

	/**
	 * Checks if the given object can be equal to this object, so that a subclass can refuse it
	 *
	 * @param other
	 *            the other object
	 * @return true, if the given object can be equal to this object
	 */
	protected boolean canEqual(final Object other)
	{
		return other instanceof Tag;
	}

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Object clone() throws CloneNotSupportedException
	{
		return new Tag(this.attributes, this.childTagPositions, this.content, this.endTag,
			this.name);
	}

	@Override
	public boolean equals(final Object o)
	{
		if (o == this)
			return true;
		if (!(o instanceof Tag))
			return false;
		final Tag other = (Tag)o;
		if (!other.canEqual(this))
			return false;
		final Object this$content = this.getContent();
		final Object other$content = other.getContent();
		if (this$content == null ? other$content != null : !this$content.equals(other$content))
			return false;
		if (this.isEndTag() != other.isEndTag())
			return false;
		final Object this$name = this.getName();
		final Object other$name = other.getName();
		if (this$name == null ? other$name != null : !this$name.equals(other$name))
			return false;
		if (this.getAttributes() == null
			? other.getAttributes() != null
			: !this.getAttributes().equals(other.getAttributes()))
			return false;
		return this.getChildren() == null
			? other.getChildren() == null
			: this.getChildren().equals(other.getChildren());
	}

	/**
	 * Gets the attributes of the tag
	 *
	 * @return the attributes of the tag
	 */
	public Map<String, String> getAttributes()
	{
		return this.attributes;
	}

	/**
	 * Sets the attributes of the tag
	 *
	 * @param attributes
	 *            the attributes of the tag
	 * @return this object
	 */
	public Tag setAttributes(Map<String, String> attributes)
	{
		this.attributes = attributes;
		return this;
	}

	/**
	 * Gets the children.
	 *
	 * @return the children
	 */
	public List<ChildTagPosition> getChildren()
	{
		return this.childTagPositions;
	}

	/**
	 * Gets the children of the tag with their positions
	 *
	 * @return the children of the tag with their positions
	 */
	public List<ChildTagPosition> getChildTagPositions()
	{
		return this.childTagPositions;
	}

	/**
	 * Sets the children of the tag with their positions
	 *
	 * @param childTagPositions
	 *            the children of the tag with their positions
	 * @return this object
	 */
	public Tag setChildTagPositions(List<ChildTagPosition> childTagPositions)
	{
		this.childTagPositions = childTagPositions;
		return this;
	}

	/**
	 * Gets the content of the tag
	 *
	 * @return the content of the tag
	 */
	public String getContent()
	{
		return this.content;
	}

	/**
	 * Sets the content of the tag
	 *
	 * @param content
	 *            the content of the tag
	 * @return this object
	 */
	public Tag setContent(String content)
	{
		this.content = content;
		return this;
	}

	/**
	 * Gets the name
	 *
	 * @return the name
	 */
	public String getName()
	{
		return this.name;
	}

	/**
	 * Sets the name
	 *
	 * @param name
	 *            the name
	 * @return this object
	 */
	public Tag setName(String name)
	{
		this.name = name;
		return this;
	}

	@Override
	public int hashCode()
	{
		final int PRIME = 59;
		int result = 1;
		final Object $content = this.getContent();
		result = result * PRIME + ($content == null ? 43 : $content.hashCode());
		result = result * PRIME + (this.isEndTag() ? 79 : 97);
		final Object $name = this.getName();
		result = result * PRIME + ($name == null ? 43 : $name.hashCode());
		final Object $attributes = this.getAttributes();
		result = result * PRIME + ($attributes == null ? 43 : $attributes.hashCode());
		final Object $children = this.getChildren();
		result = result * PRIME + ($children == null ? 43 : $children.hashCode());
		return result;
	}

	/**
	 * Gets the flag that signals if the tag has an end tag
	 *
	 * @return the flag that signals if the tag has an end tag
	 */
	public boolean isEndTag()
	{
		return this.endTag;
	}

	/**
	 * Sets the flag that signals if the tag has an end tag
	 *
	 * @param endTag
	 *            the flag that signals if the tag has an end tag
	 * @return this object
	 */
	public Tag setEndTag(boolean endTag)
	{
		this.endTag = endTag;
		return this;
	}

	/**
	 * Removes the attribute with the given name.
	 *
	 * @param name
	 *            the name
	 * @return the value of the removed attribute, or null if there is no such attribute
	 */
	public String removeAttribute(final String name)
	{
		if (getAttributes() != null)
		{
			return getAttributes().remove(name);
		}
		return null;
	}

	/**
	 * Removes the given {@link Tag} child
	 *
	 * @param child
	 *            the {@link Tag} child
	 * @return true, if the given {@link Tag} child was removed successfully otherwise false
	 */
	public boolean removeChild(final Tag child)
	{
		if (getChildren() != null)
		{
			ChildTagPosition found = null;
			for (final ChildTagPosition childTagPosition : getChildren())
			{
				if (childTagPosition.getChild().equals(child))
				{
					found = childTagPosition;
					break;
				}
			}
			if (found != null)
			{
				return getChildren().remove(found);
			}
		}
		return false;
	}

	/**
	 * Creates a new builder with the values of this object
	 *
	 * @return the new builder
	 */
	public TagBuilder toBuilder()
	{
		return new TagBuilder().attributes(this.attributes)
			.childTagPositions(this.childTagPositions).content(this.content).endTag(this.endTag)
			.name(this.name);
	}

	@Override
	public String toString()
	{
		return "Tag(content=" + this.getContent() + ", endTag=" + this.isEndTag() + ", name="
			+ this.getName() + ")";
	}

	/**
	 * Creates from this {@link Tag} object an xml string. The children stand at their positions in
	 * the content, those with the same position in the order they were added.
	 *
	 * @return the xml string
	 */
	public String toXmlString()
	{
		final StringBuilder buffer = new StringBuilder();
		buffer.append("<");
		buffer.append(getName());
		Optional<String> attr = TagExtensions.attributesToString(getAttributes());
		if (attr.isPresent())
		{
			buffer.append(attr.get());
		}
		if (isEndTag())
		{
			buffer.append(">");
			if (getChildren() != null && !getChildren().isEmpty())
			{
				final List<ChildTagPosition> inOrder = new ArrayList<>(getChildren());
				inOrder.sort(Comparator.comparing(ChildTagPosition::getPosition));
				int lastPosition = 0;
				for (final ChildTagPosition child : inOrder)
				{
					buffer.append(getContent(), lastPosition, child.getPosition());
					buffer.append(child.getChild().toXmlString());
					lastPosition = child.getPosition();
				}
				buffer.append(getContent().substring(lastPosition));
			}
			else
			{
				buffer.append(getContent());
			}
			buffer.append("</");
			buffer.append(getName());
			buffer.append(">");
		}
		else
		{
			buffer.append("/>");
		}
		return buffer.toString();
	}

	/**
	 * The builder for {@link Tag} objects
	 */
	public static class TagBuilder
	{
		private Map<String, String> attributes;
		private List<ChildTagPosition> childTagPositions;
		private String content;
		private boolean endTag;
		private String name;

		TagBuilder()
		{
		}

		/**
		 * Sets the attributes of the tag
		 *
		 * @param attributes
		 *            the attributes of the tag
		 * @return this builder
		 */
		public TagBuilder attributes(Map<String, String> attributes)
		{
			this.attributes = attributes;
			return this;
		}

		/**
		 * Creates a new {@link Tag} object with the values of this builder
		 *
		 * @return the new object
		 */
		public Tag build()
		{
			return new Tag(attributes, childTagPositions, content, endTag, name);
		}

		/**
		 * Sets the children of the tag with their positions
		 *
		 * @param childTagPositions
		 *            the children of the tag with their positions
		 * @return this builder
		 */
		public TagBuilder childTagPositions(List<ChildTagPosition> childTagPositions)
		{
			this.childTagPositions = childTagPositions;
			return this;
		}

		/**
		 * Sets the content of the tag
		 *
		 * @param content
		 *            the content of the tag
		 * @return this builder
		 */
		public TagBuilder content(String content)
		{
			this.content = content;
			return this;
		}

		/**
		 * Sets the flag that signals if the tag has an end tag
		 *
		 * @param endTag
		 *            the flag that signals if the tag has an end tag
		 * @return this builder
		 */
		public TagBuilder endTag(boolean endTag)
		{
			this.endTag = endTag;
			return this;
		}

		/**
		 * Sets the name
		 *
		 * @param name
		 *            the name
		 * @return this builder
		 */
		public TagBuilder name(String name)
		{
			this.name = name;
			return this;
		}

		@Override
		public String toString()
		{
			return "Tag.TagBuilder(attributes=" + this.attributes + ", childTagPositions="
				+ this.childTagPositions + ", content=" + this.content + ", endTag=" + this.endTag
				+ ", name=" + this.name + ")";
		}
	}
}
