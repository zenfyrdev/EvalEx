/*
  Copyright 2012-2026 Udo Klimaschewski

  Licensed under the Apache License, Version 2.0 (the "License");
  you may not use this file except in compliance with the License.
  You may obtain a copy of the License at

      http://www.apache.org/licenses/LICENSE-2.0

  Unless required by applicable law or agreed to in writing, software
  distributed under the License is distributed on an "AS IS" BASIS,
  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
  See the License for the specific language governing permissions and
  limitations under the License.
*/
package com.ezylang.evalex;

import static org.assertj.core.api.Assertions.assertThat;

import com.ezylang.evalex.config.ConstantCollection;
import com.ezylang.evalex.config.ExpressionConfiguration;
import com.ezylang.evalex.data.EvaluationValue;
import com.ezylang.evalex.data.adapter.TypeAdapter;
import com.ezylang.evalex.data.adapter.TypeAdapterRegistry;
import com.ezylang.evalex.data.adapter.context.MethodAdapterContext;
import com.ezylang.evalex.data.adapter.context.PropertyAdapterContext;
import com.ezylang.evalex.data.number.NumberUtils;
import com.ezylang.evalex.data.number.NumberValue;
import com.ezylang.evalex.functions.basic.RandomFunction;
import com.ezylang.evalex.functions.basic.RoundFunction;
import com.ezylang.evalex.functions.basic.SqrtFunction;
import com.ezylang.evalex.functions.basic.SumFunction;
import com.ezylang.evalex.parser.ExpressionParser;
import com.ezylang.evalex.parser.ParseException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.stream.Stream;
import org.assertj.core.data.Offset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

public class ExpressionParserTest {

  private ExpressionConfiguration configuration;
  private ExpressionParser parser;

  private static EvaluationValue convert(Object val, ExpressionConfiguration configuration) {
    return configuration.getEvaluationValueConverter().convertObject(val, configuration);
  }

  @BeforeEach
  void setUp() {
    var tempc = ExpressionConfiguration.builder().build();

    ConstantCollection.Builder math = ConstantCollection.builder()
        .addConstant("pi", EvaluationValue.numberValue(Math.PI))
        .addConstant("random", EvaluationValue.binaryValue(new RandomFunction()))
        .addConstant("round", EvaluationValue.binaryValue(new RoundFunction()))
        .addConstant("sqrt2", EvaluationValue.binaryValue(new SqrtFunction()))
        .addConstant("sum", EvaluationValue.binaryValue(new SumFunction()));

    ConstantCollection.Builder consts = ConstantCollection.builder(
            ExpressionConfiguration.StandardConstants)
        .addConstant("math", EvaluationValue.structureValue(math.build()))
        .addConstant("default:thing", convert(new BigDecimal(10), tempc));

    ConstantCollection.Builder objects = ConstantCollection.builder()
        .addConstant("intArray", convert(new int[] {1, 2, 3, 4}, tempc))
        .addConstant("dummy", EvaluationValue.binaryValue(new Dummy()))
        .addConstant("dummysub", EvaluationValue.binaryValue(new DummySubclassSubclass()));
    consts.addConstant("obj", EvaluationValue.structureValue(objects.build()));

    TypeAdapterRegistry.Builder adapterRegistry = TypeAdapterRegistry.builder(
            ExpressionConfiguration.getDefaultTypeAdapterRegistry())
        .addAdapter(Dummy.class, new DummyAdapter());

    configuration = ExpressionConfiguration.builder()
        .defaultConstants(consts.build())
        .typeAdapterRegistry(adapterRegistry.build())
        .build();

    parser = new ExpressionParser(configuration);
  }

  static Stream<Arguments> staticExpressions() {
    return Stream.of(
        Arguments.of("31", NumberUtils.of(31)),
        Arguments.of("+31", NumberUtils.of(31)),
        Arguments.of("-31", NumberUtils.of(-31)),
        Arguments.of("1e2", NumberUtils.of(100)),
        Arguments.of("-1e2", NumberUtils.of(-100)),
        Arguments.of("0xfff", NumberUtils.of(4095)),
        Arguments.of("30 + 20", NumberUtils.of(50)),
        Arguments.of("30 - 10.5", NumberUtils.of(19.5)),
        Arguments.of("5.5 * 2", NumberUtils.of(11)),
        Arguments.of("11 / 2", NumberUtils.of(5.5)),
        Arguments.of("2 ^ 3", NumberUtils.of(8)),
        Arguments.of("100 % 2", NumberUtils.of(0)),
        Arguments.of("23.56676 + 1.24039", NumberUtils.of(24.807)),
        Arguments.of("floor(23.56676)", NumberUtils.of(23)),
        Arguments.of("round(23.56676)", NumberUtils.of(24)),
        Arguments.of("ceiling(23.36676)", NumberUtils.of(24)),
        Arguments.of("hello", NumberUtils.of(15)),
        Arguments.of("sqrt(4)", NumberUtils.of(2)),
        Arguments.of("default:thing / 2", NumberUtils.of(5)),
        Arguments.of("obj.intArray[2]", NumberUtils.of(3)),
        Arguments.of("sqrt(obj.intArray[3])", NumberUtils.of(2)),
        Arguments.of("obj.dummy.value", NumberUtils.of(41)),
        Arguments.of("obj.dummysub.method()", NumberUtils.of(23.123)),
        Arguments.of("obj.dummy.returning(56.1)", NumberUtils.of(56.1)),
        Arguments.of("math.sqrt2(4)", NumberUtils.of(2)),
        Arguments.of("math.sum(4, 6, 2)", NumberUtils.of(12)));
  }

