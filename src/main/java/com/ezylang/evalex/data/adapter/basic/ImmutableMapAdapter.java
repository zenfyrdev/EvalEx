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
package com.ezylang.evalex.data.adapter.basic;

import com.ezylang.evalex.Expression;
import com.ezylang.evalex.data.EvaluationValue;
import com.ezylang.evalex.data.adapter.ImmutableTypeAdapter;
import com.ezylang.evalex.data.adapter.context.MethodAdapterContext;
import com.ezylang.evalex.data.adapter.context.PropertyAdapterContext;
import com.ezylang.evalex.functions.FunctionIfc;
import com.ezylang.evalex.parser.solvables.ConstantSolvable;
import com.ezylang.evalex.parser.solvables.FunctionSolvable;
import com.ezylang.evalex.parser.solvables.Solvable;
import java.util.Map;

public class ImmutableMapAdapter extends MapAdapter implements ImmutableTypeAdapter<Map<?, ?>> {

  @Override
  public Solvable resolveConstantProperty(PropertyAdapterContext<Map<?, ?>> context) {
    var _obj = context.getObject();
    if (!_obj.containsKey(context.getName())) return Solvable.UNDEFINED;
    return new ConstantSolvable(
        Expression.convertValue(_obj.get(context.getName()), context.getConfig()));
  }

  @Override
  public Solvable resolveConstantFunction(MethodAdapterContext<Map<?, ?>> context) {
    if (!context.getObject().containsKey(context.getName())) return Solvable.UNDEFINED;
    Object _obj = context.getObject().get(context.getName());
    if (!(_obj instanceof EvaluationValue)) return Solvable.UNDEFINED;
    EvaluationValue value = (EvaluationValue) _obj;

    if (!(value.getValue() instanceof FunctionIfc)) return Solvable.UNDEFINED;
    FunctionIfc def = (FunctionIfc) value.getValue();
    return new FunctionSolvable(def, context.getArgs(), context.getToken());
  }
}
