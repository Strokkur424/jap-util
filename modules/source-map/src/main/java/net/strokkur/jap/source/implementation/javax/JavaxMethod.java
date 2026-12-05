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

import net.strokkur.jap.code.util.Modifiers;
import net.strokkur.jap.source.annotation.SourceAnnotation;
import net.strokkur.jap.source.classmodel.SourceClassLike;
import net.strokkur.jap.source.classmodel.SourceMethod;
import net.strokkur.jap.source.classmodel.SourceMethodParameter;
import net.strokkur.jap.source.type.SourceType;
import net.strokkur.jap.source.util.Lazy;

import javax.lang.model.element.Element;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public record JavaxMethod(
  Element javaxElement,

  SourceClassLike enclosed,
  List<SourceAnnotation> annotations,
  Set<Modifiers> modifiers,
  Lazy<List<SourceMethodParameter>> lazyParameters,
  List<SourceType> thrown,
  SourceType returnType,
  String name
) implements SourceMethod, JavaxElement {
  @Override
  public List<SourceMethodParameter> parameters() {
    return lazyParameters.get();
  }

  @Override
  public String toString() {
    return "JavaxMethod{" +
      enclosed.classType().simpleName() +
      '#' + name +
      '(' + parameters().stream()
      .map(p -> p.type().toType().simpleName() + ' ' + p.name())
      .collect(Collectors.joining(", ")) +
      "): " + returnType.toType().simpleName() +
      '}';
  }
}