  @ParameterizedTest(name = "[{index}] {0} => {1}")
  @MethodSource("staticExpressions")
  void staticExpressionIsExpected(String expr, NumberValue expected)
      throws EvaluationException, ParseException {
    NumberValue result = solve(expr);

    assertThat(result.doubleValue()).isCloseTo(expected.doubleValue(), Offset.offset(0.0002d));
  }

  @Test
  void randomBetweenZeroAndOne() throws EvaluationException, ParseException {

    NumberValue result = solve("math.random()");

    assertThat(result).isGreaterThanOrEqualTo(NumberUtils.ZERO).isLessThan(NumberUtils.ONE);
  }

  @Test
  void variableObjectFunctionInRange() throws EvaluationException, ParseException {

    NumberValue result = solve("hello + math.random()");

    assertThat(result)
        .isGreaterThanOrEqualTo(NumberUtils.of(15))
        .isLessThanOrEqualTo(NumberUtils.of(16));
  }

  @Test
  void roundHelloRandomInRange() throws EvaluationException, ParseException {

    NumberValue result = solve("math.round(hello + math.random())");

    assertThat(result)
        .isGreaterThanOrEqualTo(NumberUtils.of(15.0))
        .isLessThanOrEqualTo(NumberUtils.of(16.0));
  }

  @Test
  void accessObjectRepeated() throws ParseException, EvaluationException {
    Expression expression = parser.parse("math.pi + math.round(hello + math.random())");
    EvaluationContext ctx = EvaluationContext.builder(configuration, expression)
        .parameter("hello", EvaluationValue.numberValue(15))
        .build();

    for (int i = 0; i < 10; i++) {
      NumberValue result = expression.solve(ctx).getNumberValue();

      assertThat(result)
          .isGreaterThanOrEqualTo(NumberUtils.of(15.0 + Math.PI))
          .isLessThanOrEqualTo(NumberUtils.of(16.0 + Math.PI));
    }
  }

  private NumberValue solve(String expr) throws EvaluationException, ParseException {
    Expression expression = parser.parse(expr);
    EvaluationContext ctx = EvaluationContext.builder(configuration, expression)
        .parameter("hello", EvaluationValue.numberValue(15))
        .build();
    return expression.solve(ctx).getNumberValue();
  }

  private class DummySubclassSubclass extends DummySubclass {}

  private class DummySubclass extends Dummy {}

  private class Dummy {
    private final int value = 41;

    public float method23() {
      return 23.123f;
    }

    public float returning(float value) {
      return value;
    }
  }

  private final class DummyAdapter implements TypeAdapter<Dummy> {

    @Override
    public EvaluationValue getProperty(
        PropertyAdapterContext<Dummy> context, EvaluationContext evalContext)
        throws EvaluationException {
      try {
        Field field = context.getObject().getClass().getDeclaredField(context.getName());
        field.setAccessible(true);
        return Expression.convertValue(field.get(context.getObject()), context.getConfig());
      } catch (Exception e) {
        throw new EvaluationException(
            context.getToken(), "failed to get '" + context.getName() + "'", e);
      }
    }

    @Override
    public EvaluationValue callFunction(
        MethodAdapterContext<Dummy> context, EvaluationContext evalContext)
        throws EvaluationException {
      switch (context.getName()) {
        case "method":
          return Expression.convertValue(context.getObject().method23(), context.getConfig());
        case "returning":
          return Expression.convertValue(
              context
                  .getObject()
                  .returning(
                      context.getArgs()[0].solve(evalContext).getNumberValue().floatValue()),
              context.getConfig());
        default:
          return EvaluationValue.NULL_VALUE;
      }
    }
  }
}
