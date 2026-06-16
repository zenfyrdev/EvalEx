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
import com.ezylang.evalex.data.EvaluationValue;
import com.ezylang.evalex.parser.Token;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class VariableSolvable implements Solvable {

  private final Token token;

  @Override
  public EvaluationValue solve(EvaluationContext context, int depth) throws EvaluationException {
    // Since you're not allowed to shadow constants, they are inlined.
    EvaluationValue result = context.getParameters().get(token.getValue());
    if (result == null) {
      result =
          context.getConfiguration().getDataAccessor().getData(token.getValue(), token, context);
    }
    if (result == null) return EvaluationValue.UNDEFINED;

    if (result.isExpressionNode()) {
      result = result.getExpressionNode().solve(context, depth + 1);
    }
    return result;
  }
}
