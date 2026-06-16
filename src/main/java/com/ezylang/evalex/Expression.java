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
package com.ezylang.evalex;

import com.ezylang.evalex.config.ExpressionConfiguration;
import com.ezylang.evalex.data.EvaluationValue;
import com.ezylang.evalex.data.number.NumberUtils;
import com.ezylang.evalex.parser.*;
import com.ezylang.evalex.parser.solvables.Solvable;
import lombok.Getter;

/**
 * Main class that allow creating, parsing, passing parameters and evaluating an expression string.
 *
 * @see <a href="https://github.com/ezylang/EvalEx">EvalEx Homepage</a>
 */
public class Expression implements Solvable {

  @Getter
  private final String expressionString;

  private final Solvable root;

  /**
   * Creates a copy with the same expression string, configuration and syntax tree from an existing
   * expression.
   *
   * @param expressionString The string representation of the expression.
   * @param root The parsed and validated AST.
   * @throws ParseException If there were problems while parsing the existing expression.
   */
  public Expression(String expressionString, Solvable root) throws ParseException {
    this.expressionString = expressionString;
    this.root = root;
  }

  /**
   * Converts a double value to an {@link EvaluationValue} by considering the configured {@link
   * java.math.MathContext}.
   *
   * @param value The double value to covert.
   * @return An {@link EvaluationValue} of type {@link EvaluationValue.DataType#NUMBER}.
   */
  public static EvaluationValue convertDoubleValue(double value) {
    return EvaluationValue.numberValue(NumberUtils.of(value));
  }

  /**
   * Converts an object value to an {@link EvaluationValue} by considering the configuration {@link
   * EvaluationValue(Object, ExpressionConfiguration)}.
   *
   * @param value The object value to covert.
   * @return An {@link EvaluationValue} of the detected type and value.
   */
  public static EvaluationValue convertValue(Object value, EvaluationContext context) {
    return EvaluationValue.of(value, context.getConfiguration());
  }

  public static EvaluationValue convertValue(Object value, ExpressionConfiguration configuration) {
    return EvaluationValue.of(value, configuration);
  }

  @Override
  public EvaluationValue solve(EvaluationContext context, int depth) throws EvaluationException {
    return this.root.solve(context, depth);
  }
}
