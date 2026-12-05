/*
 * This file is part of source-map, licensed under the MIT License.
 *
 * Copyright (c) 2026 Strokkur24
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package net.strokkur.jap.source.implementation.javax;

import net.strokkur.jap.code.convert.ConvertToExpression;
import net.strokkur.jap.code.util.Modifiers;
import net.strokkur.jap.source.annotation.SourceAnnotation;
import net.strokkur.jap.source.classmodel.SourceClassLike;
import net.strokkur.jap.source.classmodel.SourceField;
import net.strokkur.jap.source.type.SourceType;
import org.jspecify.annotations.Nullable;

import javax.lang.model.element.Element;
import java.util.List;
import java.util.Set;

public record JavaxField(
  Element javaxElement,

  SourceClassLike enclosed,
  List<SourceAnnotation> annotations,
  Set<Modifiers> modifiers,
  SourceType type,
  String name,
  @Nullable ConvertToExpression initializer
) implements SourceField, JavaxElement {
  @Override
  public String toString() {
    return "JavaxField{" +
      type.toType().fullyQualifiedName() + ' ' + name +
      '}';
  }
}
