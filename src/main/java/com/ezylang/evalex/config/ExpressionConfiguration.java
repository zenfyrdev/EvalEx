/*
  Copyright 2012-2022 Udo Klimaschewski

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
package com.ezylang.evalex.config;

import com.ezylang.evalex.data.DataAccessorIfc;
import com.ezylang.evalex.data.DummyDataAccessor;
import com.ezylang.evalex.data.EvaluationValue;
import com.ezylang.evalex.data.adapter.TypeAdapterRegistry;
import com.ezylang.evalex.data.adapter.basic.ImmutableMapAdapter;
import com.ezylang.evalex.data.adapter.basic.ListAdapter;
import com.ezylang.evalex.data.adapter.basic.MapAdapter;
import com.ezylang.evalex.data.conversion.DefaultEvaluationValueConverter;
import com.ezylang.evalex.data.conversion.EvaluationValueConverterIfc;
import com.ezylang.evalex.data.number.NumberUtils;
import com.ezylang.evalex.functions.basic.AbsFunction;
import com.ezylang.evalex.functions.basic.AverageFunction;
import com.ezylang.evalex.functions.basic.CeilingFunction;
import com.ezylang.evalex.functions.basic.CoalesceFunction;
import com.ezylang.evalex.functions.basic.FactFunction;
import com.ezylang.evalex.functions.basic.FloorFunction;
import com.ezylang.evalex.functions.basic.IfFunction;
import com.ezylang.evalex.functions.basic.Log10Function;
import com.ezylang.evalex.functions.basic.LogFunction;
import com.ezylang.evalex.functions.basic.MaxFunction;
import com.ezylang.evalex.functions.basic.MinFunction;
import com.ezylang.evalex.functions.basic.NotFunction;
import com.ezylang.evalex.functions.basic.RandomFunction;
import com.ezylang.evalex.functions.basic.RoundFunction;
import com.ezylang.evalex.functions.basic.SqrtFunction;
import com.ezylang.evalex.functions.basic.SumFunction;
import com.ezylang.evalex.functions.basic.SwitchFunction;
import com.ezylang.evalex.functions.datetime.DateTimeFormatFunction;
import com.ezylang.evalex.functions.datetime.DateTimeNewFunction;
import com.ezylang.evalex.functions.datetime.DateTimeNowFunction;
import com.ezylang.evalex.functions.datetime.DateTimeParseFunction;
import com.ezylang.evalex.functions.datetime.DateTimeToEpochFunction;
import com.ezylang.evalex.functions.datetime.DateTimeTodayFunction;
import com.ezylang.evalex.functions.datetime.DurationFromMillisFunction;
import com.ezylang.evalex.functions.datetime.DurationNewFunction;
import com.ezylang.evalex.functions.datetime.DurationParseFunction;
import com.ezylang.evalex.functions.datetime.DurationToMillisFunction;
import com.ezylang.evalex.functions.string.StringContains;
import com.ezylang.evalex.functions.string.StringEndsWithFunction;
import com.ezylang.evalex.functions.string.StringFormatFunction;
import com.ezylang.evalex.functions.string.StringLeftFunction;
import com.ezylang.evalex.functions.string.StringLengthFunction;
import com.ezylang.evalex.functions.string.StringLowerFunction;
import com.ezylang.evalex.functions.string.StringMatchesFunction;
import com.ezylang.evalex.functions.string.StringRightFunction;
import com.ezylang.evalex.functions.string.StringSplitFunction;
import com.ezylang.evalex.functions.string.StringStartsWithFunction;
import com.ezylang.evalex.functions.string.StringSubstringFunction;
import com.ezylang.evalex.functions.string.StringTrimFunction;
import com.ezylang.evalex.functions.string.StringUpperFunction;
import com.ezylang.evalex.functions.trigonometric.AcosFunction;
import com.ezylang.evalex.functions.trigonometric.AcosHFunction;
import com.ezylang.evalex.functions.trigonometric.AcosRFunction;
import com.ezylang.evalex.functions.trigonometric.AcotFunction;
import com.ezylang.evalex.functions.trigonometric.AcotHFunction;
import com.ezylang.evalex.functions.trigonometric.AcotRFunction;
import com.ezylang.evalex.functions.trigonometric.AsinFunction;
import com.ezylang.evalex.functions.trigonometric.AsinHFunction;
import com.ezylang.evalex.functions.trigonometric.AsinRFunction;
import com.ezylang.evalex.functions.trigonometric.Atan2Function;
import com.ezylang.evalex.functions.trigonometric.Atan2RFunction;
import com.ezylang.evalex.functions.trigonometric.AtanFunction;
import com.ezylang.evalex.functions.trigonometric.AtanHFunction;
import com.ezylang.evalex.functions.trigonometric.AtanRFunction;
import com.ezylang.evalex.functions.trigonometric.CosFunction;
import com.ezylang.evalex.functions.trigonometric.CosHFunction;
import com.ezylang.evalex.functions.trigonometric.CosRFunction;
import com.ezylang.evalex.functions.trigonometric.CotFunction;
import com.ezylang.evalex.functions.trigonometric.CotHFunction;
import com.ezylang.evalex.functions.trigonometric.CotRFunction;
import com.ezylang.evalex.functions.trigonometric.CscFunction;
import com.ezylang.evalex.functions.trigonometric.CscHFunction;
import com.ezylang.evalex.functions.trigonometric.CscRFunction;
import com.ezylang.evalex.functions.trigonometric.DegFunction;
import com.ezylang.evalex.functions.trigonometric.RadFunction;
import com.ezylang.evalex.functions.trigonometric.SecFunction;
import com.ezylang.evalex.functions.trigonometric.SecHFunction;
import com.ezylang.evalex.functions.trigonometric.SecRFunction;
import com.ezylang.evalex.functions.trigonometric.SinFunction;
import com.ezylang.evalex.functions.trigonometric.SinHFunction;
import com.ezylang.evalex.functions.trigonometric.SinRFunction;
import com.ezylang.evalex.functions.trigonometric.TanFunction;
import com.ezylang.evalex.functions.trigonometric.TanHFunction;
import com.ezylang.evalex.functions.trigonometric.TanRFunction;
import com.ezylang.evalex.operators.OperatorIfc;
import com.ezylang.evalex.operators.arithmetic.InfixDivisionOperator;
import com.ezylang.evalex.operators.arithmetic.InfixMinusOperator;
import com.ezylang.evalex.operators.arithmetic.InfixModuloOperator;
import com.ezylang.evalex.operators.arithmetic.InfixMultiplicationOperator;
import com.ezylang.evalex.operators.arithmetic.InfixPlusOperator;
import com.ezylang.evalex.operators.arithmetic.InfixPowerOfOperator;
import com.ezylang.evalex.operators.arithmetic.PrefixMinusOperator;
import com.ezylang.evalex.operators.arithmetic.PrefixPlusOperator;
import com.ezylang.evalex.operators.booleans.InfixAndOperator;
import com.ezylang.evalex.operators.booleans.InfixEqualsOperator;
import com.ezylang.evalex.operators.booleans.InfixGreaterEqualsOperator;
import com.ezylang.evalex.operators.booleans.InfixGreaterOperator;
import com.ezylang.evalex.operators.booleans.InfixLessEqualsOperator;
import com.ezylang.evalex.operators.booleans.InfixLessOperator;
import com.ezylang.evalex.operators.booleans.InfixNotEqualsOperator;
import com.ezylang.evalex.operators.booleans.InfixOrOperator;
import com.ezylang.evalex.operators.booleans.PrefixNotOperator;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Supplier;
import lombok.Builder;
import lombok.Getter;

/**
 * The expression configuration can be used to configure various aspects of expression parsing and
 * evaluation. <br>
 * A <code>Builder</code> is provided to create custom configurations, e.g.: <br>
 *
 * <pre>
 *   ExpressionConfiguration config = ExpressionConfiguration.builder().mathContext(MathContext.DECIMAL32).arraysAllowed(false).build();
 * </pre>
 *
 * <br>
 * Additional operators and functions can be added to an existing configuration:<br>
 *
 * <pre>
 *     ExpressionConfiguration.defaultConfiguration()
 *        .withAdditionalOperators(
 *            Map.entry("++", new PrefixPlusPlusOperator()),
 *            Map.entry("++", new PostfixPlusPlusOperator()))
 *        .withAdditionalFunctions(Map.entry("save", new SaveFunction()),
 *            Map.entry("update", new UpdateFunction()));
 * </pre>
 */
