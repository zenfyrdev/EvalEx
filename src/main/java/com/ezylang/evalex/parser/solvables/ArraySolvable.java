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
import com.ezylang.evalex.data.adapter.context.IndexAdapterContext;
import com.ezylang.evalex.parser.Token;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ArraySolvable extends AdapterBackedSolvable {

  private final Solvable[] params;
  private final Token token;

  @Override
  public EvaluationValue solve(EvaluationContext context, int depth) throws EvaluationException {
    EvaluationValue array = params[0].solve(context, depth + 1);
    if (array.isNullValue()) throw EvaluationException.ofUnsupportedDataTypeInOperation(token);

    TypeAdapter<Object> adapter = this.getAdapter(array.getValue().getClass(), context);

    if (adapter == null) {
      return EvaluationValue.UNDEFINED;
    }

    return adapter.getIndex(
        new IndexAdapterContext<>(array.getValue(), params[1], token, context.getConfiguration()),
        context);
  }
}
