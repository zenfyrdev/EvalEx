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
import com.ezylang.evalex.data.adapter.TypeAdapter;
import com.ezylang.evalex.data.adapter.context.MethodAdapterContext;
import com.ezylang.evalex.data.adapter.context.PropertyAdapterContext;
import com.ezylang.evalex.parser.Token;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class StructureSolvable extends AdapterBackedSolvable {

  private final Solvable[] params;
  private final Token token;
  private final Token nameToken;
  private final Solvable[] funcParams;

  @Override
  public EvaluationValue solve(EvaluationContext context, int depth) throws EvaluationException {
    EvaluationValue structure = this.params[0].solve(context, depth + 1);

    if (structure.isNullValue()) return EvaluationValue.UNDEFINED;

    TypeAdapter<Object> adapter = this.getAdapter(structure.getValue().getClass(), context);

    if (adapter == null) return EvaluationValue.UNDEFINED;

    EvaluationValue value;
    if (nameToken.getType() != Token.TokenType.FUNCTION) {
      value = adapter.getProperty(
          new PropertyAdapterContext<>(
              structure.getValue(), nameToken.getValue(), nameToken, context.getConfiguration()),
          context);
    } else {
      value = adapter.callFunction(
          new MethodAdapterContext<>(
              structure.getValue(),
              nameToken.getValue(),
              nameToken,
              funcParams,
              context.getConfiguration()),
          context);
    }

    if (value.isNullValue()) return EvaluationValue.UNDEFINED;

    return value;
  }
}