@Builder(toBuilder = true)
@Getter
public class ExpressionConfiguration {

  /** The standard set constants for EvalEx. */
  public static final ConstantCollection StandardConstants = getStandardConstants();

  /** Setting the decimal places to unlimited, will disable intermediate rounding. */
  public static final int DECIMAL_PLACES_ROUNDING_UNLIMITED = -1;

  /**
   * The default date time formatters used when parsing a date string. Each format will be tried and
   * the first matching will be used.
   *
   * <ul>
   *   <li>{@link DateTimeFormatter#ISO_DATE_TIME}
   *   <li>{@link DateTimeFormatter#ISO_DATE}
   *   <li>{@link DateTimeFormatter#ISO_LOCAL_DATE_TIME}
   *   <li>{@link DateTimeFormatter#ISO_LOCAL_DATE}
   * </ul>
   */
  protected static final List<DateTimeFormatter> DEFAULT_DATE_TIME_FORMATTERS =
      new ArrayList<>(List.of(
          DateTimeFormatter.ISO_DATE_TIME,
          DateTimeFormatter.ISO_DATE,
          DateTimeFormatter.ISO_LOCAL_DATE_TIME,
          DateTimeFormatter.ISO_LOCAL_DATE,
          DateTimeFormatter.RFC_1123_DATE_TIME));

