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

/**
 * The class {@link ChildTagPosition}
 */
public class ChildTagPosition implements Serializable
{

	/** The Constant serialVersionUID. */
	private static final long serialVersionUID = 1L;
	/** The child tag. */
	private Tag child;
	/** The position of the child tag in the content of its parent. */
	private Integer position;

	/**
	 * Creates a new {@link ChildTagPosition} object without any values
	 */
	public ChildTagPosition()
	{
	}

	/**
	 * Creates a new {@link ChildTagPosition} object with the given values
	 *
	 * @param child
	 *            the child tag
	 * @param position
	 *            the position of the child tag in the content of its parent
	 */
	public ChildTagPosition(Tag child, Integer position)
	{
		this.child = child;
		this.position = position;
	}

	/**
	 * Creates a new builder for {@link ChildTagPosition} objects
	 *
	 * @return the new builder
	 */
	public static ChildTagPositionBuilder builder()
	{
		return new ChildTagPositionBuilder();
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
		return other instanceof ChildTagPosition;
	}

	@Override
	public boolean equals(final Object o)
	{
		if (o == this)
			return true;
		if (!(o instanceof ChildTagPosition))
			return false;
		final ChildTagPosition other = (ChildTagPosition)o;
		if (!other.canEqual(this))
			return false;
		final Object this$child = this.getChild();
		final Object other$child = other.getChild();
		if (this$child == null ? other$child != null : !this$child.equals(other$child))
			return false;
		final Object this$position = this.getPosition();
		final Object other$position = other.getPosition();
		if (this$position == null ? other$position != null : !this$position.equals(other$position))
			return false;
		return true;
	}

	/**
	 * Gets the child tag
	 *
	 * @return the child tag
	 */
	public Tag getChild()
	{
		return this.child;
	}

	/**
	 * Sets the child tag
	 *
	 * @param child
	 *            the child tag
	 * @return this object
	 */
	public ChildTagPosition setChild(Tag child)
	{
		this.child = child;
		return this;
	}

	/**
	 * Gets the position of the child tag in the content of its parent
	 *
	 * @return the position of the child tag in the content of its parent
	 */
	public Integer getPosition()
	{
		return this.position;
	}

	/**
	 * Sets the position of the child tag in the content of its parent
	 *
	 * @param position
	 *            the position of the child tag in the content of its parent
	 * @return this object
	 */
	public ChildTagPosition setPosition(Integer position)
	{
		this.position = position;
		return this;
	}

	@Override
	public int hashCode()
	{
		final int PRIME = 59;
		int result = 1;
		final Object $child = this.getChild();
		result = result * PRIME + ($child == null ? 43 : $child.hashCode());
		final Object $position = this.getPosition();
		result = result * PRIME + ($position == null ? 43 : $position.hashCode());
		return result;
	}

	/**
	 * Creates a new builder with the values of this object
	 *
	 * @return the new builder
	 */
	public ChildTagPositionBuilder toBuilder()
	{
		return new ChildTagPositionBuilder().child(this.child).position(this.position);
	}

	@Override
	public String toString()
	{
		return "ChildTagPosition(child=" + this.getChild() + ", position=" + this.getPosition()
			+ ")";
	}

	/**
	 * The builder for {@link ChildTagPosition} objects
	 */
	public static class ChildTagPositionBuilder
	{
		private Tag child;
		private Integer position;

		ChildTagPositionBuilder()
		{
		}

		/**
		 * Creates a new {@link ChildTagPosition} object with the values of this builder
		 *
		 * @return the new object
		 */
		public ChildTagPosition build()
		{
			return new ChildTagPosition(child, position);
		}

		/**
		 * Sets the child tag
		 *
		 * @param child
		 *            the child tag
		 * @return this builder
		 */
		public ChildTagPositionBuilder child(Tag child)
		{
			this.child = child;
			return this;
		}

		/**
		 * Sets the position of the child tag in the content of its parent
		 *
		 * @param position
		 *            the position of the child tag in the content of its parent
		 * @return this builder
		 */
		public ChildTagPositionBuilder position(Integer position)
		{
			this.position = position;
			return this;
		}

		@Override
		public String toString()
		{
			return "ChildTagPosition.ChildTagPositionBuilder(child=" + this.child + ", position="
				+ this.position + ")";
		}
	}
}
