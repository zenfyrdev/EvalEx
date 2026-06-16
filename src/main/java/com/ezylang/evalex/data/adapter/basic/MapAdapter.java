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

import com.ezylang.evalex.EvaluationContext;
import com.ezylang.evalex.EvaluationException;
import com.ezylang.evalex.Expression;
import com.ezylang.evalex.data.EvaluationValue;
import com.ezylang.evalex.data.adapter.TypeAdapter;
import com.ezylang.evalex.data.adapter.context.MethodAdapterContext;
import com.ezylang.evalex.data.adapter.context.PropertyAdapterContext;
import com.ezylang.evalex.functions.FunctionIfc;
import java.util.Map;

public class MapAdapter implements TypeAdapter<Map<?, ?>> {

  @Override
  public EvaluationValue getProperty(
      PropertyAdapterContext<Map<?, ?>> context, EvaluationContext evalContext) {
    var _obj = context.getObject();
    if (!_obj.containsKey(context.getName())) return EvaluationValue.UNDEFINED;
    return Expression.convertValue(_obj.get(context.getName()), context.getConfig());
  }

  @Override
  public EvaluationValue callFunction(
      MethodAdapterContext<Map<?, ?>> context, EvaluationContext evalContext)
      throws EvaluationException {
    if (!context.getObject().containsKey(context.getName())) return EvaluationValue.UNDEFINED;
    Object _obj = context.getObject().get(context.getName());
    if (!(_obj instanceof EvaluationValue)) return EvaluationValue.UNDEFINED;
    EvaluationValue value = (EvaluationValue) _obj;

    if (!(value.getValue() instanceof FunctionIfc)) return EvaluationValue.UNDEFINED;
    FunctionIfc function = (FunctionIfc) value.getValue();
    EvaluationValue[] funcArgs = new EvaluationValue[context.getArgs().length];
    for (int i = 0; i < context.getArgs().length; i++) {
      if (function.isParameterLazy(i)) {
        funcArgs[i] = Expression.convertValue(context.getArgs()[i], context.getConfig());
      } else {
        funcArgs[i] = context.getArgs()[i].solve(evalContext);
      }
    }

    function.validatePreEvaluation(context.getToken(), funcArgs);
    return function.evaluate(evalContext, context.getToken(), funcArgs);
  }
}