  /** The operator dictionary holds all operators that will be allowed in an expression. */
  @Builder.Default
  private final OperatorDictionary operatorDictionary = OperatorDictionary.builder()
      // arithmetic
      .addOperator("+", new PrefixPlusOperator())
      .addOperator("-", new PrefixMinusOperator())
      .addOperator("+", new InfixPlusOperator())
      .addOperator("-", new InfixMinusOperator())
      .addOperator("*", new InfixMultiplicationOperator())
      .addOperator("/", new InfixDivisionOperator())
      .addOperator("^", new InfixPowerOfOperator())
      .addOperator("%", new InfixModuloOperator())
      // booleans
      .addOperator("=", new InfixEqualsOperator())
      .addOperator("==", new InfixEqualsOperator())
      .addOperator("!=", new InfixNotEqualsOperator())
      .addOperator("<>", new InfixNotEqualsOperator())
      .addOperator(">", new InfixGreaterOperator())
      .addOperator(">=", new InfixGreaterEqualsOperator())
      .addOperator("<", new InfixLessOperator())
      .addOperator("<=", new InfixLessEqualsOperator())
      .addOperator("&&", new InfixAndOperator())
      .addOperator("||", new InfixOrOperator())
      .addOperator("!", new PrefixNotOperator())
      .build();

