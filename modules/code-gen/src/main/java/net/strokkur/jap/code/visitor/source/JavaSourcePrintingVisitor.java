/*
 * This file is part of code-gen, licensed under the MIT License.
 *
 * Copyright (c) 2025 Strokkur24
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
package net.strokkur.jap.code.visitor.source;

import net.strokkur.jap.code.annotations.CodeAnnotation;
import net.strokkur.jap.code.annotations.CodeAnnotationParameter;
import net.strokkur.jap.code.classmodel.CodeAnnotationType;
import net.strokkur.jap.code.classmodel.CodeBlock;
import net.strokkur.jap.code.classmodel.CodeClass;
import net.strokkur.jap.code.classmodel.CodeClassLike;
import net.strokkur.jap.code.classmodel.CodeClassLikeTyped;
import net.strokkur.jap.code.classmodel.CodeConstructor;
import net.strokkur.jap.code.classmodel.CodeEnum;
import net.strokkur.jap.code.classmodel.CodeEnumValue;
import net.strokkur.jap.code.classmodel.CodeField;
import net.strokkur.jap.code.classmodel.CodeInterface;
import net.strokkur.jap.code.classmodel.CodeMethod;
import net.strokkur.jap.code.classmodel.CodeParameterDefinition;
import net.strokkur.jap.code.classmodel.CodePrimaryConstructor;
import net.strokkur.jap.code.classmodel.CodeRecord;
import net.strokkur.jap.code.classmodel.CodeRecordComponent;
import net.strokkur.jap.code.classmodel.MethodLike;
import net.strokkur.jap.code.documentation.AbstractDocumentationRenderer;
import net.strokkur.jap.code.documentation.CodeDocumentation;
import net.strokkur.jap.code.expression.ArrayInitExpression;
import net.strokkur.jap.code.expression.AssignExpression;
import net.strokkur.jap.code.expression.CastExpression;
import net.strokkur.jap.code.expression.CodeExpression;
import net.strokkur.jap.code.expression.ConcatExpression;
import net.strokkur.jap.code.expression.ConstructorInvocation;
import net.strokkur.jap.code.expression.FieldAccess;
import net.strokkur.jap.code.expression.InstanceOfExpr;
import net.strokkur.jap.code.expression.MethodInvocation;
import net.strokkur.jap.code.expression.MethodReference;
import net.strokkur.jap.code.expression.MultilineLambda;
import net.strokkur.jap.code.expression.RequiresBracketsOnAccess;
import net.strokkur.jap.code.expression.SingleLineLambda;
import net.strokkur.jap.code.expression.ThrowExpression;
import net.strokkur.jap.code.expression.UnaryMinusExpression;
import net.strokkur.jap.code.expression.bool.AndExpression;
import net.strokkur.jap.code.expression.bool.EqExpression;
import net.strokkur.jap.code.expression.bool.NeqExpression;
import net.strokkur.jap.code.expression.bool.NotExpression;
import net.strokkur.jap.code.expression.bool.OrExpression;
import net.strokkur.jap.code.expression.bool.ScopedNot;
import net.strokkur.jap.code.expression.simple.CodeBooleanExpression;
import net.strokkur.jap.code.expression.simple.CodeDoubleExpression;
import net.strokkur.jap.code.expression.simple.CodeFloatExpression;
import net.strokkur.jap.code.expression.simple.CodeIntExpression;
import net.strokkur.jap.code.expression.simple.CodeLongExpression;
import net.strokkur.jap.code.expression.simple.CodeNullExpression;
import net.strokkur.jap.code.expression.simple.CodeStringExpression;
import net.strokkur.jap.code.expression.simple.CodeVariableExpression;
import net.strokkur.jap.code.expression.source.FieldMethodSource;
import net.strokkur.jap.code.expression.source.MethodReferenceSource;
import net.strokkur.jap.code.expression.switchexpr.EnhancedSwitchExpression;
import net.strokkur.jap.code.expression.switchexpr.SwitchBranch;
import net.strokkur.jap.code.statement.BlankStatement;
import net.strokkur.jap.code.statement.CodeStatement;
import net.strokkur.jap.code.statement.CommentStatement;
import net.strokkur.jap.code.statement.ExpressionStatement;
import net.strokkur.jap.code.statement.IfStatement;
import net.strokkur.jap.code.statement.ReturnStatement;
import net.strokkur.jap.code.statement.TryStatement;
import net.strokkur.jap.code.statement.VariableDeclarationStatement;
import net.strokkur.jap.code.type.CodeArrayType;
import net.strokkur.jap.code.type.CodeClassType;
import net.strokkur.jap.code.type.CodePrimitiveType;
import net.strokkur.jap.code.type.CodeType;
import net.strokkur.jap.code.type.generic.CodeGenericType;
import net.strokkur.jap.code.type.generic.CodeGenericTypeDefinition;
import net.strokkur.jap.code.type.generic.GenericEnclosure;
import net.strokkur.jap.code.util.Modifiers;
import net.strokkur.jap.code.util.StyleConfig;
import net.strokkur.jap.code.visitor.CodeVisitable;
import net.strokkur.jap.code.visitor.imports.GatheredImports;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class JavaSourcePrintingVisitor extends AbstractSourcePrintingVisitor {
  public JavaSourcePrintingVisitor(
    Supplier<AbstractDocumentationRenderer> documentationRenderer,
    GatheredImports imports,
    String indentString,
    String continuationIndentString
  ) {
    super(documentationRenderer, imports, indentString, continuationIndentString);
  }

  //<editor-fold desc="Utilities"
  private void printSpaced(StringBuilder builder, List<? extends CodeVisitable> methods) {
    methods.forEach(method -> {
      builder.append("\n");
      appendNested(builder, method);
    });
  }

  private StringBuilder visitClassLike(
    CodeClassLike like, String classTypeName,
    Consumer<StringBuilder> printExtra,
    Consumer<StringBuilder> printBody
  ) {
    return append(builder -> {
      printDocumentationIndented(builder, like.documentation());
      printAnnotationsIndented(builder, like.annotations());
      printModifiersIndented(builder, like.modifiers());
      builder.append(classTypeName).append(" ");
      builder.append(like.classType().name());

      if (like instanceof CodeClassLikeTyped typed && !typed.genericTypes().isEmpty()) {
        builder.append("<");
        builder.append(joining(typed.genericTypes()));
        builder.append(">");
      }

      printExtra.accept(builder);
      builder.append(" {");
      printBody.accept(builder);
      builder.append("}\n");
    });
  }

  private StringBuilder visitMethodLike(MethodLike method, Supplier<StringBuilder> typeAndName) {
    return append(builder -> {
      printDocumentationIndented(builder, method.documentation());
      printAnnotationsIndented(builder, method.annotations());
      printModifiersIndented(builder, method.modifiers());

      if (!method.generics().isEmpty()) {
        builder.append("<");
        builder.append(joining(method.generics()));
        builder.append("> ");
      }

      builder.append(typeAndName.get());

      builder.append("(");
      builder.append(joining(method.parameters()));
      builder.append(")");

      if (!method.throwsExceptions().isEmpty()) {
        builder.append(" throws ");
        builder.append(joining(method.throwsExceptions()));
      }

      if (method.codeBlock() instanceof CodeBlock codeBlock) {
        builder.append(" {\n");
        builder.append(codeBlock.accept(this));
        appendIndent(builder);
        builder.append("}\n");
      } else {
        if (method instanceof CodeMethod cm && cm.defaults() != null) {
          builder.append(" default ").append(cm.defaults().accept(this));
        }
        builder.append(";\n");
      }
    });
  }
  //</editor-fold>

  @Override
  public StringBuilder visitAnnotation(CodeAnnotation annotation) {
    return append(builder -> {
      builder.append("@").append(annotation.type().accept(this));
      if (!annotation.parameters().isEmpty()) {
        builder.append("(");
        if (annotation.parameters().size() == 1 && annotation.parameters().getFirst().name().equals("value")) {
          builder.append(annotation.parameters().getFirst().value().accept(this));
        } else {
          builder.append(joining(annotation.parameters()));
        }
        builder.append(")");
      }
    });
  }

  @Override
  public StringBuilder visitAnnotationParameter(CodeAnnotationParameter param) {
    return append(builder -> builder.append(param.name()).append(" = ").append(param.value().accept(this)));
  }

  @Override
  public StringBuilder visitClass(CodeClass codeClass) {
    return visitClassLike(codeClass, "class",
      builder -> {
        if (codeClass.extendsType() != null) {
          builder.append(" extends ").append(codeClass.extendsType().name());
        }
        if (!codeClass.implementsTypes().isEmpty()) {
          builder.append(" implements ").append(joining(codeClass.implementsTypes()));
        }
      },
      builder -> {
        builder.append('\n');
        appendIndented(() -> {
          final List<CodeField> staticFields = codeClass.fields().stream()
            .filter(field -> field.modifiers().contains(Modifiers.STATIC))
            .toList();
          staticFields.forEach(field -> appendNested(builder, field));

          final List<CodeField> instanceFields = codeClass.fields().stream()
            .filter(field -> !field.modifiers().contains(Modifiers.STATIC))
            .toList();

          if (!staticFields.isEmpty() && !instanceFields.isEmpty()) {
            builder.append("\n");
          }
          instanceFields.forEach(field -> appendNested(builder, field));

          final List<CodeMethod> staticMethods = codeClass.methods().stream()
            .filter(method -> method.modifiers().contains(Modifiers.STATIC))
            .toList();
          printSpaced(builder, staticMethods);

          final List<CodeConstructor> constructors = codeClass.constructors();
          printSpaced(builder, constructors);

          final List<CodeMethod> instanceMethods = codeClass.methods().stream()
            .filter(Predicate.not(method -> method.modifiers().contains(Modifiers.STATIC)))
            .toList();
          printSpaced(builder, instanceMethods);
        });
        appendIndent(builder);
      }
    );
  }

  @Override
  public StringBuilder visitInterface(CodeInterface codeInterface) {
    return visitClassLike(codeInterface, "interface",
      builder -> {
        if (!codeInterface.extendsTypes().isEmpty()) {
          builder.append(" extends ").append(joining(codeInterface.extendsTypes()));
        }
      },
      builder -> {
        builder.append('\n');
        appendIndented(() -> {
          codeInterface.fields().forEach(field -> appendNested(builder, field));

          final List<CodeMethod> staticMethods = codeInterface.methods().stream()
            .filter(method -> method.modifiers().contains(Modifiers.STATIC))
            .toList();
          printSpaced(builder, staticMethods);

          final List<CodeMethod> instanceMethods = codeInterface.methods().stream()
            .filter(Predicate.not(method -> method.modifiers().contains(Modifiers.STATIC)))
            .toList();
          printSpaced(builder, instanceMethods);
        });
        appendIndent(builder);
      }
    );
  }

  @Override
  public StringBuilder visitEnum(CodeEnum codeEnum) {
    return visitClassLike(codeEnum, "enum",
      builder -> {
        if (!codeEnum.implementsTypes().isEmpty()) {
          builder.append(" implements ").append(joining(codeEnum.implementsTypes()));
        }
      },
      builder -> {
        builder.append('\n');
        appendIndented(() -> {
          final List<CodeEnumValue> values = codeEnum.values();
          for (int i = 0, valuesSize = values.size(); i < valuesSize; i++) {
            final CodeEnumValue value = values.get(i);
            builder.append(value.accept(this));
            if (i + 1 < valuesSize) {
              builder.append(",\n");
            } else {
              builder.append(";\n");
              break;
            }
          }

          if (!codeEnum.fields().isEmpty() || !codeEnum.methods().isEmpty() || !codeEnum.constructors().isEmpty()) {
            builder.append("\n");
          }

          final List<CodeField> staticFields = codeEnum.fields().stream()
            .filter(field -> field.modifiers().contains(Modifiers.STATIC))
            .toList();
          staticFields.forEach(field -> appendNested(builder, field));

          final List<CodeField> instanceFields = codeEnum.fields().stream()
            .filter(field -> !field.modifiers().contains(Modifiers.STATIC))
            .toList();

          if (!staticFields.isEmpty() && !instanceFields.isEmpty()) {
            builder.append("\n");
          }
          instanceFields.forEach(field -> appendNested(builder, field));

          final List<CodeMethod> staticMethods = codeEnum.methods().stream()
            .filter(method -> method.modifiers().contains(Modifiers.STATIC))
            .toList();
          printSpaced(builder, staticMethods);

          final List<CodeConstructor> constructors = codeEnum.constructors();
          printSpaced(builder, constructors);

          final List<CodeMethod> instanceMethods = codeEnum.methods().stream()
            .filter(Predicate.not(method -> method.modifiers().contains(Modifiers.STATIC)))
            .toList();
          printSpaced(builder, instanceMethods);
        });
        appendIndent(builder);
      }
    );
  }

  @Override
  public StringBuilder visitEnumValue(CodeEnumValue enumValue) {
    return append(builder -> {
      printDocumentationIndented(builder, enumValue.documentation());
      appendIndent(builder);
      builder.append(enumValue.name());
      if (!enumValue.parameters().isEmpty()) {
        builder.append('(').append(joining(enumValue.parameters())).append(')');
      }
    });
  }

  @Override
  public StringBuilder visitRecord(CodeRecord record) {
    return visitClassLike(record, "record",
      builder -> {
        builder.append("(");
        if (!record.components().isEmpty()) {
          builder.append('\n');
          appendIndented(() -> {
            final int components = record.components().size();
            for (int i = 0; i < components; i++) {
              final CodeRecordComponent component = record.components().get(i);
              appendIndent(builder);
              builder.append(component.accept(this));
              if (i + 1 < components) {
                builder.append(",\n");
              } else {
                builder.append("\n");
              }
            }
          });
          appendIndent(builder);
        }
        builder.append(")");

        if (!record.implementsTypes().isEmpty()) {
          builder.append(" implements ").append(joining(record.implementsTypes()));
        }
      },
      builder -> {
        builder.append('\n');
        appendIndented(() -> {
          record.fields().forEach(field -> appendNested(builder, field));

          final List<CodeMethod> staticMethods = record.methods().stream()
            .filter(method -> method.modifiers().contains(Modifiers.STATIC))
            .toList();
          printSpaced(builder, staticMethods);

          final CodePrimaryConstructor primaryConstructor = record.primaryConstructor();
          if (primaryConstructor != null) {
            printSpaced(builder, List.of(primaryConstructor));
          }

          final List<CodeConstructor> constructors = record.additionalConstructors();
          printSpaced(builder, constructors);

          final List<CodeMethod> instanceMethods = record.methods().stream()
            .filter(Predicate.not(method -> method.modifiers().contains(Modifiers.STATIC)))
            .toList();
          printSpaced(builder, instanceMethods);
        });
        appendIndent(builder);
      }
    );
  }

  @Override
  public StringBuilder visitRecordComponent(CodeRecordComponent recordComponent) {
    return append(builder -> {
      if (recordComponent.hasAnnotations()) {
        builder.append(joining(recordComponent.annotations(), " "));
        builder.append(' ');
      }
      builder.append(recordComponent.type().accept(this));
      builder.append(' ').append(recordComponent.name());
    });
  }

  @Override
  public StringBuilder visitAnnotationType(CodeAnnotationType annotationType) {
    return visitClassLike(annotationType, "@interface",
      this::nullConsumer,
      builder -> {
        builder.append('\n');
        appendIndented(() -> {
          annotationType.fields().forEach(field -> appendNested(builder, field));
          printSpaced(builder, annotationType.methods());
        });
        appendIndent(builder);
      }
    );
  }

  @Override
  public StringBuilder visitConstructor(CodeConstructor ctor) {
    return visitMethodLike(ctor, () -> ctor.type().accept(this));
  }

  @Override
  public StringBuilder visitPrimaryConstructor(CodePrimaryConstructor ctor) {
    return append(builder -> {
      printDocumentationIndented(builder, ctor.documentation());
      printAnnotationsIndented(builder, ctor.annotations());
      printModifiersIndented(builder, ctor.modifiers());

      if (!ctor.generics().isEmpty()) {
        builder.append("<");
        builder.append(joining(ctor.generics()));
        builder.append("> ");
      }

      builder.append(ctor.type().accept(this));

      if (!ctor.throwsExceptions().isEmpty()) {
        builder.append(" throws ");
        builder.append(joining(ctor.throwsExceptions()));
      }

      builder.append(" {\n");
      builder.append(ctor.code().accept(this));
      appendIndent(builder);
      builder.append("}\n");
    });
  }

  @Override
  public StringBuilder visitMethod(CodeMethod method) {
    return visitMethodLike(method, () -> append(builder -> {
      builder.append(method.returnType().accept(this));
      builder.append(" ");
      builder.append(method.name());
    }));
  }

  @Override
  public StringBuilder visitField(CodeField field) {
    return append(builder -> {
      printModifiersIndented(builder, field.modifiers());
      if (!field.annotations().isEmpty()) {
        builder.append(joining(field.annotations(), " "));
        builder.append(" ");
      }
      appendNested(builder, field.type());
      builder.append(" ");
      builder.append(field.name());
      if (field.initializer() != null) {
        builder.append(" = ");
        appendNested(builder, field.initializer());
      }
      builder.append(";\n");
    });
  }

  @Override
  public StringBuilder visitParameterDefinition(CodeParameterDefinition parameter) {
    return append(builder -> {
      if (parameter.hasAnnotations()) {
        final String annotationString = parameter.annotations().stream()
          .map(anno -> anno.accept(this).toString())
          .collect(Collectors.joining(" "));
        builder.append(annotationString).append(" ");
      }

      builder.append(parameter.type().accept(this));
      if (parameter.varargs()) {
        builder.append("...");
      }
      builder.append(" ").append(parameter.name());
    });
  }

  @Override
  public StringBuilder visitExpression(CodeExpression expression) {
    return append(builder -> {
      switch (expression) {
        case CodeBooleanExpression(boolean value) -> builder.append(value);

        case CodeDoubleExpression(double value) -> builder.append(value).append("d");

        case CodeFloatExpression(float value) -> builder.append(value).append("f");

        case CodeIntExpression(int value) -> builder.append(value);

        case CodeLongExpression(long value) -> builder.append(value).append("l");

        case CodeNullExpression ignored -> builder.append("null");

        case CodeStringExpression(String value) -> builder.append('"').append(value).append('"');

        case CodeVariableExpression(String name) -> builder.append(name);

        // Boolean expressions
        case NotExpression(CodeExpression contained) -> {
          builder.append('!');
          appendParenthesesMaybe(builder, contained, contained instanceof ScopedNot || contained instanceof RequiresBracketsOnAccess);
        }

        case AndExpression(CodeExpression left, CodeExpression right) -> {
          appendParenthesesMaybe(builder, left, left instanceof OrExpression || left instanceof RequiresBracketsOnAccess);
          builder.append(" && ");
          appendParenthesesMaybe(builder, right, right instanceof OrExpression || right instanceof RequiresBracketsOnAccess);
        }

        case OrExpression(CodeExpression left, CodeExpression right) -> {
          appendBrackets(builder, left);
          builder.append(" || ");
          appendBrackets(builder, right);
        }

        case EqExpression(CodeExpression left, CodeExpression right) -> {
          builder.append(left.accept(this));
          builder.append(" == ");
          builder.append(right.accept(this));
        }

        case NeqExpression(CodeExpression left, CodeExpression right) -> {
          builder.append(left.accept(this));
          builder.append(" != ");
          builder.append(right.accept(this));
        }

        // Other
        case AssignExpression(CodeExpression leftSide, CodeExpression rightSide) -> builder
          .append(leftSide.accept(this))
          .append(" = ")
          .append(rightSide.accept(this));

        case CastExpression(CodeExpression from, CodeType into) -> builder
          .append('(')
          .append(into.accept(this))
          .append(") ")
          .append(from.accept(this));

        case ConstructorInvocation(
          CodeClassType type, List<CodeExpression> parameters, @Nullable FieldMethodSource source, StyleConfig style
        ) -> {
          final boolean hasLambdaBlock = printMethodHead(builder, parameters, source, style);
          builder.append("new ");
          if (source != null) {
            builder.append(type.name());
          } else {
            builder.append(type.accept(this));
          }
          appendInvocationParams(builder, parameters, style, hasLambdaBlock);
        }

        case ArrayInitExpression array -> {
          if (array.type() != null) {
            builder.append("new ");
            builder.append(array.type().accept(this));
          }
          if (array.values() == null) {
            builder.append("[");
            builder.append(array.arrayLength());
            builder.append("]");
          } else {
            if (array.type() != null) {
              builder.append("[");
              builder.append("]");
            }
            builder.append("{");
            builder.append(joining(array.values()));
            builder.append("}");
          }
        }

        case FieldAccess(@Nullable FieldMethodSource source, String fieldName) -> {
          if (source == null) {
            builder.append(fieldName);
          } else {
            appendBrackets(builder, source);
            builder.append(".").append(fieldName);
          }
        }

        case InstanceOfExpr(
          CodeExpression source, CodeClassType classType, @Nullable String targetVariable, boolean isInverted
        ) -> {
          if (isInverted) {
            builder.append("!(");
          }
          builder.append(source.accept(this));
          builder.append(" instanceof ");
          builder.append(classType.accept(this));
          if (targetVariable != null) {
            builder.append(" ").append(targetVariable);
          }
          if (isInverted) {
            builder.append(")");
          }
        }

        case MethodInvocation(
          String methodName, @Nullable FieldMethodSource source, List<CodeExpression> parameters, StyleConfig style
        ) -> {
          final boolean hasLambdaBlock = printMethodHead(builder, parameters, source, style);
          builder.append(methodName);
          appendInvocationParams(builder, parameters, style, hasLambdaBlock);
        }

        case MethodReference(MethodReferenceSource source, String methodName) -> {
          appendBrackets(builder, source);
          builder
            .append("::")
            .append(methodName);
        }

        case ThrowExpression(CodeExpression inner) -> {
          builder.append("throw").append(" ").append(inner.accept(this));
        }

        case MultilineLambda(List<String> lambdaParameters, CodeBlock lambdaBlock) -> {
          appendLambdaHead(builder, lambdaParameters);
          builder.append("{\n");
          appendBlockFromLineIndent(() -> {
            builder.append(lambdaBlock.accept(this));
            appendIndent(builder);
          });
          builder.append("}");
        }

        case SingleLineLambda(List<String> lambdaParameters, CodeExpression codeExpression) -> {
          appendLambdaHead(builder, lambdaParameters);
          builder.append(codeExpression.accept(this));
        }

        case EnhancedSwitchExpression(
          CodeExpression head, List<SwitchBranch.CaseBranch> branches, @Nullable SwitchBranch defaultBranch
        ) -> {
          builder.append("switch (");
          builder.append(head.accept(this));
          builder.append(") {\n");
          appendIndented(() -> {
            builder.append(joining(branches, ""));
            if (defaultBranch != null) {
              builder.append(defaultBranch.accept(this));
            }
          });
          appendIndent(builder);
          builder.append("}");
        }

        case ConcatExpression(List<CodeExpression> expressions) -> builder.append(joining(expressions, " + "));

        case UnaryMinusExpression(CodeExpression expr) -> {
          builder.append("-");
          appendBrackets(builder, expr);
        }

        default -> throw new IllegalArgumentException("Unrecognized expression type: " + expression.getClass());
      }
    });
  }

  private boolean printMethodHead(StringBuilder builder, List<CodeExpression> parameters, @Nullable FieldMethodSource source, StyleConfig style) {
    final boolean hasLambdaBlock = source != null && opensLambdaBlock(parameters, style);
    if (source != null) {
      appendBrackets(builder, source);
      if (style.newline()) {
        builder.append("\n");
        appendContinuationIndent(builder, hasLambdaBlock);
      }
      builder.append(".");
    }
    return hasLambdaBlock;
  }

  @Override
  public StringBuilder visitEnhancedSwitchBranch(SwitchBranch branch) {
    return append(builder -> {
      appendIndent(builder);
      if (branch instanceof SwitchBranch.CaseBranch caseBranch) {
        builder.append("case ").append(caseBranch.condition().accept(this));
      } else {
        builder.append("default");
      }

      builder.append(" -> ");
      if (branch.operation() instanceof CodeBlock) {
        builder.append("{\n");
        builder.append(branch.operation().accept(this));
        appendIndent(builder);
        builder.append("}\n");
      } else {
        builder.append(branch.operation().accept(this));
        builder.append(";\n");
      }
    });
  }

  @Override
  public StringBuilder visitMatch(SwitchBranch.Match match) {
    return switch (match) {
      case SwitchBranch.MatchExpr matchExpr -> matchExpr.expr().accept(this);
      case SwitchBranch.MatchType matchType -> append(builder -> {
        builder.append(matchType.classType().accept(this));
        builder.append(" ").append(matchType.name());
        if (matchType.when() != null) {
          builder.append(" when ").append(matchType.when().accept(this));
        }
      });
    };
  }

  @Override
  public StringBuilder visitStatement(CodeStatement statement) {
    return append(builder -> {
      if (statement instanceof BlankStatement) {
        builder.append("\n");
        return;
      }

      if (statement instanceof CommentStatement(String content)) {
        for (String line : content.split("\n")) {
          appendIndent(builder);
          builder.append("// ").append(line.strip()).append("\n");
        }
        return;
      }

      appendIndent(builder);

      if (statement instanceof IfStatement(CodeExpression expr, CodeBlock ifTrue, @Nullable CodeBlock ifFalse)) {
        builder.append("if (").append(expr.accept(this)).append(") {\n");
        builder.append(ifTrue.accept(this));
        appendIndent(builder);
        builder.append("}");
        if (ifFalse != null) {
          builder.append(" {\n");
          builder.append(ifFalse.accept(this));
          appendIndent(builder);
          builder.append("}");
        }
        builder.append("\n");
        return;
      }

      // @formatter:off
      if (statement instanceof TryStatement(CodeBlock tryBlock, List<TryStatement.CatchStatement> catchStatements, @Nullable CodeBlock finallyBlock)) {
        // @formatter:on
        builder.append("try {\n");
        builder.append(tryBlock.accept(this));
        appendIndent(builder);
        builder.append("}");
        for (TryStatement.CatchStatement catchStmt : catchStatements) {
          builder.append(" catch (");
          builder.append(catchStmt.exceptionTypes().stream()
            .map(type -> type.accept(this).toString())
            .collect(Collectors.joining(" | ")));
          builder.append(" ").append(catchStmt.catchName()).append(") {\n");
          builder.append(catchStmt.catchBlock().accept(this));
          appendIndent(builder);
          builder.append("}");
        }
        if (finallyBlock != null) {
          builder.append(" finally {\n");
          builder.append(finallyBlock.accept(this));
          appendIndent(builder);
          builder.append("}");
        }
        builder.append("\n");
        return;
      }

      switch (statement) {

        case ExpressionStatement(CodeExpression expression) -> builder.append(expression.accept(this));

        case ReturnStatement(@Nullable CodeExpression returnExpression) -> {
          builder.append("return");
          if (returnExpression != null) {
            builder.append(" ").append(returnExpression.accept(this));
          }
        }

        case VariableDeclarationStatement(
          CodeType variableType, String name, @Nullable CodeExpression assignment, boolean isFinal
        ) -> {
          if (isFinal) {
            builder.append("final ");
          }
          builder.append(variableType.accept(this)).append(" ").append(name);
          if (assignment != null) {
            builder.append(" = ").append(assignment.accept(this));
          }
        }

        default -> throw new IllegalArgumentException("Unrecognized statement type: " + statement.getClass());
      }

      builder.append(";\n");
    });
  }

  @Override
  public StringBuilder visitType(CodeType type) {
    return append(builder -> {
      switch (type) {
        case CodeArrayType arrayType -> {
          builder.append(arrayType.inner().accept(this));
          if (!arrayType.annotations().isEmpty()) {
            builder.append(" ").append(joining(arrayType.annotations(), " ")).append(" ");
          }
          builder.append("[]");
        }

        case CodeClassType classType -> {
          if (!classType.annotations().isEmpty()) {
            builder.append(joining(classType.annotations(), " ")).append(" ");
          }
          if (imports.hasImport(classType)) {
            builder.append(classType.simpleName());
          } else {
            builder.append(classType.fullyQualifiedName());
          }
          if (classType.genericTypes() != null) {
            builder.append("<");
            builder.append(joining(classType.genericTypes()));
            builder.append(">");
          }
        }

        case CodeGenericType genericType -> {
          //@formatter:off
          if (genericType.genericName() == null && genericType.enclosure() instanceof GenericEnclosure.TypeEnclosure(CodeType encloses)) {
            //@formatter:on
            builder.append(encloses.accept(this));
            return;
          }

          if (!genericType.annotations().isEmpty()) {
            builder.append(joining(genericType.annotations(), " ")).append(" ");
          }

          builder.append(genericType.genericName() == null ? "?" : genericType.genericName());
          if (genericType.enclosure() != null) {
            builder.append(" ").append(genericType.enclosure().accept(this));
          }
        }

        case CodePrimitiveType primitiveType -> {
          if (!primitiveType.annotations().isEmpty()) {
            builder.append(joining(primitiveType.annotations(), " ")).append(" ");
          }
          builder.append(primitiveType.name());
        }

        default -> throw new IllegalArgumentException("Unrecognized type: " + type.getClass());
      }
    });
  }

  @Override
  public StringBuilder visitCodeBlock(CodeBlock block) {
    return append(builder -> appendIndented(() -> {
      for (CodeStatement statement : block.statements()) {
        builder.append(statement.accept(this));
      }
    }));
  }

  @Override
  public StringBuilder visitGenericTypeDefinition(CodeGenericTypeDefinition genericTypeDefinition) {
    return append(builder -> {
      builder.append(genericTypeDefinition.name());
      if (genericTypeDefinition.enclosure() != null) {
        builder.append(" ");
        builder.append(genericTypeDefinition.enclosure().accept(this));
      }
    });
  }

  @Override
  public StringBuilder visitGenericEnclosure(GenericEnclosure enclosure) {
    return append(builder -> {
      switch (enclosure) {
        case GenericEnclosure.ExtendsEnclosure(CodeType encloses) -> {
          builder.append("extends ").append(encloses.accept(this));
        }
        case GenericEnclosure.SuperEnclosure(CodeType encloses) -> {
          builder.append("super ").append(encloses.accept(this));
        }
        case GenericEnclosure.TypeEnclosure(CodeType encloses) -> builder.append(encloses.accept(this));
      }
    });
  }

  @Override
  public StringBuilder visitDocumentation(CodeDocumentation documentation) {
    throw new IllegalStateException("Not implemented; use the DocumentationRenderer instead.");
  }

  private boolean opensLambdaBlock(List<CodeExpression> parameters, StyleConfig style) {
    return style.newline() && parameters.stream().anyMatch(MultilineLambda.class::isInstance);
  }

  private void appendContinuationIndent(StringBuilder builder, boolean lambdaBlockArg) {
    if (lambdaBlockArg) {
      appendIndented(() -> appendIndent(builder));
    } else {
      appendWrapIndented(() -> appendIndent(builder));
    }
  }

  private void appendInvocationParams(StringBuilder builder, List<CodeExpression> parameters, StyleConfig style, boolean lambdaBlockArg) {
    if (lambdaBlockArg) {
      appendIndented(() -> appendMethodCallParams(builder, parameters, style));
    } else {
      appendMethodCallParams(builder, parameters, style);
    }
  }

  private void appendLambdaHead(StringBuilder builder, List<String> lambdaParams) {
    if (lambdaParams.size() != 1) {
      builder.append("(");
      builder.append(String.join(", ", lambdaParams));
      builder.append(")");
    } else {
      builder.append(lambdaParams.getFirst());
    }
    builder.append(" -> ");
  }

  private <R> void nullConsumer(R value) {

  }
}
