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

import com.ezylang.evalex.config.ExpressionConfiguration;
import com.ezylang.evalex.data.EvaluationValue;
import java.util.Collections;
import java.util.Map;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class EvaluationContext {

  private final ExpressionConfiguration configuration;
  private final Expression expression;
  private final Map<String, EvaluationValue> parameters;
  private final Object context;

  public static EvaluationContextBuilder builder(
      ExpressionConfiguration configuration, Expression expression) {
    return new EvaluationContextBuilder(configuration, expression);
  }

  public EvaluationContext withParameter(String parameter, EvaluationValue value) {
    return this.withParameters(Collections.singletonMap(parameter, value));
  }

  public EvaluationContext withParameters(Map<String, EvaluationValue> map) {
    if (map.isEmpty()) return this;
    Map<String, EvaluationValue> parameters =
        this.configuration.getParameterMapSupplier().get();
    parameters.putAll(this.parameters);
    parameters.putAll(map);
    return new EvaluationContext(
        this.configuration, this.expression, Collections.unmodifiableMap(parameters), this.context);
  }

  public static final class EvaluationContextBuilder {

    private final ExpressionConfiguration configuration;
    private final Map<String, EvaluationValue> parameters;
    private final Expression expression;
    private Object context;

    public EvaluationContextBuilder(ExpressionConfiguration configuration, Expression expression) {
      this.configuration = configuration;
      this.expression = expression;
      this.parameters = configuration.getParameterMapSupplier().get();
    }

    public EvaluationContextBuilder context(Object context) {
      this.context = context;
      return this;
    }

    public EvaluationContextBuilder parameter(String parameter, EvaluationValue value) {
      this.parameters.put(parameter, value);
      return this;
    }

    public EvaluationContext build() {
      return new EvaluationContext(
          this.configuration,
          this.expression,
          Collections.unmodifiableMap(this.parameters),
          this.context);
    }
  }
}