  /** The function dictionary holds all functions that will be allowed in an expression. */
  @Builder.Default
  private final FunctionDictionary functionDictionary = FunctionDictionary.builder()
      // basic functions
      .addFunction("ABS", new AbsFunction())
      .addFunction("AVERAGE", new AverageFunction())
      .addFunction("CEILING", new CeilingFunction())
      .addFunction("COALESCE", new CoalesceFunction())
      .addFunction("FACT", new FactFunction())
      .addFunction("FLOOR", new FloorFunction())
      .addFunction("IF", new IfFunction())
      .addFunction("LOG", new LogFunction())
      .addFunction("LOG10", new Log10Function())
      .addFunction("MAX", new MaxFunction())
      .addFunction("MIN", new MinFunction())
      .addFunction("NOT", new NotFunction())
      .addFunction("RANDOM", new RandomFunction())
      .addFunction("ROUND", new RoundFunction())
      .addFunction("SQRT", new SqrtFunction())
      .addFunction("SUM", new SumFunction())
      .addFunction("SWITCH", new SwitchFunction())
      // trigonometric
      .addFunction("ACOS", new AcosFunction())
      .addFunction("ACOSH", new AcosHFunction())
      .addFunction("ACOSR", new AcosRFunction())
      .addFunction("ACOT", new AcotFunction())
      .addFunction("ACOTH", new AcotHFunction())
      .addFunction("ACOTR", new AcotRFunction())
      .addFunction("ASIN", new AsinFunction())
      .addFunction("ASINH", new AsinHFunction())
      .addFunction("ASINR", new AsinRFunction())
      .addFunction("ATAN", new AtanFunction())
      .addFunction("ATAN2", new Atan2Function())
      .addFunction("ATAN2R", new Atan2RFunction())
      .addFunction("ATANH", new AtanHFunction())
      .addFunction("ATANR", new AtanRFunction())
      .addFunction("COS", new CosFunction())
      .addFunction("COSH", new CosHFunction())
      .addFunction("COSR", new CosRFunction())
      .addFunction("COT", new CotFunction())
      .addFunction("COTH", new CotHFunction())
      .addFunction("COTR", new CotRFunction())
      .addFunction("CSC", new CscFunction())
      .addFunction("CSCH", new CscHFunction())
      .addFunction("CSCR", new CscRFunction())
      .addFunction("DEG", new DegFunction())
      .addFunction("RAD", new RadFunction())
      .addFunction("SIN", new SinFunction())
      .addFunction("SINH", new SinHFunction())
      .addFunction("SINR", new SinRFunction())
      .addFunction("SEC", new SecFunction())
      .addFunction("SECH", new SecHFunction())
      .addFunction("SECR", new SecRFunction())
      .addFunction("TAN", new TanFunction())
      .addFunction("TANH", new TanHFunction())
      .addFunction("TANR", new TanRFunction())
      // string functions
      .addFunction("STR_CONTAINS", new StringContains())
      .addFunction("STR_ENDS_WITH", new StringEndsWithFunction())
      .addFunction("STR_FORMAT", new StringFormatFunction())
      .addFunction("STR_LEFT", new StringLeftFunction())
      .addFunction("STR_LENGTH", new StringLengthFunction())
      .addFunction("STR_LOWER", new StringLowerFunction())
      .addFunction("STR_MATCHES", new StringMatchesFunction())
      .addFunction("STR_RIGHT", new StringRightFunction())
      .addFunction("STR_SPLIT", new StringSplitFunction())
      .addFunction("STR_STARTS_WITH", new StringStartsWithFunction())
      .addFunction("STR_SUBSTRING", new StringSubstringFunction())
      .addFunction("STR_TRIM", new StringTrimFunction())
      .addFunction("STR_UPPER", new StringUpperFunction())
      // date time functions
      .addFunction("DT_DATE_NEW", new DateTimeNewFunction())
      .addFunction("DT_DATE_PARSE", new DateTimeParseFunction())
      .addFunction("DT_DATE_FORMAT", new DateTimeFormatFunction())
      .addFunction("DT_DATE_TO_EPOCH", new DateTimeToEpochFunction())
      .addFunction("DT_DURATION_NEW", new DurationNewFunction())
      .addFunction("DT_DURATION_FROM_MILLIS", new DurationFromMillisFunction())
      .addFunction("DT_DURATION_TO_MILLIS", new DurationToMillisFunction())
      .addFunction("DT_DURATION_PARSE", new DurationParseFunction())
      .addFunction("DT_NOW", new DateTimeNowFunction())
      .addFunction("DT_TODAY", new DateTimeTodayFunction())
      .build();

