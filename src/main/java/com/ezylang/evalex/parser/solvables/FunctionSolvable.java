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
package com.ezylang.evalex.parser.solvables;

import com.ezylang.evalex.EvaluationContext;
import com.ezylang.evalex.EvaluationException;
import com.ezylang.evalex.Expression;
import com.ezylang.evalex.data.EvaluationValue;
import com.ezylang.evalex.functions.FunctionIfc;
import com.ezylang.evalex.parser.Token;

public class FunctionSolvable implements Solvable {

  private final FunctionIfc function;
  private final Solvable[] params;
  private final Token token;
  private final boolean[] lazy;

  public FunctionSolvable(FunctionIfc function, Solvable[] params, Token token) {
    this.function = function;
    this.params = params;
    this.token = token;

    boolean[] lazy = new boolean[params.length];
    for (int i = 0; i < params.length; i++) lazy[i] = function.isParameterLazy(i);
    this.lazy = lazy;
  }

  @Override
  public EvaluationValue solve(EvaluationContext context, int depth) throws EvaluationException {
    EvaluationValue[] parameters = new EvaluationValue[params.length];
    for (int i = 0; i < params.length; i++) {
      parameters[i] = lazy[i]
          ? Expression.convertValue(params[i], context)
          : params[i].solve(context, depth + 1);
    }

    function.validatePreEvaluation(token, parameters);
    return function.evaluate(context, token, parameters);
  }
}