  /**
   * The data accessor is responsible for accessing variable and constant values in an expression.
   * The supplier will be called once for each new expression, the default is to create a new {@link
   * DummyDataAccessor} instance for each expression, providing a new storage for each
   * expression.
   */
  @Builder.Default
  private final DataAccessorIfc dataAccessor = DummyDataAccessor.INSTANCE;

  /**
   * Default constants will be added automatically to each expression and can be used in expression
   * evaluation.
   */
  @Builder.Default
  private final ConstantCollection defaultConstants = getStandardConstants();

  @Builder.Default
  private final Supplier<Map<String, EvaluationValue>> parameterMapSupplier =
      () -> new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

  /** Support for implicit multiplication, like in (a+b)(b+c) are allowed or not. */
  @Builder.Default
  private final boolean implicitMultiplicationAllowed = true;

  /** Support for single quote string literals, like in 'Hello World' are allowed or not. */
  @Builder.Default
  private final boolean singleQuoteStringLiteralsAllowed = false;

  /**
   * The power of operator precedence, can be set higher {@link
   * OperatorIfc#OPERATOR_PRECEDENCE_POWER_HIGHER} or to a custom value.
   */
  @Builder.Default
  private final int powerOfPrecedence = OperatorIfc.OPERATOR_PRECEDENCE_POWER;

  /**
   * If set to true (default), then the trailing decimal zeros in a number result will be stripped.
   */
  @Builder.Default
  private final boolean stripTrailingZeros = true;

  /** The time zone id. By default, the system default zone ID is used. */
  @Builder.Default
  private final ZoneId zoneId = ZoneId.systemDefault();

  /** The locale. By default, the system default locale is used. */
  @Builder.Default
  private final Locale locale = Locale.getDefault();

  /**
   * The date-time formatters. When parsing, each format will be tried and the first matching will
   * be used. For formatting, only the first will be used.
   *
   * <p>By default, the {@link ExpressionConfiguration#DEFAULT_DATE_TIME_FORMATTERS} are used.
   */
  @Builder.Default
  private final List<DateTimeFormatter> dateTimeFormatters = DEFAULT_DATE_TIME_FORMATTERS;

  /** The converter to use when converting different data types to an {@link EvaluationValue}. */
  @Builder.Default
  private final EvaluationValueConverterIfc evaluationValueConverter =
      new DefaultEvaluationValueConverter();

  /** The type adapter registry for binary structure operator eval */
  @Builder.Default
  private final TypeAdapterRegistry typeAdapterRegistry = getDefaultTypeAdapterRegistry();

  /**
   * Convenience method to create a default configuration.
   *
   * @return A configuration with default settings.
   */
  public static ExpressionConfiguration defaultConfiguration() {
    return ExpressionConfiguration.builder().build();
  }

  private static ConstantCollection getStandardConstants() {
    return ConstantCollection.builder()
        .addConstant("TRUE", EvaluationValue.TRUE)
        .addConstant("FALSE", EvaluationValue.FALSE)
        .addConstant("PI", EvaluationValue.numberValue(NumberUtils.of(Math.PI)))
        .addConstant("E", EvaluationValue.numberValue(NumberUtils.of(Math.E)))
        .addConstant("NULL", EvaluationValue.NULL_VALUE)
        .addConstant(
            "DT_FORMAT_ISO_DATE_TIME",
            EvaluationValue.stringValue("yyyy-MM-dd'T'HH:mm:ss[.SSS][XXX]['['VV']']"))
        .addConstant(
            "DT_FORMAT_LOCAL_DATE_TIME", EvaluationValue.stringValue("yyyy-MM-dd'T'HH:mm:ss[.SSS]"))
        .addConstant("DT_FORMAT_LOCAL_DATE", EvaluationValue.stringValue("yyyy-MM-dd"))
        .build();
  }

  public static TypeAdapterRegistry getDefaultTypeAdapterRegistry() {
    return TypeAdapterRegistry.builder()
        .addAdapter(Map.class, new MapAdapter())
        .addAdapter(List.class, new ListAdapter())
        .addAdapter(ConstantCollection.class, new ImmutableMapAdapter())
        .build();
  }
}
